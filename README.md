# NexaPay — Android digital wallet

An original, self-contained Android Studio student prototype for digital payments and lifestyle services. All credits, products, tickets, vouchers and transactions are fictional. No real banking credentials, Firebase project or cloud account is needed to launch it.

## 1. Open in Android Studio (Windows)

1. Extract the whole ZIP to a normal writable folder, for example `C:\AndroidProjects\NexaPay`. Do not open files directly from the ZIP viewer.
2. Launch Android Studio. Choose **Open** (or **File > Open** if a project is already open).
3. Select the extracted `NexaPay` folder that contains `settings.gradle.kts`, `gradlew.bat`, and the `app` directory. Do not select `app` alone.
4. Accept **Trust Project** if prompted. Wait for indexing and Gradle synchronization. The first synchronization downloads Android/Compose libraries and can take several minutes; Internet access to Google Maven, Maven Central, Gradle distributions and the Gradle Plugin Portal is needed.
5. Go to **File > Settings > Build, Execution, Deployment > Build Tools > Gradle**. Set Gradle JDK to an installed JDK 17 or 21, such as Android Studio's Embedded JDK (if it is 17 or 21). Use the included Gradle wrapper.
6. Open **Tools > SDK Manager**. Under SDK Platforms select **Android 15 (API 35)**. Under SDK Tools install **Android SDK Build-Tools 35** (and 34 if Gradle asks), **Android SDK Platform-Tools** and **Android Emulator**. Apply the changes and accept any SDK licenses. Complete this if sync reports a missing platform even if your emulator is already newer.
7. In **Device Manager**, start your existing Pixel 7 virtual device (any Android API 26 or newer). In the Android Studio device dropdown select that Pixel 7 and the `app` run configuration.
8. Click the green **Run ▶** button (Shift+F10 on Windows). Wait for the build, installation and app startup. No `google-services.json` is needed.
9. Choose **Demo user** on the login screen, or sign in with the credentials below. The login screen has a separate admin demo shortcut.

### Command line (optional)

In PowerShell from the project folder:

```powershell
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
.\gradlew.bat installDebug
```

Keep the Pixel 7 emulator running for `installDebug`. The debug APK will be produced at `app\build\outputs\apk\debug\app-debug.apk`. Use `./gradlew` on macOS/Linux. Android Studio creates `local.properties` for your SDK; do not copy it to another machine. If using a terminal without opening Android Studio first, set `ANDROID_HOME` or create a local `local.properties` pointing at your Android SDK.

## 2. Demo accounts

| Account | Email | Password | Initial balance |
| --- | --- | --- | --- |
| Alex | alex@nexapay.demo | Demo1234 | $1,250.00 |
| Sam | sam@nexapay.demo | Demo1234 | $250.00 |
| Administrator | admin@nexapay.demo | Demo1234 | Admin only |

You can register a new account with a fictional email and a password of at least eight characters. Newly registered demo wallets start at zero. Don't enter a real financial password or real card details. The demo shortcuts are intentionally not production authentication.

## 3. Feature walkthrough

1. **Login & registration:** create a new test account or use the Alex demo shortcut. Sign out from Profile to switch accounts.
2. **Digital wallet:** open Wallet and inspect balance, transaction history and quick actions.
3. **Top-up:** select Top up, enter a fictional amount such as $100, confirm. The test credit increases your balance and creates a record.
4. **Send money:** transfer $20 to `sam@nexapay.demo`. The sender decreases by $20 and Sam increases by $20. Sign out, sign in as Sam, and check the balance and receipt.
5. **Receive/QR:** open Receive to see an encoded personal QR. For a single-emulator demonstration, sign in as Sam, display the QR and save a screenshot; display that screenshot on another physical screen or print it. Sign out and sign in as Alex on the same installation, then scan the screenshot with the configured emulator camera. Alternatively, use the QR screen's manual recipient fallback. Both accounts must exist in the same local dataset for payment to resolve. The camera scanner uses ZXing; grant camera permission when asked. This prototype deliberately does not synchronize two independent installations.
6. **Transaction history:** search/filter a customer's records and open simulated service receipts. Credits are positive, payments are negative.
7. **Mobile recharge:** choose a fictional provider/plan, enter a sample phone number and confirm with wallet credits.
8. **Utility bills:** choose a bill type, enter an account reference/amount, confirm.
9. **Split bill:** create a $30 bill with Sam as the other participant. Each share is $15. Sign into Sam and pay the pending request. The creator receives the requested share. The creator is assumed to have paid the original bill, which is not charged again.
10. **Saving goals:** create a $500 goal, add $50, then optionally withdraw. The contribution reserves wallet funds and the withdrawal restores them.
11. **Spending analytics:** inspect actual local transaction categories, and change the available time filter. Internal savings moves are not consumption.
12. **Rewards & cashback:** eligible purchases add one point per whole demo dollar; redeem multiples of 100 points for $1 per 100 points.
13. **Event booking:** select a fictional event and quantity. Review the issued demo ticket and QR code. There is no event inventory, venue integration or QR admission validation.
14. **Gift cards:** purchase a fictional digital gift card and inspect the simulated redemption code. Codes have no external value.
15. **Subscription manager:** add a subscription with a future due date and use manual Pay to simulate a renewal; the next date advances one month. There are no background automatic charges.
16. **Digital gift envelopes:** send a test gift to Sam with a message. The amount is reserved from Alex. Switch to Sam and claim it, or Alex can cancel an unclaimed gift. A gift can only be claimed/cancelled once.
17. **Admin dashboard:** sign out and enter the admin demo. View user accounts, ledger and service orders, suspend/reactivate customers. The demo does not provide catalogue editing, reward-rule editing or real risk monitoring.

