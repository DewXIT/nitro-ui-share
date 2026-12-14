package com.margelo.nitro.nitrouilibs.share

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.margelo.nitro.core.Promise
import com.margelo.nitroui.runtime.NitroActivity
import com.margelo.nitroui.runtime.NitroActivityInitializer
import java.lang.ref.WeakReference

/** Keeps the current Activity so the chooser opens in the app's task. */
object ShareActivity : NitroActivityInitializer {
  internal var current = WeakReference<NitroActivity>(null)

  override fun onCreate(activity: NitroActivity) {
    current = WeakReference(activity)
  }
}

/**
 * Android reports which app was picked from the chooser through the
 * IntentSender passed to `Intent.createChooser`, but not whether anything was
 * sent. The promise resolves when the Activity resumes after the chooser (or
 * the picked app) closes: `completed` with the picked package, or `dismissed`.
 */
class HybridShare : HybridShareSpec() {
  companion object : HybridShareSpec.Companion {
    private var pending: Promise<ShareResult>? = null

    override fun share(content: ShareContent): Promise<ShareResult> {
      content.url?.takeIf { it.isNotEmpty() }?.let { link ->
        if (link.any { it.isWhitespace() } || Uri.parse(link).scheme.isNullOrEmpty()) {
          return Promise.rejected(IllegalArgumentException("$link is not a valid URL."))
        }
      }
      val parts = listOfNotNull(content.text?.takeIf { it.isNotEmpty() }, content.url?.takeIf { it.isNotEmpty() })
      if (parts.isEmpty()) {
        return Promise.rejected(IllegalArgumentException("Share.share needs text or url."))
      }
      if (pending != null) {
        return Promise.rejected(IllegalStateException("A share sheet is already open."))
      }
      val activity = ShareActivity.current.get()
        ?: return Promise.rejected(IllegalStateException("No Activity is available to show the share sheet."))

      val lifecycle = activity.lifecycle
      if (lifecycle.currentState != Lifecycle.State.RESUMED) {
        return Promise.rejected(IllegalStateException("The app must be in the foreground to share."))
      }

      val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, parts.joinToString("\n"))
        content.title?.let { putExtra(Intent.EXTRA_SUBJECT, it) }
      }

      // The chooser sends this broadcast back with the picked component.
      val action = "${activity.packageName}.nitrouishare.TARGET_CHOSEN"
      var chosen: String? = null
      val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
          val component: ComponentName? =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
              intent.getParcelableExtra(Intent.EXTRA_CHOSEN_COMPONENT, ComponentName::class.java)
            } else {
              @Suppress("DEPRECATION")
              intent.getParcelableExtra(Intent.EXTRA_CHOSEN_COMPONENT)
            }
          chosen = component?.packageName
        }
      }
      val promise = Promise<ShareResult>()
      var registered = false
      fun cleanup(observer: LifecycleEventObserver) {
        pending = null
        lifecycle.removeObserver(observer)
        if (registered) activity.unregisterReceiver(receiver)
      }

      // Adding an observer replays events up to RESUMED, so only a resume that
      // follows a pause (the chooser covering the Activity) ends the share.
      var paused = false
      val observer = object : LifecycleEventObserver {
        override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
          when (event) {
            Lifecycle.Event.ON_PAUSE -> paused = true
            Lifecycle.Event.ON_RESUME, Lifecycle.Event.ON_DESTROY -> {
              if (event == Lifecycle.Event.ON_RESUME && !paused) return
              cleanup(this)
              val target = chosen
              promise.resolve(
                if (target != null) ShareResult(ShareStatus.COMPLETED, target)
                else ShareResult(ShareStatus.DISMISSED, null)
              )
            }
            else -> {}
          }
        }
      }
      try {
        // The system adds the picked component. Scope the mutable callback to this app.
        val callback = PendingIntent.getBroadcast(
          activity,
          0,
          Intent(action).setPackage(activity.packageName),
          PendingIntent.FLAG_CANCEL_CURRENT or PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_MUTABLE
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          activity.registerReceiver(receiver, IntentFilter(action), Context.RECEIVER_NOT_EXPORTED)
        } else {
          @Suppress("UnspecifiedRegisterReceiverFlag")
          activity.registerReceiver(receiver, IntentFilter(action))
        }
        registered = true
        pending = promise
        lifecycle.addObserver(observer)
        activity.startActivity(Intent.createChooser(send, content.title, callback.intentSender))
      } catch (error: Exception) {
        cleanup(observer)
        promise.reject(IllegalStateException("Could not open the share sheet.", error))
      }
      return promise
    }
  }
}
