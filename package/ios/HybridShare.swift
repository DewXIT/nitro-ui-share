internal import Foundation
internal import NitroModules
internal import UIKit

final class HybridShare: HybridShareSpec {
  static func share(content: ShareContent) throws -> any Promise<ShareResult> {
    var items: [Any] = []
    if let text = content.text, text.isEmpty == false { items.append(text) }
    if let link = content.url {
      guard let url = URL(string: link), url.scheme?.isEmpty == false else {
        throw RuntimeError("\(link) is not a valid URL.")
      }
      items.append(url)
    }
    if items.isEmpty {
      throw RuntimeError("Share.share needs text or url.")
    }
    guard let presenter = topViewController() else {
      throw RuntimeError("No visible view controller can present the share sheet.")
    }

    let promise: any Promise<ShareResult> = .pending()
    let controller = UIActivityViewController(activityItems: items, applicationActivities: nil)
    controller.completionWithItemsHandler = { activityType, completed, _, error in
      if let error {
        promise.reject(error: RuntimeError(error.localizedDescription))
        return
      }
      promise.resolve(
        result: ShareResult(
          status: completed ? .completed : .dismissed,
          activityType: activityType?.rawValue
        )
      )
    }
    // iPad presents the sheet as a popover, which needs an anchor.
    if let popover = controller.popoverPresentationController {
      popover.sourceView = presenter.view
      popover.sourceRect = CGRect(x: presenter.view.bounds.midX, y: presenter.view.bounds.midY, width: 0, height: 0)
      popover.permittedArrowDirections = []
    }
    presenter.present(controller, animated: true)
    return promise
  }

  private static func topViewController() -> UIViewController? {
    let scenes = UIApplication.shared.connectedScenes.compactMap { $0 as? UIWindowScene }
    let scene = scenes.first { $0.activationState == .foregroundActive } ?? scenes.first
    let window = scene?.windows.first { $0.isKeyWindow } ?? scene?.windows.first
    var top = window?.rootViewController
    while let presented = top?.presentedViewController, presented.isBeingDismissed == false {
      top = presented
    }
    return top
  }
}
