import { Android, iOS, type HybridObject } from 'nitro-core'

export * from '#nitro/Share'

/** What to share. Pass `text`, `url`, or both. */
export interface ShareContent {
  /** Plain text, such as a message or caption. */
  text?: string
  /** A link. iOS shows a rich preview for it. */
  url?: string
  /** Android only: the subject for apps such as email, and the chooser title before Android 10. iOS ignores it. */
  title?: string
}

/**
 * How the share ended.
 * - `completed`: the user picked a target and finished (iOS).
 * - `dismissed`: the user closed the sheet without sharing (iOS).
 * - `presented`: the chooser opened. Android does not report what happened next.
 */
export type ShareStatus = 'completed' | 'dismissed' | 'presented'

/** The result of {@linkcode Share.share}. */
export interface ShareResult {
  status: ShareStatus
  /** iOS only: the chosen activity, such as `com.apple.UIKit.activity.Mail`. */
  activityType?: string
}

/** Opens the system share sheet. */
@iOS({ language: 'swift', implementation: { className: 'HybridShare' } })
@Android({ language: 'kotlin', implementation: { className: 'HybridShare' } })
export declare class Share extends HybridObject {
  /** Shows the share sheet. Rejects when `content` has neither `text` nor `url`. */
  static share(content: ShareContent): Promise<ShareResult>
}
