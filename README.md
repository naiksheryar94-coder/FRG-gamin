# FRG — Native Android starter

A native Kotlin + Jetpack Compose starter inspired by the general category of the supplied reference APK. It is an independent implementation and does not copy proprietary source, assets, branding, or backend services.

## Current build
- Native Android app (Kotlin + Jetpack Compose)
- Home, Games, Wallet and Profile screens
- Local demo credits and sample game-result flow
- No cash deposits, wagering, cash-out, transfers or redemption
- Demo credits are fictional and have no monetary value

## Build APK using GitHub Actions (phone-friendly)
1. Create a new **public or private** GitHub repository named `FRG-Android`.
2. On Android, open the repository in Chrome and choose **Add file → Upload files**.
3. Upload the contents of this project ZIP (extract it first using your file manager; upload the folders/files, not the ZIP itself).
4. Commit the files to the `main` branch.
5. Open the repository's **Actions** tab. The workflow named **Build FRG Android APK** runs automatically.
6. Open the completed workflow run, scroll to **Artifacts**, and download `FRG-debug-apk`.
7. Extract the artifact ZIP and install `app-debug.apk` on your Android phone. Allow installation from your browser/files app if Android asks.

## Local build
Requires JDK 17 and Android SDK 35:
`gradle assembleDebug`
Output: `app/build/outputs/apk/debug/app-debug.apk`

## Backend (Firebase) — next phase
The `backend/` directory contains a Firebase Cloud Functions scaffold and Firestore security rules. Configure Firebase project credentials and deploy only after reviewing the configuration. The Android demo currently runs locally and does not yet authenticate users or sync balances.

## Important
Do not connect this demo to real-money gaming, betting, deposits, withdrawals or cash prizes. Use only non-transferable virtual points. Check applicable laws and platform policies before any public release.
