# Divya Kathalu Android

## Local checks

Use JDK 21, Android SDK 36.1, and the included Gradle wrapper. Run the following from the repository root on Windows.

```
gradlew.bat testDebugUnitTest assembleDebug
```

On Linux or macOS use ./gradlew. The Firebase configuration is optional for local email registration, local stories, and music. Google sign-in, cloud synchronization and AI require the project owner's Firebase configuration. Do not commit local credentials or signing keys.

For the separate Firestore test suite run npm ci, start a local Firestore emulator on 127.0.0.1 port 8085, then run npm test. This suite uses its own test project.

## Content

- Signed-out users go to login after splash and session restoration. A valid remembered session opens the main app.
- The story reader uses the episode order across the whole story. Parts one and two are free. Part three and later require an active monthly subscription. A new chapter does not restart the free allowance.
- Short stories are partitioned along existing paragraph boundaries. Original chapter order, first episode IDs, text, and final morals are retained. The separate animated scenes, songs and temple features are outside this reading plan.
- Story audio uses device speech synthesis. All 179 parts include offline Telugu speech synthesized locally with eSpeak NG. A supported device voice takes priority. Regenerate bundled audio after changing story contents or part order. English narration uses available English text and a compatible voice. Otherwise playback falls back to Telugu. This build does not include human recordings for the stories.
- The eighteen music files are extended arrangements of the supplied clips. No new vocals were recorded. Confirm redistribution rights before publishing.

## Monthly plan and launch checks

1. Use the existing application ID com.aistudio.divyakathalu.kthlvm. In Play Console create subscription divyakatha_premium_monthly with one active, auto-renewing, one-month base plan. Set regions and pricing there. The app displays the price returned by Play.
2. Use an internal testing track and a Play license tester. Check purchase, pending payment, cancellation, renewal, expiration, restore, account switching, and loss of connection. A sideloaded debug APK without a configured Play account is insufficient for these checks.
3. This implementation uses the Play Billing client to query purchases and acknowledge matching purchases. Local email accounts use device-local IDs. A reinstall or a different phone can create a different ID. Before selling, use stable server identities, verify purchases on a trusted backend, and synchronize renewals and revocations. The text is bundled with the app. For production, deliver paid content from an entitlement-aware backend.
4. Test speech, headphones, media controls, background playback, offline behavior and accessibility on representative physical devices. Sign a release with the owner-controlled signing key only after those checks.
