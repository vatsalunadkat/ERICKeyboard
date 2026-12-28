#import <Foundation/NSArray.h>
#import <Foundation/NSDictionary.h>
#import <Foundation/NSError.h>
#import <Foundation/NSObject.h>
#import <Foundation/NSSet.h>
#import <Foundation/NSString.h>
#import <Foundation/NSValue.h>

@class SharedKeyboardColorEntry, SharedKeyboardKotlinEnumCompanion, SharedKeyboardKotlinEnum<E>, SharedKeyboardColorPaletteType, SharedKeyboardKotlinArray<T>, SharedKeyboardColorPalettes, SharedKeyboardDirection, SharedKeyboardColorPart, SharedKeyboardControllerButton, SharedKeyboardControllerConfusionAnalyzer, SharedKeyboardControllerConfusionDrillSample, SharedKeyboardControllerStickSnapshot, SharedKeyboardDialSectionMode, SharedKeyboardControllerPassiveSignal, SharedKeyboardControllerConfusionType, SharedKeyboardControllerInputProcessor, SharedKeyboardControllerState, SharedKeyboardCursorCheck, SharedKeyboardSingleSwipeBinding, SharedKeyboardCustomLayout, SharedKeyboardCustomLayoutManagerCompanion, SharedKeyboardKeyboardLanguage, SharedKeyboardLayoutType, SharedKeyboardCustomLayoutProblem, SharedKeyboardCustomLayoutProblemCompanion, SharedKeyboardCustomLayoutProblemDoubleCharacters, SharedKeyboardCustomLayoutProblemIncomplete, SharedKeyboardCustomLayoutProblemLongName, SharedKeyboardCustomLayoutProblemNoName, SharedKeyboardCustomLayoutSerializer, SharedKeyboardCustomPalette, SharedKeyboardPaletteSlot, SharedKeyboardDialLabelFit, SharedKeyboardLabelPoint, SharedKeyboardDialSegment, SharedKeyboardDialLabelPlacement, SharedKeyboardDialRow, SharedKeyboardDialRowFit, SharedKeyboardDialSizePreset, SharedKeyboardDialSizePresetCompanion, SharedKeyboardEmojiCatalogPayload, SharedKeyboardErickAppTranslations, SharedKeyboardGamerAction, SharedKeyboardGamerPage, SharedKeyboardGamerField, SharedKeyboardGamerPhraseGroup, SharedKeyboardGamerPhrases, SharedKeyboardGamerTouch, SharedKeyboardGamerWheelState, SharedKeyboardHapticLevel, SharedKeyboardHapticPulse, SharedKeyboardHapticType, SharedKeyboardHighEmphasis, SharedKeyboardInputAction, SharedKeyboardInputMode, SharedKeyboardKeyboardMode, SharedKeyboardSuggestion, SharedKeyboardKeyboardBackground, SharedKeyboardPhotoSize, SharedKeyboardKeyboardFactory, SharedKeyboardKeyboardStateMachine, SharedKeyboardKeyboardHeightScale, SharedKeyboardKeyboardLanguageCompanion, SharedKeyboardKeyboardLanguageProfile, SharedKeyboardKeyboardLanguageProfiles, SharedKeyboardKeyboardLogicCompanion, SharedKeyboardKotlinPair<__covariant A, __covariant B>, SharedKeyboardSuggestionAcceptance, SharedKeyboardNumpadKey, SharedKeyboardPredictionDomain, SharedKeyboardLearnedWord, SharedKeyboardLearnedWords, SharedKeyboardLearnedWordsFileRead, SharedKeyboardLearnedWordsFile, SharedKeyboardLearnedWordsFileProblem, SharedKeyboardLearningPlatform, SharedKeyboardPracticeLessonSetup, SharedKeyboardLessonPause, SharedKeyboardLessonSettings, SharedKeyboardLessonSettingsUpdate, SharedKeyboardNumpadAction, SharedKeyboardNumpadLayout, SharedKeyboardPracticeExercise, SharedKeyboardPracticeLessonSection, SharedKeyboardPracticeLesson, SharedKeyboardPracticeLessons, SharedKeyboardQuickstartStep, SharedKeyboardUtilitySwipe, SharedKeyboardPredictionProfileBundle, SharedKeyboardPreviewBarFit, SharedKeyboardPrivacyTexts, SharedKeyboardSetupWizard, SharedKeyboardSetupWizardAnswers, SharedKeyboardSetupWizardSettings, SharedKeyboardSetupWizardChange, SharedKeyboardSetupWizardOption, SharedKeyboardSetupWizardSetting, SharedKeyboardSetupWizardController, SharedKeyboardSetupWizardQuestion, SharedKeyboardTextSizePreset, SharedKeyboardSingleSwipeBindingCompanion, SharedKeyboardSingleSwipeBindingAction, SharedKeyboardSingleSwipeBindingCharacter, SharedKeyboardSuggestionType, SharedKeyboardTextFit, SharedKeyboardTextSizePresetCompanion, SharedKeyboardWordBlocklist, SharedKeyboardWordPredictionEngineCompanion, SharedKeyboardWordPredictionEngine, SharedKeyboardKotlinIntArray, SharedKeyboardKotlinIntIterator, SharedKeyboardKotlinThrowable, SharedKeyboardKotlinException, SharedKeyboardKotlinRuntimeException, SharedKeyboardKotlinIllegalStateException;

@protocol SharedKeyboardPlatform, SharedKeyboardKotlinx_coroutines_coreFlow, SharedKeyboardKotlinComparable, SharedKeyboardCustomLayoutStorage, SharedKeyboardKeyboardActionDelegate, SharedKeyboardKotlinx_coroutines_coreCoroutineScope, SharedKeyboardKotlinTimeSource, SharedKeyboardKotlinx_coroutines_coreFlowCollector, SharedKeyboardKotlinIterator, SharedKeyboardKotlinCoroutineContext, SharedKeyboardKotlinTimeMark, SharedKeyboardKotlinCoroutineContextElement, SharedKeyboardKotlinCoroutineContextKey;

NS_ASSUME_NONNULL_BEGIN
#pragma clang diagnostic push
#pragma clang diagnostic ignored "-Wunknown-warning-option"
#pragma clang diagnostic ignored "-Wincompatible-property-type"
#pragma clang diagnostic ignored "-Wnullability"

#pragma push_macro("_Nullable_result")
#if !__has_feature(nullability_nullable_result)
#undef _Nullable_result
#define _Nullable_result _Nullable
#endif

__attribute__((swift_name("KotlinBase")))
@interface SharedKeyboardBase : NSObject
- (instancetype)init __attribute__((unavailable));
+ (instancetype)new __attribute__((unavailable));
+ (void)initialize __attribute__((objc_requires_super));
@end

@interface SharedKeyboardBase (SharedKeyboardBaseCopying) <NSCopying>
@end

__attribute__((swift_name("KotlinMutableSet")))
@interface SharedKeyboardMutableSet<ObjectType> : NSMutableSet<ObjectType>
@end

__attribute__((swift_name("KotlinMutableDictionary")))
@interface SharedKeyboardMutableDictionary<KeyType, ObjectType> : NSMutableDictionary<KeyType, ObjectType>
@end

@interface NSError (NSErrorSharedKeyboardKotlinException)
@property (readonly) id _Nullable kotlinException;
@end

__attribute__((swift_name("KotlinNumber")))
@interface SharedKeyboardNumber : NSNumber
- (instancetype)initWithChar:(char)value __attribute__((unavailable));
- (instancetype)initWithUnsignedChar:(unsigned char)value __attribute__((unavailable));
- (instancetype)initWithShort:(short)value __attribute__((unavailable));
- (instancetype)initWithUnsignedShort:(unsigned short)value __attribute__((unavailable));
- (instancetype)initWithInt:(int)value __attribute__((unavailable));
- (instancetype)initWithUnsignedInt:(unsigned int)value __attribute__((unavailable));
- (instancetype)initWithLong:(long)value __attribute__((unavailable));
- (instancetype)initWithUnsignedLong:(unsigned long)value __attribute__((unavailable));
- (instancetype)initWithLongLong:(long long)value __attribute__((unavailable));
- (instancetype)initWithUnsignedLongLong:(unsigned long long)value __attribute__((unavailable));
- (instancetype)initWithFloat:(float)value __attribute__((unavailable));
- (instancetype)initWithDouble:(double)value __attribute__((unavailable));
- (instancetype)initWithBool:(BOOL)value __attribute__((unavailable));
- (instancetype)initWithInteger:(NSInteger)value __attribute__((unavailable));
- (instancetype)initWithUnsignedInteger:(NSUInteger)value __attribute__((unavailable));
+ (instancetype)numberWithChar:(char)value __attribute__((unavailable));
+ (instancetype)numberWithUnsignedChar:(unsigned char)value __attribute__((unavailable));
+ (instancetype)numberWithShort:(short)value __attribute__((unavailable));
+ (instancetype)numberWithUnsignedShort:(unsigned short)value __attribute__((unavailable));
+ (instancetype)numberWithInt:(int)value __attribute__((unavailable));
+ (instancetype)numberWithUnsignedInt:(unsigned int)value __attribute__((unavailable));
+ (instancetype)numberWithLong:(long)value __attribute__((unavailable));
+ (instancetype)numberWithUnsignedLong:(unsigned long)value __attribute__((unavailable));
+ (instancetype)numberWithLongLong:(long long)value __attribute__((unavailable));
+ (instancetype)numberWithUnsignedLongLong:(unsigned long long)value __attribute__((unavailable));
+ (instancetype)numberWithFloat:(float)value __attribute__((unavailable));
+ (instancetype)numberWithDouble:(double)value __attribute__((unavailable));
+ (instancetype)numberWithBool:(BOOL)value __attribute__((unavailable));
+ (instancetype)numberWithInteger:(NSInteger)value __attribute__((unavailable));
+ (instancetype)numberWithUnsignedInteger:(NSUInteger)value __attribute__((unavailable));
@end

__attribute__((swift_name("KotlinByte")))
@interface SharedKeyboardByte : SharedKeyboardNumber
- (instancetype)initWithChar:(char)value;
+ (instancetype)numberWithChar:(char)value;
@end

__attribute__((swift_name("KotlinUByte")))
@interface SharedKeyboardUByte : SharedKeyboardNumber
- (instancetype)initWithUnsignedChar:(unsigned char)value;
+ (instancetype)numberWithUnsignedChar:(unsigned char)value;
@end

__attribute__((swift_name("KotlinShort")))
@interface SharedKeyboardShort : SharedKeyboardNumber
- (instancetype)initWithShort:(short)value;
+ (instancetype)numberWithShort:(short)value;
@end

__attribute__((swift_name("KotlinUShort")))
@interface SharedKeyboardUShort : SharedKeyboardNumber
- (instancetype)initWithUnsignedShort:(unsigned short)value;
+ (instancetype)numberWithUnsignedShort:(unsigned short)value;
@end

__attribute__((swift_name("KotlinInt")))
@interface SharedKeyboardInt : SharedKeyboardNumber
- (instancetype)initWithInt:(int)value;
+ (instancetype)numberWithInt:(int)value;
@end

__attribute__((swift_name("KotlinUInt")))
@interface SharedKeyboardUInt : SharedKeyboardNumber
- (instancetype)initWithUnsignedInt:(unsigned int)value;
+ (instancetype)numberWithUnsignedInt:(unsigned int)value;
@end

__attribute__((swift_name("KotlinLong")))
@interface SharedKeyboardLong : SharedKeyboardNumber
- (instancetype)initWithLongLong:(long long)value;
+ (instancetype)numberWithLongLong:(long long)value;
@end

__attribute__((swift_name("KotlinULong")))
@interface SharedKeyboardULong : SharedKeyboardNumber
- (instancetype)initWithUnsignedLongLong:(unsigned long long)value;
+ (instancetype)numberWithUnsignedLongLong:(unsigned long long)value;
@end

__attribute__((swift_name("KotlinFloat")))
@interface SharedKeyboardFloat : SharedKeyboardNumber
- (instancetype)initWithFloat:(float)value;
+ (instancetype)numberWithFloat:(float)value;
@end

__attribute__((swift_name("KotlinDouble")))
@interface SharedKeyboardDouble : SharedKeyboardNumber
- (instancetype)initWithDouble:(double)value;
+ (instancetype)numberWithDouble:(double)value;
@end

__attribute__((swift_name("KotlinBoolean")))
@interface SharedKeyboardBoolean : SharedKeyboardNumber
- (instancetype)initWithBool:(BOOL)value;
+ (instancetype)numberWithBool:(BOOL)value;
@end

__attribute__((swift_name("Platform")))
@protocol SharedKeyboardPlatform
@required
@property (readonly) NSString *name __attribute__((swift_name("name")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("IOSPlatform")))
@interface SharedKeyboardIOSPlatform : SharedKeyboardBase <SharedKeyboardPlatform>
- (instancetype)init __attribute__((swift_name("init()"))) __attribute__((objc_designated_initializer));
+ (instancetype)new __attribute__((availability(swift, unavailable, message="use object initializers instead")));
@property (readonly) NSString *name __attribute__((swift_name("name")));
@end

