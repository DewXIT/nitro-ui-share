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
 * - `completed`: the user picked a target. On iOS they also finished sharing;
 *   Android only reports which app was picked.
 * - `dismissed`: the user closed the sheet without picking a target.
 * - `presented`: no longer returned. Kept so existing code still compiles.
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
   * Shows the share sheet and resolves when it closes. Rejects when `content`
   * has neither `text` nor `url`, or (Android) when a sheet is already open.
   */
  static share(content: ShareContent): Promise<ShareResult>
}
