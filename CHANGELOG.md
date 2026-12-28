# Changelog

All notable changes to the ERICK (Ergonomic Radial Inclusive Controller Keyboard) project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## Current Availability

- Android: Available now on [Google Play](https://play.google.com/store/apps/details?id=com.vatoo.erick)
- iOS: App Store release coming soon. Historical sections below may still mention pre-store APK or source-install workflows from earlier milestones.

## [Unreleased]

### Appearance
- **Background Image (Android and iOS)** - Choose a photo in Settings, Appearance, and ERICK shows it behind the dials, the top bar, the emoji keyboard and the number pad. An overlay from 0% to 80%, a blur, and a dark or light overlay style keep the text readable. ERICK keeps a small copy on the device, without its location data, needs no new permission, and cannot see your other photos. Remove Image deletes the copy.
- **Readable Settings Inside the iOS Keyboard** - In the System, Light and Dark themes, the dials showed through the settings of the keyboard. The settings now have the background of the keyboard.
- **Custom Color Palette in the iPhone App (iOS)** - The settings of the ERICK app now have your own palette too, with an editor for its eight colors. The editor was in the settings inside the keyboard, where you could not type into the hex, R, G and B fields, because a keyboard cannot type into itself. There you still choose the palette, and a sentence says where you change its colors. A half-typed hex color now stays in its field. VoiceOver says the direction of each color, a name for the color, and which one is selected. The dials show the new colors when the keyboard opens again.
- **Custom Palette With 6 Sections (Android and iOS)** - With 6 sections, the editor of your own palette now shows only the six colors that the dial uses, with their real directions. Before, it showed eight, and some of the names were wrong. The other two colors stay stored. On Android, the editor now also keeps your changes when you turn the phone, and TalkBack says the direction of each color.
- **Layout Editor Shows Your Palette (Android and iOS)** - With Pastel or your own palette, the editor for custom layouts showed the standard colors. It now shows the colors of the keyboard.
- **Damaged Custom Colors (Android and iOS)** - When a stored color of your own palette is damaged or missing, ERICK now uses the default color of that direction. Before, this could stop the iOS keyboard.
- **AMOLED Black theme (Android and iOS)** - A fourth Theme choice with a pure black keyboard for OLED screens. It uses the dark theme's text and icons, keeps the direction colors, and leaves the app's own screens in the normal dark theme.
- **Auto-Capitalize in Your Language (Android and iOS)** - The Auto-Capitalize setting and its explanation are now translated. Before, they stayed in English.
- **Accents in Every Translation (Android and iOS)** - The Spanish, Portuguese, French, German, Italian, Norwegian, Danish, Swedish and Finnish texts now have their accents and special letters, such as "für" and "Configuración". Before, they showed "fur" and "Configuracion". The names of the colors, the emoji groups and some other texts were in English in these languages, and are now translated. The General suggestions no longer say that they are English. In French, the settings for sounds and vibration had the same title as the Back button, "Retour". They are now "Sons et vibrations".
- **Back Goes Back One Screen (Android)** - On the Custom Layouts, layout editor and Custom Palette screens, Android's Back now goes to the screen before. Before, it closed all of Settings.
- **TalkBack Says the Selected Font (Android)** - TalkBack now reads which font is selected in Settings, Appearance. It also reads which color palette or source layout is selected, and the name of each on/off switch together with its state.
- **Large System Text on the Top Bar (Android)** - With a large system text size, the emoji and `123` buttons and the Shift badge no longer cut off their labels.
- **Dark Buttons on a Light Keyboard (Android)** - With a light keyboard, the hide and switch buttons that Android draws below it are now dark. Before, they were white on light gray.
- **VoiceOver Names the Buttons (iOS)** - VoiceOver read some buttons with the name of their picture, such as "gear" for Settings. In the app and in the keyboard, it now says what the button does, in the language of the keyboard, and whether a card is open or a setup step is completed. It skips icons that only decorate.
- **OpenDyslexic on iPhone (iOS)** - Choosing the OpenDyslexic font now changes the letters. Before, the iOS app and keyboard kept showing the system font.
- **One Back Button in Settings (iOS)** - The settings of the ERICK app showed two Back buttons next to each other. Now they show one, as the other screens do.

### Typing Quality
- **Every Sign in Every Language (Android and iOS)** - With 6 sections, Spanish, Portuguese and French could not type `?`, and several languages missed other signs. Now, with a built-in layout, every language types every sign of a computer keyboard. The accent letters have new places in Symbols. In Spanish, Portuguese, French and Italian, some signs move to the Shift page of Symbols and some rare signs go away. In the other languages the letters take empty places. French has `œ`, Swedish, Danish and Norwegian have `é`, and Finnish has `å`, with words that use `œ` and `é`. The settings and the help say where the special letters are.
- **No Old Lock After a Dial Change (Android and iOS)** - In One-Handed mode, a change between 6 and 8 sections now ends the locked group.
- **See What a Suggestion Does (Android and iOS)** - The suggestion bar now shows what a tap does. In a word that ERICK completes, the new letters are bold. A word that changes a letter or an accent, such as "mañana" for "manana", has a line under it. A next word looks as before. TalkBack and VoiceOver say the type too, for example "Correction, their". A long word gets smaller letters, so that the bar never cuts it off. The new section "How Suggestions Work" in the help explains the marks, and also what ERICK learns.
- **Better Words When ERICK Knows No Next Word (Android and iOS)** - In the middle of a sentence, ERICK now shows common words such as "the" and "to". Before, it showed words that start a sentence, such as "Hello". These now show at the start of each sentence, also behind an opening sign such as "¿". Before, a sentence could start with the next words of the sentence before it.
- **Double-Space for Period (Android and iOS)** - Two quick Space swipes after a word now type a period and a space, and the next letter is a capital when Auto-Capitalize is on. The new toggle in Settings, Input Mode, is on by default, also for people who update.
- **Block a Word (Android and iOS)** - Long-press a suggestion and choose Block, and ERICK never suggests that word again, in any language. You can still type it. The new Blocked Words screen in Settings, Prediction, adds words, unblocks them, or clears the list.
- **Learned Words (Android and iOS)** - The new Learned Words screen in Settings, Prediction, shows the words ERICK learned in each language and how often you typed them. You can search, add, delete, or clear them, and export them to a JSON file and import it on another device. The file is plain text, and ERICK never sends it: you choose where it goes.
- **Spelling Corrections With Few Matches** - When ERICK has fewer than three suggestions for what you typed, it now also shows the corrections it found. Before, it left them out unless they filled all three places.
- **Better Suggestions After the First Letters (Android and iOS)** - ERICK now compares all words that start with your letters, and shows the most frequent ones. Before, it looked only at the first twelve in the alphabet, so "s" gave "say", "see" and "same", and never "she" or "so". In a language other than English, the Prediction Domain no longer puts English words in the suggestions.
- **Real Word Lists for Nine Languages (Android and iOS)** - Spanish, Portuguese, French, German, Italian, Norwegian Bokmål, Danish, Swedish and Finnish now have 900 to 1,000 common words each, and next words for more than 60 of them. Before, each had about 20. French and Italian suggest words with an apostrophe, such as "c'est" and "l'ora", and ERICK puts no space behind "l'" or "dell'" and then completes the next word. German nouns have their capital when they are in ERICK's own word list. Words that ERICK learned from you still show in small letters, unless you type a capital. Portuguese is Brazilian Portuguese.
- **Suggestions Next to Quotes and Opening Signs (Android and iOS)** - A tap on a suggestion behind "¿", "¡", "«", "“", "‘" or "„" no longer puts a space between the sign and the word. In French, a space belongs behind "«", so ERICK puts one there. Behind a quote that closes, the next word now gets its space.
- **Space Before the Next Word** - When the cursor stands directly before a word, a suggestion that replaces nothing now gets a space behind it. Before, it joined that word.
- **Suggestions Follow the Cursor (Android and iOS)** - A tap on a suggestion no longer deletes text that you did not type there. Before, this could happen after you moved the cursor, changed to another field, or used the emoji keyboard in the middle of a word. Now ERICK reads the word before the cursor again, so its suggestions are for that word. It also no longer learns a half word that you left, or joins it with the next one. On a web page on iPhone, iOS does not always tell ERICK that you went to another field of the same page, so the suggestions can still be for the old field. A tap on one then adds that word and deletes nothing. If you type on instead, ERICK can still learn the two half words as one.
- **Corrections for a Missing or Extra Letter (Android and iOS)** - ERICK now also corrects a word with a missing or an extra letter near its start or in its middle, such as "bonjur" to "bonjour". Before, the search for the right word stopped too early.
- **Corrections for Two Swapped Letters (Android and iOS)** - ERICK now counts two swapped letters as one mistake, so "teh" offers "the". Before, it counted two mistakes and did not offer the word.
- **Suggestions Keep Your Capitals (Android and iOS)** - A tap on a suggestion for "Hel" gave "hello" with a small letter. Now it gives "Hello", and "HEL" gives "HELLO". Next words follow Shift and Caps Lock: with Caps Lock on, the bar shows "THE" and types it.
- **A Typing Error Keeps Its Correction (Android and iOS)** - ERICK learns each word that you type, also one with a typing error, and then it offered no correction for it. Now it goes on until you used that word a few times, and the first correction is a real word.
- **Letters with Both Sticks (Android and iOS)** - When both sticks of a controller came back to the center at the same moment, Quick Type typed Space, Enter or Backspace, or changed Shift, instead of the letter. Now it types the letter.
- **No Lock after the Letter in One-Handed (Android and iOS)** - When you typed a letter before you let go of the letter dial, the letter group stayed locked, and the next swipe for Space typed another letter. Now the lock is gone after each letter, for fingers and for controllers.

### Privacy
- **Your Words Stay Out of the Cloud Backup (Android)** - The cloud backup of your phone no longer holds the words that ERICK learned, the blocked words and the recent emojis. A direct transfer from phone to phone keeps them, from Android 9 on. If you change to a new phone without one, export your learned words first.
- **Learned Words of a Newer Version Are Kept (Android and iOS)** - When an older version of ERICK opens learned words that a newer one stored, it keeps the parts and the languages that it does not know. Before, it deleted them.
- **Clear Privacy Texts (Android and iOS)** - Both apps and the settings of the iOS keyboard now say the same: ERICK does not send what you type to anybody, what it stores on your device, and where you can see and delete the words that it learned. They also say what a backup contains. On iPhone and iPad, a backup, also in iCloud, contains the learned words, the blocked words and the recent emojis. Before, some texts said that ERICK stores no typed text, although it learns words.
- **Shown Passwords in Some iPhone Apps** - ERICK no longer learns words in a field where autocorrection and spell checking are both off. In some apps, a password that the app shows as normal text is such a field. The rule also applies to other fields with these settings, for example a code field. ERICK still shows suggestions there, but keeps emojis from such a field out of the Recent tab. In other apps and on most web pages, a shown password looks like any other text, so ERICK can still learn it.
- **Passwords Are Not Learned (Android and iOS)** - ERICK no longer learns words in a password field, and shows no suggestions there. On Android, the same applies to a field that asks the keyboard not to learn, for example in a private browser tab. When an app or a web page shows a password as normal text, ERICK cannot always know that it is a password, above all on iPhone. Auto-Capitalize no longer gives a password a capital first letter. A password that ERICK learned before this version stays in the list: you can delete it in Settings, Prediction, Learned Words.
- **Clearer Privacy Texts (Website and Documents)** - The privacy policy now says what ERICK stores on your device, that a backup of your device can contain some of it, and how you delete it. The policy and the FAQ also say that the website uses a Google Ads tag.
- **A Shown Password Stays Protected After a Rotation (Android)** - When an app showed your password as normal text and you turned the phone, ERICK could take the password for normal text, offer suggestions for it and learn it. Now the field stays protected.

### Keyboard UI
- **Setup Wizard Shows What It Changes (Android and iOS)** - The Setup Wizard now opens with the answers that fit your settings, and lists each setting that Apply changes, with its new value. A new question makes the text larger. Before, it always started with the same answers, could replace your color palette, and on Android reset the dead zone and the Y-axis of a controller also for touch users, without saying so. The iOS app now has the wizard too, and the settings Dial Mode and Prediction Domain, which were only in the settings of the keyboard.
- **Gamer Mode (Android and iOS)** - A new switch in Settings, Input Mode, adds a button to the top bar that opens a wheel with six large fields in the place of the dials. Two flicks type a ready-made phrase such as "Need help", with one finger or one stick. The wheel also has Enter, Backspace and Space, and the way to the letters and the number pad. You can change each of the 25 phrases in the app, and the default ones follow your keyboard language. Send at Once, off by default, presses Enter after each phrase. On a controller, Select opens and closes the wheel, B goes back and A presses Enter. TalkBack and VoiceOver can read and choose each field. The wheel closes when the keyboard goes away. ERICK does not learn words from a phrase. Gamer mode is off by default.
- **Number Pad (Android and iOS)** - The new `123` button in the top bar opens a number pad in the place of the dials: the digits, a period, a comma, and a backspace that speeds up when you hold it. A second page has more symbols. `ABC` goes back to the dials, and the keyboard height does not change. ERICK never learns a word or a number with digits from the number pad, so it does not store a PIN or suggest it later.
- **Dial Actions in Your Language (Android and iOS)** - The right dial named its actions in English in every language. It now uses the language of the keyboard, for example "Leerzeichen" for Space and "Neue Zeile" for New Line in German. A long name has two lines or smaller letters, so that it stays inside its segment.
- **Letters of Your Language on the iOS Dial (iOS)** - With a keyboard language such as Spanish, the dial, the preview bar and the preview under Text and Dial Size now show its special letters, such as é and á. Before, their places looked empty, although a swipe typed the letter.
- **Text and Dial Size (Android and iOS)** - New settings under Accessibility make the labels on the dials, the preview and the suggestions, and the dials themselves larger, each on its own. High Emphasis Preview gives the preview a strong border, dims the other labels while you use a dial, and makes the active character larger where the bar has room. A new screen in the app shows the result on real dials, also when the keyboard is not turned on yet. The keyboard keeps its height, and nothing changes until you choose a size.
- **Dial Letters Match What You Type (Android)** - With the Efficiency layout and in the 6-section Symbols mode, the dial showed other letters than ERICK typed. It now takes its letters from the same place as the typing, and also shows the special letters of the keyboard language. What you type did not change.
- **Right Dial Shows Your Custom Layout (Android and iOS)** - With a custom layout, the right dial showed the standard characters and actions. It now shows the ones of your layout.
- **Custom Layouts With the Letters of Your Language (Android and iOS)** - A custom layout that you made from Logical, or as a blank one, had empty places where your language has its special letters, for example `ä` in German. Now it has them. A layout that you made before does not change: add the letters in the editor, or make a new copy.
- **Layout Editor Takes a New Character (Android)** - When you typed a new character into a filled place of the layout editor, the old one stayed. Now the new character replaces the old one, as on iPhone.
- **Custom Layouts Need 8 Sections (Android and iOS)** - A custom layout is made for 8 sections, so with 6 sections some letters, Space and Backspace could be out of reach. In 6-section mode, ERICK now types and shows the Logical layout, and the settings say why. Your choice stays, and your layout is back when you return to 8 sections.
- **Highlight and Preview Follow What You Do (Android and iOS)** - The dials and the preview now always show the letter group and the character that ERICK uses for your next swipe. On iOS, the highlight is on the dial that you use in left-handed mode, and it also shows with a game controller. On Android, the highlight starts where typing starts, and stays while you hold a dial and the letters change. In One-Handed mode, the preview shows the locked group while you use the other dial. In Steady Type and One-Handed, no character is active while ERICK waits for both dials to go back to the center.
- **An Interrupted Touch Types Nothing (Android and iOS)** - When the system ends a touch, for example for a system gesture, Android typed the character. On iOS, the letter group stayed held, and the next swipe used it. Now both dials go back to the center and nothing is typed.
- **Up on a Game Controller Is Up (iOS)** - With a game controller on iOS, up and down were the wrong way round: the stick up typed from the group at the bottom of the dial. Now the stick, the highlight and the typed letter have the same direction. If you got used to the old direction, this changes what you type.
- **A Controller That Disconnects Types Nothing (Android and iOS)** - When a controller went away while you held a stick, ERICK took it as a release and typed the letter. Now nothing is typed. The same applies when the ERICK app on iPhone stops passing the controller on for a moment, and both sticks must then go back to the center once before they work again, if you still hold one.
- **A Hidden Keyboard Leaves the Controller Alone (Android and iOS)** - On Android, the sticks could still type while the keyboard was hidden. Now their input goes to the app. A stick that you hold while the keyboard goes away or comes back types nothing. On iPhone, the controller also types nothing while the settings of the keyboard are open.
- **Invert Controller Y-Axis Works (Android)** - With this setting on, the thumb on the dial moved the other way, but the typed letter did not change. Now both change.
- **Symbols Hint for 6 Sections (iOS)** - The keyboard's settings said that Symbols is on the NW swipe. It is on the N swipe, and the text is now translated.
- **Period in the Shifted Symbols (Android and iOS)** - In the 6-section Symbols mode with Shift, the right dial showed `>`, but the swipe types a period. It now shows the period.
- **Keyboard Height (Android and iOS)** - A new slider in Settings, Appearance, sets the keyboard height from 75% to 150% in steps of 5%. The default, 100%, keeps the current size. The dials stay round, so in portrait on a phone, where they already fill the width, a taller keyboard adds space around them and does not make them larger.
- **Keyboard Stays Open in Landscape (Android)** - At the normal height, the keyboard covered the whole screen in landscape, and apps such as Chrome closed it at once. It now takes at most 70% of the height that the screen has for it, so the app above stays visible.
- **Room for Android's Keyboard Buttons (Android)** - The keyboard now ends above the hide and switch buttons that Android draws at the bottom of the screen. Before, they covered part of the bottom row.
- **Dials Keep Shift and Caps Lock After a Rotation (Android)** - After a rotation with Shift or Caps Lock on, the dials showed small letters while ERICK typed capitals. They now show the mode that is on.
- **Less Work with a Controller (iOS)** - With a controller connected, the iPhone keyboard drew itself again 60 times a second, also when no stick moved. Now it draws only when something changes, which saves battery.
- **A New Field Starts Without Your Old Shift (Android)** - A Shift that you set by hand stayed on when you went to another field, and a Shift that you turned off stayed off there. Now each new field follows its own rule: a capital at the start when Auto-Capitalize asks for it, and small letters otherwise. Caps Lock stays, and a rotation keeps your Shift. Some apps and web pages do not tell ERICK that you went to another field, and there the Shift still stays.
- **A Locked Group Keeps Its Preview (Android)** - In One-Handed mode, the suggestions could take the place of the preview of the locked group, for example when an app reported its text late after a rotation. The preview now stays until the lock ends.
- **Settings Name the Layout in Use (Android)** - The closed Keyboard Layout section named your custom layout also with 6 sections, where ERICK types Logical. It now names the layout that the keyboard uses, also when Efficiency is selected and the keyboard language is not English.
- **Changes to a Custom Layout Work at Once (Android)** - When you deleted or edited the custom layout in use, the keyboard could go on typing the old one. It now follows the change at once. After a deletion it types Logical.

### Feedback
- **Vibration for Each Type of Action (Android and iOS)** - With **Haptic Feedback** on, **Customize Haptics** in the keyboard's settings sets letters, utility keys, suggestions, errors, mode changes and held delete to Off, Light, Medium or Strong. Each type has its own pattern, and supported controllers follow the same choices. On Android, letters and utility keys keep their earlier vibration by default. On iPhone, each type has its own feel, and letters are softer than before by default: set **Letters** to Strong for the former strength.
- **New Vibrations** - With **Haptic Feedback** on, a chord without a character, an accepted suggestion, Shift, Caps Lock, Symbols and the emoji panel now vibrate too. A held backspace gives a lighter pulse for each deletion than before, and now also rumbles the controller that holds it.

### Learning and Practice
- **A Clear Lesson Path (Android and iOS)** - The practice lessons are shorter, and each one has one goal: First Letters, Utility Swipes, Numbers, Symbols, and 8-Section Transition, then One-Handed and Controller Drill, and Quote Practice last. The quickstart now names the real lessons.
- **Your Settings Come Back After a Lesson (Android and iOS)** - A lesson uses its own dial mode, layout and input mode. When you leave it, your own settings come back, also after the system closed the app. Before, the settings of the lesson stayed. Keep these settings, at the end of a lesson, makes them your own. A setting that you change yourself during a lesson stays.
- **One Name for Each Input Mode (Android and iOS)** - The quickstart, the help and the lessons now say Quick Type, Steady Type and One-Handed, as the settings do. The iPhone app no longer mentions the Controller Diagnostics screen, which only Android has.
- **See What to Type With a Tall Keyboard (iOS)** - In a practice lesson and in Typing Practice, a tall keyboard could cover the letters to type. The screen now scrolls to them when the keyboard opens or changes its height.
- **The Texts Say How the Dials Work (Android and iOS)** - The quickstart, the help and the settings now say when each input mode types the letter, and name the real directions of the six swipes, for example up-left for Symbols. Before, some of them were wrong.
- **Back Goes to the Practice Lessons (Android)** - In a lesson, Android's Back now goes to the list of lessons. In Quote Practice it goes to the lesson, and in the typing game to the main screen. Before, it closed the screen or the app.
- **Emoji Delete Key With TalkBack (Android)** - A double tap with TalkBack on the delete key of the emoji keyboard now deletes. Before, nothing happened.

### Stability
- **A Keyboard for Your Password After a Restart (Android)** - After a restart of the phone, ERICK crashed on the lock screen, because Android opens the stored settings only after the first unlock. The page for the password then had no keyboard. Now Android shows a system keyboard there, and ERICK is back after the unlock.
- **Old Keyboards Leave the Memory (iOS)** - Each time iOS made a new ERICK keyboard, the one before could stay in memory. Now iOS can free it.
- **New Custom Layouts Keep the Old Ones (Android and iOS)** - A custom layout that you made after a restart of ERICK could replace an older one without a warning. On Android, two open settings screens could do the same.
- **Why a Custom Layout Is Not Saved (Android and iOS)** - When a custom layout has the same character in two places, the editor now stays open and names each of these characters. Before, ERICK did not save it and did not say so, and on Android the editor closed and your changes were gone. In the iPhone app, Save now goes back to the list. On iPhone, a layout name can no longer be longer than 30 characters, as on Android. A character that you type in a place there now replaces the old one. Before, the place showed both and ERICK kept the old one. On Android, the editor keeps your changes when you turn the phone, and an emoji fits in a place.
- **Layout Editor Only in the iPhone App (iOS)** - The settings inside the iOS keyboard also had a layout editor. Creating or deleting a layout there closed the keyboard, because iOS does not let a keyboard show an alert, and you could not type a name or a character. The settings now say that you create and edit layouts in the ERICK app. You still choose a layout in the keyboard.
- **Emoji Keyboard on iOS Shows Emoji Again** - The emoji panel of the iOS keyboard was empty, because line breaks inside the shared emoji list made iOS refuse all of it. On Android, two emoji had a line break in their data.
- **iOS Keyboard Opens Again** - The iOS keyboard crashed each time it opened, because the shared code read a value before it was set. Android was not affected.
- **iOS Dials Show the Real Mode** - In One-Handed mode, a letter typed with a swipe in the direction of Shift, such as the Spanish `á`, turned the dials to capitals while ERICK still typed small letters. The dials, the badge and the preview now always show the mode that ERICK types in, also with a custom layout that moves Shift. Android was not affected.

## [v2.2.0] - Current

## What's New

### Keyboard UI and Emoji Input
- **Emoji Keyboard Mode (Android and iOS)** - Added a shared-catalog-backed emoji panel with a left preview-row emoji or `ABC` button, 11 Unicode/CLDR category tabs, long-press skin-tone selection, a 32-item recent list, and a curated `Emoticons` tab that commits ASCII faces and kaomoji as plain text.
- **Floating Mode Badge** - Moved the shift, caps lock, and symbols indicator out of the preview row into a centered floating pill below the top bar so the emoji button could take the left slot without increasing keyboard height.
- **Emoji Panel Stability and Responsive Sizing** - Android skin-tone long-press no longer triggers a transient keyboard relayout, the emoji panel now keeps the same overall keyboard-height footprint as the main keyboard, the Android category header now stays visually separated from the scrolling emoji grid, and the iOS emoji grid adapts more defensively across narrower and wider widths.

### Documentation, Website, and Developer Experience
- **Release History Refresh** - Added dedicated v2.2.0 release notes and website release-page coverage without overwriting the earlier v2.0.0 history.
- **Public Docs and Website Refresh** - Updated the README, user guide, website pages, diagrams, and availability messaging to match the v2.2.0 release and current iOS status.

## [v2.0.0] - Apr 30, 2026

## What's New

### Language and Typing Quality
- **Multi-Language Support** - Added selectable keyboard-language profiles for English, Spanish, Portuguese, French, German, Italian, Norwegian Bokmål, Danish, Swedish, and Finnish. Non-English languages now use shared logical-first character overlays and per-language prediction resources, while learned word history stays isolated per language instead of being overwritten by one shared profile.
- **Localized UI Across Both Platforms** - Settings, quickstart, practice lessons, help content, controller diagnostics, benefit and audience guidance, and quote-practice surfaces now follow the active keyboard language on Android and iOS through the shared translation catalog.
- **8-Section Efficiency Preset Refresh** - The built-in 8-section Efficiency layout now uses the current exact shipped-symbol mixed-shortform winner from the benchmark-pack rerun instead of the older legacy arrangement.
- **6-Section Efficiency Preset Refresh** - The built-in 6-section Efficiency layout now uses the measured mixed-shortform winner from the shipped-wheel optimizer path instead of the earlier placeholder arrangement, so the preset that users can select in settings matches the strongest checked-in 6-section research candidate.
- **6-Section Symbols Layer Refresh** - The dedicated 6-section symbols layer now uses a measured mixed-shortform symbol-cluster ordering while preserving the shipped direct-period utility swipe and the existing shifted-symbol pairings.

### Documentation, Website, and Developer Experience
- **Public Docs and Website Refresh** - Updated the README, user guide, website pages, and availability messaging to match the v2.0 Play Store rollout, current iOS status, controller workflow, learning surfaces, and shipped multilingual support.

## [v1.2.0] - Apr 25, 2026

## What's New

### Learning, Practice, and Guidance
- **Guided Quickstart (Android and iOS)** - Added a first-run quickstart covering dial mechanics, utility swipes, assisted typing, and controller typing, with replay and resume support.
- **Responsive Quickstart Actions** - Quickstart action rows now reflow cleanly on smaller screens and with larger text sizes so Skip, Back, Next, and Finish stay readable.
- **Practice Hub (Android and iOS)** - Added reusable lessons for 8-section basics, 6-section basics, utility swipes, assisted one-handed typing, controller drills, and quote practice.
- **Structured Multi-Step Lessons** - Guided drills now move through letters, numbers, and punctuation or symbols in sequence, apply the recommended preset automatically, and support contextual lesson actions, help, replay, and previous or next navigation.
- **Simpler Home and Help Flows** - Android and iOS home screens now emphasize Quickstart, Practice Lessons, and a compact test field, while help content has been reorganized into a clearer progressive learning path.
- **Quote Practice Polish** - Quote practice now includes contextual help, a restart-session action, and lighter default instructional copy.
- **Who ERICK Can Help Content** - Added clearer accessibility and audience guidance across the Android app, iOS app, user guide, and website.

### Controller, Feedback, and Accessibility
- **Controller Diagnostics Screen (Android)** - Added a host-app diagnostics screen with live raw stick values, normalized values, resolved directions, assisted-mode lock state, left-handed routing, dead-zone calibration, Y-axis inversion, and reset actions.
- **Controller Tuning in Settings** - Android settings now expose controller dead zone, Y-axis inversion, and a direct path into Controller Diagnostics.
- **Controller Rumble on Supported Hardware** - When **Haptic Feedback** is enabled, controller-originated input now also rumbles supported Android gamepads and iOS controllers that expose GameController haptics directly to the keyboard extension.
- **Android Controller Inversion Fix** - The Android controller Y-axis inversion setting now affects actual controller typing input, not just the joystick preview state.
- **More Scannable Accessibility and Settings Flows** - Settings now lead with clearer summaries and simpler custom layout and palette editing flows.

### Prediction and Typing Quality
- **Persistent Learned Predictions** - The shared predictor now persists learned words and learned bigram history through the platform storage layer.
- **Smarter Suggestion Acceptance** - Suggestion taps now use shared punctuation-aware spacing behavior instead of diverging Android and iOS heuristics.
- **Shared Controller and Preview Consistency Fixes** - Controller normalization, assisted-mode controller behavior, and 6-section preview ordering were tightened so diagnostics, previews, and typing behavior stay aligned.
- **Expanded Shared Validation** - Added focused shared tests for controller normalization, learned prediction ranking, learned bigrams, and punctuation-aware suggestion acceptance.

### Documentation, Website, and Developer Experience
- **Public Docs and Website Refresh** - Updated the README, user guide, website pages, and availability messaging to match the current Play Store rollout, current iOS status, controller workflow, and learning surfaces.
- **AI-First Repo Hardening** - Added shared and tool-specific guidance for Copilot, Claude Code, Cursor, and AGENTS-aware workflows, along with clearer validation routing across Android, iOS, docs, and research surfaces.
- **Large File Splits for Safer Iteration** - Split major Android and iOS settings, host-app, and joystick/controller surfaces into smaller files to make maintenance and follow-up feature work safer.

## [v1.0] - April 13, 2026

## What's New

### Major Feature: 6-Section Dial Mode
- **Optional 6-Section Dial** - New dial geometry with 6 directions (N, NE, SE, S, SW, NW) at 60-degree intervals instead of 8 at 45 degrees. Larger segments improve targeting accuracy, especially for users with motor limitations. Enabled via a toggle in Settings (off by default).
- **36-Slot Chord Grid** - 6x6 chord layout maps 26 letters + 10 digits in normal mode. Shifted mode provides uppercase letters and common symbols.
- **Symbols Mode** - Dedicated symbols layer toggled by swiping N on the utility wheel. Provides punctuation, brackets, math operators, and special characters across a 6x6 grid. Shift works within symbols mode for additional Unicode currency, math, and arrow characters.
- **6-Section Efficiency Layout** - Frequency-optimized chord layout re-generated for the 6x6 grid using the Parallel Tempering optimizer. Most common letters (e, t, a, o, i, n) placed on same-direction (diagonal) chords.
- **Remapped Utility Actions** - 6-section single-swipe actions: NE = Shift, SE = Space, S = Period, SW = Enter, NW = Backspace, N = Symbols toggle.
- **6-Color Palettes** - All 7 color palettes (Default, Okabe-Ito, Deuteranopia, Protanopia, Tritanopia, Pastel, Custom) updated with 6-color variants. Custom palette editor adapts to show 6 or 8 color slots.
- **Preview Bar Support** - Live preview bar fully functional in 6-section mode with correct direction-to-color mapping on both platforms.
- **Inner Ring Text Positioning** - Inner ring character labels shifted slightly outward (58% radial bias) for better readability within the circular geometry.
- **Ring Border** - Solid black ring border separating inner and outer character rings on both platforms.

### Improvements
- **Google Play Release** - The Android app is now published on Google Play for general availability.
- **Settings Dropdown Default** - Settings sections now start collapsed on both Android and iOS instead of opening with the Layout section expanded.
- **Fresh Install Sync** - Fixed 6-section dial mode not applying on Android when enabled at fresh install (before keyboard views were created).
- **Haptic & Sound Tuning** - Adjusted haptic feedback intensity and key click sound behavior.

### Platform Parity
All 6-section dial features implemented identically on Android and iOS:
- Android: Canvas-based 6-segment rendering in JoystickView, DataStore persistence, IME preview bar
- iOS: SwiftUI SectorSlice-based 6-segment rendering in JoystickView, App Group persistence, KeyboardViewController preview
- Shared KMP: KeyboardLogic 6-way direction detection, all chord maps, KeyboardStateMachine symbols mode, ColorPalettes 6-color variants, CustomLayout 6x6 support

### Breaking Changes
None - existing 8-section mode is unchanged and remains the default. User preferences are fully compatible.

---

## [v0.7.4-beta] - Mar 31, 2026

## What's New

### Major Features
- **Three Input Modes** - Choose how chords are triggered via a new Input Mode settings section:
  - **Quick Type** (default): Type at full speed - characters appear as soon as you release either dial.
  - **Steady Type**: Take your time - characters appear only after both dials return to center.
  - **One-Handed**: Type with one hand - lock a direction on the left dial, then swipe the right dial to type.
- **Custom Color Palettes** - Create your own 8-color palette with a full color editor. Android uses HSV sliders with hex/RGB input; iOS uses the native ColorPicker with hex/RGB fields. Accessible via a "Create Your Own" option in the Colorblind Mode section.
- **Haptic Feedback & Typing Sounds** - New Feedback settings section with toggleable haptic vibration (strong for utility keys, light for letters) and system typing sounds. Both default to off.

### Improvements
- **Pastel Palette Icon Fix** - Fixed utility icons on the right dial appearing invisible when using Pastel palette colors with low luminance (Lavender, Lilac, Slate). Icons now correctly use black instead of white on light-colored pastel backgrounds.
- **Preview Text Capsule Fix** - Fixed text being cut off at 1 and 3 characters in the preview capsule.
- **Shift/Caps Indicator Redesign** - Redesigned the shift indicator badge for better visibility.
- **How to Type Emoji Update** - Changed the indicator icon/emoji for the How to Type overlay.
- **Website Deployment Fix** - Updated deployment workflow for the documentation website.

### Breaking Changes
None - existing user preferences remain compatible. New preferences (`input_mode`, `custom_palette_colors`, `haptic_feedback`, `typing_sounds`) default to backward-compatible values.

---

## [v0.5.1-alpha] - Mar 28, 2026

## What's New

### Major Features
- **Typing Practice Mini-Game** - In-app typing game on both Android (Jetpack Compose) and iOS (SwiftUI). Presents curated quotes for practice with real-time WPM, accuracy, and streak tracking. Features per-character correctness highlighting, shake animation on errors, invisible input capture, and a live stats bar. Activated by typing "start" in the test field.
- **Website Redesign** - Complete rebuild of the documentation site using React 19, Vite 8, and Tailwind CSS v4. New SPA with Landing, Features, Evolution timeline, and Privacy pages. GitHub Pages deployment via dedicated workflow. Legacy v1 site preserved under `docs/v1/`.
- **Architecture Diagrams** - Added `ERICK_architecture.drawio` and exported PNG documenting the full KMP shared module, platform layers, controller/touch input flows, and build artifacts.

### Improvements
- **Preview Text Readability** - Added outlined/stroked preview text on both platforms for better contrast across light and dark themes. Android uses a custom `OutlinedTextView` with configurable stroke color/width; iOS uses stacked offset `Text` views with `strokeOffsets` helper.
- **Shift Indicator Relocation** - Moved the Android shift indicator into the preview row to prevent overlap with the capsule.
- **UI Contrast Fixes** - Forced preview card content color to black on Android Compose screens for better legibility; iOS cards forced to light color scheme where needed.
- **iOS Settings GitHub Link** - Added a GitHub repository link button in the iOS SettingsView.
- **AD_ID Opt-Out** - Added `com.google.android.gms.permission.AD_ID` with `tools:node="remove"` in the Android manifest to explicitly opt out of advertising ID collection.
- **Demo Media Refresh** - Replaced landscape GIFs with new portrait typing/controller demos, added v0.4.2 screenshots to the Evolution timeline, updated hero banner to `ERICK_feature_graphic_black.png`.
- **GIF Cropping Fix** - Removed forced `aspect-[9/16]` and `object-cover` constraints on website demo media.
- **Build Hygiene** - Added `build/` to root `.gitignore`, cleaned up stale build assets.

### Breaking Changes
None - existing user preferences remain compatible.

---

## Installation

### Android (Available Now)
Download the .apk file and install it.

**Requirements:**
- Android 7.0 (API 24) or higher
- ~20 MB storage space

### iOS
iOS keyboard with native SwiftUI interface and shared Kotlin logic. Build from source via the Xcode project.

---

## Demo
TODO

---
---

## [v0.4.2-alpha] - Mar 21, 2026

## What's New

### Major Features
- **Physical Gaming Controller Support** - Full DualShock 4, 8BitDo, and other Bluetooth game controller support on both Android and iOS. Left and right analog sticks map to the left and right joystick dials respectively. On iOS, a ControllerBridge in the host app shares controller state with the keyboard extension via App Group, since extensions run in a separate process.
- **Word Prediction & Autocorrect** - Cross-platform word suggestion engine built into the shared Kotlin module. Displays up to 3 real-time suggestions above the keyboard. Tap to accept a suggestion, which replaces the current partial word. Includes next-word prediction after committing text.
- **Accelerating Backspace** - Hold-to-delete-words support on both platforms. A single tap deletes one character; holding backspace accelerates to delete entire words, matching native keyboard behavior.
- **Collapsible Settings Menu (Android)** - Replaced the long scrolling settings screen with an accordion-style layout using animated collapsible sections. Only one section expands at a time (Layout, Appearance, Accessibility, Privacy & Security). Font and theme options now use compact radio buttons instead of large pickers with preview text.
- **Collapsible Settings Menu (iOS Keyboard Extension)** - Redesigned the in-keyboard settings overlay from a flat Form to a ScrollView with collapsible card sections, matching the Android accordion pattern. Includes a custom `CollapsibleSettingsSection` component with animated chevron rotation and compact radio rows.

### Improvements
- **Documentation & Website Overhaul** - Comprehensive updates to README.md, APP_CONTEXT.md, android/README.md, ios/README.md, and the GitHub Pages site (docs/index.html, docs/accessibility.html). All documentation now reflects the full feature set including controller support, word prediction, custom layouts, and accessibility options.
- **Code Comment Localization** - Translated all 62 Simplified Chinese code comments to English across 6 source files: `MyInputMethodService.kt`, `KeyboardStateMachine.kt`, `KeyboardLogic.kt`, `KeyboardContracts.kt`, `ControllerBridge.swift`, and `KeyboardViewController.swift`. Improves readability and onboarding for all contributors.
- **JIRA Sprint Documentation** - Added Sprint 3 ticket tracking documentation.

### Bug Fixes
- Fixed Android UI rendering issues after controller input integration.
- Fixed right-stick UI sync when using physical controllers on iOS.

### Breaking Changes
None - existing user preferences remain compatible.

---

## Installation

### Android (Available Now)
Download the .apk file and install it.

**Requirements:**
- Android 7.0 (API 24) or higher
- ~20 MB storage space

### iOS
iOS keyboard with native SwiftUI interface and shared Kotlin logic. Build from source via the Xcode project.

---

## Demo
TODO

---
---

## [v0.3.2-alpha] - Mar 14, 2026

## What's New

### Major Features
- Radial Dial Keyboard UI (Android) - Completely overhauled joystick interface with distinct left/right radial dials, 8-segment radial blocks, direction-based color palettes, and layered concentric blocks. Includes icon support for control keys (backspace, caps lock, space, enter, home, end, shift).
- Live Character Preview - Real-time preview bar on Android showing highlighted, color-coded characters as you swipe, making chord input significantly more intuitive.
- Efficiency Layout - New optimized keyboard layout based on English letter frequency, selectable from Settings on both Android and iOS. Fully wired through shared logic and platform UIs.
- Refined iOS Radial Keyboard UI - iOS joystick views redesigned to closely match the Android radial dial design, with improved color and letter alignment and live preview feedback.
- iOS Onboarding Flow: Full step-by-step onboarding added to the iOS app with color sync matching the Android experience.
- iOS Settings Screen & App Logo - Native SwiftUI settings screen integrated with ERICK branding assets and app icon.
- Shared App-Group Preferences (iOS): Layout and theme preferences are now shared between the iOS host app and the keyboard extension via a shared UserDefaults app group, keeping them in sync.

### Improvements
- Color Palette Centralization - New ColorPalettes shared module object provides consistent direction-based colors across Android and iOS.
- Keyboard State Machine Integration (Android): MyInputMethodService now fully manages the KeyboardStateMachine lifecycle with a coroutine scope, routing all touch input through the shared state machine.
- iOS Swift Interop: Added explicit factory function overloads for iOS/Swift consumers so Kotlin default arguments are reliably exposed via Kotlin/Native.
- Xcode Project Portability: Removed machine-specific absolute paths from Xcode build settings, making the iOS project buildable across different developer machines.

### Bug Fixes
- Removed double swipe-right dial binds from shared Android and iOS logic.
- Fixed coroutine/lifecycle cleanup in IME service on Android.
- Fixed SettingsActivity layout option enabling/disabling logic.

### Breaking Changes
None - existing user preferences remain compatible.

---

## Installation

###Android (Available Now)
Download the .apk file and install it.

**Requirements:**
- Android 7.0 (API 24) or higher
- ~15 MB storage space

### iOS
iOS keyboard with native SwiftUI interface and shared Kotlin logic. Build from source via the Xcode project.

---

## Demo
TODO

---
---

## [v0.2.1-alpha] - Mar 7, 2026

## What's New

### Major Features
- **Kotlin Multiplatform Architecture** - Cross-platform keyboard logic ready for iOS expansion
- **Intelligent Setup Guide** - Step-by-step onboarding with real-time status indicators
- **Redesigned Settings** - Material 3 design with 4 organized sections (Layout, Appearance, Accessibility, Privacy)
- **Professional Branding** - Custom ERICK logo and consistent naming
- **Enhanced Keyboard UI** - Larger joysticks, cleaner layout, optimized touch targets

### Bug Fixes
- Fixed keyboard status not refreshing when selecting input method
- Fixed layout crashes and missing imports
- Improved reactive state management

### Breaking Changes
- None - this is backwards compatible with existing user preferences.

---

## Installation

### Android (Available Now)
Download the `.apk` file and install it

**Requirements:**
- Android 7.0 (API 24) or higher
- 10 MB storage space

### iOS (Coming Q2 2026)
iOS keyboard with native SwiftUI interface and shared Kotlin logic.

---

### User Onboarding & Typing Demo
<img src="https://github.com/vatsalunadkat/ERICKeyboard/blob/0cdf578a7a3596009c78906d2e717a7c7de9afdd/documentation/demo%20files/v0.2.1a_user_onboarding.gif" height="400" /> & <img src="https://github.com/vatsalunadkat/ERICKeyboard/blob/0cdf578a7a3596009c78906d2e717a7c7de9afdd/documentation/demo%20files/v0.2.1a_typing_demo.gif" height="400" /> 

---
---

## [v0.1.7-alpha] - Jul 8, 2022

This release includes:
- Support for Android 12
- Added detection for controller i.e. to check if the controller is connected. 
- Disabled touch-based controller. (In-works for further improvement) 
- Bug fixes (3 major issues and various minor issues resolved)

Install using APK file provided.

### Swipe Typing vs Typing with Controller
<img src="https://github.com/vatsalunadkat/ERICKeyboard/blob/0cdf578a7a3596009c78906d2e717a7c7de9afdd/documentation/demo%20files/swipe.gif" height="200" /> vs <img src="https://github.com/vatsalunadkat/ERICKeyboard/blob/0cdf578a7a3596009c78906d2e717a7c7de9afdd/documentation/demo%20files/controller.gif" height="200" />

### Keyboard Typing with No Fingers vs Typing with Controller
<img src="https://github.com/vatsalunadkat/ERICKeyboard/blob/0cdf578a7a3596009c78906d2e717a7c7de9afdd/documentation/demo%20files/no%20hands.gif" height="200" /> vs <img src="https://github.com/vatsalunadkat/ERICKeyboard/blob/0cdf578a7a3596009c78906d2e717a7c7de9afdd/documentation/demo%20files/no%20hands%20type.gif" height="200" />

<br>
Worked on by @VatsalUnadkat and @bisensamiksha 

---
---

## Upcoming in Future Releases

### [Planned for 1.0.0]
- Multi-language support (extended dictionaries, character sets)
- 6 Section dials mode

---

**Note**: Alpha versions are pre-release builds for testing and development. Features and APIs may change without notice.
