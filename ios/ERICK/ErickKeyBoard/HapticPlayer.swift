import UIKit
import SharedKeyboard

/// Plays the shared haptic patterns on the phone with the impact generators of UIKit.
///
/// An impact has no length, so the type selects the generator style and the level sets the intensity.
@MainActor
final class HapticPlayer {
    // Kept and prepared, because a new generator starts late
    private let light = UIImpactFeedbackGenerator(style: .light)
    private let rigid = UIImpactFeedbackGenerator(style: .rigid)
    private let soft = UIImpactFeedbackGenerator(style: .soft)
    private let heavy = UIImpactFeedbackGenerator(style: .heavy)
    private var pendingImpacts: [DispatchWorkItem] = []

    /// Milliseconds between the impacts of an error, which stand in for its one long pulse.
    private static let errorImpactInterval = 60

    func prepare() {
        light.prepare()
        rigid.prepare()
        soft.prepare()
        heavy.prepare()
    }

    /// Plays the pattern once. It replaces a pattern that is still playing.
    func play(type: HapticType, level: HapticLevel) {
        let pulses = type.pattern(level: level)
        guard !pulses.isEmpty else { return }
        pendingImpacts.forEach { $0.cancel() }
        pendingImpacts = []

        let generators = generators(for: type)
        let starts = type == .errors
            ? generators.indices.map { $0 * Self.errorImpactInterval }
            : startTimes(of: pulses)
        for (generator, start) in zip(generators, starts) {
            impact(generator, intensity: intensity(for: level), afterMilliseconds: start)
        }
    }

    /// One generator for each impact of the type.
    private func generators(for type: HapticType) -> [UIImpactFeedbackGenerator] {
        switch type {
        case .utilityKeys: return [rigid]
        case .suggestions: return [light, light]
        case .errors: return [heavy, heavy, heavy]
        case .modeChanges: return [light, heavy]
        case .heldDelete: return [soft]
        default: return [light]
        }
    }

    /// Higher than the shared strengths, which are vibration motor values and feel faint as an impact.
    private func intensity(for level: HapticLevel) -> CGFloat {
        switch level {
        case .light: return 0.5
        case .medium: return 0.75
        default: return 1
        }
    }

    private func startTimes(of pulses: [HapticPulse]) -> [Int] {
        var end = 0
        return pulses.map { pulse in
            let start = end + Int(pulse.pauseMillis)
            end = start + Int(pulse.lengthMillis)
            return start
        }
    }

    private func impact(_ generator: UIImpactFeedbackGenerator, intensity: CGFloat, afterMilliseconds delay: Int) {
        guard delay > 0 else {
            generator.impactOccurred(intensity: intensity)
            generator.prepare()
            return
        }
        generator.prepare()
        let work = DispatchWorkItem {
            generator.impactOccurred(intensity: intensity)
            generator.prepare()
        }
        pendingImpacts.append(work)
        DispatchQueue.main.asyncAfter(deadline: .now() + .milliseconds(delay), execute: work)
    }
}
