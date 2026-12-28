import UIKit
import SwiftUI
import GameController
import CoreHaptics
import AudioToolbox
import SharedKeyboard // Import the KMP shared module

// 3. iOS input method core controller
class KeyboardViewController: UIInputViewController, KeyboardActionDelegate, UIGestureRecognizerDelegate {

    var stateMachine: KeyboardStateMachine!
    var viewModel = KeyboardViewModel()
    private let keyboardLogic = KeyboardLogic()
    private let deadzoneRadius: Float = 40
    private var currentController: GCController?
    private var controllerHapticEngine: CHHapticEngine?
    private var controllerHapticPlayer: CHHapticPatternPlayer?
    private let hapticPlayer = HapticPlayer()
    private var activeControllerSticks = 0
    /// Whether this keyboard missed stick positions. A stick that is pushed in the next one was not pushed for ERICK.
    private var hasMissedSticks = true
    private var localControllerTimer: Timer?
    private var prevLocalLeftActive = false
    private var prevLocalRightActive = false
    private var controllerBridgeTimer: Timer?
    private var prevBridgeLeftActive = false
    private var prevBridgeRightActive = false
    private var hasRegisteredControllerObservers = false
    private var isDispatchingControllerInput = false
    private var isKeyboardVisible = false
    /// The counters of the bridge at the last poll. A button without an entry starts at its next count.
    private var seenBridgePresses: [ControllerButton: Int] = [:]
    private let recentEmojisStore = RecentEmojisStore()
    private let blockedWordsStore = BlockedWordsStore()
    private var lastStoredBlockedWords: Set<String> = []
    /// What the state machine uses now. It starts with Auto-Capitalize on.
    private var isAutoCapitalizationApplied = true
    /// The settings that a practice lesson in the host app changes.
    private static let lessonSettingKeys = ["six_section_dial", "layout_type", "input_mode"]
    private var appliedLessonSettings: [String?] = []
    private var lessonSettingsObserver: SettingsObserver?
    private static let blockedMessageDuration: TimeInterval = 1.5
    private var blockedMessageToken = UUID()
    private var emojiBackspaceToken = UUID()
    private var waitingSuggestion: WaitingSuggestion?
    /// While this is set, iOS still reports the steps of an accepted suggestion one by one.
    private var ignoredReportsToken: UUID?
    private static let longestCursorCheck: TimeInterval = 0.3
    /// One photo for the whole process, because iOS can keep the controllers of earlier keyboards in memory.
    private static var loadedBackground: (version: Int, photo: UIImage?) = (0, nil)
    private var heightConstraint: NSLayoutConstraint?
    
    private static let appGroupId = "group.com.vatoo.erick"
    private var appGroupDefaults: UserDefaults? { UserDefaults(suiteName: Self.appGroupId) }
    private static let controllerBridgeStaleInterval: TimeInterval = 0.2
    private static let defaultKeyboardHeight: CGFloat = 280 // Comfortable touch typing

    override func viewDidLoad() {
        super.viewDidLoad()
        
        // --- Initialize the cross-platform state machine ---
        // Kotlin global functions are auto-namespaced under a 'Kt' suffix in Swift
//        stateMachine = // Swift now naturally calls the secondary constructor we wrote
        // Use the Kotlin factory (KeyboardFactory) to create the engine
        stateMachine = KeyboardFactory.shared.createEngine(delegate: WeakKeyboardDelegate(self))
        
        // Read layout preference and apply to the state machine
        applyLayoutPreference()
        viewModel.recentEmojis = recentEmojisStore.load()
        
        // --- UI mounting and closure wiring ---
        let containerView = KeyboardContainerView(viewModel: viewModel) { [weak self] dx, dy, isLeft, isDown, isUp in
            self?.handleTouch(dx: dx, dy: dy, isLeft: isLeft, isDown: isDown, isUp: isUp)
        } onTouchCancelled: { [weak self] isLeft in
            self?.cancelTouch(isLeft: isLeft)
        } onSettingsOpened: { [weak self] in
            self?.handleSettingsOpened()
        } onSettingsChanged: { [weak self] in
            self?.handleSettingsChanged()
        } onSuggestionTapped: { [weak self] index in
            self?.onSuggestionTapped(index)
        } onSuggestionLongPressed: { [weak self] index in
            self?.askToBlockSuggestion(index)
        } onBlockConfirmed: { [weak self] in
            self?.blockPromptedWord()
        } onBlockCancelled: { [weak self] in
            self?.dismissBlockPrompt()
        } onEmojiButtonTapped: { [weak self] in
            self?.toggleEmojiPanel()
        } onEmojiCommitText: { [weak self] text in
            self?.commitEmojiText(text)
        } onEmojiBackspacePressStarted: { [weak self] in
            self?.startEmojiBackspaceRepeat()
        } onEmojiBackspacePressEnded: { [weak self] in
            self?.stopEmojiBackspaceRepeat()
        } onNumpadButtonTapped: { [weak self] in
            self?.stateMachine.toggleNumpad()
        } onNumpadKey: { [weak self] key in
            self?.stateMachine.commitNumpadKey(key: key)
        } onNumpadBackspacePressStarted: { [weak self] in
            self?.stateMachine.pressNumpadBackspace()
        } onNumpadBackspacePressEnded: { [weak self] in
            self?.stateMachine.releaseNumpadBackspace()
        } onNumpadBackspacePressCancelled: { [weak self] in
            self?.stateMachine.cancelNumpadBackspace()
        } onGamerButtonTapped: { [weak self] in
            self?.stateMachine.toggleGamerWheel()
        } onGamerTouch: { [weak self] x, y, touch in
            self?.stateMachine.handleGamerTouch(x: x, y: y, touch: touch)
            self?.refreshViewState()
        } onGamerFieldChosen: { [weak self] direction in
            self?.stateMachine.chooseGamerField(direction: direction)
            self?.refreshViewState()
        }
        
        // Use UIHostingController to wrap SwiftUI into a traditional UIKit View
        let hostingController = UIHostingController(rootView: containerView)
        hostingController.view.translatesAutoresizingMaskIntoConstraints = false
        hostingController.view.backgroundColor = .clear
        
        self.addChild(hostingController)
        self.view.addSubview(hostingController.view)
        hostingController.didMove(toParent: self)

        let touchObserver = UIGestureRecognizer()
        touchObserver.delegate = self
        self.view.addGestureRecognizer(touchObserver)
        
        // Set up iOS Auto Layout constraints (fill the screen, height from the keyboard height setting)
        let heightConstraint = self.view.heightAnchor.constraint(equalToConstant: Self.defaultKeyboardHeight)
        heightConstraint.priority = .init(999)
        self.heightConstraint = heightConstraint
        updateKeyboardHeight()
        
        // 2. Activate all constraints
        NSLayoutConstraint.activate([
            hostingController.view.leftAnchor.constraint(equalTo: self.view.leftAnchor),
            hostingController.view.rightAnchor.constraint(equalTo: self.view.rightAnchor),
            hostingController.view.topAnchor.constraint(equalTo: self.view.topAnchor),
            hostingController.view.bottomAnchor.constraint(equalTo: self.view.bottomAnchor),
            heightConstraint
        ])
        
        // Physical controller input (DualShock 4 and other Bluetooth controllers)
        setupControllerInput()
        startControllerBridgePolling()
    }
    
