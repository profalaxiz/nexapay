# NexaPay

An Android digital wallet and mobile payment application built with Kotlin and Jetpack Compose.

NexaPay was developed as a semester project for the mobile programming course at university. The idea was to build a mobile application that combines everyday payments, personal finance management and social features while applying the Android development concepts studied during the course.

**Latest release:** [NexaPay v3.0](https://github.com/profalaxiz/nexapay/releases/tag/v3.0.0)

[Download APK](https://github.com/profalaxiz/nexapay/releases/download/v3.0.0/NexaPay-v3.0.apk)

## Features

### Wallet and Payments
- Send and receive money
- Top up wallet balance
- Generate and scan payment QR codes
- Manage sample bank accounts and cards
- View transaction history and share receipts

### Services
- Mobile recharge
- Utility bill payments
- Event ticket booking
- Gift card purchases

### Personal Finance
- Savings goals
- Subscription management
- Bill splitting
- Spending analytics
- Rewards and points

### Social Features
- Send and manage friend requests
- Private messaging
- Unread message and friend request badges
- Gift envelopes with an animated opening experience

### Administration
- View customer accounts and transactions
- Suspend and reactivate customer accounts

## Tech Stack

| Technology | Purpose |
|---|---|
| Kotlin | Application logic |
| Jetpack Compose | User interface |
| Material 3 | UI components and styling |
| SharedPreferences | Local data storage |
| Gradle | Build and dependency management |
| JUnit | Unit testing |
| Git | Version control |

## Android Concepts

The project covers several concepts studied during the Mobile Programming course:

- Activities and activity lifecycle
- Explicit and implicit intents
- Bound Android services
- System notifications
- Event handling
- Dialogs and navigation
- Persistent data storage
- Camera and QR code scanning
- UI animations

## Screenshots

### Main Interface

<p align="center">
  <img src="screenshots/01-login.png" width="23%" alt="Login">
  <img src="screenshots/02-home.png" width="23%" alt="Home">
  <img src="screenshots/03-services.png" width="23%" alt="Services">
  <img src="screenshots/04-wallet.png" width="23%" alt="Wallet">
</p>

### Payments and Transactions

<p align="center">
  <img src="screenshots/05-qr.png" width="30%" alt="QR Payment">
  <img src="screenshots/07-receipt.png" width="30%" alt="Receipt">
</p>

<p align="center">
  <img src="screenshots/06-voucher.png" width="45%" alt="Voucher">
</p>

<p align="center">
  <img src="screenshots/08-share.png" width="40%" alt="Receipt Sharing">
</p>

### Social Features

<p align="center">
  <img src="screenshots/11-gift.png" width="30%" alt="Gift Envelope">
  <img src="screenshots/12-friends.png" width="30%" alt="Friends">
  <img src="screenshots/13-chat.png" width="30%" alt="Messaging">
</p>

### Additional Features

<p align="center">
  <img src="screenshots/10-summary.png" width="30%" alt="Wallet Summary">
  <img src="screenshots/14-methods.png" width="30%" alt="Payment Methods">
  <img src="screenshots/15-admin.png" width="30%" alt="Administration">
</p>

<p align="center">
  <img src="screenshots/09-notification.png" width="45%" alt="Notifications">
</p>

## Project Structure

```text
nexapay/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/nexapay/app/
│   │   │   ├── res/
│   │   │   └── AndroidManifest.xml
│   │   └── test/
│   └── build.gradle.kts
├── gradle/
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

## Getting Started

### Requirements

- Android Studio
- Android SDK 35
- JDK 17
- Android device or emulator (API 26 or later)

### Installation

1. Clone the repository:

   ```bash
   git clone https://github.com/profalaxiz/nexapay.git
   ```

2. Open the project in Android Studio.
3. Wait for Gradle synchronization to finish.
4. Select an emulator or connected Android device.
5. Build and run the application.

## Testing

The application was manually tested on a Pixel 7 emulator. Automated unit tests were also implemented to check the main application logic, including transactions, account management, friendships, messaging and payment methods.

Final unit test results: **11 passed, 0 failed.**
<p align="center">
  <img src="screenshots/16-tests.png" width="90%" alt="Unit Test Results">
</p>

To run the unit tests on Windows:

```bash
.\gradlew.bat testDebugUnitTest
```

To build the APK:

```bash
.\gradlew.bat assembleDebug
```

## Version History

| Version | Description |
|---|---|
| 1.0 | Working baseline with core wallet and payment features |
| 2.0 | System notifications, receipt activity, sharing intents and bound Android service |
| 3.0 | Interface improvements, gift animation, friend requests, messaging and payment method management |

## Current Limitations

NexaPay is an educational project that operates locally using virtual money. It is not connected to real banks or payment providers. Messages and account data are stored on the device.

## Future Improvements

- Backend and database integration
- Real-time messaging across devices
- Customizable payment methods
- Improved authentication and security
- Payment provider sandbox integration
- Automatic subscription payments

