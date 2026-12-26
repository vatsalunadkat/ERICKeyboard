import Foundation

/// Reports on the main queue when a stored setting changes, also when the host app changes it.
final class SettingsObserver: NSObject {
    private let defaults: UserDefaults
    private let keys: [String]
    private let onChange: () -> Void

    init(defaults: UserDefaults, keys: [String], onChange: @escaping () -> Void) {
        self.defaults = defaults
        self.keys = keys
        self.onChange = onChange
        super.init()
        keys.forEach { defaults.addObserver(self, forKeyPath: $0, options: [], context: nil) }
    }

    deinit {
        keys.forEach { defaults.removeObserver(self, forKeyPath: $0) }
    }

    override func observeValue(
        forKeyPath keyPath: String?,
        of object: Any?,
        change: [NSKeyValueChangeKey: Any]?,
        context: UnsafeMutableRawPointer?
    ) {
        let onChange = onChange
        DispatchQueue.main.async { onChange() }
    }
}
