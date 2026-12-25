import SwiftUI

/// A slider that saves its value when the user lets go. `onSave` returns false when it could not save.
struct SaveOnReleaseSlider: View {
    let title: String
    let value: Int
    let range: ClosedRange<Int>
    let step: Int
    let valueText: (Int) -> String
    let onSave: (Int) async -> Bool

    /// What the user has chosen, until it is the saved value.
    @State private var draft: Int?

    private var shownValue: Int { draft ?? value }

    var body: some View {
        VStack(alignment: .leading, spacing: 4) {
            Text("\(title): \(valueText(shownValue))")
            slider(onChange: { draft = $0 }, onRelease: saveDraft)
                // VoiceOver changes the value without a touch that ends, so there every step saves
                .accessibilityRepresentation {
                    slider(onChange: { draft = $0; saveDraft() }, onRelease: {})
                        .accessibilityValue(valueText(shownValue))
                }
        }
        .onChange(of: value) {
            if draft == value { draft = nil }
        }
    }

    private func slider(onChange: @escaping (Int) -> Void, onRelease: @escaping () -> Void) -> some View {
        Slider(
            value: Binding(get: { Double(shownValue) }, set: { onChange(Int($0.rounded())) }),
            in: Double(range.lowerBound)...Double(range.upperBound),
            step: Double(step)
        ) {
            Text(title)
        } onEditingChanged: { isEditing in
            if !isEditing { onRelease() }
        }
    }

    private func saveDraft() {
        guard let chosen = draft else { return }
        Task {
            let isSaved = await onSave(chosen)
            // Without a new value, nothing else ends the draft
            if draft == chosen && (!isSaved || chosen == value) { draft = nil }
        }
    }
}
