package com.margelo.nitro.nitrouilibs.share

import android.app.PendingIntent
import android.content.ActivityNotFoundException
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
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        activity.registerReceiver(receiver, IntentFilter(action), Context.RECEIVER_NOT_EXPORTED)
      } else {
        @Suppress("UnspecifiedRegisterReceiverFlag")
        activity.registerReceiver(receiver, IntentFilter(action))
      }
      // Mutable so the chooser can add the picked component. Android 14
      // requires a mutable PendingIntent to name its package explicitly.
      val callback = PendingIntent.getBroadcast(
        activity,
        0,
        Intent(action).setPackage(activity.packageName),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_MUTABLE
      )

      val promise = Promise<ShareResult>()
      pending = promise
      val lifecycle = activity.lifecycle
      // Adding an observer replays events up to RESUMED, so only a resume that
      // follows a pause (the chooser covering the Activity) ends the share.
      var paused = false
      val observer = object : LifecycleEventObserver {
        override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
          when (event) {
            Lifecycle.Event.ON_PAUSE -> paused = true
            Lifecycle.Event.ON_RESUME, Lifecycle.Event.ON_DESTROY -> {
              if (event == Lifecycle.Event.ON_RESUME && !paused) return
              lifecycle.removeObserver(this)
              activity.unregisterReceiver(receiver)
              pending = null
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
      lifecycle.addObserver(observer)

      return try {
        activity.startActivity(Intent.createChooser(send, content.title, callback.intentSender))
        promise
      } catch (error: ActivityNotFoundException) {
        lifecycle.removeObserver(observer)
        activity.unregisterReceiver(receiver)
        pending = null
        Promise.rejected(IllegalStateException("No app can share this content.", error))
      }
    }
  }
}
