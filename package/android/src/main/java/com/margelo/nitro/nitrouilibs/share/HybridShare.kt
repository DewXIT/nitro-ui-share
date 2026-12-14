package com.margelo.nitro.nitrouilibs.share

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.service.chooser.ChooserResult
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.IntentCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.margelo.nitro.core.Promise
import com.margelo.nitroui.runtime.NitroActivity
import com.margelo.nitroui.runtime.NitroActivityInitializer
import java.lang.ref.WeakReference
import java.util.UUID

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
    private const val SELECTION_GRACE_MS = 300L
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

      // Keep late broadcasts from an earlier chooser out of the next request.
      val action = "${activity.packageName}.nitrouishare.TARGET_CHOSEN.${UUID.randomUUID()}"
      var chosen: String? = null
      var received = false
      lateinit var receiver: BroadcastReceiver
      val promise = Promise<ShareResult>()
      val handler = Handler(Looper.getMainLooper())
      var registered = false
      var returned = false
      var callback: PendingIntent? = null
      var launcher: ActivityResultLauncher<Intent>? = null
      lateinit var observer: LifecycleEventObserver

      fun cleanup() {
        handler.removeCallbacksAndMessages(null)
        pending = null
        lifecycle.removeObserver(observer)
        launcher?.unregister()
        if (registered) activity.unregisterReceiver(receiver)
        callback?.cancel()
      }

      fun finish() {
        if (pending !== promise) return
        cleanup()
        val target = chosen
        promise.resolve(
          if (target != null) ShareResult(ShareStatus.COMPLETED, target)
          else ShareResult(ShareStatus.DISMISSED, null)
        )
      }

      fun finishOnReturn() {
        if (!returned || lifecycle.currentState != Lifecycle.State.RESUMED) return
        if (received) {
          finish()
          return
        }
        // The result and the selection broadcast can arrive in either order.
        // Cancellation sends no broadcast, so bound the wait after returning.
        handler.removeCallbacksAndMessages(null)
        handler.postDelayed({
          if (lifecycle.currentState == Lifecycle.State.RESUMED) finish()
        }, SELECTION_GRACE_MS)
      }

      receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
          val selected = if (Build.VERSION.SDK_INT >= 35) {
            intent.getParcelableExtra(Intent.EXTRA_CHOOSER_RESULT, ChooserResult::class.java)?.selectedComponent
          } else null
          val component = selected ?: IntentCompat.getParcelableExtra(
            intent, Intent.EXTRA_CHOSEN_COMPONENT, ComponentName::class.java
          )
          chosen = component?.packageName
          received = true
          finishOnReturn()
        }
      }

      observer = LifecycleEventObserver { _, event ->
        when (event) {
          Lifecycle.Event.ON_RESUME -> finishOnReturn()
          Lifecycle.Event.ON_DESTROY -> finish()
          else -> {}
        }
      }

      try {
        // Android fills in the selection, so the one-shot callback must be mutable.
        val sender = PendingIntent.getBroadcast(
          activity,
          0,
          Intent(action).setPackage(activity.packageName),
          PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_MUTABLE
        )
        callback = sender
        ContextCompat.registerReceiver(activity, receiver, IntentFilter(action), ContextCompat.RECEIVER_NOT_EXPORTED)
        registered = true
        pending = promise
        lifecycle.addObserver(observer)
        // The result marks the chooser's return even in multi-window mode where
        // our host can remain resumed. The broadcast supplies the selected app.
        val request = activity.activityResultRegistry.register(action, ActivityResultContracts.StartActivityForResult()) {
          returned = true
          // Unregister only after the registry has finished dispatching the result.
          handler.post { finishOnReturn() }
        }
        launcher = request
        request.launch(Intent.createChooser(send, content.title, sender.intentSender))
      } catch (error: Exception) {
        cleanup()
        promise.reject(IllegalStateException("Could not open the share sheet.", error))
      }
      return promise
    }
  }
}
