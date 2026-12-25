import SwiftUI
import SharedKeyboard

/// Where the dials are below the top bar. A larger dial size uses the empty space, and the keyboard keeps its height.
struct DialRowMetrics {
    let rightSize: CGFloat
    let leftSize: CGFloat
    let areaHeight: CGFloat
    let horizontalPadding: CGFloat
    let spacing: CGFloat
    let topInset: CGFloat
    let bottomInset: CGFloat
    let rightOffset: CGFloat

    init(keyboardSize: CGSize, dialSize: DialSizePreset) {
        let space = CGFloat(dialSize.emptySpaceScale)
        horizontalPadding = 16 * space
        spacing = 18 * space
        topInset = 40 + 12 * space
        bottomInset = 8 * space
        rightOffset = -6 * space
        areaHeight = keyboardSize.height - topInset - bottomInset
        rightSize = min(areaHeight, (keyboardSize.width - horizontalPadding * 2 - spacing) / 2.08)
        // The left dial is a little taller than the dial area when the height is the limit. It may use the
        // bottom inset, but not more, or the keyboard's edge clips it.
        let fill = JoystickView.fill(for: dialSize)
        let drawnFraction = dialSize == .default_ ? fill : fill * (1 + JoystickView.borderRatio)
        leftSize = min(rightSize * 1.08, (areaHeight + bottomInset * 2) / drawnFraction)
    }
}

/// Both dials with the space around them. The keyboard and the preview in the app's settings use it.
struct KeyboardDialRow: View {
    @ObservedObject var viewModel: KeyboardViewModel
    let keyboardSize: CGSize
    var onTouch: (Float, Float, Bool, Bool, Bool) -> Void

    var body: some View {
        let metrics = DialRowMetrics(keyboardSize: keyboardSize, dialSize: viewModel.dialSize)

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
