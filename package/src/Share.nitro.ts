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
 * - `completed`: the user picked a target and finished (iOS).
 * - `dismissed`: the user closed the sheet without sharing (iOS).
 * - `presented`: the chooser opened (Android).
 */
export type ShareStatus = 'completed' | 'dismissed' | 'presented'

/** The result of {@linkcode Share.share}. */
export interface ShareResult {
  status: ShareStatus
  /** The chosen activity on iOS, such as `com.apple.UIKit.activity.Mail`. */
  activityType?: string
}

/** Opens the system share sheet. */
@iOS({ language: 'swift', implementation: { className: 'HybridShare' } })
@Android({ language: 'kotlin', implementation: { className: 'HybridShare' } })
export declare class Share extends HybridObject {
  /** Shows the share sheet. Rejects when `content` has neither `text` nor `url`. */
  static share(content: ShareContent): Promise<ShareResult>
}
