# Work It 2.9 dependency and privacy review

Reviewed 29 December 2026. This is a source and dependency review. It does not certify an app store verdict or legal compliance.

## Android and web

- Android uses platform APIs and the system WebView. No advertising, payments, third-party analytics, crash reporting or social sign-in SDK is packaged. The release check accepts only INTERNET and VIBRATE. Package installation is handled outside Work It.
- The WebView displays bundled code with file access blocked and network requests restricted to the encrypted sync endpoint. The build pins the inline script by hash. Android checks the fixed GitHub Pages update URL using HTTPS. That host receives normal network metadata. A profile email address is unnecessary.
- The Android voice action opens the installed speech service. Browser dictation uses the browser provider. Either may process speech online. The user starts input explicitly. Supervised guest mode disables dictation. The device-side age affirmation does not verify parental identity.
- The web app uses GitHub Pages and a service worker for app files. Essential local data includes session state, tasks, profile preferences, a device-level storage choice and security events. Optional language persistence is off until selected. Browser data and JSON exports are readable by people with access to the device.
- The Android document picker can give persistent access to a backup document chosen by the user. Unlinking or deleting a workspace stops future saves. Existing copies are outside the app. Encrypted backups use Web Crypto. The linked key is kept locally for automatic writing.
- DM Sans and Montserrat notices are embedded in index.html. The icons and generated avatars are drawn locally. No stock image service is used. This review does not cover rights in user-imported photos.

## Optional Windows desktop build

The initial npm resolution reported 10 affected packages, 3 high and 7 moderate. The new lockfile uses Electron 42.11.18, electron-builder 26.18.0 and Transformers.js 4.4.0 with patched minimatch, semver and tar resolutions. npm audit reported zero known vulnerabilities in the updated dependency tree. The builder and inference package imported in Node 24. The packaged Windows executable and model downloads were not exercised.

The optional desktop assistant downloads Whisper Small and Qwen2.5 from Hugging Face and runs inference locally. The model host receives normal download metadata. Keep model terms under review before redistributing weights. No model weights are included here.

## Release checks

Run npm ci and npm audit on a trusted build machine and review dependency changes before packaging. Use node test.cjs for the local logic suite. Rebuild the mobile files and signed APK before running release.py. Keep signing material private. Do not disable browser or Play Protect checks. For a warning, record the exact wording, file digest, source and platform. Use the relevant provider review process for an incorrect classification.

## Optional cloud access

The web and Android editions use the same HTTPS service on ChatGPT Sites with D1. Each normalized ID supplies a distinct password derivation salt. Web Crypto derives separate access and AES-GCM encryption keys from a PBKDF2-SHA256 result. The service checks a digest of the bearer proof and uses conditional revision updates. Device storage contains a usable session key and readable tasks until sign-out. Use a strong unique password and a trusted device. Local profile recovery does not unlock cloud data. IP and planner request counters use SQL. Google OAuth and Redis are not configured.

## Optional account statistics

No analytics SDK or extra Android permission was added. Only opted-in
cloud accounts send foreground duration samples. The server caps each
sample at 60 seconds and limits credit to elapsed time between updates.
Each sample requires the current account consent revision. IP sharing
uses the network address presented by the hosting provider when available.
Only the latest address is kept. Disabling IP sharing clears it. Opting
out of activity clears all statistics. Account deletion removes the row.
The admin directory requires the server-bound owner proof.
