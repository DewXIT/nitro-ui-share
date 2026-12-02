package com.margelo.nitro.nitrouilibs.share

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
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

class HybridShare : HybridShareSpec() {
  companion object : HybridShareSpec.Companion {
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
      val activity = ShareActivity.current.get()
        ?: return Promise.rejected(IllegalStateException("No Activity is available to show the share sheet."))

      val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, parts.joinToString("\n"))
        content.title?.let { putExtra(Intent.EXTRA_SUBJECT, it) }
      }
      val chooser = Intent.createChooser(send, content.title)
      return try {
        activity.startActivity(chooser)
        Promise.resolved(ShareResult(ShareStatus.PRESENTED, null))
      } catch (error: ActivityNotFoundException) {
        Promise.rejected(IllegalStateException("No app can share this content.", error))
      }
    }
  }
}