## 4. Project structure

```text
NexaPay/
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/nexapay/app/
│       │   │   ├── MainActivity.kt      # Activity entry point
│       │   │   ├── ShellTheme.kt       # Material3 design system
│       │   │   ├── Shell.kt            # Login, dashboard, navigation, profile
│       │   │   ├── AppStore.kt         # Local data, ledger, validation and auth
│       │   │   ├── WalletServices.kt   # Wallet, QR, transfers, services
│       │   │   └── Extras.kt           # Advanced features and admin
│       │   └── res/                    # App icon and Android theme
│       └── test/                         # Wallet and account domain unit tests
├── gradle/wrapper/                      # Official Gradle wrapper
├── build.gradle.kts
├── gradle.properties
├── settings.gradle.kts
├── gradlew / gradlew.bat
└── README.md
```

Architecture: Kotlin, Jetpack Compose and Material3, reactive `AppStore` state, SharedPreferences JSON snapshot for single-device persistence, ZXing Android Embedded for QR scanning/generation. AGP 8.7.3, Gradle 8.9, Kotlin 2.0.21, compileSdk/targetSdk 35, minSdk 26. Java 17 bytecode target.

## 5. Data and security scope

The app stores its demo state privately on the device. Amounts use integer cents. Each mutation saves one updated snapshot, checks balance and account state, and records wallet movement where appropriate. Passwords are salted PBKDF2 hashes; this is still an offline educational implementation, not a secure payment service. No real financial APIs or bank/card details are used. The demo administrator and demo shortcuts intentionally allow local access for a presentation.

This project is not a deployed fintech platform or a production-ready security architecture. Storage is not a server-authoritative ledger, data remains local to one installation, QR requests do not cross-synchronize, users can reset or alter a modified build, account access is offline, gift expiry and background renewals are not scheduled, and transaction history is not a compliance ledger. For real multi-device use, replace `AppStore` with server-side authenticated APIs, transactional database persistence, backend permissions, secure session/authentication, idempotency, payment-provider sandbox integration and independent security/compliance review. Do not connect this demo to real money.

## 6. Test or reset

Run `testDebugUnitTest` in Android Studio's Gradle pane or use the command above. Tests cover money parser, account registration/login, top-up, balance checks, transfer conservation, saving goals, split requests, gift claim, service/reward and subscription actions, and authorization. The Android emulator is needed for a UI/camera smoke test; tests cover domain rules only.

Reset the demonstration: open the emulator's Android **Settings > Apps > NexaPay > Storage & cache > Clear storage**. This erases all local accounts and activity and recreates the seeded demo data on next launch. This is destructive to demo data; it does not erase any other app.

## 7. Troubleshooting

- **SDK location not found:** use Android Studio SDK Manager, then reopen the project; let it create `local.properties`.
- **Gradle JDK unsupported / Java error:** set the Gradle JDK to JDK 17 or 21. Do not use JDK 25 with this Gradle wrapper.
- **Could not resolve dependencies:** confirm Internet access to official repositories, go online if Gradle offline mode is selected, disable stale proxy settings, then sync again. The archive does not include the large Gradle distribution or Maven caches.
- **Android SDK 35 missing:** install Android 15 (API 35) under SDK Platforms even if the emulator uses another version.
- **No device found:** start Pixel 7 in Device Manager, wait for its home screen, and select it in the toolbar.
- **Camera cannot scan:** grant camera permission, configure a virtual/webcam camera in your AVD settings, or use the manual recipient field. A second app installation has a separate local dataset.
- **App not refreshed:** click Run again. Clear app storage only if you want a fresh demo.

## 8. Verification status at delivery

- All six production Kotlin source files compiled successfully with Kotlin 2.0.21 and the actual Compose compiler plugin, Android API 35, the matching Compose libraries and ZXing. Compiler warnings were limited to deprecated directional icon APIs.
- All eight included JUnit domain tests passed independently using the real Compose runtime (not stubbed business logic). Four additional external checks also passed for JSON state round-trip, exact gift cancellation, invalid operations leaving balances unchanged, and persistence failure leaving the observable state unchanged. Actual device SharedPreferences behavior still requires an emulator test.
- The app's own Android resources compiled and linked with AAPT2 against API 35.
- The complete Gradle dependency download and APK packaging were not finished in the verification environment; no APK is included. The app has not been launched on a Pixel 7 emulator here. Use the run instructions above to build and launch on your machine.
