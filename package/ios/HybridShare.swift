internal import Foundation
internal import NitroModules
internal import UIKit

final class HybridShare: HybridShareSpec {
  static func share(content: ShareContent) throws -> any Promise<ShareResult> {
    // Errors reject the promise (as on Android) instead of throwing synchronously.
    let promise: any Promise<ShareResult> = .pending()
    func fail(_ message: String) -> any Promise<ShareResult> {
      promise.reject(error: RuntimeError(message))
      return promise
    }

    var items: [Any] = []
    if let text = content.text, text.isEmpty == false { items.append(text) }
    if let link = content.url, link.isEmpty == false {
      guard let url = URL(string: link), url.scheme?.isEmpty == false else {
        return fail("\(link) is not a valid URL.")
      }
      items.append(url)
    }
    if items.isEmpty {
      return fail("Share.share needs text or url.")
    }
    guard let presenter = topViewController() else {
      return fail("No visible view controller can present the share sheet.")
    }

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
