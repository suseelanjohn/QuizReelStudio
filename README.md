# QuizReel Studio 2.0
Native Android Kotlin project. Upload repository contents including `.github` and run Build Android APK in Actions. Java 17, Gradle 8.9, SDK 35. Existing question bank remains compatible when installed as an update with the same signing key.

## Workflow
Bank → select questions → Studio → generate. Settings stores orientation, duration, narration and branding. Templates has previews for all three aspect ratios and four scene stages. Tablet widths of 700dp and above use a navigation rail and two-column editor. Library displays thumbnails for exports made by this version, with external playback and sharing. Older exports remain in Movies/QuizReelStudio. Removing a history entry does not delete the actual video.

## Renderer
Replaces flexible YUV byte-buffer input with Canvas bitmap → OpenGL texture → EGL recordable MediaCodec input surface, explicit presentation timestamps, AVC + AAC muxing. Checks video sample count, dimensions, decodability and nonuniform sampled frame before publishing. This is not a guarantee of compatibility on every device.

## Testing
CI runs assembleDebug and lintDebug. Local Android SDK is unavailable; compilation and device testing are pending. Test a single question in each orientation with and without narration, verify playback and thumbnails, then test multiple questions and rotation. Keep app open during rendering. Template preview is scene-based, not full motion playback. Voice availability depends on installed TTS engine. No background render service or cloud dependencies.
