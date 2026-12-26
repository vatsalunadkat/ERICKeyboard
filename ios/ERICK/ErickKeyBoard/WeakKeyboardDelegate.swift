import Foundation
import SharedKeyboard

/// Stands between the state machine and the keyboard. The state machine keeps its delegate, and the keyboard keeps the
/// state machine, so without this iOS could never free an old keyboard.
final class WeakKeyboardDelegate: NSObject, KeyboardActionDelegate {
    private weak var target: KeyboardActionDelegate?

    init(_ target: KeyboardActionDelegate) {
        self.target = target
        super.init()
    }

    func commitText(text: String) {
        target?.commitText(text: text)
    }

    func sendInputAction(action: InputAction) {
        target?.sendInputAction(action: action)
    }

    func replaceTextBeforeCursor(charsToDelete: Int32, text: String) {
        target?.replaceTextBeforeCursor(charsToDelete: charsToDelete, text: text)
    }

    func onModeChanged(mode: KeyboardMode) {
        target?.onModeChanged(mode: mode)
    }

    func onHapticFeedback(type: HapticType) {
        target?.onHapticFeedback(type: type)
    }

    func onSuggestionsUpdated(suggestions: [Suggestion]) {
        target?.onSuggestionsUpdated(suggestions: suggestions)
    }

    func getCurrentWordPrefix() -> String? {
        target?.getCurrentWordPrefix()
    }

    func getTextBeforeCursor(maxCharacters: Int32) -> String {
        target?.getTextBeforeCursor(maxCharacters: maxCharacters) ?? ""
    }

    func loadPredictionProfile() -> String {
        target?.loadPredictionProfile() ?? ""
    }

    func savePredictionProfile(serializedProfile: String) {
        target?.savePredictionProfile(serializedProfile: serializedProfile)
    }
}
