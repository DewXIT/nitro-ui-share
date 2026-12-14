import { Android, iOS, type HybridObject } from 'nitro-core'

export * from '#nitro/Share'

/** What to share. Pass `text`, `url`, or both. */
export interface ShareContent {
  /** Plain text, such as a message or caption. */
  text?: string
  /** A link. iOS shows a rich preview for it. */
  url?: string
  /** Android: the subject in apps such as email. */
  title?: string
}

/**
 * How the share ended.
 * - `completed`: the activity finished on iOS or the user picked an app on Android.
 * - `dismissed`: the sheet closed without a completed activity or reported app selection.
 * - `presented`: kept for compatibility with existing code.
 */
export type ShareStatus = 'completed' | 'dismissed' | 'presented'

/** The result of {@linkcode Share.share}. */
export interface ShareResult {
  status: ShareStatus
  /**
   * The chosen target: an activity type on iOS, such as
   * `com.apple.UIKit.activity.Mail`, or a package name on Android, such as
   * `com.google.android.gm`.
   */
  activityType?: string
}

/** Opens the system share sheet. */
@iOS({ language: 'swift', implementation: { className: 'HybridShare' } })
@Android({ language: 'kotlin', implementation: { className: 'HybridShare' } })
export declare class Share extends HybridObject {
  /**
   * Resolves when the activity finishes on iOS or the app resumes on Android.
   * Rejects for missing content, an invalid URL, or a failure to open the sheet.
   * On Android, a second call while the sheet is open also rejects.
   */
  static share(content: ShareContent): Promise<ShareResult>
}
