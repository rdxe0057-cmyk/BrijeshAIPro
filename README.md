# Brijesh AI Pro — Android Studio project

A starter Android app with provider selection and API-key settings for OpenAI ChatGPT, Anthropic Claude, and Google Gemini.

## Build the APK
1. Install Android Studio (current stable) on a computer.
2. Open this `BrijeshAIPro` folder in Android Studio.
3. Allow Gradle sync and install Android SDK Platform 35 if prompted.
4. Select **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
5. Android Studio will show the generated APK location (usually `app/build/outputs/apk/debug/app-debug.apk`).

## First use
- Choose ChatGPT, Claude, or Gemini.
- Paste the matching API key and tap **SAVE API KEY**.
- Enter a prompt and tap **SEND MESSAGE**.
- Each provider requires its own API key and may require billing/credits.

## Important security notes
- This is a starter/demo client, not a production-hardened app. It stores keys in app-private SharedPreferences, which is not equivalent to hardware-backed secret storage. Do not use it on a shared or rooted device.
- For a public release, route provider calls through your own authenticated backend; never ship a shared API key in an APK. Add rate limits, abuse protection, privacy disclosures, and secure key management.
- Provider model names and API availability can change. Update them against the providers' current documentation before release.