    /// The run loop keeps each timer until it is invalidated, also when the keyboard was loaded and never shown.
    deinit {
        localControllerTimer?.invalidate()
        controllerBridgeTimer?.invalidate()
    }

    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        isKeyboardVisible = false
        lessonSettingsObserver = nil
        acceptWaitingSuggestion()
        localControllerTimer?.invalidate()
        localControllerTimer = nil
        controllerBridgeTimer?.invalidate()
        controllerBridgeTimer = nil
        stopEmojiBackspaceRepeat()
        stateMachine.cancelNumpadBackspace()
        cancelControllerSticks()
        cancelTouch(isLeft: true)
        cancelTouch(isLeft: false)
        // Closes the wheel, so that a stick types no phrase while the keyboard is hidden. viewWillAppear turns it on again.
        stateMachine.setGamerModeEnabled(enabled: false)
        stopControllerHaptics()
    }

    override func viewDidDisappear(_ animated: Bool) {
        super.viewDidDisappear(animated)
        // A controller that stays in memory must not keep an earlier photo. viewWillAppear sets it again.
        viewModel.backgroundPhoto = nil
    }
    
    // MARK: - GameController (DualShock 4, etc.)
    private static let controllerDeadZone: Float = 0.25
    /// Milliseconds, the pulse of a letter. A longer pulse is a continuous event, because a transient one has no length.
    private static let longestTransientPulse: Int64 = 18
    
    private func setupControllerInput() {
        if !hasRegisteredControllerObservers {
            NotificationCenter.default.addObserver(
                self,
                selector: #selector(controllerDidConnect),
                name: .GCControllerDidConnect,
                object: nil
            )
            NotificationCenter.default.addObserver(
                self,
                selector: #selector(controllerDidDisconnect),
                name: .GCControllerDidDisconnect,
                object: nil
            )
            hasRegisteredControllerObservers = true
        }
        GCController.startWirelessControllerDiscovery {}
        setupCurrentController()
    }
    
    @objc private func controllerDidConnect(_ note: Notification) {
        DispatchQueue.main.async { [weak self] in
            self?.setupCurrentController()
        }
    }
    
    @objc private func controllerDidDisconnect(_ note: Notification) {
        DispatchQueue.main.async { [weak self] in
            guard let self = self else { return }
            self.stopControllerHaptics()
            self.currentController = nil
            self.localControllerTimer?.invalidate()
            self.localControllerTimer = nil
            self.prevLocalLeftActive = false
            self.prevLocalRightActive = false
            self.viewModel.updateControllerSticks(left: (0, 0), right: (0, 0))
            self.cancelControllerSticks()
        }
    }
    
    private func setupCurrentController() {
        guard let controller = GCController.controllers().first,
              let _ = controller.extendedGamepad else { return }

        if currentController !== controller {
            currentController = controller
            prepareControllerHaptics()
        } else if controllerHapticEngine == nil {
            prepareControllerHaptics()
        }

        startLocalControllerPolling()
        listenToControllerButtons()
    }

    /// A poll can miss a short press, so the controller reports each one. It has only one handler for each button, and
    /// iOS can keep hidden keyboards in memory: only the visible keyboard may set the handlers.
    private func listenToControllerButtons() {
        guard isKeyboardVisible, let gamepad = currentController?.extendedGamepad else { return }
        let buttons: [(GCControllerButtonInput?, ControllerButton)] = [
            (gamepad.buttonOptions, .select), (gamepad.buttonA, .a), (gamepad.buttonB, .b)
        ]
        for (input, button) in buttons {
            input?.pressedChangedHandler = { [weak self] _, _, isPressed in
                guard isPressed else { return }
                self?.dispatchControllerButton(button)
            }
        }
    }

    /// Only for the visible keyboard: a controller can also connect while iOS keeps a hidden one in memory.
    private func startLocalControllerPolling() {
        localControllerTimer?.invalidate()
        guard isKeyboardVisible else { return }
        localControllerTimer = Timer.scheduledTimer(withTimeInterval: 1.0 / 60.0, repeats: true) { [weak self] _ in
            self?.pollLocalController()
        }
        RunLoop.main.add(localControllerTimer!, forMode: .common)
    }

    private func pollLocalController() {
        guard let extended = currentController?.extendedGamepad else { return }

        let lx = extended.leftThumbstick.xAxis.value
        let ly = extended.leftThumbstick.yAxis.value
        let rx = extended.rightThumbstick.xAxis.value
        let ry = extended.rightThumbstick.yAxis.value

        viewModel.updateControllerSticks(
            left: normalizedControllerStick(x: lx, y: ly),
            right: normalizedControllerStick(x: rx, y: ry)
        )

        dispatchControllerInput(leftX: lx, leftY: ly, rightX: rx, rightY: ry)

        DispatchQueue.main.async { [weak self] in
            self?.refreshViewState()
        }
    }
    
    private func normalizedControllerStick(x: Float, y: Float) -> (x: Float, y: Float) {
        let dead = Self.controllerDeadZone
        var nx = x
        var ny = y
        let mag = sqrt(nx * nx + ny * ny)
        if mag > dead {
            let scale = (mag - dead) / (1 - dead)
            nx = (nx / mag) * scale
            ny = (ny / mag) * scale
        } else {
            nx = 0
            ny = 0
        }
        return (nx, ny)
    }

    /// The user must see what a stick or a button does, and the keyboard's own settings cover the wheel and the dials.
    private var isControllerInputAllowed: Bool {
        isKeyboardVisible && !viewModel.showSettings
    }

    /// Ends both sticks without a choice and without typing. Zeros would be a release.
    private func cancelControllerSticks() {
        activeControllerSticks = 0
        hasMissedSticks = true
        stateMachine.cancelSticks()
        refreshViewState()
    }

    private func dispatchControllerInput(leftX: Float, leftY: Float, rightX: Float, rightY: Float) {
        let isListening = isControllerInputAllowed && !hasMissedSticks
        hasMissedSticks = false
        if isListening {
            let activeSticks = [hypot(leftX, leftY), hypot(rightX, rightY)].filter { $0 > Self.controllerDeadZone }.count
            if activeSticks > activeControllerSticks {
                prepareHaptics()
            }
            if activeSticks != activeControllerSticks {
                acceptWaitingSuggestion()
            }
            activeControllerSticks = activeSticks
        }

        isDispatchingControllerInput = true
        defer { isDispatchingControllerInput = false }
        // GameController gives up as a positive y, but the shared code reads y as on a screen, where up is negative
        stateMachine.handleControllerInput(
            leftX: leftX, leftY: -leftY, rightX: rightX, rightY: -rightY, isListening: isListening
        )
    }

    private func dispatchControllerButton(_ button: ControllerButton) {
        guard isControllerInputAllowed, viewModel.isGamerModeEnabled else { return }
        acceptWaitingSuggestion()
        isDispatchingControllerInput = true
        defer { isDispatchingControllerInput = false }
        stateMachine.handleControllerButton(button: button)
        refreshViewState()
    }

    private func prepareControllerHaptics() {
        stopControllerHaptics()
        controllerHapticEngine = currentController?.haptics?.createEngine(withLocality: GCHapticsLocality.default)
    }

    private func stopControllerHaptics() {
        controllerHapticPlayer = nil
        controllerHapticEngine?.stop(completionHandler: nil)
        controllerHapticEngine = nil
    }

    private func performControllerHaptic(type: HapticType, level: HapticLevel) {
        let pulses = type.pattern(level: level)
        guard !pulses.isEmpty else { return }
        if controllerHapticEngine == nil {
            prepareControllerHaptics()
        }
        guard let engine = controllerHapticEngine else { return }

        let parameters = [
            CHHapticEventParameter(parameterID: CHHapticEvent.ParameterID.hapticIntensity, value: controllerIntensity(for: level)),
            CHHapticEventParameter(parameterID: CHHapticEvent.ParameterID.hapticSharpness, value: controllerSharpness(for: type))
        ]
        var start: TimeInterval = 0
        let events = pulses.map { pulse -> CHHapticEvent in
            start += TimeInterval(pulse.pauseMillis) / 1000
            let length = TimeInterval(pulse.lengthMillis) / 1000
            defer { start += length }
            return pulse.lengthMillis > Self.longestTransientPulse
                ? CHHapticEvent(eventType: .hapticContinuous, parameters: parameters, relativeTime: start, duration: length)
                : CHHapticEvent(eventType: .hapticTransient, parameters: parameters, relativeTime: start)
        }

        do {
            try engine.start()
            // Stop the pattern before, so that two patterns never play at the same time
            try? controllerHapticPlayer?.stop(atTime: CHHapticTimeImmediate)
            let player = try engine.makePlayer(with: CHHapticPattern(events: events, parameters: []))
            try player.start(atTime: CHHapticTimeImmediate)
            controllerHapticPlayer = player
        } catch {
            stopControllerHaptics()
        }
    }

    private func controllerIntensity(for level: HapticLevel) -> Float {
        switch level {
        case .light: return 0.45
        case .medium: return 0.85
        default: return 1
        }
    }

    private func controllerSharpness(for type: HapticType) -> Float {
        switch type {
        case .utilityKeys, .modeChanges: return 0.55
        case .errors: return 0.8
        case .heldDelete: return 1
        default: return 0.3
        }
    }

    // MARK: - App Group bridge (host app reads controller, keyboard extension reads)
    private func startControllerBridgePolling() {
        controllerBridgeTimer?.invalidate()
        controllerBridgeTimer = Timer.scheduledTimer(withTimeInterval: 1.0 / 60.0, repeats: true) { [weak self] _ in
            self?.pollControllerBridge()
        }
        RunLoop.main.add(controllerBridgeTimer!, forMode: .common)
    }
    
    private func pollControllerBridge() {
        if currentController?.extendedGamepad != nil {
            // This keyboard gets the presses itself, so the ones that the app counts now must not come again later
            seenBridgePresses = [:]
            return
        }

        guard let defaults = appGroupDefaults else { return }
        let now = Date().timeIntervalSince1970
        // The app removes the time when the controller goes away
        let ts = defaults.object(forKey: "controller_timestamp") as? TimeInterval
        let isStale = ts.map { now - $0 >= Self.controllerBridgeStaleInterval } ?? true
        if isStale {
            if prevBridgeLeftActive || prevBridgeRightActive {
                viewModel.updateControllerSticks(left: (0, 0), right: (0, 0))
                cancelControllerSticks()
            }
            prevBridgeLeftActive = false
            prevBridgeRightActive = false
            // Also when both sticks were in the center: a stick can be pushed before the data comes back
            hasMissedSticks = true
            return
        }
        
        let lnx = defaults.object(forKey: "controller_left_x") as? Float ?? 0
        let lny = defaults.object(forKey: "controller_left_y") as? Float ?? 0
        let rnx = defaults.object(forKey: "controller_right_x") as? Float ?? 0
        let rny = defaults.object(forKey: "controller_right_y") as? Float ?? 0
        
        let leftActive = abs(lnx) > 0.01 || abs(lny) > 0.01
        let rightActive = abs(rnx) > 0.01 || abs(rny) > 0.01

        viewModel.updateControllerSticks(left: (lnx, lny), right: (rnx, rny))

        // Route through the KMP state machine's dedicated controller handler
        // Note: bridge values are already dead-zone-filtered and normalized [0..1]
        // by ControllerBridge.tick(), so pass them as raw axis values and let
        // the state machine's normalizeControllerStick() handle scaling.
        dispatchControllerInput(leftX: lnx, leftY: lny, rightX: rnx, rightY: rny)

        DispatchQueue.main.async { [weak self] in
            self?.refreshViewState()
        }

        prevBridgeLeftActive = leftActive
        prevBridgeRightActive = rightActive

        dispatchBridgeButtons(from: defaults)
    }

    /// The app counts the presses, so a short one between two polls is not lost.
    private func dispatchBridgeButtons(from defaults: UserDefaults) {
        let keys: [(ControllerButton, String)] = [
            (.select, "controller_select_presses"), (.a, "controller_a_presses"), (.b, "controller_b_presses")
        ]
        for (button, key) in keys {
            let count = defaults.integer(forKey: key)
            let seen = seenBridgePresses[button] ?? count
            seenBridgePresses[button] = count
            for _ in 0..<max(0, count - seen) {
                dispatchControllerButton(button)
            }
        }
    }
    
    /// Asked at the start of every touch on the keyboard: the dials, the suggestions and the emoji panel.
    /// The recognizer never takes the touch.
    func gestureRecognizer(_ gestureRecognizer: UIGestureRecognizer, shouldReceive touch: UITouch) -> Bool {
        prepareHaptics()
        acceptWaitingSuggestion()
        return false
    }

    // --- Core dispatch: feed iOS touch data to the Kotlin state machine ---
    func handleTouch(dx: Float, dy: Float, isLeft: Bool, isDown: Bool, isUp: Bool) {
        // A finger that only rests on a dial types nothing
        if isUp || hypot(dx, dy) > deadzoneRadius { acceptWaitingSuggestion() }
        stateMachine.handleTouch(x: dx, y: dy, isLeft: isLeft, actionDownOrMove: isDown, actionUp: isUp)
        
        // Not in the next turn of the main queue: the dial could show the old mode for one frame
        refreshViewState()
    }

    private func cancelTouch(isLeft: Bool) {
        stateMachine.cancelTouch(isLeft: isLeft)
        refreshViewState()
    }

    // ==========================================
    // Kotlin state machine delegate methods (Action Delegate)
    // ==========================================

    func commitText(text: String) {
        self.textDocumentProxy.insertText(text)
        performHaptic(.letters)
        playClickSound(soft: true)
    }

    func replaceTextBeforeCursor(charsToDelete: Int32, text: String) {
        for _ in 0..<charsToDelete {
            self.textDocumentProxy.deleteBackward()
        }
        self.textDocumentProxy.insertText(text)
        performHaptic(.utilityKeys)
        playClickSound(soft: false)
    }

    func onModeChanged(mode: KeyboardMode) {
        DispatchQueue.main.async { [weak self] in
            // The state machine can call this before viewDidLoad has stored it
            guard let self = self, self.stateMachine != nil else { return }
            // While the emoji panel is open, the mode changes only when the panel closes
            self.stopEmojiBackspaceRepeat()
            self.refreshViewState()
        }
    }

    func sendInputAction(action: InputAction) {
        switch action {
        case .space:
            self.textDocumentProxy.insertText(" ")
        case .enter:
            self.textDocumentProxy.insertText("\n")
        case .backspace, .deleteForward:
            self.textDocumentProxy.deleteBackward()
            refreshCurrentWordAfterDeletion()
        case .deleteWord:
            deleteWordBackward()
            refreshCurrentWordAfterDeletion()
        case .moveHome:
            if let before = self.textDocumentProxy.documentContextBeforeInput {
                self.textDocumentProxy.adjustTextPosition(byCharacterOffset: -before.count)
            }
        case .moveEnd:
            if let after = self.textDocumentProxy.documentContextAfterInput {
                self.textDocumentProxy.adjustTextPosition(byCharacterOffset: after.count)
            }
        case .tab:
            self.textDocumentProxy.insertText("\t")
        case .dpadLeft:
            self.textDocumentProxy.adjustTextPosition(byCharacterOffset: -1)
        case .dpadRight:
            self.textDocumentProxy.adjustTextPosition(byCharacterOffset: 1)
        default:
            break
        }
        // The caller knows whether a deletion is single or held, and gives the feedback for it
        if action != .backspace && action != .deleteWord {
            performHaptic(.utilityKeys)
        }
        playClickSound(soft: false)
    }

    /// The state machine counts one letter for each deletion, but with selected text only the selection goes away, and
    /// iOS does not call textDidChange for the keyboard's own changes. This waits until the state machine is done.
    private func refreshCurrentWordAfterDeletion() {
        DispatchQueue.main.async { [weak self] in
            self?.stateMachine.refreshCurrentWord()
        }
    }

    /// With selected text, deleteBackward removes only the selection. Returns whether there was a selection.
    @discardableResult
    private func deleteSelectedText() -> Bool {
        guard self.textDocumentProxy.selectedText?.isEmpty == false else { return false }
        self.textDocumentProxy.deleteBackward()
        return true
    }

    private func deleteWordBackward() {
        if deleteSelectedText() { return }
        guard let before = self.textDocumentProxy.documentContextBeforeInput, !before.isEmpty else {
            return
        }
        var i = before.endIndex
        // Skip trailing whitespace
        while i > before.startIndex && before[before.index(before: i)].isWhitespace {
            i = before.index(before: i)
        }
        // Skip word characters
        while i > before.startIndex && !before[before.index(before: i)].isWhitespace {
            i = before.index(before: i)
        }
        let charsToDelete = before.distance(from: i, to: before.endIndex)
        for _ in 0..<charsToDelete {
            self.textDocumentProxy.deleteBackward()
        }
    }

    func onHapticFeedback(type: HapticType) {
        performHaptic(type)
    }

    private var isHapticFeedbackEnabled: Bool {
        return Self.appGroupDefaults.bool(forKey: "haptic_feedback")
    }

    /// Wakes the generators before an action can play a pattern, because they go back to sleep after a pause in typing.
    private func prepareHaptics() {
        guard isHapticFeedbackEnabled else { return }
        hapticPlayer.prepare()
    }

    private func performHaptic(_ type: HapticType) {
        guard isHapticFeedbackEnabled else { return }
        let level = type.levelForKey(key: Self.appGroupDefaults.string(forKey: type.preferenceKey))
        // A held backspace repeats on a timer, outside the dispatch of the controller input
        if isDispatchingControllerInput || stateMachine.isBackspaceHeldByController {
            performControllerHaptic(type: type, level: level)
        }
        hapticPlayer.play(type: type, level: level)
    }

    private func playClickSound(soft: Bool) {
        guard Self.appGroupDefaults.bool(forKey: "typing_sounds") else { return }
        // 1104 = standard keyboard click for both letter and utility keys
        AudioServicesPlaySystemSound(1104)
    }

    func onSuggestionsUpdated(suggestions: [Suggestion]) {
        DispatchQueue.main.async { [weak self] in
            // The question is about a suggestion on the bar; new suggestions make it out of date
            if case .confirm = self?.viewModel.blockPrompt, suggestions != self?.viewModel.suggestions {
                self?.dismissBlockPrompt()
            }
            self?.viewModel.suggestions = suggestions
            self?.viewModel.suggestionContextLabel = self?.suggestionContextLabel(for: suggestions) ?? ""
        }
    }

    func loadPredictionProfile() -> String {
        Self.appGroupDefaults.string(forKey: "prediction_profile") ?? ""
    }

    func savePredictionProfile(serializedProfile: String) {
        Self.appGroupDefaults.set(serializedProfile, forKey: "prediction_profile")
    }

    func getCurrentWordPrefix() -> String? {
        guard let before = self.textDocumentProxy.documentContextBeforeInput, !before.isEmpty else {
            return ""
        }
        var i = before.endIndex
        while i > before.startIndex {
            let prev = before.index(before: i)
            let ch = before[prev]
            if ch.isLetter || ch.isNumber || ch == "'" {
                i = prev
            } else {
                break
            }
        }
        return String(before[i...])
    }

    func getTextBeforeCursor(maxCharacters: Int32) -> String {
        let before = self.textDocumentProxy.documentContextBeforeInput ?? ""
        let limit = max(0, Int(maxCharacters))
        guard before.count > limit else { return before }
        return String(before.suffix(limit))
    }

    private func onSuggestionTapped(_ index: Int) {
        // VoiceOver and a second finger can tap without a new touch. The bar then still shows the old suggestions
        guard waitingSuggestion == nil else { return acceptWaitingSuggestion() }
        let suggestions = viewModel.suggestions
        guard index < suggestions.count else { return }
        let suggestion = suggestions[index].text
        let word = stateMachine.getCurrentWordBuffer()
        let deletesWord = !word.isEmpty && textBeforeCursor.hasSuffix(word)
        // A move of the cursor would end the selection
        if deletesWord && self.textDocumentProxy.selectedText?.isEmpty != false {
            acceptAfterCursorCheck(suggestion)
        } else {
            acceptSuggestion(suggestion, before: textBeforeCursor, after: textAfterCursor)
        }
    }

    private var textBeforeCursor: String { textDocumentProxy.documentContextBeforeInput ?? "" }
    private var textAfterCursor: String { textDocumentProxy.documentContextAfterInput ?? "" }

    private func acceptSuggestion(_ suggestion: String, before: String, after: String) {
        let result = stateMachine.acceptSuggestion(
            suggestion: suggestion,
            textBeforeCursor: before,
            textAfterCursor: after
        )
        let charsToDelete = Int(result.charsToDelete)
        if charsToDelete > 0 {
            deleteSelectedText()
        }
        // Delete the partial word
        for _ in 0..<charsToDelete {
            self.textDocumentProxy.deleteBackward()
        }
        self.textDocumentProxy.insertText(result.leadingText + result.suggestion + result.trailingText)
        performHaptic(.suggestions)
        stateMachine.refreshAutoCapitalization()
        refreshViewState()
    }

    // MARK: - Is the cursor still in the same field?

    /// A tapped suggestion that waits for the text at the cursor, and the text that iOS gave before.
    private struct WaitingSuggestion {
        let id = UUID()
        let suggestion: String
        let before: String
        let after: String
    }

    /// In Safari, iOS does not always tell the keyboard that the user went to another field, and still gives the text of
    /// the old one. The suggestion would then delete text in the new field. A move of the cursor makes iOS read the text
    /// again. On the simulator this takes about 20 milliseconds.
    private func acceptAfterCursorCheck(_ suggestion: String) {
        let waiting = WaitingSuggestion(suggestion: suggestion, before: textBeforeCursor, after: textAfterCursor)
        waitingSuggestion = waiting
        // The end of the time for an earlier suggestion must not read the text during this check
        ignoredReportsToken = nil
        textDocumentProxy.adjustTextPosition(byCharacterOffset: -1)
        DispatchQueue.main.asyncAfter(deadline: .now() + Self.longestCursorCheck) { [weak self] in
            guard self?.waitingSuggestion?.id == waiting.id else { return }
            self?.acceptWaitingSuggestion()
        }
    }

    /// iOS answers in two steps: the text from before the move, and then the text at the new place.
    private func hasNewText(since waiting: WaitingSuggestion) -> Bool {
        textBeforeCursor != waiting.before || textAfterCursor != waiting.after
    }

    /// Each new input calls this first, so that nothing is typed while the cursor is one letter too far to the left.
    private func acceptWaitingSuggestion() {
        guard let waiting = waitingSuggestion else { return }
        waitingSuggestion = nil
        var before = textBeforeCursor
        var after = textAfterCursor
        // Without an answer, the keyboard can only trust the text from before
        let isSameWord = !hasNewText(since: waiting) || CursorCheck.shared.isSameWord(
            oldBefore: waiting.before,
            oldAfter: waiting.after,
            newBefore: before,
            newAfter: after
        )
        // At the start of a text, the cursor could not move
        if isSameWord || !before.isEmpty {
            textDocumentProxy.adjustTextPosition(byCharacterOffset: 1)
            // iOS reports this move late, so the text of the other field moves here
            before.append(contentsOf: after.prefix(1))
            after = String(after.dropFirst())
        }
        if isSameWord {
            acceptSuggestion(waiting.suggestion, before: waiting.before, after: waiting.after)
        } else {
            applyPrivateField()
            stateMachine.forgetCurrentWord()
            acceptSuggestion(waiting.suggestion, before: before, after: after)
        }
        ignoreReportsForAMoment()
    }

    /// iOS reports the moves and the deletions late and one by one. The keyboard would take such a half-done text for
    /// another word, and forget the suggestions for the next one.
    private func ignoreReportsForAMoment() {
        let token = UUID()
        ignoredReportsToken = token
        DispatchQueue.main.asyncAfter(deadline: .now() + Self.longestCursorCheck) { [weak self] in
            guard let self, self.ignoredReportsToken == token else { return }
            self.ignoredReportsToken = nil
            self.handleTextChange()
        }
    }

    // MARK: - Block a suggested word (ERICK-164)

    /// Asks before it blocks, so that a long-press by accident changes nothing.
    private func askToBlockSuggestion(_ index: Int) {
        guard index < viewModel.suggestions.count else { return }
        showBlockPrompt(.confirm(word: viewModel.suggestions[index].text))
    }

    private func showBlockPrompt(_ prompt: BlockPrompt) {
        viewModel.blockPrompt = prompt
        UIAccessibility.post(notification: .announcement, argument: prompt.text(languageKey: keyboardLanguageKey))
    }

    private func blockPromptedWord() {
        guard case .confirm(let word) = viewModel.blockPrompt else { return }
        stateMachine.setBlockedWords(words: blockedWordsStore.add(word))
        lastStoredBlockedWords = blockedWordsStore.load()
        showBlockPrompt(.blocked)

        let token = UUID()
        blockedMessageToken = token
        DispatchQueue.main.asyncAfter(deadline: .now() + Self.blockedMessageDuration) { [weak self] in
            guard let self = self, self.blockedMessageToken == token else { return }
            self.dismissBlockPrompt()
        }
    }

    private func dismissBlockPrompt() {
        blockedMessageToken = UUID()
        viewModel.update(\.blockPrompt, to: nil)
    }

    private static let appGroupDefaults = UserDefaults(suiteName: "group.com.vatoo.erick") ?? .standard

    private var isEfficiencyLayout: Bool {
        return Self.appGroupDefaults.string(forKey: "layout_type") == "efficiency"
    }

    private var isCustomLayout: Bool {
        return Self.appGroupDefaults.string(forKey: "layout_type") == "custom"
    }

    private var activeCustomLayoutId: String {
        return Self.appGroupDefaults.string(forKey: "custom_layout_id") ?? ""
    }

    private var currentColorPaletteKey: String {
        ColorPaletteDefinitions.activeKey(from: Self.appGroupDefaults)
    }

    private var isLeftHandedMode: Bool {
        return Self.appGroupDefaults.bool(forKey: "left_handed_mode")
    }

    private var isAutoCapitalizationEnabled: Bool {
        guard Self.appGroupDefaults.object(forKey: "auto_capitalization") != nil else {
            return true
        }
        return Self.appGroupDefaults.bool(forKey: "auto_capitalization")
    }

    private var isDoubleSpacePeriodEnabled: Bool {
        guard Self.appGroupDefaults.object(forKey: "double_space_period") != nil else {
            return true
        }
        return Self.appGroupDefaults.bool(forKey: "double_space_period")
    }

    private var keyboardLanguageKey: String {
        return Self.appGroupDefaults.string(forKey: "keyboard_language") ?? "english"
    }

    private var storedLessonSettings: [String?] {
        Self.lessonSettingKeys.map { Self.appGroupDefaults.string(forKey: $0) }
    }

    /// A lesson can start or end while the keyboard is on screen.
    private func observeLessonSettings() {
        lessonSettingsObserver = SettingsObserver(defaults: Self.appGroupDefaults, keys: Self.lessonSettingKeys) { [weak self] in
            guard let self, self.storedLessonSettings != self.appliedLessonSettings else { return }
            self.applyLayoutPreference()
            self.refreshViewState()
        }
    }

    private func applyLayoutPreference() {
        appliedLessonSettings = storedLessonSettings
        let keyboardLanguage = sharedKeyboardLanguage(for: keyboardLanguageKey)
        stateMachine.setKeyboardLanguage(language: keyboardLanguage)
        keyboardLogic.activeLanguage = keyboardLanguage
        viewModel.keyboardLanguage = keyboardLanguage

        let layoutType: LayoutType
        if isCustomLayout {
            layoutType = .custom
        } else if isEfficiencyLayout {
            layoutType = .efficiency
        } else {
            layoutType = .logical
        }
        stateMachine.setLayoutType(layout: layoutType)
        viewModel.layoutType = layoutType

        // Load custom layout if applicable
        if layoutType == LayoutType.custom {
            let storage = IOSCustomLayoutStorage()
            let manager = CustomLayoutManager(storage: storage)
            manager.loadAll()
            let customId = activeCustomLayoutId
            if !customId.isEmpty {
                stateMachine.activeCustomLayout = manager.getById(id: customId)
            } else {
                stateMachine.activeCustomLayout = nil
            }
        } else {
            stateMachine.activeCustomLayout = nil
        }
        viewModel.customLayout = stateMachine.activeCustomLayout

        viewModel.colorPaletteKey = currentColorPaletteKey

        let leftHanded = isLeftHandedMode
        stateMachine.setLeftHandedMode(enabled: leftHanded)
        viewModel.isLeftHanded = leftHanded

        // Apply 6-section dial mode
        let sixSection = Self.appGroupDefaults.bool(forKey: "six_section_dial")
        let dialMode: DialSectionMode = sixSection ? .sixSection : .eightSection
        stateMachine.setDialSectionMode(mode: dialMode)
        keyboardLogic.dialSectionMode = dialMode
        viewModel.sixSectionMode = sixSection

        // Apply theme mode
        let themeMode = Self.appGroupDefaults.string(forKey: "theme_mode") ?? "system"
        switch themeMode {
        case "dark", "amoled":
            viewModel.isDarkMode = true
        case "light":
            viewModel.isDarkMode = false
        default:
            viewModel.isDarkMode = self.traitCollection.userInterfaceStyle == .dark
        }
        viewModel.isPureBlack = themeMode == "amoled"
        applyBackgroundImage()

        // Apply font preference
        viewModel.fontPreference = Self.appGroupDefaults.string(forKey: "font_preference") ?? "system"

        viewModel.applyDisplaySizes(from: Self.appGroupDefaults)

        // Apply input mode
        let inputModeStr = Self.appGroupDefaults.string(forKey: "input_mode") ?? "instant"
        let inputMode: InputMode
        switch inputModeStr {
        case "confirm":
            inputMode = .confirm
        case "assisted":
            inputMode = .assisted
        default:
            inputMode = .instant
        }
        stateMachine.setInputMode(mode: inputMode)
        applyPrivateField()
        // Also without a change: a keyboard that opens again forgets that the user turned an automatic Shift off
        applyAutoCapitalization()
        applyDoubleSpacePeriod()
        applyGamerMode()

        let predictionDomainKey = Self.appGroupDefaults.string(forKey: "prediction_domain") ?? "general"
        let predictionDomain: PredictionDomain
        switch predictionDomainKey {
        case "conversation":
            predictionDomain = .conversation
        case "productivity":
            predictionDomain = .productivity
        case "accessibility":
            predictionDomain = .accessibility
        case "gaming":
            predictionDomain = .gaming
        default:
            predictionDomain = .general
        }
        stateMachine.setPredictionDomain(domain: predictionDomain)
        lastStoredBlockedWords = blockedWordsStore.load()
        stateMachine.setBlockedWords(words: lastStoredBlockedWords)
    }

    private func applyGamerMode() {
        let isEnabled = Self.appGroupDefaults.bool(forKey: "gamer_mode")
        stateMachine.setGamerModeEnabled(enabled: isEnabled)
        stateMachine.setSendAtOnceEnabled(enabled: Self.appGroupDefaults.bool(forKey: "send_at_once"))
        stateMachine.setGamerPhrases(stored: Self.appGroupDefaults.string(forKey: "gamer_phrases") ?? "")
        viewModel.isGamerModeEnabled = isEnabled
    }

    /// The photo stays in memory, and the file is only read again when the version in the settings changes.
    private func applyBackgroundImage() {
        let version = BackgroundImageStore.version
        if version != Self.loadedBackground.version {
            Self.loadedBackground = (version, BackgroundImageStore.loadShownPhoto(version: version))
        }
        viewModel.backgroundPhoto = Self.loadedBackground.photo
        viewModel.backgroundOverlay = BackgroundImageStore.overlayColor(
            percent: Self.appGroupDefaults.object(forKey: BackgroundImageStore.overlayPercentKey) as? Int,
            style: Self.appGroupDefaults.string(forKey: BackgroundImageStore.overlayStyleKey),
            isDarkTheme: viewModel.isDarkMode
        )
    }

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        isKeyboardVisible = true
        // Presses from before are not for this keyboard
        seenBridgePresses = [:]
        observeLessonSettings()
        applyLayoutPreference()
        // The app can have changed the colors of the custom palette
        viewModel.paletteRefreshToken += 1
        stateMachine.refreshPredictionProfile()
        updateKeyboardHeight()
        viewModel.recentEmojis = recentEmojisStore.load()
        setupControllerInput()
        startControllerBridgePolling()
        stateMachine.refreshAutoCapitalization()
        dismissBlockPrompt()
        refreshViewState()
    }

    override func viewWillTransition(to size: CGSize, with coordinator: UIViewControllerTransitionCoordinator) {
        super.viewWillTransition(to: size, with: coordinator)
        // The screen has its new size only once the transition runs
        coordinator.animate(alongsideTransition: { [weak self] _ in
            self?.updateKeyboardHeight()
        })
    }

    override func textDidChange(_ textInput: UITextInput?) {
        super.textDidChange(textInput)
        guard stateMachine != nil else { return }
        if let waiting = waitingSuggestion {
            if hasNewText(since: waiting) { acceptWaitingSuggestion() }
            return
        }
        guard ignoredReportsToken == nil else { return }
        handleTextChange()
    }

    private func handleTextChange() {
        applyPrivateField()
        stateMachine.refreshCurrentWord()
        applyAutoCapitalizationIfChanged()
        applyDoubleSpacePeriod()
        applyBlockedWordsIfChanged()
        stateMachine.refreshAutoCapitalization()
        refreshViewState()
    }

    /// The host app can change the list while the keyboard is on screen. This runs for every letter, so it only
    /// compares the stored list with the last one read, and a word that could not be stored stays blocked.
    private func applyBlockedWordsIfChanged() {
        let words = blockedWordsStore.load()
        guard words != lastStoredBlockedWords else { return }
        lastStoredBlockedWords = words
        stateMachine.setBlockedWords(words: words)
    }

    /// iOS shows its own keyboard in these fields, so this is a second lock. A shown password without a content type
    /// is not one of them: see isAutocorrectionAndSpellCheckingOff. On most web pages it looks like any other text.
    private var isPasswordField: Bool {
        let contentType: UITextContentType? = textDocumentProxy.textContentType ?? nil
        return textDocumentProxy.isSecureTextEntry == true || contentType == .password || contentType == .newPassword
    }

    /// iOS turns both off in a UIKit field that was secure before, so it can be a password that the app shows now.
    private var isAutocorrectionAndSpellCheckingOff: Bool {
        textDocumentProxy.autocorrectionType == .no && textDocumentProxy.spellCheckingType == .no
    }

    /// ERICK learns nothing in a password, or in a field that may show one.
    private func applyPrivateField() {
        stateMachine.setPrivateField(isPrivate: isPasswordField)
        stateMachine.setFieldAllowsLearning(allowsLearning: !isAutocorrectionAndSpellCheckingOff)
    }

    /// A password must not start with a capital that the user did not choose.
    private var isAutoCapitalizationAllowed: Bool {
        isAutoCapitalizationEnabled && !isPasswordField
    }

    private func applyAutoCapitalization() {
        isAutoCapitalizationApplied = isAutoCapitalizationAllowed
        stateMachine.setAutoCapitalizationEnabled(enabled: isAutoCapitalizationApplied)
    }

    /// This runs for every letter, and each call to the state machine forgets that the user turned an automatic Shift off.
    private func applyAutoCapitalizationIfChanged() {
        guard isAutoCapitalizationAllowed != isAutoCapitalizationApplied else { return }
        applyAutoCapitalization()
    }

    /// Two spaces must stay two spaces in a password, an email address or a web address.
    private func applyDoubleSpacePeriod() {
        let keyboardType = textDocumentProxy.keyboardType ?? .default
        let isLiteralTextField = isPasswordField
            || keyboardType == .URL || keyboardType == .emailAddress
        stateMachine.setDoubleSpacePeriodEnabled(enabled: isDoubleSpacePeriodEnabled && !isLiteralTextField)
    }

    private func updateKeyboardHeight() {
        let storedScale = Self.appGroupDefaults.object(forKey: "keyboard_height_scale") as? Double
        heightConstraint?.constant = CGFloat(KeyboardHeightScale.shared.targetHeight(
            defaultHeight: Float(Self.defaultKeyboardHeight),
            scale: storedScale.map { Float($0) } ?? KeyboardHeightScale.shared.DEFAULT,
            screenHeight: Float(UIScreen.main.bounds.height)
        ))
    }

    /// The settings cover the keyboard, so the user does not see what a stick would choose or type.
    private func handleSettingsOpened() {
        stateMachine.closeGamerWheel()
        cancelControllerSticks()
    }

    private func handleSettingsChanged() {
        applyLayoutPreference()
        updateKeyboardHeight()
        viewModel.paletteRefreshToken += 1
        refreshViewState()
    }

    private func toggleEmojiPanel() {
        stateMachine.toggleEmojiPanel()
    }

    private func commitEmojiText(_ text: String) {
        commitText(text: text)
        // iOS does not call textDidChange for the text of the keyboard itself
        stateMachine.refreshCurrentWord()
        if stateMachine.isLearningAllowed {
            viewModel.recentEmojis = recentEmojisStore.record(text)
        }
        refreshViewState()
    }

    private func startEmojiBackspaceRepeat() {
        stopEmojiBackspaceRepeat()
        sendInputAction(action: .backspace)
        performHaptic(.utilityKeys)
        let token = UUID()
        emojiBackspaceToken = token
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.3) { [weak self] in
            self?.runEmojiBackspaceStep(token: token, elapsed: 0)
        }
    }

    private func runEmojiBackspaceStep(token: UUID, elapsed: TimeInterval) {
        guard token == emojiBackspaceToken else { return }

        let action: InputAction
        let nextDelay: TimeInterval
        let nextElapsed: TimeInterval

        if elapsed < 1.2 {
            action = .backspace
            nextDelay = 0.1
            nextElapsed = elapsed + 0.1
        } else if elapsed < 2.7 {
            action = .deleteWord
            nextDelay = 0.2
            nextElapsed = elapsed + 0.2
        } else {
            action = .deleteWord
            nextDelay = 0.1
            nextElapsed = elapsed + 0.1
        }

        sendInputAction(action: action)
        performHaptic(.heldDelete)
        DispatchQueue.main.asyncAfter(deadline: .now() + nextDelay) { [weak self] in
            self?.runEmojiBackspaceStep(token: token, elapsed: nextElapsed)
        }
    }

    private func stopEmojiBackspaceRepeat() {
        emojiBackspaceToken = UUID()
    }

    private func refreshViewState() {
        let mode = wheelMode(for: stateMachine.currentMode)
        let letterDirection = wheelDirection(for: stateMachine.letterDirection)
        let actionDirection = wheelDirection(for: stateMachine.actionDirection)
        viewModel.update(\.previewText, to: stateMachine.getPreviewText())
        viewModel.update(\.leftDirection, to: viewModel.isLeftHanded ? actionDirection : letterDirection)
        viewModel.update(\.rightDirection, to: viewModel.isLeftHanded ? letterDirection : actionDirection)
        refreshGamerWheel(isOpen: mode == .gamer)
        viewModel.update(\.keyboardMode, to: mode)
        viewModel.update(\.colorPaletteKey, to: currentColorPaletteKey)
        viewModel.update(\.bothDialsAtHome, to: stateMachine.areBothDialsAtHome())
        if !viewModel.bothDialsAtHome || mode.isPanel {
            dismissBlockPrompt()
        }
        viewModel.update(\.suggestionContextLabel, to: suggestionContextLabel(for: viewModel.suggestions))
        updatePreviewState(mode: mode, letterDirection: letterDirection, actionDirection: actionDirection)
    }

    private func refreshGamerWheel(isOpen: Bool) {
        let old = viewModel.gamerWheel
        let new = isOpen ? stateMachine.getGamerWheel() : nil
        guard new != old else { return }
        viewModel.gamerWheel = new
        // The focus of VoiceOver stays on its field, so without this the user does not hear that the page changed
        if let old, let new, old.fields != new.fields {
            UIAccessibility.post(
                notification: .announcement,
                argument: new.fields.map(\.spokenName).joined(separator: ", ")
            )
        }
    }

    private func suggestionContextLabel(for suggestions: [Suggestion]) -> String {
        return ""
    }

    private func updatePreviewState(mode: WheelMode, letterDirection: WheelDirection, actionDirection: WheelDirection) {
        if viewModel.bothDialsAtHome {
            // Also with a locked group: the suggestions keep their place until a dial moves
            viewModel.update(\.previewItems, to: [])
            viewModel.update(\.highlightedPreviewIndex, to: nil)
        } else if letterDirection != .none {
            // Left-dial hold, or a locked group: show characters for that group
            let items = previewItems(for: letterDirection, mode: mode)
            viewModel.update(\.previewItems, to: items)
            let activeDirection = wheelDirection(for: stateMachine.activeCharacterDirection)
            viewModel.update(\.highlightedPreviewIndex, to: items.firstIndex(where: { $0.direction == activeDirection }))
        } else {
            // Right-dial-only hold: show character at this position across all left-dial groups
            viewModel.update(\.previewItems, to: rightDialPreviewItems(for: actionDirection, mode: mode))
            viewModel.update(\.highlightedPreviewIndex, to: nil)
        }
    }

    private func previewItems(for direction: WheelDirection, mode: WheelMode) -> [KeyboardPreviewItem] {
        KeyboardPreviewItem.letters(
            for: direction,
            mode: mode,
            layout: stateMachine.currentLayoutType,
            customLayout: stateMachine.activeCustomLayout,
            sixSectionMode: viewModel.sixSectionMode,
            colorPaletteKey: currentColorPaletteKey,
            logic: keyboardLogic
        )
    }

    /// Right-dial-only preview: returns the character at the given right-dial position
    /// across all 8 left-dial groups.
    private func rightDialPreviewItems(for direction: WheelDirection, mode: WheelMode) -> [KeyboardPreviewItem] {
        guard direction != .none else { return [] }

        let isSix = viewModel.sixSectionMode
        let palette = isSix ? ColorPaletteDefinitions.palette6(for: currentColorPaletteKey) : ColorPaletteDefinitions.palette(for: currentColorPaletteKey)
        let dirIndex = isSix ? wheelDirectionIndex6(direction) : wheelDirectionIndex(direction)
        guard dirIndex >= 0 && dirIndex < palette.count else { return [] }
        let color = Color(hex: palette[dirIndex].hex)

        let sharedRightDir = sharedDirection(for: direction)
        let sharedM = sharedMode(for: mode)
        let allLeftDirs: [WheelDirection] = isSix ? [.n, .ne, .se, .s, .sw, .nw] : [.n, .ne, .e, .se, .s, .sw, .w, .nw]
        var result: [KeyboardPreviewItem] = []
        var itemId = 0

        for leftDir in allLeftDirs {
            let text = keyboardLogic.getChordResult(
                leftDir: sharedDirection(for: leftDir),
                rightDir: sharedRightDir,
                mode: sharedM,
                layout: stateMachine.currentLayoutType,
                customLayout: stateMachine.activeCustomLayout
            )
            if !text.isEmpty {
                result.append(KeyboardPreviewItem(id: itemId, direction: direction, text: text, color: color))
                itemId += 1
            }
        }

        return result
    }

    private func wheelDirectionIndex(_ dir: WheelDirection) -> Int {
        switch dir {
        case .n: return 0; case .ne: return 1; case .e: return 2; case .se: return 3
        case .s: return 4; case .sw: return 5; case .w: return 6; case .nw: return 7
        case .none: return -1
        }
    }

    private func wheelDirectionIndex6(_ dir: WheelDirection) -> Int {
        switch dir {
        case .n: return 0; case .ne: return 1; case .se: return 2
        case .s: return 3; case .sw: return 4; case .nw: return 5
        default: return -1
        }
    }

    private func sharedDirection(for direction: WheelDirection) -> Direction {
        switch direction {
        case .none: return .none
        case .n: return .n
        case .ne: return .ne
        case .e: return .e
        case .se: return .se
        case .s: return .s
        case .sw: return .sw
        case .w: return .w
        case .nw: return .nw
        }
    }

    private func sharedMode(for mode: WheelMode) -> KeyboardMode {
        switch mode {
        case .normal: return .normal
        case .shifted: return .shifted
        case .capsLocked: return .capsLocked
        case .symbols: return .symbols
        case .symbolsShifted: return .symbolsShifted
        case .emoji: return .emoji
        case .numpad: return .numpad
        case .gamer: return .gamer
        }
    }

    private func wheelMode(for mode: KeyboardMode) -> WheelMode {
        switch mode {
        case .normal: return .normal
        case .shifted: return .shifted
        case .capsLocked: return .capsLocked
        case .symbols: return .symbols
        case .symbolsShifted: return .symbolsShifted
        case .emoji: return .emoji
        case .numpad: return .numpad
        case .gamer: return .gamer
        default: return .normal
        }
    }

    private func wheelDirection(for direction: Direction) -> WheelDirection {
        switch direction {
        case .none: return .none
        case .n: return .n
        case .ne: return .ne
        case .e: return .e
        case .se: return .se
        case .s: return .s
        case .sw: return .sw
        case .w: return .w
        case .nw: return .nw
        default: return .none
        }
    }
}

