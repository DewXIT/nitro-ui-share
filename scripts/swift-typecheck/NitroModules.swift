// Stand-ins for the NitroModules Swift module, copied from
// nitro-core/native/apple/core/{Promise,RuntimeError,HybridObject}.swift
// with the C++ bridge parts removed, so the Swift sources type-check without the
// Swift 6.4 toolchain that Package.swift requires. Used by scripts/swift-typecheck.sh.
public import Foundation

public protocol Promise<T>: Sendable {
  associatedtype T
  func resolve(result: T)
  func reject(error: Error)
  func addOnResolvedListener(_: @escaping @Sendable (T) -> Void)
  func addOnRejectedListener(_: @escaping @Sendable (Error) -> Void)
}

extension Promise where T == Void {
  public func resolve() { self.resolve(result: ()) }
}

// Mirrors the generated Promise___<Module>__<Type> bridge classes.
public final class StubPromise<T>: Promise, @unchecked Sendable {
  public func resolve(result: T) {}
  public func reject(error: Error) {}
  public func addOnResolvedListener(_: @escaping @Sendable (T) -> Void) {}
  public func addOnRejectedListener(_: @escaping @Sendable (Error) -> Void) {}
}

@frozen
public struct RuntimeError: LocalizedError, CustomStringConvertible {
  public let message: String
  public var description: String { message }
  public var errorDescription: String? { description }
  public init(_ message: String) { self.message = message }
}

public protocol HybridObject: AnyObject, CustomStringConvertible {
  var memorySize: Int { get }
  func dispose()
  func toString() -> String
}

extension HybridObject {
  public var description: String { toString() }
  public var memorySize: Int { 0 }
  public func dispose() {}
  public func toString() -> String { "[HybridObject object]" }
}
