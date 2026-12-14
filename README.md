# QuizReel Studio
Native Kotlin Android starter with local question bank, English/Tamil device TTS, timed quiz scenes, three themes, branding, multi-question and batch exports, and portrait/landscape/square H.264 + AAC MP4 generation.

## GitHub build
Create an empty repository, extract this ZIP and upload its contents (including `.github`). Alternatively run `git init`, `git add .`, `git commit -m "Initial QuizReel Studio"`, `git branch -M main`, `git remote add origin YOUR_REPO_URL`, `git push -u origin main`. In Actions select Build Android APK, then download the debug artifact from a successful run. No secrets required. Workflow installs Gradle 8.9; no wrapper is bundled. Local builds require JDK 17, Android SDK 35 and Gradle 8.9: `gradle :app:assembleDebug`.

## Usage
Save questions with four choices, correct answer and explanation. Choose formats, mode, narration, duration and theme. Tap Generate MP4 videos and keep the app open. Outputs are saved in Movies/QuizReelStudio. Install offline TTS voices in Android settings if available. The timeline extends for longer narration. Missing explanations are not fabricated.

## Status and limitations
Source implementation only: not compiled or device-tested in the authoring environment. CI is the first build verification. Test on physical devices: flexible YUV encoder support, TTS WAV format, Tamil font rendering, playback, audio sync and long text. Rendering uses CPU pixel conversion and can be slow; keep app foreground. No background music, subtitle files, cover export, CSV/PDF import, full timeline preview, editing saved questions, platform-specific validation, 4K, cloud AI or release signing yet. Basic animated reveal and countdown only; not a fully validated production editor. Long text may clip at minimum font size. Multi-question videos repeat scene hooks/outros and may exceed platform limits. Debug APK is not a Play Store release. No Gradle wrapper binary is supplied.
