import SwiftUI

extension View {
    /// Says why ERICK did not save a layout, while there are reasons.
    func layoutNotSavedAlert(_ reasons: Binding<String?>, languageKey: String) -> some View {
        alert(
            erickText("Layout not saved", languageKey: languageKey),
            isPresented: Binding(get: { reasons.wrappedValue != nil }, set: { if !$0 { reasons.wrappedValue = nil } }),
            presenting: reasons.wrappedValue
        ) { _ in
            Button(erickText("OK", languageKey: languageKey), role: .cancel) {}
        } message: { text in
            Text(text)
        }
    }
}