__attribute__((swift_name("SettingsRepository")))
@protocol SharedKeyboardSettingsRepository
@required
- (void)setColorblindModeEnabled:(BOOL)enabled __attribute__((swift_name("setColorblindMode(enabled:)")));
- (void)setDarkThemeEnabled:(BOOL)enabled __attribute__((swift_name("setDarkTheme(enabled:)")));
- (void)setLayoutTypeLayoutType:(NSString *)layoutType __attribute__((swift_name("setLayoutType(layoutType:)")));
- (void)setLeftHandedModeEnabled:(BOOL)enabled __attribute__((swift_name("setLeftHandedMode(enabled:)")));
@property (readonly) id<SharedKeyboardKotlinx_coroutines_coreFlow> colorblindMode __attribute__((swift_name("colorblindMode")));
@property (readonly) id<SharedKeyboardKotlinx_coroutines_coreFlow> darkTheme __attribute__((swift_name("darkTheme")));
@property (readonly) id<SharedKeyboardKotlinx_coroutines_coreFlow> layoutType __attribute__((swift_name("layoutType")));
@property (readonly) id<SharedKeyboardKotlinx_coroutines_coreFlow> leftHandedMode __attribute__((swift_name("leftHandedMode")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("ColorEntry")))
@interface SharedKeyboardColorEntry : SharedKeyboardBase
- (instancetype)initWithName:(NSString *)name hex:(NSString *)hex __attribute__((swift_name("init(name:hex:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardColorEntry *)doCopyName:(NSString *)name hex:(NSString *)hex __attribute__((swift_name("doCopy(name:hex:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) NSString *hex __attribute__((swift_name("hex")));
@property (readonly) NSString *name __attribute__((swift_name("name")));
@end

__attribute__((swift_name("KotlinComparable")))
@protocol SharedKeyboardKotlinComparable
@required
- (int32_t)compareToOther:(id _Nullable)other __attribute__((swift_name("compareTo(other:)")));
@end

__attribute__((swift_name("KotlinEnum")))
@interface SharedKeyboardKotlinEnum<E> : SharedKeyboardBase <SharedKeyboardKotlinComparable>
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer));
@property (class, readonly, getter=companion) SharedKeyboardKotlinEnumCompanion *companion __attribute__((swift_name("companion")));
- (int32_t)compareToOther:(E)other __attribute__((swift_name("compareTo(other:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) NSString *name __attribute__((swift_name("name")));
@property (readonly) int32_t ordinal __attribute__((swift_name("ordinal")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("ColorPaletteType")))
@interface SharedKeyboardColorPaletteType : SharedKeyboardKotlinEnum<SharedKeyboardColorPaletteType *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKeyboardColorPaletteType *default_ __attribute__((swift_name("default_")));
@property (class, readonly) SharedKeyboardColorPaletteType *okabeIto __attribute__((swift_name("okabeIto")));
@property (class, readonly) SharedKeyboardColorPaletteType *deuteranopia __attribute__((swift_name("deuteranopia")));
@property (class, readonly) SharedKeyboardColorPaletteType *protanopia __attribute__((swift_name("protanopia")));
@property (class, readonly) SharedKeyboardColorPaletteType *tritanopia __attribute__((swift_name("tritanopia")));
@property (class, readonly) SharedKeyboardColorPaletteType *pastel __attribute__((swift_name("pastel")));
@property (class, readonly) SharedKeyboardColorPaletteType *custom __attribute__((swift_name("custom")));
+ (SharedKeyboardKotlinArray<SharedKeyboardColorPaletteType *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKeyboardColorPaletteType *> *entries __attribute__((swift_name("entries")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("ColorPalettes")))
@interface SharedKeyboardColorPalettes : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)colorPalettes __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardColorPalettes *shared __attribute__((swift_name("shared")));
- (NSString *)contrastTextColorHex:(NSString *)hex paletteType:(SharedKeyboardColorPaletteType * _Nullable)paletteType __attribute__((swift_name("contrastTextColor(hex:paletteType:)")));
- (NSString *)getColorForDirectionHexDir:(SharedKeyboardDirection *)dir paletteType:(SharedKeyboardColorPaletteType *)paletteType __attribute__((swift_name("getColorForDirectionHex(dir:paletteType:)")));
- (NSString *)getColorForDirectionHex6Dir:(SharedKeyboardDirection *)dir paletteType:(SharedKeyboardColorPaletteType *)paletteType __attribute__((swift_name("getColorForDirectionHex6(dir:paletteType:)")));
- (NSArray<SharedKeyboardColorEntry *> *)getCustomPalette __attribute__((swift_name("getCustomPalette()")));
- (NSArray<SharedKeyboardColorEntry *> *)getCustomPalette6 __attribute__((swift_name("getCustomPalette6()")));
- (NSArray<SharedKeyboardColorEntry *> *)getPaletteType:(SharedKeyboardColorPaletteType *)type __attribute__((swift_name("getPalette(type:)")));
- (NSArray<SharedKeyboardColorEntry *> *)getPalette6Type:(SharedKeyboardColorPaletteType *)type __attribute__((swift_name("getPalette6(type:)")));
- (void)setCustomPaletteColors:(NSArray<SharedKeyboardColorEntry *> *)colors __attribute__((swift_name("setCustomPalette(colors:)")));
- (void)setCustomPalette6Colors:(NSArray<SharedKeyboardColorEntry *> *)colors __attribute__((swift_name("setCustomPalette6(colors:)")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("ColorPart")))
@interface SharedKeyboardColorPart : SharedKeyboardKotlinEnum<SharedKeyboardColorPart *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKeyboardColorPart *red __attribute__((swift_name("red")));
@property (class, readonly) SharedKeyboardColorPart *green __attribute__((swift_name("green")));
@property (class, readonly) SharedKeyboardColorPart *blue __attribute__((swift_name("blue")));
+ (SharedKeyboardKotlinArray<SharedKeyboardColorPart *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKeyboardColorPart *> *entries __attribute__((swift_name("entries")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("ControllerButton")))
@interface SharedKeyboardControllerButton : SharedKeyboardKotlinEnum<SharedKeyboardControllerButton *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKeyboardControllerButton *a __attribute__((swift_name("a")));
@property (class, readonly) SharedKeyboardControllerButton *b __attribute__((swift_name("b")));
@property (class, readonly) SharedKeyboardControllerButton *x __attribute__((swift_name("x")));
@property (class, readonly) SharedKeyboardControllerButton *y __attribute__((swift_name("y")));
@property (class, readonly) SharedKeyboardControllerButton *leftBumper __attribute__((swift_name("leftBumper")));
@property (class, readonly) SharedKeyboardControllerButton *rightBumper __attribute__((swift_name("rightBumper")));
@property (class, readonly) SharedKeyboardControllerButton *leftTrigger __attribute__((swift_name("leftTrigger")));
@property (class, readonly) SharedKeyboardControllerButton *rightTrigger __attribute__((swift_name("rightTrigger")));
@property (class, readonly) SharedKeyboardControllerButton *start __attribute__((swift_name("start")));
@property (class, readonly) SharedKeyboardControllerButton *select __attribute__((swift_name("select")));
+ (SharedKeyboardKotlinArray<SharedKeyboardControllerButton *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKeyboardControllerButton *> *entries __attribute__((swift_name("entries")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("ControllerConfusionAnalyzer")))
@interface SharedKeyboardControllerConfusionAnalyzer : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)controllerConfusionAnalyzer __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardControllerConfusionAnalyzer *shared __attribute__((swift_name("shared")));
- (SharedKeyboardControllerConfusionDrillSample *)classifyDrillSampleExpectedDirection:(SharedKeyboardDirection *)expectedDirection snapshot:(SharedKeyboardControllerStickSnapshot *)snapshot deadZone:(float)deadZone dialSectionMode:(SharedKeyboardDialSectionMode *)dialSectionMode __attribute__((swift_name("classifyDrillSample(expectedDirection:snapshot:deadZone:dialSectionMode:)")));
- (NSString *)deadZoneBandDeadZone:(float)deadZone __attribute__((swift_name("deadZoneBand(deadZone:)")));
- (SharedKeyboardControllerPassiveSignal * _Nullable)detectSnapBackReversalPreviousDirection:(SharedKeyboardDirection *)previousDirection lastDirectionBeforeRelease:(SharedKeyboardDirection *)lastDirectionBeforeRelease deadZone:(float)deadZone __attribute__((swift_name("detectSnapBackReversal(previousDirection:lastDirectionBeforeRelease:deadZone:)")));
- (NSArray<SharedKeyboardDirection *> *)directionsForModeDialSectionMode:(SharedKeyboardDialSectionMode *)dialSectionMode __attribute__((swift_name("directionsForMode(dialSectionMode:)")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("ControllerConfusionDrillSample")))
@interface SharedKeyboardControllerConfusionDrillSample : SharedKeyboardBase
- (instancetype)initWithExpectedDirection:(SharedKeyboardDirection *)expectedDirection resolvedDirection:(SharedKeyboardDirection *)resolvedDirection confusionType:(SharedKeyboardControllerConfusionType *)confusionType deadZoneBand:(NSString *)deadZoneBand __attribute__((swift_name("init(expectedDirection:resolvedDirection:confusionType:deadZoneBand:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardControllerConfusionDrillSample *)doCopyExpectedDirection:(SharedKeyboardDirection *)expectedDirection resolvedDirection:(SharedKeyboardDirection *)resolvedDirection confusionType:(SharedKeyboardControllerConfusionType *)confusionType deadZoneBand:(NSString *)deadZoneBand __attribute__((swift_name("doCopy(expectedDirection:resolvedDirection:confusionType:deadZoneBand:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) SharedKeyboardControllerConfusionType *confusionType __attribute__((swift_name("confusionType")));
@property (readonly) NSString *deadZoneBand __attribute__((swift_name("deadZoneBand")));
@property (readonly) SharedKeyboardDirection *expectedDirection __attribute__((swift_name("expectedDirection")));
@property (readonly) SharedKeyboardDirection *resolvedDirection __attribute__((swift_name("resolvedDirection")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("ControllerConfusionType")))
@interface SharedKeyboardControllerConfusionType : SharedKeyboardKotlinEnum<SharedKeyboardControllerConfusionType *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKeyboardControllerConfusionType *exactMatch __attribute__((swift_name("exactMatch")));
@property (class, readonly) SharedKeyboardControllerConfusionType *adjacentSlip __attribute__((swift_name("adjacentSlip")));
@property (class, readonly) SharedKeyboardControllerConfusionType *mirrorSlip __attribute__((swift_name("mirrorSlip")));
@property (class, readonly) SharedKeyboardControllerConfusionType *deadZoneJitter __attribute__((swift_name("deadZoneJitter")));
@property (class, readonly) SharedKeyboardControllerConfusionType *otherMismatch __attribute__((swift_name("otherMismatch")));
@property (class, readonly) SharedKeyboardControllerConfusionType *snapBackReversal __attribute__((swift_name("snapBackReversal")));
+ (SharedKeyboardKotlinArray<SharedKeyboardControllerConfusionType *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKeyboardControllerConfusionType *> *entries __attribute__((swift_name("entries")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("ControllerInputProcessor")))
@interface SharedKeyboardControllerInputProcessor : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)controllerInputProcessor __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardControllerInputProcessor *shared __attribute__((swift_name("shared")));
- (SharedKeyboardControllerStickSnapshot *)resolveStickX:(float)x y:(float)y deadZone:(float)deadZone invertY:(BOOL)invertY dialSectionMode:(SharedKeyboardDialSectionMode *)dialSectionMode __attribute__((swift_name("resolveStick(x:y:deadZone:invertY:dialSectionMode:)")));
@property (readonly) float DEFAULT_DEAD_ZONE __attribute__((swift_name("DEFAULT_DEAD_ZONE")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("ControllerPassiveSignal")))
@interface SharedKeyboardControllerPassiveSignal : SharedKeyboardBase
- (instancetype)initWithConfusionType:(SharedKeyboardControllerConfusionType *)confusionType deadZoneBand:(NSString *)deadZoneBand __attribute__((swift_name("init(confusionType:deadZoneBand:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardControllerPassiveSignal *)doCopyConfusionType:(SharedKeyboardControllerConfusionType *)confusionType deadZoneBand:(NSString *)deadZoneBand __attribute__((swift_name("doCopy(confusionType:deadZoneBand:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) SharedKeyboardControllerConfusionType *confusionType __attribute__((swift_name("confusionType")));
@property (readonly) NSString *deadZoneBand __attribute__((swift_name("deadZoneBand")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("ControllerState")))
@interface SharedKeyboardControllerState : SharedKeyboardBase
- (instancetype)initWithIsConnected:(BOOL)isConnected controllerName:(NSString *)controllerName leftStickX:(float)leftStickX leftStickY:(float)leftStickY rightStickX:(float)rightStickX rightStickY:(float)rightStickY __attribute__((swift_name("init(isConnected:controllerName:leftStickX:leftStickY:rightStickX:rightStickY:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardControllerState *)doCopyIsConnected:(BOOL)isConnected controllerName:(NSString *)controllerName leftStickX:(float)leftStickX leftStickY:(float)leftStickY rightStickX:(float)rightStickX rightStickY:(float)rightStickY __attribute__((swift_name("doCopy(isConnected:controllerName:leftStickX:leftStickY:rightStickX:rightStickY:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) NSString *controllerName __attribute__((swift_name("controllerName")));
@property (readonly) BOOL isConnected __attribute__((swift_name("isConnected")));
@property (readonly) float leftStickX __attribute__((swift_name("leftStickX")));
@property (readonly) float leftStickY __attribute__((swift_name("leftStickY")));
@property (readonly) float rightStickX __attribute__((swift_name("rightStickX")));
@property (readonly) float rightStickY __attribute__((swift_name("rightStickY")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("ControllerStickSnapshot")))
@interface SharedKeyboardControllerStickSnapshot : SharedKeyboardBase
- (instancetype)initWithRawX:(float)rawX rawY:(float)rawY adjustedX:(float)adjustedX adjustedY:(float)adjustedY directionSpaceX:(float)directionSpaceX directionSpaceY:(float)directionSpaceY magnitude:(float)magnitude isActive:(BOOL)isActive direction:(SharedKeyboardDirection *)direction __attribute__((swift_name("init(rawX:rawY:adjustedX:adjustedY:directionSpaceX:directionSpaceY:magnitude:isActive:direction:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardControllerStickSnapshot *)doCopyRawX:(float)rawX rawY:(float)rawY adjustedX:(float)adjustedX adjustedY:(float)adjustedY directionSpaceX:(float)directionSpaceX directionSpaceY:(float)directionSpaceY magnitude:(float)magnitude isActive:(BOOL)isActive direction:(SharedKeyboardDirection *)direction __attribute__((swift_name("doCopy(rawX:rawY:adjustedX:adjustedY:directionSpaceX:directionSpaceY:magnitude:isActive:direction:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) float adjustedX __attribute__((swift_name("adjustedX")));
@property (readonly) float adjustedY __attribute__((swift_name("adjustedY")));
@property (readonly) SharedKeyboardDirection *direction __attribute__((swift_name("direction")));
@property (readonly) float directionSpaceX __attribute__((swift_name("directionSpaceX")));
@property (readonly) float directionSpaceY __attribute__((swift_name("directionSpaceY")));
@property (readonly) BOOL isActive __attribute__((swift_name("isActive")));
@property (readonly) float magnitude __attribute__((swift_name("magnitude")));
@property (readonly) float rawX __attribute__((swift_name("rawX")));
@property (readonly) float rawY __attribute__((swift_name("rawY")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CursorCheck")))
@interface SharedKeyboardCursorCheck : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)cursorCheck __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardCursorCheck *shared __attribute__((swift_name("shared")));
- (BOOL)isSameWordOldBefore:(NSString *)oldBefore oldAfter:(NSString *)oldAfter newBefore:(NSString *)newBefore newAfter:(NSString *)newAfter __attribute__((swift_name("isSameWord(oldBefore:oldAfter:newBefore:newAfter:)")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CustomLayout")))
@interface SharedKeyboardCustomLayout : SharedKeyboardBase
- (instancetype)initWithId:(NSString *)id name:(NSString *)name normalChordMap:(NSDictionary<SharedKeyboardDirection *, NSArray<NSString *> *> *)normalChordMap shiftedChordMap:(NSDictionary<SharedKeyboardDirection *, NSArray<NSString *> *> *)shiftedChordMap singleSwipeNormalMap:(NSDictionary<SharedKeyboardDirection *, SharedKeyboardSingleSwipeBinding *> *)singleSwipeNormalMap singleSwipeShiftedMap:(NSDictionary<SharedKeyboardDirection *, SharedKeyboardSingleSwipeBinding *> *)singleSwipeShiftedMap sectionCount:(int32_t)sectionCount __attribute__((swift_name("init(id:name:normalChordMap:shiftedChordMap:singleSwipeNormalMap:singleSwipeShiftedMap:sectionCount:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardCustomLayout *)doCopyId:(NSString *)id name:(NSString *)name normalChordMap:(NSDictionary<SharedKeyboardDirection *, NSArray<NSString *> *> *)normalChordMap shiftedChordMap:(NSDictionary<SharedKeyboardDirection *, NSArray<NSString *> *> *)shiftedChordMap singleSwipeNormalMap:(NSDictionary<SharedKeyboardDirection *, SharedKeyboardSingleSwipeBinding *> *)singleSwipeNormalMap singleSwipeShiftedMap:(NSDictionary<SharedKeyboardDirection *, SharedKeyboardSingleSwipeBinding *> *)singleSwipeShiftedMap sectionCount:(int32_t)sectionCount __attribute__((swift_name("doCopy(id:name:normalChordMap:shiftedChordMap:singleSwipeNormalMap:singleSwipeShiftedMap:sectionCount:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
- (BOOL)worksWithMode:(SharedKeyboardDialSectionMode *)mode __attribute__((swift_name("worksWith(mode:)")));
@property (readonly) NSString *id __attribute__((swift_name("id")));
@property (readonly) NSString *name __attribute__((swift_name("name")));
@property (readonly) NSDictionary<SharedKeyboardDirection *, NSArray<NSString *> *> *normalChordMap __attribute__((swift_name("normalChordMap")));
@property (readonly) int32_t sectionCount __attribute__((swift_name("sectionCount")));
@property (readonly) NSDictionary<SharedKeyboardDirection *, NSArray<NSString *> *> *shiftedChordMap __attribute__((swift_name("shiftedChordMap")));
@property (readonly) NSDictionary<SharedKeyboardDirection *, SharedKeyboardSingleSwipeBinding *> *singleSwipeNormalMap __attribute__((swift_name("singleSwipeNormalMap")));
@property (readonly) NSDictionary<SharedKeyboardDirection *, SharedKeyboardSingleSwipeBinding *> *singleSwipeShiftedMap __attribute__((swift_name("singleSwipeShiftedMap")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CustomLayoutManager")))
@interface SharedKeyboardCustomLayoutManager : SharedKeyboardBase
- (instancetype)initWithStorage:(id<SharedKeyboardCustomLayoutStorage>)storage __attribute__((swift_name("init(storage:)"))) __attribute__((objc_designated_initializer));
@property (class, readonly, getter=companion) SharedKeyboardCustomLayoutManagerCompanion *companion __attribute__((swift_name("companion")));
- (SharedKeyboardCustomLayout *)createBlankName:(NSString *)name sectionCount:(int32_t)sectionCount language:(SharedKeyboardKeyboardLanguage *)language __attribute__((swift_name("createBlank(name:sectionCount:language:)")));
- (void)deleteId:(NSString *)id __attribute__((swift_name("delete(id:)")));
- (SharedKeyboardCustomLayout *)duplicateFromBuiltInSourceLayout:(SharedKeyboardLayoutType *)sourceLayout customName:(NSString *)customName sectionCount:(int32_t)sectionCount language:(SharedKeyboardKeyboardLanguage *)language __attribute__((swift_name("duplicateFromBuiltIn(sourceLayout:customName:sectionCount:language:)")));
- (NSArray<SharedKeyboardCustomLayout *> *)getAll __attribute__((swift_name("getAll()")));
- (SharedKeyboardCustomLayout * _Nullable)getByIdId:(NSString *)id __attribute__((swift_name("getById(id:)")));
- (void)loadAll __attribute__((swift_name("loadAll()")));
- (BOOL)renameId:(NSString *)id newName:(NSString *)newName __attribute__((swift_name("rename(id:newName:)")));
- (NSArray<SharedKeyboardCustomLayoutProblem *> *)saveLayout:(SharedKeyboardCustomLayout *)layout __attribute__((swift_name("save(layout:)")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CustomLayoutManager.Companion")))
@interface SharedKeyboardCustomLayoutManagerCompanion : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardCustomLayoutManagerCompanion *shared __attribute__((swift_name("shared")));
- (NSString *)limitedNameName:(NSString *)name __attribute__((swift_name("limitedName(name:)")));
- (NSArray<SharedKeyboardCustomLayoutProblem *> *)validateLayoutLayout:(SharedKeyboardCustomLayout *)layout __attribute__((swift_name("validateLayout(layout:)")));
@property (readonly) int32_t MAX_NAME_LENGTH __attribute__((swift_name("MAX_NAME_LENGTH")));
@end

__attribute__((swift_name("CustomLayoutProblem")))
@interface SharedKeyboardCustomLayoutProblem : SharedKeyboardBase
@property (class, readonly, getter=companion) SharedKeyboardCustomLayoutProblemCompanion *companion __attribute__((swift_name("companion")));
@property (readonly) NSString *message __attribute__((swift_name("message")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CustomLayoutProblem.Companion")))
@interface SharedKeyboardCustomLayoutProblemCompanion : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardCustomLayoutProblemCompanion *shared __attribute__((swift_name("shared")));
- (NSString *)textProblems:(NSArray<SharedKeyboardCustomLayoutProblem *> *)problems language:(SharedKeyboardKeyboardLanguage *)language __attribute__((swift_name("text(problems:language:)")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CustomLayoutProblem.DoubleCharacters")))
@interface SharedKeyboardCustomLayoutProblemDoubleCharacters : SharedKeyboardCustomLayoutProblem
- (instancetype)initWithNormal:(NSArray<NSString *> *)normal shifted:(NSArray<NSString *> *)shifted __attribute__((swift_name("init(normal:shifted:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardCustomLayoutProblemDoubleCharacters *)doCopyNormal:(NSArray<NSString *> *)normal shifted:(NSArray<NSString *> *)shifted __attribute__((swift_name("doCopy(normal:shifted:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) NSArray<NSString *> *normal __attribute__((swift_name("normal")));
@property (readonly) NSArray<NSString *> *shifted __attribute__((swift_name("shifted")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CustomLayoutProblem.Incomplete")))
@interface SharedKeyboardCustomLayoutProblemIncomplete : SharedKeyboardCustomLayoutProblem
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)incomplete __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardCustomLayoutProblemIncomplete *shared __attribute__((swift_name("shared")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CustomLayoutProblem.LongName")))
@interface SharedKeyboardCustomLayoutProblemLongName : SharedKeyboardCustomLayoutProblem
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)longName __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardCustomLayoutProblemLongName *shared __attribute__((swift_name("shared")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CustomLayoutProblem.NoName")))
@interface SharedKeyboardCustomLayoutProblemNoName : SharedKeyboardCustomLayoutProblem
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)noName __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardCustomLayoutProblemNoName *shared __attribute__((swift_name("shared")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CustomLayoutSerializer")))
@interface SharedKeyboardCustomLayoutSerializer : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)customLayoutSerializer __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardCustomLayoutSerializer *shared __attribute__((swift_name("shared")));
- (NSArray<SharedKeyboardCustomLayout *> *)deserializeAllJson:(NSString *)json __attribute__((swift_name("deserializeAll(json:)")));
- (NSString *)serializeAllLayouts:(NSArray<SharedKeyboardCustomLayout *> *)layouts __attribute__((swift_name("serializeAll(layouts:)")));
@end

__attribute__((swift_name("CustomLayoutStorage")))
@protocol SharedKeyboardCustomLayoutStorage
@required
- (NSString *)loadAllLayoutsJson __attribute__((swift_name("loadAllLayoutsJson()")));
- (void)saveAllLayoutsJsonJson:(NSString *)json __attribute__((swift_name("saveAllLayoutsJson(json:)")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("CustomPalette")))
@interface SharedKeyboardCustomPalette : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)customPalette __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardCustomPalette *shared __attribute__((swift_name("shared")));
- (NSString *)cleanHexTextText:(NSString *)text __attribute__((swift_name("cleanHexText(text:)")));
- (NSString *)cleanNumberTextText:(NSString *)text __attribute__((swift_name("cleanNumberText(text:)")));
- (NSString *)colorRed:(int32_t)red green:(int32_t)green blue:(int32_t)blue __attribute__((swift_name("color(red:green:blue:)")));
- (NSArray<NSString *> *)colorsStored:(NSString * _Nullable)stored __attribute__((swift_name("colors(stored:)")));
- (BOOL)isCompleteHexText:(NSString *)hexText __attribute__((swift_name("isComplete(hexText:)")));
- (int32_t)partColor:(NSString *)color part:(SharedKeyboardColorPart *)part __attribute__((swift_name("part(color:part:)")));
- (NSArray<SharedKeyboardPaletteSlot *> *)slotsSectionMode:(SharedKeyboardDialSectionMode *)sectionMode language:(SharedKeyboardKeyboardLanguage *)language __attribute__((swift_name("slots(sectionMode:language:)")));
- (NSString *)storeColors:(NSArray<NSString *> *)colors __attribute__((swift_name("store(colors:)")));
- (NSArray<NSString *> *)withColorColors:(NSArray<NSString *> *)colors index:(int32_t)index color:(NSString *)color __attribute__((swift_name("withColor(colors:index:color:)")));
- (NSString *)withPartColor:(NSString *)color part:(SharedKeyboardColorPart *)part value:(int32_t)value __attribute__((swift_name("withPart(color:part:value:)")));
@property (readonly) NSString *DEFAULT_COLORS __attribute__((swift_name("DEFAULT_COLORS")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("DialLabelFit")))
@interface SharedKeyboardDialLabelFit : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)dialLabelFit __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardDialLabelFit *shared __attribute__((swift_name("shared")));
- (NSArray<SharedKeyboardLabelPoint *> *)boxWidth:(float)width height:(float)height __attribute__((swift_name("box(width:height:)")));
- (BOOL)fitsOutline:(NSArray<SharedKeyboardLabelPoint *> *)outline segment:(SharedKeyboardDialSegment *)segment __attribute__((swift_name("fits(outline:segment:)")));
- (SharedKeyboardDialLabelPlacement *)placeTargetScale:(float)targetScale outline:(NSArray<SharedKeyboardLabelPoint *> *)outline segment:(SharedKeyboardDialSegment *)segment __attribute__((swift_name("place(targetScale:outline:segment:)")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("DialLabelPlacement")))
@interface SharedKeyboardDialLabelPlacement : SharedKeyboardBase
- (instancetype)initWithScale:(float)scale centerRadius:(float)centerRadius __attribute__((swift_name("init(scale:centerRadius:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardDialLabelPlacement *)doCopyScale:(float)scale centerRadius:(float)centerRadius __attribute__((swift_name("doCopy(scale:centerRadius:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) float centerRadius __attribute__((swift_name("centerRadius")));
@property (readonly) float scale __attribute__((swift_name("scale")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("DialRow")))
@interface SharedKeyboardDialRow : SharedKeyboardBase
- (instancetype)initWithLeftSize:(double)leftSize rightSize:(double)rightSize areaHeight:(double)areaHeight topInset:(double)topInset bottomInset:(double)bottomInset horizontalPadding:(double)horizontalPadding spacing:(double)spacing rightOffset:(double)rightOffset __attribute__((swift_name("init(leftSize:rightSize:areaHeight:topInset:bottomInset:horizontalPadding:spacing:rightOffset:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardDialRow *)doCopyLeftSize:(double)leftSize rightSize:(double)rightSize areaHeight:(double)areaHeight topInset:(double)topInset bottomInset:(double)bottomInset horizontalPadding:(double)horizontalPadding spacing:(double)spacing rightOffset:(double)rightOffset __attribute__((swift_name("doCopy(leftSize:rightSize:areaHeight:topInset:bottomInset:horizontalPadding:spacing:rightOffset:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) double areaHeight __attribute__((swift_name("areaHeight")));
@property (readonly) double bottomInset __attribute__((swift_name("bottomInset")));
@property (readonly) double horizontalPadding __attribute__((swift_name("horizontalPadding")));
@property (readonly) double leftSize __attribute__((swift_name("leftSize")));
@property (readonly) double rightOffset __attribute__((swift_name("rightOffset")));
@property (readonly) double rightSize __attribute__((swift_name("rightSize")));
@property (readonly) double spacing __attribute__((swift_name("spacing")));
@property (readonly) double topInset __attribute__((swift_name("topInset")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("DialRowFit")))
@interface SharedKeyboardDialRowFit : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)dialRowFit __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardDialRowFit *shared __attribute__((swift_name("shared")));
- (double)fillDialSize:(SharedKeyboardDialSizePreset *)dialSize __attribute__((swift_name("fill(dialSize:)")));
- (SharedKeyboardDialRow *)placeWidth:(double)width height:(double)height dialSize:(SharedKeyboardDialSizePreset *)dialSize __attribute__((swift_name("place(width:height:dialSize:)")));
@property (readonly) double BORDER_RATIO __attribute__((swift_name("BORDER_RATIO")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("DialSectionMode")))
@interface SharedKeyboardDialSectionMode : SharedKeyboardKotlinEnum<SharedKeyboardDialSectionMode *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKeyboardDialSectionMode *eightSection __attribute__((swift_name("eightSection")));
@property (class, readonly) SharedKeyboardDialSectionMode *sixSection __attribute__((swift_name("sixSection")));
+ (SharedKeyboardKotlinArray<SharedKeyboardDialSectionMode *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKeyboardDialSectionMode *> *entries __attribute__((swift_name("entries")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("DialSegment")))
@interface SharedKeyboardDialSegment : SharedKeyboardBase
- (instancetype)initWithInnerRadius:(float)innerRadius outerRadius:(float)outerRadius centerAngleDegrees:(float)centerAngleDegrees sweepDegrees:(float)sweepDegrees centerRadius:(float)centerRadius sideGap:(float)sideGap __attribute__((swift_name("init(innerRadius:outerRadius:centerAngleDegrees:sweepDegrees:centerRadius:sideGap:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardDialSegment *)doCopyInnerRadius:(float)innerRadius outerRadius:(float)outerRadius centerAngleDegrees:(float)centerAngleDegrees sweepDegrees:(float)sweepDegrees centerRadius:(float)centerRadius sideGap:(float)sideGap __attribute__((swift_name("doCopy(innerRadius:outerRadius:centerAngleDegrees:sweepDegrees:centerRadius:sideGap:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) float centerAngleDegrees __attribute__((swift_name("centerAngleDegrees")));
@property (readonly) float centerRadius __attribute__((swift_name("centerRadius")));
@property (readonly) float innerRadius __attribute__((swift_name("innerRadius")));
@property (readonly) float outerRadius __attribute__((swift_name("outerRadius")));
@property (readonly) float sideGap __attribute__((swift_name("sideGap")));
@property (readonly) float sweepDegrees __attribute__((swift_name("sweepDegrees")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("DialSizePreset")))
@interface SharedKeyboardDialSizePreset : SharedKeyboardKotlinEnum<SharedKeyboardDialSizePreset *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly, getter=companion) SharedKeyboardDialSizePresetCompanion *companion __attribute__((swift_name("companion")));
@property (class, readonly) SharedKeyboardDialSizePreset *default_ __attribute__((swift_name("default_")));
@property (class, readonly) SharedKeyboardDialSizePreset *large __attribute__((swift_name("large")));
@property (class, readonly) SharedKeyboardDialSizePreset *maximum __attribute__((swift_name("maximum")));
+ (SharedKeyboardKotlinArray<SharedKeyboardDialSizePreset *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKeyboardDialSizePreset *> *entries __attribute__((swift_name("entries")));
- (float)fillFractionDefaultFraction:(float)defaultFraction largestFraction:(float)largestFraction __attribute__((swift_name("fillFraction(defaultFraction:largestFraction:)")));
@property (readonly) float emptySpaceScale __attribute__((swift_name("emptySpaceScale")));
@property (readonly) NSString *key __attribute__((swift_name("key")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("DialSizePreset.Companion")))
@interface SharedKeyboardDialSizePresetCompanion : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardDialSizePresetCompanion *shared __attribute__((swift_name("shared")));
- (SharedKeyboardDialSizePreset *)fromKeyKey:(NSString * _Nullable)key __attribute__((swift_name("fromKey(key:)")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("Direction")))
@interface SharedKeyboardDirection : SharedKeyboardKotlinEnum<SharedKeyboardDirection *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKeyboardDirection *none __attribute__((swift_name("none")));
@property (class, readonly) SharedKeyboardDirection *n __attribute__((swift_name("n")));
@property (class, readonly) SharedKeyboardDirection *ne __attribute__((swift_name("ne")));
@property (class, readonly) SharedKeyboardDirection *e __attribute__((swift_name("e")));
@property (class, readonly) SharedKeyboardDirection *se __attribute__((swift_name("se")));
@property (class, readonly) SharedKeyboardDirection *s __attribute__((swift_name("s")));
@property (class, readonly) SharedKeyboardDirection *sw __attribute__((swift_name("sw")));
@property (class, readonly) SharedKeyboardDirection *w __attribute__((swift_name("w")));
@property (class, readonly) SharedKeyboardDirection *nw __attribute__((swift_name("nw")));
+ (SharedKeyboardKotlinArray<SharedKeyboardDirection *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKeyboardDirection *> *entries __attribute__((swift_name("entries")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("EmojiCatalogPayload")))
@interface SharedKeyboardEmojiCatalogPayload : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)emojiCatalogPayload __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardEmojiCatalogPayload *shared __attribute__((swift_name("shared")));
- (NSString *)load __attribute__((swift_name("load()")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("ErickAppTranslations")))
@interface SharedKeyboardErickAppTranslations : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)erickAppTranslations __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardErickAppTranslations *shared __attribute__((swift_name("shared")));
- (NSString *)textLanguage:(SharedKeyboardKeyboardLanguage *)language english:(NSString *)english __attribute__((swift_name("text(language:english:)")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("GamerAction")))
@interface SharedKeyboardGamerAction : SharedKeyboardKotlinEnum<SharedKeyboardGamerAction *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKeyboardGamerAction *openPage __attribute__((swift_name("openPage")));
@property (class, readonly) SharedKeyboardGamerAction *typePhrase __attribute__((swift_name("typePhrase")));
@property (class, readonly) SharedKeyboardGamerAction *enter __attribute__((swift_name("enter")));
@property (class, readonly) SharedKeyboardGamerAction *backspace __attribute__((swift_name("backspace")));
@property (class, readonly) SharedKeyboardGamerAction *space __attribute__((swift_name("space")));
@property (class, readonly) SharedKeyboardGamerAction *letters __attribute__((swift_name("letters")));
@property (class, readonly) SharedKeyboardGamerAction *numbers __attribute__((swift_name("numbers")));
+ (SharedKeyboardKotlinArray<SharedKeyboardGamerAction *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKeyboardGamerAction *> *entries __attribute__((swift_name("entries")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("GamerField")))
@interface SharedKeyboardGamerField : SharedKeyboardBase
- (instancetype)initWithDirection:(SharedKeyboardDirection *)direction centerDegrees:(int32_t)centerDegrees label:(NSString *)label spokenName:(NSString *)spokenName action:(SharedKeyboardGamerAction *)action opens:(SharedKeyboardGamerPage * _Nullable)opens __attribute__((swift_name("init(direction:centerDegrees:label:spokenName:action:opens:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardGamerField *)doCopyDirection:(SharedKeyboardDirection *)direction centerDegrees:(int32_t)centerDegrees label:(NSString *)label spokenName:(NSString *)spokenName action:(SharedKeyboardGamerAction *)action opens:(SharedKeyboardGamerPage * _Nullable)opens __attribute__((swift_name("doCopy(direction:centerDegrees:label:spokenName:action:opens:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) SharedKeyboardGamerAction *action __attribute__((swift_name("action")));
@property (readonly) int32_t centerDegrees __attribute__((swift_name("centerDegrees")));
@property (readonly) SharedKeyboardDirection *direction __attribute__((swift_name("direction")));
@property (readonly) NSString *label __attribute__((swift_name("label")));
@property (readonly) SharedKeyboardGamerPage * _Nullable opens __attribute__((swift_name("opens")));
@property (readonly) NSString *spokenName __attribute__((swift_name("spokenName")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("GamerPage")))
@interface SharedKeyboardGamerPage : SharedKeyboardKotlinEnum<SharedKeyboardGamerPage *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKeyboardGamerPage *start __attribute__((swift_name("start")));
@property (class, readonly) SharedKeyboardGamerPage *callouts __attribute__((swift_name("callouts")));
@property (class, readonly) SharedKeyboardGamerPage *counts __attribute__((swift_name("counts")));
@property (class, readonly) SharedKeyboardGamerPage *requests __attribute__((swift_name("requests")));
@property (class, readonly) SharedKeyboardGamerPage *reactions __attribute__((swift_name("reactions")));
@property (class, readonly) SharedKeyboardGamerPage *social __attribute__((swift_name("social")));
@property (class, readonly) SharedKeyboardGamerPage *keys __attribute__((swift_name("keys")));
+ (SharedKeyboardKotlinArray<SharedKeyboardGamerPage *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKeyboardGamerPage *> *entries __attribute__((swift_name("entries")));
@property (readonly) SharedKeyboardGamerPhraseGroup * _Nullable group __attribute__((swift_name("group")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("GamerPhraseGroup")))
@interface SharedKeyboardGamerPhraseGroup : SharedKeyboardKotlinEnum<SharedKeyboardGamerPhraseGroup *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKeyboardGamerPhraseGroup *callouts __attribute__((swift_name("callouts")));
@property (class, readonly) SharedKeyboardGamerPhraseGroup *counts __attribute__((swift_name("counts")));
@property (class, readonly) SharedKeyboardGamerPhraseGroup *requests __attribute__((swift_name("requests")));
@property (class, readonly) SharedKeyboardGamerPhraseGroup *reactions __attribute__((swift_name("reactions")));
@property (class, readonly) SharedKeyboardGamerPhraseGroup *social __attribute__((swift_name("social")));
+ (SharedKeyboardKotlinArray<SharedKeyboardGamerPhraseGroup *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKeyboardGamerPhraseGroup *> *entries __attribute__((swift_name("entries")));
@property (readonly) NSString *title __attribute__((swift_name("title")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("GamerPhrases")))
@interface SharedKeyboardGamerPhrases : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)gamerPhrases __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardGamerPhrases *shared __attribute__((swift_name("shared")));
- (NSString *)changeStored:(NSString *)stored language:(SharedKeyboardKeyboardLanguage *)language group:(SharedKeyboardGamerPhraseGroup *)group index:(int32_t)index text:(NSString *)text __attribute__((swift_name("change(stored:language:group:index:text:)")));
- (NSArray<NSString *> *)defaultsLanguage:(SharedKeyboardKeyboardLanguage *)language group:(SharedKeyboardGamerPhraseGroup *)group __attribute__((swift_name("defaults(language:group:)")));
- (NSString *)limitLengthText:(NSString *)text __attribute__((swift_name("limitLength(text:)")));
- (NSArray<NSString *> *)phrasesStored:(NSString *)stored language:(SharedKeyboardKeyboardLanguage *)language group:(SharedKeyboardGamerPhraseGroup *)group __attribute__((swift_name("phrases(stored:language:group:)")));
@property (readonly) int32_t MAX_LENGTH __attribute__((swift_name("MAX_LENGTH")));
@property (readonly) int32_t PHRASES_PER_GROUP __attribute__((swift_name("PHRASES_PER_GROUP")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("GamerTouch")))
@interface SharedKeyboardGamerTouch : SharedKeyboardKotlinEnum<SharedKeyboardGamerTouch *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKeyboardGamerTouch *downOrMove __attribute__((swift_name("downOrMove")));
@property (class, readonly) SharedKeyboardGamerTouch *up __attribute__((swift_name("up")));
@property (class, readonly) SharedKeyboardGamerTouch *cancel __attribute__((swift_name("cancel")));
+ (SharedKeyboardKotlinArray<SharedKeyboardGamerTouch *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKeyboardGamerTouch *> *entries __attribute__((swift_name("entries")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("GamerWheelState")))
@interface SharedKeyboardGamerWheelState : SharedKeyboardBase
- (instancetype)initWithFields:(NSArray<SharedKeyboardGamerField *> *)fields highlighted:(SharedKeyboardDirection *)highlighted __attribute__((swift_name("init(fields:highlighted:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardGamerWheelState *)doCopyFields:(NSArray<SharedKeyboardGamerField *> *)fields highlighted:(SharedKeyboardDirection *)highlighted __attribute__((swift_name("doCopy(fields:highlighted:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) NSArray<SharedKeyboardGamerField *> *fields __attribute__((swift_name("fields")));
@property (readonly) SharedKeyboardDirection *highlighted __attribute__((swift_name("highlighted")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("HapticLevel")))
@interface SharedKeyboardHapticLevel : SharedKeyboardKotlinEnum<SharedKeyboardHapticLevel *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKeyboardHapticLevel *off __attribute__((swift_name("off")));
@property (class, readonly) SharedKeyboardHapticLevel *light __attribute__((swift_name("light")));
@property (class, readonly) SharedKeyboardHapticLevel *medium __attribute__((swift_name("medium")));
@property (class, readonly) SharedKeyboardHapticLevel *strong __attribute__((swift_name("strong")));
+ (SharedKeyboardKotlinArray<SharedKeyboardHapticLevel *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKeyboardHapticLevel *> *entries __attribute__((swift_name("entries")));
@property (readonly) NSString *key __attribute__((swift_name("key")));
@property (readonly) float strength __attribute__((swift_name("strength")));
@property (readonly) NSString *textKey __attribute__((swift_name("textKey")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("HapticPulse")))
@interface SharedKeyboardHapticPulse : SharedKeyboardBase
- (instancetype)initWithPauseMillis:(int64_t)pauseMillis lengthMillis:(int64_t)lengthMillis strength:(float)strength __attribute__((swift_name("init(pauseMillis:lengthMillis:strength:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardHapticPulse *)doCopyPauseMillis:(int64_t)pauseMillis lengthMillis:(int64_t)lengthMillis strength:(float)strength __attribute__((swift_name("doCopy(pauseMillis:lengthMillis:strength:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) int64_t lengthMillis __attribute__((swift_name("lengthMillis")));
@property (readonly) int64_t pauseMillis __attribute__((swift_name("pauseMillis")));
@property (readonly) float strength __attribute__((swift_name("strength")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("HapticType")))
@interface SharedKeyboardHapticType : SharedKeyboardKotlinEnum<SharedKeyboardHapticType *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKeyboardHapticType *letters __attribute__((swift_name("letters")));
@property (class, readonly) SharedKeyboardHapticType *utilityKeys __attribute__((swift_name("utilityKeys")));
@property (class, readonly) SharedKeyboardHapticType *suggestions __attribute__((swift_name("suggestions")));
@property (class, readonly) SharedKeyboardHapticType *errors __attribute__((swift_name("errors")));
@property (class, readonly) SharedKeyboardHapticType *modeChanges __attribute__((swift_name("modeChanges")));
@property (class, readonly) SharedKeyboardHapticType *heldDelete __attribute__((swift_name("heldDelete")));
+ (SharedKeyboardKotlinArray<SharedKeyboardHapticType *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKeyboardHapticType *> *entries __attribute__((swift_name("entries")));
- (SharedKeyboardHapticLevel *)levelForKeyKey:(NSString * _Nullable)key __attribute__((swift_name("levelForKey(key:)")));
- (NSArray<SharedKeyboardHapticPulse *> *)patternLevel:(SharedKeyboardHapticLevel *)level __attribute__((swift_name("pattern(level:)")));
@property (readonly) SharedKeyboardHapticLevel *defaultLevel __attribute__((swift_name("defaultLevel")));
@property (readonly) NSString *preferenceKey __attribute__((swift_name("preferenceKey")));
@property (readonly) NSString *textKey __attribute__((swift_name("textKey")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("HighEmphasis")))
@interface SharedKeyboardHighEmphasis : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)highEmphasis __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardHighEmphasis *shared __attribute__((swift_name("shared")));
- (NSString *)dimmedLabelHexSegmentHex:(NSString *)segmentHex __attribute__((swift_name("dimmedLabelHex(segmentHex:)")));
- (NSString *)dimmedSegmentHexSegmentHex:(NSString *)segmentHex __attribute__((swift_name("dimmedSegmentHex(segmentHex:)")));
@property (readonly) float ACTIVE_CHARACTER_SCALE __attribute__((swift_name("ACTIVE_CHARACTER_SCALE")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("InputAction")))
@interface SharedKeyboardInputAction : SharedKeyboardKotlinEnum<SharedKeyboardInputAction *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKeyboardInputAction *space __attribute__((swift_name("space")));
@property (class, readonly) SharedKeyboardInputAction *enter __attribute__((swift_name("enter")));
@property (class, readonly) SharedKeyboardInputAction *backspace __attribute__((swift_name("backspace")));
@property (class, readonly) SharedKeyboardInputAction *deleteForward __attribute__((swift_name("deleteForward")));
@property (class, readonly) SharedKeyboardInputAction *deleteWord __attribute__((swift_name("deleteWord")));
@property (class, readonly) SharedKeyboardInputAction *toggleShift __attribute__((swift_name("toggleShift")));
@property (class, readonly) SharedKeyboardInputAction *toggleCaps __attribute__((swift_name("toggleCaps")));
@property (class, readonly) SharedKeyboardInputAction *toggleSymbols __attribute__((swift_name("toggleSymbols")));
@property (class, readonly) SharedKeyboardInputAction *toggleEmoji __attribute__((swift_name("toggleEmoji")));
@property (class, readonly) SharedKeyboardInputAction *moveHome __attribute__((swift_name("moveHome")));
@property (class, readonly) SharedKeyboardInputAction *moveEnd __attribute__((swift_name("moveEnd")));
@property (class, readonly) SharedKeyboardInputAction *dpadUp __attribute__((swift_name("dpadUp")));
@property (class, readonly) SharedKeyboardInputAction *dpadDown __attribute__((swift_name("dpadDown")));
@property (class, readonly) SharedKeyboardInputAction *dpadLeft __attribute__((swift_name("dpadLeft")));
@property (class, readonly) SharedKeyboardInputAction *dpadRight __attribute__((swift_name("dpadRight")));
@property (class, readonly) SharedKeyboardInputAction *pageUp __attribute__((swift_name("pageUp")));
@property (class, readonly) SharedKeyboardInputAction *pageDown __attribute__((swift_name("pageDown")));
@property (class, readonly) SharedKeyboardInputAction *tab __attribute__((swift_name("tab")));
+ (SharedKeyboardKotlinArray<SharedKeyboardInputAction *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKeyboardInputAction *> *entries __attribute__((swift_name("entries")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("InputMode")))
@interface SharedKeyboardInputMode : SharedKeyboardKotlinEnum<SharedKeyboardInputMode *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKeyboardInputMode *instant __attribute__((swift_name("instant")));
@property (class, readonly) SharedKeyboardInputMode *confirm __attribute__((swift_name("confirm")));
@property (class, readonly) SharedKeyboardInputMode *assisted __attribute__((swift_name("assisted")));
+ (SharedKeyboardKotlinArray<SharedKeyboardInputMode *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKeyboardInputMode *> *entries __attribute__((swift_name("entries")));
@end

__attribute__((swift_name("KeyboardActionDelegate")))
@protocol SharedKeyboardKeyboardActionDelegate
@required
- (void)commitTextText:(NSString *)text __attribute__((swift_name("commitText(text:)")));
- (NSString * _Nullable)getCurrentWordPrefix __attribute__((swift_name("getCurrentWordPrefix()")));
- (NSString *)getTextBeforeCursorMaxCharacters:(int32_t)maxCharacters __attribute__((swift_name("getTextBeforeCursor(maxCharacters:)")));
- (NSString *)loadPredictionProfile __attribute__((swift_name("loadPredictionProfile()")));
- (void)onHapticFeedbackType:(SharedKeyboardHapticType *)type __attribute__((swift_name("onHapticFeedback(type:)")));
- (void)onModeChangedMode:(SharedKeyboardKeyboardMode *)mode __attribute__((swift_name("onModeChanged(mode:)")));
- (void)onSuggestionsUpdatedSuggestions:(NSArray<SharedKeyboardSuggestion *> *)suggestions __attribute__((swift_name("onSuggestionsUpdated(suggestions:)")));
- (void)replaceTextBeforeCursorCharsToDelete:(int32_t)charsToDelete text:(NSString *)text __attribute__((swift_name("replaceTextBeforeCursor(charsToDelete:text:)")));
- (void)savePredictionProfileSerializedProfile:(NSString *)serializedProfile __attribute__((swift_name("savePredictionProfile(serializedProfile:)")));
- (void)sendInputActionAction:(SharedKeyboardInputAction *)action __attribute__((swift_name("sendInputAction(action:)")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("KeyboardBackground")))
@interface SharedKeyboardKeyboardBackground : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)keyboardBackground __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardKeyboardBackground *shared __attribute__((swift_name("shared")));
- (int32_t)blurStored:(SharedKeyboardInt * _Nullable)stored __attribute__((swift_name("blur(stored:)")));
- (float)blurSigmaBlur:(int32_t)blur size:(SharedKeyboardPhotoSize *)size __attribute__((swift_name("blurSigma(blur:size:)")));
- (BOOL)isHardToReadOverlayPercent:(int32_t)overlayPercent __attribute__((swift_name("isHardToRead(overlayPercent:)")));
- (BOOL)isOverlayDarkStyle:(NSString * _Nullable)style isDarkTheme:(BOOL)isDarkTheme __attribute__((swift_name("isOverlayDark(style:isDarkTheme:)")));
- (int32_t)overlayPercentStored:(SharedKeyboardInt * _Nullable)stored __attribute__((swift_name("overlayPercent(stored:)")));
- (NSString *)overlayStyleStored:(NSString * _Nullable)stored __attribute__((swift_name("overlayStyle(stored:)")));
- (SharedKeyboardPhotoSize *)storedSizeWidth:(int32_t)width height:(int32_t)height __attribute__((swift_name("storedSize(width:height:)")));
@property (readonly) int32_t DEFAULT_BLUR __attribute__((swift_name("DEFAULT_BLUR")));
@property (readonly) int32_t DEFAULT_OVERLAY_PERCENT __attribute__((swift_name("DEFAULT_OVERLAY_PERCENT")));
@property (readonly) int32_t MAX_BLUR __attribute__((swift_name("MAX_BLUR")));
@property (readonly) int32_t MAX_OVERLAY_PERCENT __attribute__((swift_name("MAX_OVERLAY_PERCENT")));
@property (readonly) int32_t MIN_BLUR __attribute__((swift_name("MIN_BLUR")));
@property (readonly) int32_t MIN_OVERLAY_PERCENT __attribute__((swift_name("MIN_OVERLAY_PERCENT")));
@property (readonly) NSString *OVERLAY_AUTO __attribute__((swift_name("OVERLAY_AUTO")));
@property (readonly) NSString *OVERLAY_DARK __attribute__((swift_name("OVERLAY_DARK")));
@property (readonly) NSString *OVERLAY_LIGHT __attribute__((swift_name("OVERLAY_LIGHT")));
@property (readonly) int32_t OVERLAY_STEP_PERCENT __attribute__((swift_name("OVERLAY_STEP_PERCENT")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("KeyboardFactory")))
@interface SharedKeyboardKeyboardFactory : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)keyboardFactory __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardKeyboardFactory *shared __attribute__((swift_name("shared")));
- (SharedKeyboardKeyboardStateMachine *)createEngineDelegate:(id<SharedKeyboardKeyboardActionDelegate>)delegate __attribute__((swift_name("createEngine(delegate:)")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("KeyboardHeightScale")))
@interface SharedKeyboardKeyboardHeightScale : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)keyboardHeightScale __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardKeyboardHeightScale *shared __attribute__((swift_name("shared")));
- (float)normalizeScale:(float)scale __attribute__((swift_name("normalize(scale:)")));
- (int32_t)percentageScale:(float)scale __attribute__((swift_name("percentage(scale:)")));
- (float)targetHeightDefaultHeight:(float)defaultHeight scale:(float)scale screenHeight:(float)screenHeight __attribute__((swift_name("targetHeight(defaultHeight:scale:screenHeight:)")));
@property (readonly) float DEFAULT __attribute__((swift_name("DEFAULT")));
@property (readonly) float MAX __attribute__((swift_name("MAX")));
@property (readonly) float MIN __attribute__((swift_name("MIN")));
@property (readonly) float STEP __attribute__((swift_name("STEP")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("KeyboardLanguage")))
@interface SharedKeyboardKeyboardLanguage : SharedKeyboardKotlinEnum<SharedKeyboardKeyboardLanguage *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly, getter=companion) SharedKeyboardKeyboardLanguageCompanion *companion __attribute__((swift_name("companion")));
@property (class, readonly) SharedKeyboardKeyboardLanguage *english __attribute__((swift_name("english")));
@property (class, readonly) SharedKeyboardKeyboardLanguage *spanish __attribute__((swift_name("spanish")));
@property (class, readonly) SharedKeyboardKeyboardLanguage *portuguese __attribute__((swift_name("portuguese")));
@property (class, readonly) SharedKeyboardKeyboardLanguage *french __attribute__((swift_name("french")));
@property (class, readonly) SharedKeyboardKeyboardLanguage *german __attribute__((swift_name("german")));
@property (class, readonly) SharedKeyboardKeyboardLanguage *italian __attribute__((swift_name("italian")));
@property (class, readonly) SharedKeyboardKeyboardLanguage *norwegianBokmal __attribute__((swift_name("norwegianBokmal")));
@property (class, readonly) SharedKeyboardKeyboardLanguage *danish __attribute__((swift_name("danish")));
@property (class, readonly) SharedKeyboardKeyboardLanguage *swedish __attribute__((swift_name("swedish")));
@property (class, readonly) SharedKeyboardKeyboardLanguage *finnish __attribute__((swift_name("finnish")));
+ (SharedKeyboardKotlinArray<SharedKeyboardKeyboardLanguage *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKeyboardKeyboardLanguage *> *entries __attribute__((swift_name("entries")));
@property (readonly) NSString *displayName __attribute__((swift_name("displayName")));
@property (readonly) NSString *englishName __attribute__((swift_name("englishName")));
@property (readonly) NSString *key __attribute__((swift_name("key")));
@property (readonly) NSString *ownName __attribute__((swift_name("ownName")));
@property (readonly) NSString *settingsText __attribute__((swift_name("settingsText")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("KeyboardLanguage.Companion")))
@interface SharedKeyboardKeyboardLanguageCompanion : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardKeyboardLanguageCompanion *shared __attribute__((swift_name("shared")));
- (SharedKeyboardKeyboardLanguage *)fromKeyKey:(NSString * _Nullable)key __attribute__((swift_name("fromKey(key:)")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("KeyboardLanguageProfile")))
@interface SharedKeyboardKeyboardLanguageProfile : SharedKeyboardBase
- (instancetype)initWithLanguageCode:(NSString *)languageCode logical8Extras:(NSArray<NSString *> *)logical8Extras symbols6Extras:(NSArray<NSString *> *)symbols6Extras defaultSuggestions:(NSArray<NSString *> *)defaultSuggestions __attribute__((swift_name("init(languageCode:logical8Extras:symbols6Extras:defaultSuggestions:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardKeyboardLanguageProfile *)doCopyLanguageCode:(NSString *)languageCode logical8Extras:(NSArray<NSString *> *)logical8Extras symbols6Extras:(NSArray<NSString *> *)symbols6Extras defaultSuggestions:(NSArray<NSString *> *)defaultSuggestions __attribute__((swift_name("doCopy(languageCode:logical8Extras:symbols6Extras:defaultSuggestions:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) NSArray<NSString *> *defaultSuggestions __attribute__((swift_name("defaultSuggestions")));
@property (readonly) NSString *languageCode __attribute__((swift_name("languageCode")));
@property (readonly) NSArray<NSString *> *logical8Extras __attribute__((swift_name("logical8Extras")));
@property (readonly) NSArray<NSString *> *symbols6Extras __attribute__((swift_name("symbols6Extras")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("KeyboardLanguageProfiles")))
@interface SharedKeyboardKeyboardLanguageProfiles : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)keyboardLanguageProfiles __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardKeyboardLanguageProfiles *shared __attribute__((swift_name("shared")));
- (NSString *)localeTagLanguage:(SharedKeyboardKeyboardLanguage *)language __attribute__((swift_name("localeTag(language:)")));
- (NSDictionary<SharedKeyboardDirection *, NSDictionary<SharedKeyboardInt *, NSString *> *> *)logical8NormalOverlayLanguage:(SharedKeyboardKeyboardLanguage *)language __attribute__((swift_name("logical8NormalOverlay(language:)")));
- (NSDictionary<SharedKeyboardDirection *, NSDictionary<SharedKeyboardInt *, NSString *> *> *)logical8ShiftedOverlayLanguage:(SharedKeyboardKeyboardLanguage *)language __attribute__((swift_name("logical8ShiftedOverlay(language:)")));
- (SharedKeyboardKeyboardLanguageProfile *)profileLanguage:(SharedKeyboardKeyboardLanguage *)language __attribute__((swift_name("profile(language:)")));
- (BOOL)supportsEfficiencyLayoutLanguage:(SharedKeyboardKeyboardLanguage *)language __attribute__((swift_name("supportsEfficiencyLayout(language:)")));
- (NSDictionary<SharedKeyboardDirection *, NSDictionary<SharedKeyboardInt *, NSString *> *> *)symbols6NormalOverlayLanguage:(SharedKeyboardKeyboardLanguage *)language __attribute__((swift_name("symbols6NormalOverlay(language:)")));
- (NSDictionary<SharedKeyboardDirection *, NSDictionary<SharedKeyboardInt *, NSString *> *> *)symbols6ShiftedOverlayLanguage:(SharedKeyboardKeyboardLanguage *)language normalMap:(NSDictionary<SharedKeyboardDirection *, NSArray<NSString *> *> *)normalMap shiftedMap:(NSDictionary<SharedKeyboardDirection *, NSArray<NSString *> *> *)shiftedMap __attribute__((swift_name("symbols6ShiftedOverlay(language:normalMap:shiftedMap:)")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("KeyboardLogic")))
@interface SharedKeyboardKeyboardLogic : SharedKeyboardBase
- (instancetype)init __attribute__((swift_name("init()"))) __attribute__((objc_designated_initializer));
+ (instancetype)new __attribute__((availability(swift, unavailable, message="use object initializers instead")));
@property (class, readonly, getter=companion) SharedKeyboardKeyboardLogicCompanion *companion __attribute__((swift_name("companion")));
- (NSArray<SharedKeyboardKotlinPair<SharedKeyboardDirection *, NSString *> *> *)getCharactersAtPositionRightDir:(SharedKeyboardDirection *)rightDir mode:(SharedKeyboardKeyboardMode *)mode layout:(SharedKeyboardLayoutType *)layout customLayout:(SharedKeyboardCustomLayout * _Nullable)customLayout __attribute__((swift_name("getCharactersAtPosition(rightDir:mode:layout:customLayout:)")));
- (NSArray<NSString *> *)getCharactersForDirectionDir:(SharedKeyboardDirection *)dir mode:(SharedKeyboardKeyboardMode *)mode layout:(SharedKeyboardLayoutType *)layout customLayout:(SharedKeyboardCustomLayout * _Nullable)customLayout __attribute__((swift_name("getCharactersForDirection(dir:mode:layout:customLayout:)")));
- (NSString *)getChordResultLeftDir:(SharedKeyboardDirection *)leftDir rightDir:(SharedKeyboardDirection *)rightDir mode:(SharedKeyboardKeyboardMode *)mode layout:(SharedKeyboardLayoutType *)layout customLayout:(SharedKeyboardCustomLayout * _Nullable)customLayout __attribute__((swift_name("getChordResult(leftDir:rightDir:mode:layout:customLayout:)")));
- (SharedKeyboardDirection *)getDirectionFromXYX:(float)x y:(float)y __attribute__((swift_name("getDirectionFromXY(x:y:)")));
- (NSArray<SharedKeyboardDirection *> *)getDirections __attribute__((swift_name("getDirections()")));
- (NSArray<SharedKeyboardDirection *> *)getPreviewDirections __attribute__((swift_name("getPreviewDirections()")));
- (NSString *)getSingleSwipeLabelDir:(SharedKeyboardDirection *)dir mode:(SharedKeyboardKeyboardMode *)mode customLayout:(SharedKeyboardCustomLayout * _Nullable)customLayout __attribute__((swift_name("getSingleSwipeLabel(dir:mode:customLayout:)")));
- (id _Nullable)getSingleSwipeResultDir:(SharedKeyboardDirection *)dir mode:(SharedKeyboardKeyboardMode *)mode customLayout:(SharedKeyboardCustomLayout * _Nullable)customLayout __attribute__((swift_name("getSingleSwipeResult(dir:mode:customLayout:)")));
@property SharedKeyboardKeyboardLanguage *activeLanguage __attribute__((swift_name("activeLanguage")));
@property SharedKeyboardDialSectionMode *dialSectionMode __attribute__((swift_name("dialSectionMode")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("KeyboardLogic.Companion")))
@interface SharedKeyboardKeyboardLogicCompanion : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardKeyboardLogicCompanion *shared __attribute__((swift_name("shared")));
@property (readonly) NSArray<SharedKeyboardDirection *> *directions6 __attribute__((swift_name("directions6")));
@property (readonly) NSArray<SharedKeyboardDirection *> *directions8 __attribute__((swift_name("directions8")));
@property (readonly) NSArray<SharedKeyboardDirection *> *previewDirections6 __attribute__((swift_name("previewDirections6")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("KeyboardMode")))
@interface SharedKeyboardKeyboardMode : SharedKeyboardKotlinEnum<SharedKeyboardKeyboardMode *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKeyboardKeyboardMode *normal __attribute__((swift_name("normal")));
@property (class, readonly) SharedKeyboardKeyboardMode *shifted __attribute__((swift_name("shifted")));
@property (class, readonly) SharedKeyboardKeyboardMode *capsLocked __attribute__((swift_name("capsLocked")));
@property (class, readonly) SharedKeyboardKeyboardMode *symbols __attribute__((swift_name("symbols")));
@property (class, readonly) SharedKeyboardKeyboardMode *symbolsShifted __attribute__((swift_name("symbolsShifted")));
@property (class, readonly) SharedKeyboardKeyboardMode *emoji __attribute__((swift_name("emoji")));
@property (class, readonly) SharedKeyboardKeyboardMode *numpad __attribute__((swift_name("numpad")));
@property (class, readonly) SharedKeyboardKeyboardMode *gamer __attribute__((swift_name("gamer")));
+ (SharedKeyboardKotlinArray<SharedKeyboardKeyboardMode *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKeyboardKeyboardMode *> *entries __attribute__((swift_name("entries")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("KeyboardStateMachine")))
@interface SharedKeyboardKeyboardStateMachine : SharedKeyboardBase
- (instancetype)initWithDelegate:(id<SharedKeyboardKeyboardActionDelegate>)delegate coroutineScope:(id<SharedKeyboardKotlinx_coroutines_coreCoroutineScope>)coroutineScope timeSource:(id<SharedKeyboardKotlinTimeSource>)timeSource __attribute__((swift_name("init(delegate:coroutineScope:timeSource:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardSuggestionAcceptance *)acceptSuggestionSuggestion:(NSString *)suggestion textBeforeCursor:(NSString *)textBeforeCursor textAfterCursor:(NSString *)textAfterCursor __attribute__((swift_name("acceptSuggestion(suggestion:textBeforeCursor:textAfterCursor:)")));
- (BOOL)areBothDialsAtHome __attribute__((swift_name("areBothDialsAtHome()")));
- (void)cancelNumpadBackspace __attribute__((swift_name("cancelNumpadBackspace()")));
- (void)cancelSticks __attribute__((swift_name("cancelSticks()")));
- (void)cancelTouchIsLeft:(BOOL)isLeft __attribute__((swift_name("cancelTouch(isLeft:)")));
- (void)chooseGamerFieldDirection:(SharedKeyboardDirection *)direction __attribute__((swift_name("chooseGamerField(direction:)")));
- (void)closeGamerWheel __attribute__((swift_name("closeGamerWheel()")));
- (void)commitNumpadKeyKey:(SharedKeyboardNumpadKey *)key __attribute__((swift_name("commitNumpadKey(key:)")));
- (SharedKeyboardKeyboardStateMachine *)createKeyboardStateMachineForIOSDelegate:(id<SharedKeyboardKeyboardActionDelegate>)delegate __attribute__((swift_name("createKeyboardStateMachineForIOS(delegate:)")));
- (void)forgetCurrentWord __attribute__((swift_name("forgetCurrentWord()")));
- (NSArray<SharedKeyboardKotlinPair<SharedKeyboardDirection *, NSString *> *> *)getCharactersAtPositionRightDir:(SharedKeyboardDirection *)rightDir __attribute__((swift_name("getCharactersAtPosition(rightDir:)")));
- (NSArray<NSString *> *)getCharactersForDirectionDir:(SharedKeyboardDirection *)dir __attribute__((swift_name("getCharactersForDirection(dir:)")));
- (NSArray<SharedKeyboardColorEntry *> *)getCurrentPalette __attribute__((swift_name("getCurrentPalette()")));
- (NSString *)getCurrentWordBuffer __attribute__((swift_name("getCurrentWordBuffer()")));
- (SharedKeyboardDialSectionMode *)getDialSectionMode __attribute__((swift_name("getDialSectionMode()")));
- (NSArray<SharedKeyboardDirection *> *)getDirections __attribute__((swift_name("getDirections()")));
- (SharedKeyboardGamerWheelState *)getGamerWheel __attribute__((swift_name("getGamerWheel()")));
- (SharedKeyboardKeyboardLanguage *)getKeyboardLanguage __attribute__((swift_name("getKeyboardLanguage()")));
- (NSArray<SharedKeyboardDirection *> *)getPreviewDirections __attribute__((swift_name("getPreviewDirections()")));
- (NSString *)getPreviewText __attribute__((swift_name("getPreviewText()")));
- (BOOL)handleControllerButtonButton:(SharedKeyboardControllerButton *)button __attribute__((swift_name("handleControllerButton(button:)")));
- (void)handleControllerInputLeftX:(float)leftX leftY:(float)leftY rightX:(float)rightX rightY:(float)rightY isListening:(BOOL)isListening __attribute__((swift_name("handleControllerInput(leftX:leftY:rightX:rightY:isListening:)")));
- (void)handleGamerTouchX:(float)x y:(float)y touch:(SharedKeyboardGamerTouch *)touch __attribute__((swift_name("handleGamerTouch(x:y:touch:)")));
- (void)handleTouchX:(float)x y:(float)y isLeft:(BOOL)isLeft actionDownOrMove:(BOOL)actionDownOrMove actionUp:(BOOL)actionUp __attribute__((swift_name("handleTouch(x:y:isLeft:actionDownOrMove:actionUp:)")));
- (BOOL)isPanelOpen __attribute__((swift_name("isPanelOpen()")));
- (BOOL)isSymbolsMode __attribute__((swift_name("isSymbolsMode()")));
- (void)pressNumpadBackspace __attribute__((swift_name("pressNumpadBackspace()")));
- (void)refreshAutoCapitalization __attribute__((swift_name("refreshAutoCapitalization()")));
- (void)refreshCurrentWord __attribute__((swift_name("refreshCurrentWord()")));
- (void)refreshPredictionProfile __attribute__((swift_name("refreshPredictionProfile()")));
- (void)releaseNumpadBackspace __attribute__((swift_name("releaseNumpadBackspace()")));
- (void)setAutoCapitalizationEnabledEnabled:(BOOL)enabled __attribute__((swift_name("setAutoCapitalizationEnabled(enabled:)")));
- (void)setBlockedWordsWords:(NSSet<NSString *> *)words __attribute__((swift_name("setBlockedWords(words:)")));
- (void)setColorPalettePalette:(SharedKeyboardColorPaletteType *)palette __attribute__((swift_name("setColorPalette(palette:)")));
- (void)setControllerDeadZoneDeadZone:(float)deadZone __attribute__((swift_name("setControllerDeadZone(deadZone:)")));
- (void)setControllerYAxisInvertedInverted:(BOOL)inverted __attribute__((swift_name("setControllerYAxisInverted(inverted:)")));
- (void)setDialSectionModeMode:(SharedKeyboardDialSectionMode *)mode __attribute__((swift_name("setDialSectionMode(mode:)")));
- (void)setDoubleSpacePeriodEnabledEnabled:(BOOL)enabled __attribute__((swift_name("setDoubleSpacePeriodEnabled(enabled:)")));
- (void)setFieldAllowsLearningAllowsLearning:(BOOL)allowsLearning __attribute__((swift_name("setFieldAllowsLearning(allowsLearning:)")));
- (void)setGamerModeEnabledEnabled:(BOOL)enabled __attribute__((swift_name("setGamerModeEnabled(enabled:)")));
- (void)setGamerPhrasesStored:(NSString *)stored __attribute__((swift_name("setGamerPhrases(stored:)")));
- (void)setInputModeMode:(SharedKeyboardInputMode *)mode __attribute__((swift_name("setInputMode(mode:)")));
- (void)setKeyboardLanguageLanguage:(SharedKeyboardKeyboardLanguage *)language __attribute__((swift_name("setKeyboardLanguage(language:)")));
- (void)setLayoutTypeLayout:(SharedKeyboardLayoutType *)layout __attribute__((swift_name("setLayoutType(layout:)")));
- (void)setLeftHandedModeEnabled:(BOOL)enabled __attribute__((swift_name("setLeftHandedMode(enabled:)")));
- (void)setPredictionDomainDomain:(SharedKeyboardPredictionDomain *)domain __attribute__((swift_name("setPredictionDomain(domain:)")));
- (void)setPrivateFieldIsPrivate:(BOOL)isPrivate __attribute__((swift_name("setPrivateField(isPrivate:)")));
- (void)setSendAtOnceEnabledEnabled:(BOOL)enabled __attribute__((swift_name("setSendAtOnceEnabled(enabled:)")));
- (void)startNewField __attribute__((swift_name("startNewField()")));
- (void)toggleEmojiPanel __attribute__((swift_name("toggleEmojiPanel()")));
- (void)toggleGamerWheel __attribute__((swift_name("toggleGamerWheel()")));
- (void)toggleNumpad __attribute__((swift_name("toggleNumpad()")));
@property (readonly) SharedKeyboardDirection *actionDirection __attribute__((swift_name("actionDirection")));
@property (readonly) SharedKeyboardDirection *activeCharacterDirection __attribute__((swift_name("activeCharacterDirection")));
@property SharedKeyboardCustomLayout * _Nullable activeCustomLayout __attribute__((swift_name("activeCustomLayout")));
@property (readonly) SharedKeyboardLayoutType *currentLayoutType __attribute__((swift_name("currentLayoutType")));
@property (readonly) SharedKeyboardKeyboardMode *currentMode __attribute__((swift_name("currentMode")));
@property (readonly) SharedKeyboardColorPaletteType *currentPaletteType __attribute__((swift_name("currentPaletteType")));
@property (readonly) NSArray<NSString *> *currentSuggestions __attribute__((swift_name("currentSuggestions")));
@property (readonly) SharedKeyboardInputMode *inputMode __attribute__((swift_name("inputMode")));
@property (readonly) BOOL isBackspaceHeldByController __attribute__((swift_name("isBackspaceHeldByController")));
@property (readonly) BOOL isLearningAllowed __attribute__((swift_name("isLearningAllowed")));
@property (readonly) BOOL isNextWordMode __attribute__((swift_name("isNextWordMode")));
@property (readonly) BOOL isPrivateField __attribute__((swift_name("isPrivateField")));
@property (readonly) BOOL leftHandedMode __attribute__((swift_name("leftHandedMode")));
@property (readonly) SharedKeyboardDirection *letterDirection __attribute__((swift_name("letterDirection")));
@property (readonly) SharedKeyboardDirection *lockedLeftDir __attribute__((swift_name("lockedLeftDir")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("LabelPoint")))
@interface SharedKeyboardLabelPoint : SharedKeyboardBase
- (instancetype)initWithX:(float)x y:(float)y __attribute__((swift_name("init(x:y:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardLabelPoint *)doCopyX:(float)x y:(float)y __attribute__((swift_name("doCopy(x:y:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) float x __attribute__((swift_name("x")));
@property (readonly) float y __attribute__((swift_name("y")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("LayoutType")))
@interface SharedKeyboardLayoutType : SharedKeyboardKotlinEnum<SharedKeyboardLayoutType *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKeyboardLayoutType *logical __attribute__((swift_name("logical")));
@property (class, readonly) SharedKeyboardLayoutType *efficiency __attribute__((swift_name("efficiency")));
@property (class, readonly) SharedKeyboardLayoutType *custom __attribute__((swift_name("custom")));
+ (SharedKeyboardKotlinArray<SharedKeyboardLayoutType *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKeyboardLayoutType *> *entries __attribute__((swift_name("entries")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("LearnedWord")))
@interface SharedKeyboardLearnedWord : SharedKeyboardBase
- (instancetype)initWithWord:(NSString *)word count:(int32_t)count added:(BOOL)added __attribute__((swift_name("init(word:count:added:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardLearnedWord *)doCopyWord:(NSString *)word count:(int32_t)count added:(BOOL)added __attribute__((swift_name("doCopy(word:count:added:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) BOOL added __attribute__((swift_name("added")));
@property (readonly) int32_t count __attribute__((swift_name("count")));
@property (readonly) NSString *word __attribute__((swift_name("word")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("LearnedWords")))
@interface SharedKeyboardLearnedWords : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)learnedWords __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardLearnedWords *shared __attribute__((swift_name("shared")));
- (NSString *)addWordBundle:(NSString *)bundle language:(SharedKeyboardKeyboardLanguage *)language word:(NSString *)word __attribute__((swift_name("addWord(bundle:language:word:)")));
- (BOOL)canAddWord:(NSString *)word __attribute__((swift_name("canAdd(word:)")));
- (NSString *)clearWordsBundle:(NSString *)bundle language:(SharedKeyboardKeyboardLanguage *)language __attribute__((swift_name("clearWords(bundle:language:)")));
- (NSString *)deleteWordBundle:(NSString *)bundle language:(SharedKeyboardKeyboardLanguage *)language word:(NSString *)word __attribute__((swift_name("deleteWord(bundle:language:word:)")));
- (NSString *)exportFileBundle:(NSString *)bundle language:(SharedKeyboardKeyboardLanguage *)language __attribute__((swift_name("exportFile(bundle:language:)")));
- (NSString *)fileNameLanguage:(SharedKeyboardKeyboardLanguage *)language __attribute__((swift_name("fileName(language:)")));
- (NSString *)mergeBundle:(NSString *)bundle file:(SharedKeyboardLearnedWordsFileRead *)file __attribute__((swift_name("merge(bundle:file:)")));
- (SharedKeyboardLearnedWordsFile *)readFileText:(NSString *)text __attribute__((swift_name("readFile(text:)")));
- (NSArray<SharedKeyboardLearnedWord *> *)searchWords:(NSArray<SharedKeyboardLearnedWord *> *)words query:(NSString *)query __attribute__((swift_name("search(words:query:)")));
- (NSArray<SharedKeyboardLearnedWord *> *)wordsBundle:(NSString *)bundle language:(SharedKeyboardKeyboardLanguage *)language __attribute__((swift_name("words(bundle:language:)")));
@property (readonly) int32_t MAX_FILE_BYTES __attribute__((swift_name("MAX_FILE_BYTES")));
@end

__attribute__((swift_name("LearnedWordsFile")))
@interface SharedKeyboardLearnedWordsFile : SharedKeyboardBase
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("LearnedWordsFile.Read")))
@interface SharedKeyboardLearnedWordsFileRead : SharedKeyboardLearnedWordsFile
@property (readonly) SharedKeyboardKeyboardLanguage *language __attribute__((swift_name("language")));
@property (readonly) int32_t mergedCount __attribute__((swift_name("mergedCount")));
@property (readonly) int32_t skippedCount __attribute__((swift_name("skippedCount")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("LearnedWordsFile.Refused")))
@interface SharedKeyboardLearnedWordsFileRefused : SharedKeyboardLearnedWordsFile
- (instancetype)initWithProblem:(SharedKeyboardLearnedWordsFileProblem *)problem __attribute__((swift_name("init(problem:)"))) __attribute__((objc_designated_initializer));
@property (readonly) SharedKeyboardLearnedWordsFileProblem *problem __attribute__((swift_name("problem")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("LearnedWordsFileProblem")))
@interface SharedKeyboardLearnedWordsFileProblem : SharedKeyboardKotlinEnum<SharedKeyboardLearnedWordsFileProblem *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKeyboardLearnedWordsFileProblem *tooLarge __attribute__((swift_name("tooLarge")));
@property (class, readonly) SharedKeyboardLearnedWordsFileProblem *broken __attribute__((swift_name("broken")));
@property (class, readonly) SharedKeyboardLearnedWordsFileProblem *wrongFormat __attribute__((swift_name("wrongFormat")));
@property (class, readonly) SharedKeyboardLearnedWordsFileProblem *newerVersion __attribute__((swift_name("newerVersion")));
@property (class, readonly) SharedKeyboardLearnedWordsFileProblem *unknownLanguage __attribute__((swift_name("unknownLanguage")));
+ (SharedKeyboardKotlinArray<SharedKeyboardLearnedWordsFileProblem *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKeyboardLearnedWordsFileProblem *> *entries __attribute__((swift_name("entries")));
@property (readonly) NSString *message __attribute__((swift_name("message")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("LearningPlatform")))
@interface SharedKeyboardLearningPlatform : SharedKeyboardKotlinEnum<SharedKeyboardLearningPlatform *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKeyboardLearningPlatform *android __attribute__((swift_name("android")));
@property (class, readonly) SharedKeyboardLearningPlatform *ios __attribute__((swift_name("ios")));
+ (SharedKeyboardKotlinArray<SharedKeyboardLearningPlatform *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKeyboardLearningPlatform *> *entries __attribute__((swift_name("entries")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("LessonPause")))
@interface SharedKeyboardLessonPause : SharedKeyboardBase
- (instancetype)initWithUsers:(SharedKeyboardPracticeLessonSetup *)users lessons:(SharedKeyboardPracticeLessonSetup *)lessons __attribute__((swift_name("init(users:lessons:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardLessonPause *)doCopyUsers:(SharedKeyboardPracticeLessonSetup *)users lessons:(SharedKeyboardPracticeLessonSetup *)lessons __attribute__((swift_name("doCopy(users:lessons:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) SharedKeyboardPracticeLessonSetup *lessons __attribute__((swift_name("lessons")));
@property (readonly) SharedKeyboardPracticeLessonSetup *users __attribute__((swift_name("users")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("LessonSettings")))
@interface SharedKeyboardLessonSettings : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)lessonSettings __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardLessonSettings *shared __attribute__((swift_name("shared")));
- (SharedKeyboardLessonSettingsUpdate *)applyLessonId:(NSString *)lessonId setup:(SharedKeyboardPracticeLessonSetup *)setup current:(SharedKeyboardPracticeLessonSetup *)current stored:(NSString * _Nullable)stored __attribute__((swift_name("apply(lessonId:setup:current:stored:)")));
- (BOOL)canKeepLessonId:(NSString *)lessonId stored:(NSString * _Nullable)stored __attribute__((swift_name("canKeep(lessonId:stored:)")));
- (SharedKeyboardLessonSettingsUpdate * _Nullable)endLessonId:(NSString *)lessonId current:(SharedKeyboardPracticeLessonSetup *)current stored:(NSString * _Nullable)stored __attribute__((swift_name("end(lessonId:current:stored:)")));
- (SharedKeyboardLessonSettingsUpdate * _Nullable)keepLessonId:(NSString *)lessonId current:(SharedKeyboardPracticeLessonSetup *)current stored:(NSString * _Nullable)stored __attribute__((swift_name("keep(lessonId:current:stored:)")));
- (SharedKeyboardLessonPause *)pauseLessonId:(NSString *)lessonId setup:(SharedKeyboardPracticeLessonSetup *)setup current:(SharedKeyboardPracticeLessonSetup *)current stored:(NSString * _Nullable)stored __attribute__((swift_name("pause(lessonId:setup:current:stored:)")));
- (SharedKeyboardLessonSettingsUpdate * _Nullable)restoreCurrent:(SharedKeyboardPracticeLessonSetup *)current stored:(NSString * _Nullable)stored __attribute__((swift_name("restore(current:stored:)")));
- (SharedKeyboardLessonSettingsUpdate * _Nullable)startLessonId:(NSString *)lessonId setup:(SharedKeyboardPracticeLessonSetup *)setup current:(SharedKeyboardPracticeLessonSetup *)current stored:(NSString * _Nullable)stored pause:(SharedKeyboardLessonPause * _Nullable)pause __attribute__((swift_name("start(lessonId:setup:current:stored:pause:)")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("LessonSettingsUpdate")))
@interface SharedKeyboardLessonSettingsUpdate : SharedKeyboardBase
- (instancetype)initWithSettings:(SharedKeyboardPracticeLessonSetup *)settings stored:(NSString * _Nullable)stored __attribute__((swift_name("init(settings:stored:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardLessonSettingsUpdate *)doCopySettings:(SharedKeyboardPracticeLessonSetup *)settings stored:(NSString * _Nullable)stored __attribute__((swift_name("doCopy(settings:stored:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) SharedKeyboardPracticeLessonSetup *settings __attribute__((swift_name("settings")));
@property (readonly) NSString * _Nullable stored __attribute__((swift_name("stored")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("NumpadAction")))
@interface SharedKeyboardNumpadAction : SharedKeyboardKotlinEnum<SharedKeyboardNumpadAction *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKeyboardNumpadAction *space __attribute__((swift_name("space")));
@property (class, readonly) SharedKeyboardNumpadAction *backspace __attribute__((swift_name("backspace")));
@property (class, readonly) SharedKeyboardNumpadAction *changePage __attribute__((swift_name("changePage")));
+ (SharedKeyboardKotlinArray<SharedKeyboardNumpadAction *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKeyboardNumpadAction *> *entries __attribute__((swift_name("entries")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("NumpadKey")))
@interface SharedKeyboardNumpadKey : SharedKeyboardBase
- (instancetype)initWithLabel:(NSString *)label action:(SharedKeyboardNumpadAction * _Nullable)action spokenName:(NSString *)spokenName __attribute__((swift_name("init(label:action:spokenName:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardNumpadKey *)doCopyLabel:(NSString *)label action:(SharedKeyboardNumpadAction * _Nullable)action spokenName:(NSString *)spokenName __attribute__((swift_name("doCopy(label:action:spokenName:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) SharedKeyboardNumpadAction * _Nullable action __attribute__((swift_name("action")));
@property (readonly) NSString *label __attribute__((swift_name("label")));
@property (readonly) NSString *spokenName __attribute__((swift_name("spokenName")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("NumpadLayout")))
@interface SharedKeyboardNumpadLayout : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)numpadLayout __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardNumpadLayout *shared __attribute__((swift_name("shared")));
@property (readonly) int32_t COLUMNS __attribute__((swift_name("COLUMNS")));
@property (readonly) NSArray<NSArray<NSArray<SharedKeyboardNumpadKey *> *> *> *pages __attribute__((swift_name("pages")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("PaletteSlot")))
@interface SharedKeyboardPaletteSlot : SharedKeyboardBase
- (instancetype)initWithLabel:(NSString *)label spokenName:(NSString *)spokenName __attribute__((swift_name("init(label:spokenName:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardPaletteSlot *)doCopyLabel:(NSString *)label spokenName:(NSString *)spokenName __attribute__((swift_name("doCopy(label:spokenName:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) NSString *label __attribute__((swift_name("label")));
@property (readonly) NSString *spokenName __attribute__((swift_name("spokenName")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("PhotoSize")))
@interface SharedKeyboardPhotoSize : SharedKeyboardBase
- (instancetype)initWithWidth:(int32_t)width height:(int32_t)height __attribute__((swift_name("init(width:height:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardPhotoSize *)doCopyWidth:(int32_t)width height:(int32_t)height __attribute__((swift_name("doCopy(width:height:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) int32_t height __attribute__((swift_name("height")));
@property (readonly) int32_t width __attribute__((swift_name("width")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("PracticeExercise")))
@interface SharedKeyboardPracticeExercise : SharedKeyboardBase
- (instancetype)initWithId:(NSString *)id title:(NSString *)title coaching:(NSString *)coaching targetText:(NSString *)targetText __attribute__((swift_name("init(id:title:coaching:targetText:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardPracticeExercise *)doCopyId:(NSString *)id title:(NSString *)title coaching:(NSString *)coaching targetText:(NSString *)targetText __attribute__((swift_name("doCopy(id:title:coaching:targetText:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) NSString *coaching __attribute__((swift_name("coaching")));
@property (readonly) NSString *id __attribute__((swift_name("id")));
@property (readonly) NSString *targetText __attribute__((swift_name("targetText")));
@property (readonly) NSString *title __attribute__((swift_name("title")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("PracticeLesson")))
@interface SharedKeyboardPracticeLesson : SharedKeyboardBase
- (instancetype)initWithId:(NSString *)id title:(NSString *)title focus:(NSString *)focus instructions:(NSArray<NSString *> *)instructions exercises:(NSArray<SharedKeyboardPracticeExercise *> *)exercises successHint:(NSString *)successHint setup:(SharedKeyboardPracticeLessonSetup * _Nullable)setup setupReason:(NSString *)setupReason settingsNote:(NSString *)settingsNote section:(SharedKeyboardPracticeLessonSection *)section recommendedStep:(SharedKeyboardInt * _Nullable)recommendedStep isFreeform:(BOOL)isFreeform __attribute__((swift_name("init(id:title:focus:instructions:exercises:successHint:setup:setupReason:settingsNote:section:recommendedStep:isFreeform:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardPracticeLesson *)doCopyId:(NSString *)id title:(NSString *)title focus:(NSString *)focus instructions:(NSArray<NSString *> *)instructions exercises:(NSArray<SharedKeyboardPracticeExercise *> *)exercises successHint:(NSString *)successHint setup:(SharedKeyboardPracticeLessonSetup * _Nullable)setup setupReason:(NSString *)setupReason settingsNote:(NSString *)settingsNote section:(SharedKeyboardPracticeLessonSection *)section recommendedStep:(SharedKeyboardInt * _Nullable)recommendedStep isFreeform:(BOOL)isFreeform __attribute__((swift_name("doCopy(id:title:focus:instructions:exercises:successHint:setup:setupReason:settingsNote:section:recommendedStep:isFreeform:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) NSArray<SharedKeyboardPracticeExercise *> *exercises __attribute__((swift_name("exercises")));
@property (readonly) NSString *focus __attribute__((swift_name("focus")));
@property (readonly) NSString *id __attribute__((swift_name("id")));
@property (readonly) NSArray<NSString *> *instructions __attribute__((swift_name("instructions")));
@property (readonly) BOOL isFreeform __attribute__((swift_name("isFreeform")));
@property (readonly) SharedKeyboardInt * _Nullable recommendedStep __attribute__((swift_name("recommendedStep")));
@property (readonly) SharedKeyboardPracticeLessonSection *section __attribute__((swift_name("section")));
@property (readonly) NSString *settingsNote __attribute__((swift_name("settingsNote")));
@property (readonly) SharedKeyboardPracticeLessonSetup * _Nullable setup __attribute__((swift_name("setup")));
@property (readonly) NSString *setupReason __attribute__((swift_name("setupReason")));
@property (readonly) NSString *successHint __attribute__((swift_name("successHint")));
@property (readonly) NSString *title __attribute__((swift_name("title")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("PracticeLessonSection")))
@interface SharedKeyboardPracticeLessonSection : SharedKeyboardKotlinEnum<SharedKeyboardPracticeLessonSection *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKeyboardPracticeLessonSection *startHere __attribute__((swift_name("startHere")));
@property (class, readonly) SharedKeyboardPracticeLessonSection *followUp __attribute__((swift_name("followUp")));
@property (class, readonly) SharedKeyboardPracticeLessonSection *advanced __attribute__((swift_name("advanced")));
+ (SharedKeyboardKotlinArray<SharedKeyboardPracticeLessonSection *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKeyboardPracticeLessonSection *> *entries __attribute__((swift_name("entries")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("PracticeLessonSetup")))
@interface SharedKeyboardPracticeLessonSetup : SharedKeyboardBase
- (instancetype)initWithSixSectionDial:(BOOL)sixSectionDial layoutType:(NSString *)layoutType inputMode:(NSString *)inputMode __attribute__((swift_name("init(sixSectionDial:layoutType:inputMode:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardPracticeLessonSetup *)doCopySixSectionDial:(BOOL)sixSectionDial layoutType:(NSString *)layoutType inputMode:(NSString *)inputMode __attribute__((swift_name("doCopy(sixSectionDial:layoutType:inputMode:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) NSString *inputMode __attribute__((swift_name("inputMode")));
@property (readonly) NSString *layoutType __attribute__((swift_name("layoutType")));
@property (readonly) BOOL sixSectionDial __attribute__((swift_name("sixSectionDial")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("PracticeLessons")))
@interface SharedKeyboardPracticeLessons : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)practiceLessons __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardPracticeLessons *shared __attribute__((swift_name("shared")));
- (NSSet<NSString *> *)existingIdsStoredIds:(NSSet<NSString *> *)storedIds __attribute__((swift_name("existingIds(storedIds:)")));
- (NSArray<SharedKeyboardPracticeLesson *> *)lessonsLanguage:(SharedKeyboardKeyboardLanguage *)language platform:(SharedKeyboardLearningPlatform *)platform __attribute__((swift_name("lessons(language:platform:)")));
- (NSArray<SharedKeyboardQuickstartStep *> *)quickstartStepsLanguage:(SharedKeyboardKeyboardLanguage *)language platform:(SharedKeyboardLearningPlatform *)platform __attribute__((swift_name("quickstartSteps(language:platform:)")));
- (NSArray<SharedKeyboardUtilitySwipe *> *)sixSectionSwipesLanguage:(SharedKeyboardKeyboardLanguage *)language __attribute__((swift_name("sixSectionSwipes(language:)")));
@property (readonly) NSString *QUOTE_PRACTICE_ID __attribute__((swift_name("QUOTE_PRACTICE_ID")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("PredictionDomain")))
@interface SharedKeyboardPredictionDomain : SharedKeyboardKotlinEnum<SharedKeyboardPredictionDomain *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKeyboardPredictionDomain *general __attribute__((swift_name("general")));
@property (class, readonly) SharedKeyboardPredictionDomain *conversation __attribute__((swift_name("conversation")));
@property (class, readonly) SharedKeyboardPredictionDomain *productivity __attribute__((swift_name("productivity")));
@property (class, readonly) SharedKeyboardPredictionDomain *accessibility __attribute__((swift_name("accessibility")));
@property (class, readonly) SharedKeyboardPredictionDomain *gaming __attribute__((swift_name("gaming")));
+ (SharedKeyboardKotlinArray<SharedKeyboardPredictionDomain *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKeyboardPredictionDomain *> *entries __attribute__((swift_name("entries")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("PredictionProfileBundle")))
@interface SharedKeyboardPredictionProfileBundle : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)predictionProfileBundle __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardPredictionProfileBundle *shared __attribute__((swift_name("shared")));
- (NSDictionary<SharedKeyboardKeyboardLanguage *, NSString *> *)deserializeSerialized:(NSString *)serialized __attribute__((swift_name("deserialize(serialized:)")));
- (NSString *)serializeProfiles:(NSDictionary<SharedKeyboardKeyboardLanguage *, NSString *> *)profiles stored:(NSString *)stored __attribute__((swift_name("serialize(profiles:stored:)")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("PreviewBarFit")))
@interface SharedKeyboardPreviewBarFit : SharedKeyboardBase
- (instancetype)initWithTextScale:(float)textScale highlightScale:(float)highlightScale cellScale:(float)cellScale spacingScale:(float)spacingScale __attribute__((swift_name("init(textScale:highlightScale:cellScale:spacingScale:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardPreviewBarFit *)doCopyTextScale:(float)textScale highlightScale:(float)highlightScale cellScale:(float)cellScale spacingScale:(float)spacingScale __attribute__((swift_name("doCopy(textScale:highlightScale:cellScale:spacingScale:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) float cellScale __attribute__((swift_name("cellScale")));
@property (readonly) float highlightScale __attribute__((swift_name("highlightScale")));
@property (readonly) float spacingScale __attribute__((swift_name("spacingScale")));
@property (readonly) float textScale __attribute__((swift_name("textScale")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("PrivacyTexts")))
@interface SharedKeyboardPrivacyTexts : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)privacyTexts __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardPrivacyTexts *shared __attribute__((swift_name("shared")));
@property (readonly) NSString *ANDROID_BACKUP __attribute__((swift_name("ANDROID_BACKUP")));
@property (readonly) NSString *IOS_BACKUP __attribute__((swift_name("IOS_BACKUP")));
@property (readonly) NSString *LEARNED_WORDS __attribute__((swift_name("LEARNED_WORDS")));
@property (readonly) NSString *NOT_SENT __attribute__((swift_name("NOT_SENT")));
@property (readonly) NSString *SOURCE_CODE __attribute__((swift_name("SOURCE_CODE")));
@property (readonly) NSString *STORED __attribute__((swift_name("STORED")));
@property (readonly) NSArray<NSString *> *android __attribute__((swift_name("android")));
@property (readonly) NSArray<NSString *> *ios __attribute__((swift_name("ios")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("QuickstartStep")))
@interface SharedKeyboardQuickstartStep : SharedKeyboardBase
- (instancetype)initWithId:(NSString *)id title:(NSString *)title summary:(NSString *)summary details:(NSString *)details tryNext:(NSString *)tryNext __attribute__((swift_name("init(id:title:summary:details:tryNext:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardQuickstartStep *)doCopyId:(NSString *)id title:(NSString *)title summary:(NSString *)summary details:(NSString *)details tryNext:(NSString *)tryNext __attribute__((swift_name("doCopy(id:title:summary:details:tryNext:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) NSString *details __attribute__((swift_name("details")));
@property (readonly) NSString *id __attribute__((swift_name("id")));
@property (readonly) NSString *summary __attribute__((swift_name("summary")));
@property (readonly) NSString *title __attribute__((swift_name("title")));
@property (readonly) NSString *tryNext __attribute__((swift_name("tryNext")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("SetupWizard")))
@interface SharedKeyboardSetupWizard : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)setupWizard __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardSetupWizard *shared __attribute__((swift_name("shared")));
- (SharedKeyboardSetupWizardAnswers *)answersForSettings:(SharedKeyboardSetupWizardSettings *)settings __attribute__((swift_name("answersFor(settings:)")));
- (NSArray<SharedKeyboardSetupWizardChange *> *)changesSettings:(SharedKeyboardSetupWizardSettings *)settings recommended:(SharedKeyboardSetupWizardSettings *)recommended __attribute__((swift_name("changes(settings:recommended:)")));
- (SharedKeyboardSetupWizardSettings *)recommendAnswers:(SharedKeyboardSetupWizardAnswers *)answers settings:(SharedKeyboardSetupWizardSettings *)settings __attribute__((swift_name("recommend(answers:settings:)")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("SetupWizardAnswers")))
@interface SharedKeyboardSetupWizardAnswers : SharedKeyboardBase
- (instancetype)initWithOptions:(NSSet<SharedKeyboardSetupWizardOption *> *)options __attribute__((swift_name("init(options:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardSetupWizardAnswers *)chooseOption:(SharedKeyboardSetupWizardOption *)option __attribute__((swift_name("choose(option:)")));
- (BOOL)containsOption:(SharedKeyboardSetupWizardOption *)option __attribute__((swift_name("contains(option:)")));
- (SharedKeyboardSetupWizardAnswers *)doCopyOptions:(NSSet<SharedKeyboardSetupWizardOption *> *)options __attribute__((swift_name("doCopy(options:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("SetupWizardChange")))
@interface SharedKeyboardSetupWizardChange : SharedKeyboardBase
- (instancetype)initWithSetting:(SharedKeyboardSetupWizardSetting *)setting title:(NSString *)title value:(NSString *)value __attribute__((swift_name("init(setting:title:value:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardSetupWizardChange *)doCopySetting:(SharedKeyboardSetupWizardSetting *)setting title:(NSString *)title value:(NSString *)value __attribute__((swift_name("doCopy(setting:title:value:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) SharedKeyboardSetupWizardSetting *setting __attribute__((swift_name("setting")));
@property (readonly) NSString *title __attribute__((swift_name("title")));
@property (readonly) NSString *value __attribute__((swift_name("value")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("SetupWizardController")))
@interface SharedKeyboardSetupWizardController : SharedKeyboardBase
- (instancetype)initWithDeadZone:(float)deadZone yAxisInverted:(BOOL)yAxisInverted __attribute__((swift_name("init(deadZone:yAxisInverted:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardSetupWizardController *)doCopyDeadZone:(float)deadZone yAxisInverted:(BOOL)yAxisInverted __attribute__((swift_name("doCopy(deadZone:yAxisInverted:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) float deadZone __attribute__((swift_name("deadZone")));
@property (readonly) BOOL yAxisInverted __attribute__((swift_name("yAxisInverted")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("SetupWizardOption")))
@interface SharedKeyboardSetupWizardOption : SharedKeyboardKotlinEnum<SharedKeyboardSetupWizardOption *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKeyboardSetupWizardOption *touchFirst __attribute__((swift_name("touchFirst")));
@property (class, readonly) SharedKeyboardSetupWizardOption *controllerFirst __attribute__((swift_name("controllerFirst")));
@property (class, readonly) SharedKeyboardSetupWizardOption *both __attribute__((swift_name("both")));
@property (class, readonly) SharedKeyboardSetupWizardOption *largerTargets __attribute__((swift_name("largerTargets")));
@property (class, readonly) SharedKeyboardSetupWizardOption *fullEight __attribute__((swift_name("fullEight")));
@property (class, readonly) SharedKeyboardSetupWizardOption *fastest __attribute__((swift_name("fastest")));
@property (class, readonly) SharedKeyboardSetupWizardOption *steadier __attribute__((swift_name("steadier")));
@property (class, readonly) SharedKeyboardSetupWizardOption *oneHanded __attribute__((swift_name("oneHanded")));
@property (class, readonly) SharedKeyboardSetupWizardOption *rightHanded __attribute__((swift_name("rightHanded")));
@property (class, readonly) SharedKeyboardSetupWizardOption *leftHanded __attribute__((swift_name("leftHanded")));
@property (class, readonly) SharedKeyboardSetupWizardOption *standardColors __attribute__((swift_name("standardColors")));
@property (class, readonly) SharedKeyboardSetupWizardOption *colorblindSafe __attribute__((swift_name("colorblindSafe")));
@property (class, readonly) SharedKeyboardSetupWizardOption *standardText __attribute__((swift_name("standardText")));
@property (class, readonly) SharedKeyboardSetupWizardOption *largerText __attribute__((swift_name("largerText")));
+ (SharedKeyboardKotlinArray<SharedKeyboardSetupWizardOption *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKeyboardSetupWizardOption *> *entries __attribute__((swift_name("entries")));
@property (readonly) SharedKeyboardSetupWizardQuestion *question __attribute__((swift_name("question")));
@property (readonly) NSString *text __attribute__((swift_name("text")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("SetupWizardQuestion")))
@interface SharedKeyboardSetupWizardQuestion : SharedKeyboardKotlinEnum<SharedKeyboardSetupWizardQuestion *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKeyboardSetupWizardQuestion *hardware __attribute__((swift_name("hardware")));
@property (class, readonly) SharedKeyboardSetupWizardQuestion *targets __attribute__((swift_name("targets")));
@property (class, readonly) SharedKeyboardSetupWizardQuestion *typing __attribute__((swift_name("typing")));
@property (class, readonly) SharedKeyboardSetupWizardQuestion *hand __attribute__((swift_name("hand")));
@property (class, readonly) SharedKeyboardSetupWizardQuestion *colors __attribute__((swift_name("colors")));
@property (class, readonly) SharedKeyboardSetupWizardQuestion *textSize __attribute__((swift_name("textSize")));
+ (SharedKeyboardKotlinArray<SharedKeyboardSetupWizardQuestion *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKeyboardSetupWizardQuestion *> *entries __attribute__((swift_name("entries")));
@property (readonly) NSArray<SharedKeyboardSetupWizardOption *> *options __attribute__((swift_name("options")));
@property (readonly) NSString *title __attribute__((swift_name("title")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("SetupWizardSetting")))
@interface SharedKeyboardSetupWizardSetting : SharedKeyboardKotlinEnum<SharedKeyboardSetupWizardSetting *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKeyboardSetupWizardSetting *dialMode __attribute__((swift_name("dialMode")));
@property (class, readonly) SharedKeyboardSetupWizardSetting *inputMode __attribute__((swift_name("inputMode")));
@property (class, readonly) SharedKeyboardSetupWizardSetting *leftHandedMode __attribute__((swift_name("leftHandedMode")));
@property (class, readonly) SharedKeyboardSetupWizardSetting *colorblindMode __attribute__((swift_name("colorblindMode")));
@property (class, readonly) SharedKeyboardSetupWizardSetting *colorPalette __attribute__((swift_name("colorPalette")));
@property (class, readonly) SharedKeyboardSetupWizardSetting *labelSize __attribute__((swift_name("labelSize")));
@property (class, readonly) SharedKeyboardSetupWizardSetting *previewSize __attribute__((swift_name("previewSize")));
@property (class, readonly) SharedKeyboardSetupWizardSetting *highEmphasisPreview __attribute__((swift_name("highEmphasisPreview")));
@property (class, readonly) SharedKeyboardSetupWizardSetting *controllerDeadZone __attribute__((swift_name("controllerDeadZone")));
@property (class, readonly) SharedKeyboardSetupWizardSetting *controllerYAxis __attribute__((swift_name("controllerYAxis")));
+ (SharedKeyboardKotlinArray<SharedKeyboardSetupWizardSetting *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKeyboardSetupWizardSetting *> *entries __attribute__((swift_name("entries")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("SetupWizardSettings")))
@interface SharedKeyboardSetupWizardSettings : SharedKeyboardBase
- (instancetype)initWithSixSectionDial:(BOOL)sixSectionDial inputMode:(NSString *)inputMode leftHandedMode:(BOOL)leftHandedMode colorblindMode:(BOOL)colorblindMode colorPalette:(NSString *)colorPalette labelSize:(SharedKeyboardTextSizePreset *)labelSize previewSize:(SharedKeyboardTextSizePreset *)previewSize highEmphasisPreview:(BOOL)highEmphasisPreview controller:(SharedKeyboardSetupWizardController * _Nullable)controller __attribute__((swift_name("init(sixSectionDial:inputMode:leftHandedMode:colorblindMode:colorPalette:labelSize:previewSize:highEmphasisPreview:controller:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardSetupWizardSettings *)doCopySixSectionDial:(BOOL)sixSectionDial inputMode:(NSString *)inputMode leftHandedMode:(BOOL)leftHandedMode colorblindMode:(BOOL)colorblindMode colorPalette:(NSString *)colorPalette labelSize:(SharedKeyboardTextSizePreset *)labelSize previewSize:(SharedKeyboardTextSizePreset *)previewSize highEmphasisPreview:(BOOL)highEmphasisPreview controller:(SharedKeyboardSetupWizardController * _Nullable)controller __attribute__((swift_name("doCopy(sixSectionDial:inputMode:leftHandedMode:colorblindMode:colorPalette:labelSize:previewSize:highEmphasisPreview:controller:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) NSString *colorPalette __attribute__((swift_name("colorPalette")));
@property (readonly) BOOL colorblindMode __attribute__((swift_name("colorblindMode")));
@property (readonly) SharedKeyboardSetupWizardController * _Nullable controller __attribute__((swift_name("controller")));
@property (readonly) BOOL highEmphasisPreview __attribute__((swift_name("highEmphasisPreview")));
@property (readonly) NSString *inputMode __attribute__((swift_name("inputMode")));
@property (readonly) SharedKeyboardTextSizePreset *labelSize __attribute__((swift_name("labelSize")));
@property (readonly) BOOL leftHandedMode __attribute__((swift_name("leftHandedMode")));
@property (readonly) SharedKeyboardTextSizePreset *previewSize __attribute__((swift_name("previewSize")));
@property (readonly) BOOL sixSectionDial __attribute__((swift_name("sixSectionDial")));
@end

__attribute__((swift_name("SingleSwipeBinding")))
@interface SharedKeyboardSingleSwipeBinding : SharedKeyboardBase
@property (class, readonly, getter=companion) SharedKeyboardSingleSwipeBindingCompanion *companion __attribute__((swift_name("companion")));
- (NSString *)toSerializable __attribute__((swift_name("toSerializable()")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("SingleSwipeBinding.Action")))
@interface SharedKeyboardSingleSwipeBindingAction : SharedKeyboardSingleSwipeBinding
- (instancetype)initWithAction:(SharedKeyboardInputAction *)action __attribute__((swift_name("init(action:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardSingleSwipeBindingAction *)doCopyAction:(SharedKeyboardInputAction *)action __attribute__((swift_name("doCopy(action:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) SharedKeyboardInputAction *action __attribute__((swift_name("action")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("SingleSwipeBinding.Character")))
@interface SharedKeyboardSingleSwipeBindingCharacter : SharedKeyboardSingleSwipeBinding
- (instancetype)initWithChar:(NSString *)char_ __attribute__((swift_name("init(char:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardSingleSwipeBindingCharacter *)doCopyChar:(NSString *)char_ __attribute__((swift_name("doCopy(char:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly, getter=char) NSString *char_ __attribute__((swift_name("char_")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("SingleSwipeBinding.Companion")))
@interface SharedKeyboardSingleSwipeBindingCompanion : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardSingleSwipeBindingCompanion *shared __attribute__((swift_name("shared")));
- (SharedKeyboardSingleSwipeBinding * _Nullable)fromSerializableS:(NSString *)s __attribute__((swift_name("fromSerializable(s:)")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("Suggestion")))
@interface SharedKeyboardSuggestion : SharedKeyboardBase
- (instancetype)initWithText:(NSString *)text type:(SharedKeyboardSuggestionType *)type typedLength:(int32_t)typedLength __attribute__((swift_name("init(text:type:typedLength:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardSuggestion *)doCopyText:(NSString *)text type:(SharedKeyboardSuggestionType *)type typedLength:(int32_t)typedLength __attribute__((swift_name("doCopy(text:type:typedLength:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) NSString *text __attribute__((swift_name("text")));
@property (readonly) SharedKeyboardSuggestionType *type __attribute__((swift_name("type")));
@property (readonly) int32_t typedLength __attribute__((swift_name("typedLength")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("SuggestionAcceptance")))
@interface SharedKeyboardSuggestionAcceptance : SharedKeyboardBase
- (instancetype)initWithCharsToDelete:(int32_t)charsToDelete leadingText:(NSString *)leadingText suggestion:(NSString *)suggestion trailingText:(NSString *)trailingText __attribute__((swift_name("init(charsToDelete:leadingText:suggestion:trailingText:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardSuggestionAcceptance *)doCopyCharsToDelete:(int32_t)charsToDelete leadingText:(NSString *)leadingText suggestion:(NSString *)suggestion trailingText:(NSString *)trailingText __attribute__((swift_name("doCopy(charsToDelete:leadingText:suggestion:trailingText:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) int32_t charsToDelete __attribute__((swift_name("charsToDelete")));
@property (readonly) NSString *leadingText __attribute__((swift_name("leadingText")));
@property (readonly) NSString *suggestion __attribute__((swift_name("suggestion")));
@property (readonly) NSString *trailingText __attribute__((swift_name("trailingText")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("SuggestionType")))
@interface SharedKeyboardSuggestionType : SharedKeyboardKotlinEnum<SharedKeyboardSuggestionType *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly) SharedKeyboardSuggestionType *completion __attribute__((swift_name("completion")));
@property (class, readonly) SharedKeyboardSuggestionType *correction __attribute__((swift_name("correction")));
@property (class, readonly) SharedKeyboardSuggestionType *nextWord __attribute__((swift_name("nextWord")));
+ (SharedKeyboardKotlinArray<SharedKeyboardSuggestionType *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKeyboardSuggestionType *> *entries __attribute__((swift_name("entries")));
@property (readonly) NSString *textKey __attribute__((swift_name("textKey")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("TextFit")))
@interface SharedKeyboardTextFit : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)textFit __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardTextFit *shared __attribute__((swift_name("shared")));
- (float)inkOffsetWanted:(float)wanted inkTop:(float)inkTop inkBottom:(float)inkBottom maxHeight:(float)maxHeight __attribute__((swift_name("inkOffset(wanted:inkTop:inkBottom:maxHeight:)")));
- (SharedKeyboardPreviewBarFit *)previewBarTextWidths:(NSArray<SharedKeyboardFloat *> *)textWidths highlightIndex:(int32_t)highlightIndex textHeight:(float)textHeight highlightHeight:(float)highlightHeight cellWidth:(float)cellWidth spacing:(float)spacing maxWidth:(float)maxWidth maxHeight:(float)maxHeight preset:(SharedKeyboardTextSizePreset *)preset highEmphasis:(BOOL)highEmphasis __attribute__((swift_name("previewBar(textWidths:highlightIndex:textHeight:highlightHeight:cellWidth:spacing:maxWidth:maxHeight:preset:highEmphasis:)")));
- (float)questionTextWidth:(float)textWidth longestLineWidth:(float)longestLineWidth lineHeight:(float)lineHeight buttonTextWidths:(NSArray<SharedKeyboardFloat *> *)buttonTextWidths buttonPadding:(float)buttonPadding minButtonWidth:(float)minButtonWidth maxWidth:(float)maxWidth maxHeight:(float)maxHeight preset:(SharedKeyboardTextSizePreset *)preset minScale:(float)minScale __attribute__((swift_name("question(textWidth:longestLineWidth:lineHeight:buttonTextWidths:buttonPadding:minButtonWidth:maxWidth:maxHeight:preset:minScale:)")));
- (float)scaleTargetScale:(float)targetScale width:(float)width height:(float)height maxWidth:(float)maxWidth maxHeight:(float)maxHeight minScale:(float)minScale __attribute__((swift_name("scale(targetScale:width:height:maxWidth:maxHeight:minScale:)")));
@property (readonly) float MIN_NARROW_QUESTION_SCALE __attribute__((swift_name("MIN_NARROW_QUESTION_SCALE")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("TextSizePreset")))
@interface SharedKeyboardTextSizePreset : SharedKeyboardKotlinEnum<SharedKeyboardTextSizePreset *>
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (instancetype)initWithName:(NSString *)name ordinal:(int32_t)ordinal __attribute__((swift_name("init(name:ordinal:)"))) __attribute__((objc_designated_initializer)) __attribute__((unavailable));
@property (class, readonly, getter=companion) SharedKeyboardTextSizePresetCompanion *companion __attribute__((swift_name("companion")));
@property (class, readonly) SharedKeyboardTextSizePreset *default_ __attribute__((swift_name("default_")));
@property (class, readonly) SharedKeyboardTextSizePreset *large __attribute__((swift_name("large")));
@property (class, readonly) SharedKeyboardTextSizePreset *extraLarge __attribute__((swift_name("extraLarge")));
+ (SharedKeyboardKotlinArray<SharedKeyboardTextSizePreset *> *)values __attribute__((swift_name("values()")));
@property (class, readonly) NSArray<SharedKeyboardTextSizePreset *> *entries __attribute__((swift_name("entries")));
@property (readonly) NSString *key __attribute__((swift_name("key")));
@property (readonly) float labelScale __attribute__((swift_name("labelScale")));
@property (readonly) float previewScale __attribute__((swift_name("previewScale")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("TextSizePreset.Companion")))
@interface SharedKeyboardTextSizePresetCompanion : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardTextSizePresetCompanion *shared __attribute__((swift_name("shared")));
- (SharedKeyboardTextSizePreset *)fromKeyKey:(NSString * _Nullable)key __attribute__((swift_name("fromKey(key:)")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("UtilitySwipe")))
@interface SharedKeyboardUtilitySwipe : SharedKeyboardBase
- (instancetype)initWithDirection:(NSString *)direction action:(NSString *)action __attribute__((swift_name("init(direction:action:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardUtilitySwipe *)doCopyDirection:(NSString *)direction action:(NSString *)action __attribute__((swift_name("doCopy(direction:action:)")));
- (BOOL)isEqual:(id _Nullable)other __attribute__((swift_name("isEqual(_:)")));
- (NSUInteger)hash __attribute__((swift_name("hash()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) NSString *action __attribute__((swift_name("action")));
@property (readonly) NSString *direction __attribute__((swift_name("direction")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("WordBlocklist")))
@interface SharedKeyboardWordBlocklist : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)wordBlocklist __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardWordBlocklist *shared __attribute__((swift_name("shared")));
- (NSString * _Nullable)normalizeWord:(NSString *)word __attribute__((swift_name("normalize(word:)")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("WordPredictionEngine")))
@interface SharedKeyboardWordPredictionEngine : SharedKeyboardBase
- (instancetype)init __attribute__((swift_name("init()"))) __attribute__((objc_designated_initializer));
+ (instancetype)new __attribute__((availability(swift, unavailable, message="use object initializers instead")));
@property (class, readonly, getter=companion) SharedKeyboardWordPredictionEngineCompanion *companion __attribute__((swift_name("companion")));
- (void)addUserWordWord:(NSString *)word count:(int32_t)count __attribute__((swift_name("addUserWord(word:count:)")));
- (BOOL)containsWord:(NSString *)word __attribute__((swift_name("contains(word:)")));
- (NSString *)elisionBeforeWord:(NSString *)word __attribute__((swift_name("elisionBefore(word:)")));
- (NSString *)exportLearnedProfile __attribute__((swift_name("exportLearnedProfile()")));
- (NSArray<NSString *> *)getCompletionsPrefix:(NSString *)prefix limit:(int32_t)limit previousWord:(NSString *)previousWord __attribute__((swift_name("getCompletions(prefix:limit:previousWord:)")));
- (NSArray<NSString *> *)getCorrectionsWord:(NSString *)word limit:(int32_t)limit maxDistance:(int32_t)maxDistance previousWord:(NSString *)previousWord __attribute__((swift_name("getCorrections(word:limit:maxDistance:previousWord:)")));
- (NSArray<NSString *> *)getDefaultSuggestionsLimit:(int32_t)limit __attribute__((swift_name("getDefaultSuggestions(limit:)")));
- (NSArray<NSString *> *)getNextWordSuggestionsPreviousWord:(NSString *)previousWord limit:(int32_t)limit isSentenceStart:(BOOL)isSentenceStart __attribute__((swift_name("getNextWordSuggestions(previousWord:limit:isSentenceStart:)")));
- (NSArray<NSString *> *)getSuggestionsCurrentWord:(NSString *)currentWord limit:(int32_t)limit previousWord:(NSString *)previousWord __attribute__((swift_name("getSuggestions(currentWord:limit:previousWord:)")));
- (void)importLearnedProfileSerializedProfile:(NSString *)serializedProfile __attribute__((swift_name("importLearnedProfile(serializedProfile:)")));
- (void)insertWord:(NSString *)word frequency:(int32_t)frequency __attribute__((swift_name("insert(word:frequency:)")));
- (void)insertBigramWord:(NSString *)word nextWord:(NSString *)nextWord frequency:(int32_t)frequency __attribute__((swift_name("insertBigram(word:nextWord:frequency:)")));
- (BOOL)isElisionWord:(NSString *)word __attribute__((swift_name("isElision(word:)")));
- (void)learnBigramPreviousWord:(NSString *)previousWord nextWord:(NSString *)nextWord count:(int32_t)count __attribute__((swift_name("learnBigram(previousWord:nextWord:count:)")));
- (void)learnWordWord:(NSString *)word count:(int32_t)count userAdded:(BOOL)userAdded __attribute__((swift_name("learnWord(word:count:userAdded:)")));
- (void)setBlockedWordsWords:(NSSet<NSString *> *)words __attribute__((swift_name("setBlockedWords(words:)")));
- (void)setPredictionDomainDomain:(SharedKeyboardPredictionDomain *)domain __attribute__((swift_name("setPredictionDomain(domain:)")));
- (NSString *)withoutElisionWord:(NSString *)word __attribute__((swift_name("withoutElision(word:)")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("WordPredictionEngine.Companion")))
@interface SharedKeyboardWordPredictionEngineCompanion : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardWordPredictionEngineCompanion *shared __attribute__((swift_name("shared")));
- (SharedKeyboardWordPredictionEngine *)createWithDefaultDictionaryLanguage:(SharedKeyboardKeyboardLanguage *)language __attribute__((swift_name("createWithDefaultDictionary(language:)")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("PhotoBlurKt")))
@interface SharedKeyboardPhotoBlurKt : SharedKeyboardBase
+ (void)blurPhotoPixels:(SharedKeyboardKotlinIntArray *)pixels width:(int32_t)width height:(int32_t)height sigma:(float)sigma __attribute__((swift_name("blurPhoto(pixels:width:height:sigma:)")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("Platform_iosKt")))
@interface SharedKeyboardPlatform_iosKt : SharedKeyboardBase
+ (id<SharedKeyboardPlatform>)getPlatform __attribute__((swift_name("getPlatform()")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("WholeCharacterKt")))
@interface SharedKeyboardWholeCharacterKt : SharedKeyboardBase
+ (NSString *)firstWholeCharacterText:(NSString *)text __attribute__((swift_name("firstWholeCharacter(text:)")));
+ (NSString *)replacedCharacterOld:(NSString *)old typed:(NSString *)typed __attribute__((swift_name("replacedCharacter(old:typed:)")));
@end

__attribute__((swift_name("Kotlinx_coroutines_coreFlow")))
@protocol SharedKeyboardKotlinx_coroutines_coreFlow
@required

/**
 * @note This method converts instances of CancellationException to errors.
 * Other uncaught Kotlin exceptions are fatal.
*/
- (void)collectCollector:(id<SharedKeyboardKotlinx_coroutines_coreFlowCollector>)collector completionHandler:(void (^)(NSError * _Nullable))completionHandler __attribute__((swift_name("collect(collector:completionHandler:)")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("KotlinEnumCompanion")))
@interface SharedKeyboardKotlinEnumCompanion : SharedKeyboardBase
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
+ (instancetype)companion __attribute__((swift_name("init()")));
@property (class, readonly, getter=shared) SharedKeyboardKotlinEnumCompanion *shared __attribute__((swift_name("shared")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("KotlinArray")))
@interface SharedKeyboardKotlinArray<T> : SharedKeyboardBase
+ (instancetype)arrayWithSize:(int32_t)size init:(T _Nullable (^)(SharedKeyboardInt *))init __attribute__((swift_name("init(size:init:)")));
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (T _Nullable)getIndex:(int32_t)index __attribute__((swift_name("get(index:)")));
- (id<SharedKeyboardKotlinIterator>)iterator __attribute__((swift_name("iterator()")));
- (void)setIndex:(int32_t)index value:(T _Nullable)value __attribute__((swift_name("set(index:value:)")));
@property (readonly) int32_t size __attribute__((swift_name("size")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("KotlinPair")))
@interface SharedKeyboardKotlinPair<__covariant A, __covariant B> : SharedKeyboardBase
- (instancetype)initWithFirst:(A _Nullable)first second:(B _Nullable)second __attribute__((swift_name("init(first:second:)"))) __attribute__((objc_designated_initializer));
- (SharedKeyboardKotlinPair<A, B> *)doCopyFirst:(A _Nullable)first second:(B _Nullable)second __attribute__((swift_name("doCopy(first:second:)")));
- (BOOL)equalsOther:(id _Nullable)other __attribute__((swift_name("equals(other:)")));
- (int32_t)hashCode __attribute__((swift_name("hashCode()")));
- (NSString *)toString __attribute__((swift_name("toString()")));
@property (readonly) A _Nullable first __attribute__((swift_name("first")));
@property (readonly) B _Nullable second __attribute__((swift_name("second")));
@end

__attribute__((swift_name("Kotlinx_coroutines_coreCoroutineScope")))
@protocol SharedKeyboardKotlinx_coroutines_coreCoroutineScope
@required
@property (readonly) id<SharedKeyboardKotlinCoroutineContext> coroutineContext __attribute__((swift_name("coroutineContext")));
@end


/**
 * @note annotations
 *   kotlin.SinceKotlin(version="1.9")
*/
__attribute__((swift_name("KotlinTimeSource")))
@protocol SharedKeyboardKotlinTimeSource
@required
- (id<SharedKeyboardKotlinTimeMark>)markNow __attribute__((swift_name("markNow()")));
@end

__attribute__((objc_subclassing_restricted))
__attribute__((swift_name("KotlinIntArray")))
@interface SharedKeyboardKotlinIntArray : SharedKeyboardBase
+ (instancetype)arrayWithSize:(int32_t)size __attribute__((swift_name("init(size:)")));
+ (instancetype)arrayWithSize:(int32_t)size init:(SharedKeyboardInt *(^)(SharedKeyboardInt *))init __attribute__((swift_name("init(size:init:)")));
+ (instancetype)alloc __attribute__((unavailable));
+ (instancetype)allocWithZone:(struct _NSZone *)zone __attribute__((unavailable));
- (int32_t)getIndex:(int32_t)index __attribute__((swift_name("get(index:)")));
- (SharedKeyboardKotlinIntIterator *)iterator __attribute__((swift_name("iterator()")));
- (void)setIndex:(int32_t)index value:(int32_t)value __attribute__((swift_name("set(index:value:)")));
@property (readonly) int32_t size __attribute__((swift_name("size")));
@end

__attribute__((swift_name("KotlinThrowable")))
@interface SharedKeyboardKotlinThrowable : SharedKeyboardBase
- (instancetype)init __attribute__((swift_name("init()"))) __attribute__((objc_designated_initializer));
+ (instancetype)new __attribute__((availability(swift, unavailable, message="use object initializers instead")));
- (instancetype)initWithMessage:(NSString * _Nullable)message __attribute__((swift_name("init(message:)"))) __attribute__((objc_designated_initializer));
- (instancetype)initWithCause:(SharedKeyboardKotlinThrowable * _Nullable)cause __attribute__((swift_name("init(cause:)"))) __attribute__((objc_designated_initializer));
- (instancetype)initWithMessage:(NSString * _Nullable)message cause:(SharedKeyboardKotlinThrowable * _Nullable)cause __attribute__((swift_name("init(message:cause:)"))) __attribute__((objc_designated_initializer));

/**
 * @note annotations
 *   kotlin.experimental.ExperimentalNativeApi
*/
- (SharedKeyboardKotlinArray<NSString *> *)getStackTrace __attribute__((swift_name("getStackTrace()")));
- (void)printStackTrace __attribute__((swift_name("printStackTrace()")));
- (NSString *)description __attribute__((swift_name("description()")));
@property (readonly) SharedKeyboardKotlinThrowable * _Nullable cause __attribute__((swift_name("cause")));
@property (readonly) NSString * _Nullable message __attribute__((swift_name("message")));
- (NSError *)asError __attribute__((swift_name("asError()")));
@end

__attribute__((swift_name("KotlinException")))
@interface SharedKeyboardKotlinException : SharedKeyboardKotlinThrowable
- (instancetype)init __attribute__((swift_name("init()"))) __attribute__((objc_designated_initializer));
+ (instancetype)new __attribute__((availability(swift, unavailable, message="use object initializers instead")));
- (instancetype)initWithMessage:(NSString * _Nullable)message __attribute__((swift_name("init(message:)"))) __attribute__((objc_designated_initializer));
- (instancetype)initWithCause:(SharedKeyboardKotlinThrowable * _Nullable)cause __attribute__((swift_name("init(cause:)"))) __attribute__((objc_designated_initializer));
- (instancetype)initWithMessage:(NSString * _Nullable)message cause:(SharedKeyboardKotlinThrowable * _Nullable)cause __attribute__((swift_name("init(message:cause:)"))) __attribute__((objc_designated_initializer));
@end

__attribute__((swift_name("KotlinRuntimeException")))
@interface SharedKeyboardKotlinRuntimeException : SharedKeyboardKotlinException
- (instancetype)init __attribute__((swift_name("init()"))) __attribute__((objc_designated_initializer));
+ (instancetype)new __attribute__((availability(swift, unavailable, message="use object initializers instead")));
- (instancetype)initWithMessage:(NSString * _Nullable)message __attribute__((swift_name("init(message:)"))) __attribute__((objc_designated_initializer));
- (instancetype)initWithCause:(SharedKeyboardKotlinThrowable * _Nullable)cause __attribute__((swift_name("init(cause:)"))) __attribute__((objc_designated_initializer));
- (instancetype)initWithMessage:(NSString * _Nullable)message cause:(SharedKeyboardKotlinThrowable * _Nullable)cause __attribute__((swift_name("init(message:cause:)"))) __attribute__((objc_designated_initializer));
@end

__attribute__((swift_name("KotlinIllegalStateException")))
@interface SharedKeyboardKotlinIllegalStateException : SharedKeyboardKotlinRuntimeException
- (instancetype)init __attribute__((swift_name("init()"))) __attribute__((objc_designated_initializer));
+ (instancetype)new __attribute__((availability(swift, unavailable, message="use object initializers instead")));
- (instancetype)initWithMessage:(NSString * _Nullable)message __attribute__((swift_name("init(message:)"))) __attribute__((objc_designated_initializer));
- (instancetype)initWithCause:(SharedKeyboardKotlinThrowable * _Nullable)cause __attribute__((swift_name("init(cause:)"))) __attribute__((objc_designated_initializer));
- (instancetype)initWithMessage:(NSString * _Nullable)message cause:(SharedKeyboardKotlinThrowable * _Nullable)cause __attribute__((swift_name("init(message:cause:)"))) __attribute__((objc_designated_initializer));
@end


/**
 * @note annotations
 *   kotlin.SinceKotlin(version="1.4")
*/
__attribute__((swift_name("KotlinCancellationException")))
@interface SharedKeyboardKotlinCancellationException : SharedKeyboardKotlinIllegalStateException
- (instancetype)init __attribute__((swift_name("init()"))) __attribute__((objc_designated_initializer));
+ (instancetype)new __attribute__((availability(swift, unavailable, message="use object initializers instead")));
- (instancetype)initWithMessage:(NSString * _Nullable)message __attribute__((swift_name("init(message:)"))) __attribute__((objc_designated_initializer));
- (instancetype)initWithCause:(SharedKeyboardKotlinThrowable * _Nullable)cause __attribute__((swift_name("init(cause:)"))) __attribute__((objc_designated_initializer));
- (instancetype)initWithMessage:(NSString * _Nullable)message cause:(SharedKeyboardKotlinThrowable * _Nullable)cause __attribute__((swift_name("init(message:cause:)"))) __attribute__((objc_designated_initializer));
@end

__attribute__((swift_name("Kotlinx_coroutines_coreFlowCollector")))
@protocol SharedKeyboardKotlinx_coroutines_coreFlowCollector
@required

/**
 * @note This method converts instances of CancellationException to errors.
 * Other uncaught Kotlin exceptions are fatal.
*/
- (void)emitValue:(id _Nullable)value completionHandler:(void (^)(NSError * _Nullable))completionHandler __attribute__((swift_name("emit(value:completionHandler:)")));
@end

__attribute__((swift_name("KotlinIterator")))
@protocol SharedKeyboardKotlinIterator
@required
- (BOOL)hasNext __attribute__((swift_name("hasNext()")));
- (id _Nullable)next __attribute__((swift_name("next()")));
@end


/**
 * @note annotations
 *   kotlin.SinceKotlin(version="1.3")
*/
__attribute__((swift_name("KotlinCoroutineContext")))
@protocol SharedKeyboardKotlinCoroutineContext
@required
- (id _Nullable)foldInitial:(id _Nullable)initial operation:(id _Nullable (^)(id _Nullable, id<SharedKeyboardKotlinCoroutineContextElement>))operation __attribute__((swift_name("fold(initial:operation:)")));
- (id<SharedKeyboardKotlinCoroutineContextElement> _Nullable)getKey:(id<SharedKeyboardKotlinCoroutineContextKey>)key __attribute__((swift_name("get(key:)")));
- (id<SharedKeyboardKotlinCoroutineContext>)minusKeyKey:(id<SharedKeyboardKotlinCoroutineContextKey>)key __attribute__((swift_name("minusKey(key:)")));
- (id<SharedKeyboardKotlinCoroutineContext>)plusContext:(id<SharedKeyboardKotlinCoroutineContext>)context __attribute__((swift_name("plus(context:)")));
@end


/**
 * @note annotations
 *   kotlin.SinceKotlin(version="1.9")
*/
__attribute__((swift_name("KotlinTimeMark")))
@protocol SharedKeyboardKotlinTimeMark
@required
- (int64_t)elapsedNow __attribute__((swift_name("elapsedNow()")));
- (BOOL)hasNotPassedNow __attribute__((swift_name("hasNotPassedNow()")));
- (BOOL)hasPassedNow __attribute__((swift_name("hasPassedNow()")));
- (id<SharedKeyboardKotlinTimeMark>)minusDuration:(int64_t)duration __attribute__((swift_name("minus(duration:)")));
- (id<SharedKeyboardKotlinTimeMark>)plusDuration:(int64_t)duration __attribute__((swift_name("plus(duration:)")));
@end

__attribute__((swift_name("KotlinIntIterator")))
@interface SharedKeyboardKotlinIntIterator : SharedKeyboardBase <SharedKeyboardKotlinIterator>
- (instancetype)init __attribute__((swift_name("init()"))) __attribute__((objc_designated_initializer));
+ (instancetype)new __attribute__((availability(swift, unavailable, message="use object initializers instead")));
- (SharedKeyboardInt *)next __attribute__((swift_name("next()")));
- (int32_t)nextInt __attribute__((swift_name("nextInt()")));
@end

__attribute__((swift_name("KotlinCoroutineContextElement")))
@protocol SharedKeyboardKotlinCoroutineContextElement <SharedKeyboardKotlinCoroutineContext>
@required
@property (readonly) id<SharedKeyboardKotlinCoroutineContextKey> key __attribute__((swift_name("key")));
@end

__attribute__((swift_name("KotlinCoroutineContextKey")))
@protocol SharedKeyboardKotlinCoroutineContextKey
@required
@end

#pragma pop_macro("_Nullable_result")
#pragma clang diagnostic pop
NS_ASSUME_NONNULL_END
