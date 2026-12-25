import SwiftUI
import SharedKeyboard

/// Both dials with the space around them. The keyboard and the preview in the app's settings use it.
struct KeyboardDialRow: View {
    @ObservedObject var viewModel: KeyboardViewModel
    let keyboardSize: CGSize
    var onTouch: (Float, Float, Bool, Bool, Bool) -> Void

    var body: some View {
        let metrics = DialRowFit.shared.place(
            width: keyboardSize.width,
            height: keyboardSize.height,
            dialSize: viewModel.dialSize
        )

        HStack(spacing: metrics.spacing) {
            dial(
                isLeft: true,
                activeDirection: viewModel.leftDirection != .none ? viewModel.leftDirection : viewModel.lockedLeftDirection,
                controllerStick: viewModel.leftControllerStickNormalized
            )
            .frame(width: metrics.leftSize, height: metrics.leftSize)

            dial(
                isLeft: false,
                activeDirection: viewModel.rightDirection,
                controllerStick: viewModel.rightControllerStickNormalized
            )
            .frame(width: metrics.rightSize, height: metrics.rightSize)
            .offset(x: metrics.rightOffset)
        }
        .frame(
            width: metrics.leftSize + metrics.rightSize + metrics.spacing,
            height: metrics.areaHeight,
            alignment: .center
        )
        .frame(maxWidth: .infinity, maxHeight: .infinity, alignment: .center)
        .padding(.top, metrics.topInset)
        .padding(.bottom, metrics.bottomInset)
        .padding(.horizontal, metrics.horizontalPadding)
    }

    private func dial(
        isLeft: Bool,
        activeDirection: WheelDirection,
        controllerStick: (x: Float, y: Float)
    ) -> JoystickView {
        JoystickView(
            isRightSide: isLeft == viewModel.isLeftHanded,
            activeDirection: activeDirection,
            keyboardMode: viewModel.keyboardMode,
            isEfficiency: viewModel.isEfficiency,
            sixSectionMode: viewModel.sixSectionMode,
            keyboardLanguage: viewModel.keyboardLanguage,
            colorPaletteKey: viewModel.colorPaletteKey,
            fontPreference: viewModel.fontPreference,
            customNormalSections: viewModel.customNormalSections,
            customShiftedSections: viewModel.customShiftedSections,
            paletteRefreshToken: viewModel.paletteRefreshToken,
            isPureBlack: viewModel.isPureBlack,
            labelSize: viewModel.labelSize,
            dialSize: viewModel.dialSize,
            highEmphasis: viewModel.highEmphasisPreview,
            controllerStickNormalized: controllerStick
        ) { dx, dy, isDownOrMove, isUp in
            onTouch(dx, dy, isLeft, isDownOrMove, isUp)
        }
    }
}
