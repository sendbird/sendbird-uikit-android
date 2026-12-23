# Sendbird UIKit for Android
![Platform](https://img.shields.io/badge/platform-ANDROID-orange.svg)
![Languages](https://img.shields.io/badge/language-JAVA-orange.svg)

## Introduction

We are introducing a new version of the Sendbird UIKit. Version 3 features a new modular architecture with more granular components that give you enhanced flexibility to customize your web and mobile apps. Check out our [migration guides](/changelogs/MIGRATIONGUIDE_V3.md) and download [our samples](https://github.com/sendbird/sendbird-uikit-android/tree/main/uikit-samples)

Sendbird UIKit for Android is a development kit with an user interface that enables an easy and fast integration of standard chat features into new or existing client apps. This repository houses the UIKit source code in addition to two samples as explained below.

- **uikit** is where you can find the open source code. Check out [UIKit Open Source Guidelines](https://github.com/sendbird/sendbird-uikit-android-sources/blob/main/OPENSOURCE_GUIDELINES.md) for more information regarding our stance on open source.
- **uikit-samples** consists of four use cases of UIKit.
You can navigate to each use case through the four menus that appear when you run it.
  * Basic Usage - A sample that contains the basic usage of UIKit. Please check the [README](uikit-samples/src/main/java/com/sendbird/uikit/samples/basic/README.md) for details.
  * Customizations - Examples that have applied customization to UIKit. Please check the [README](uikit-samples/src/main/java/com/sendbird/uikit/samples/customization/README.md) for details.
  * AI Chatbot: You can chat with the AI Chatbot running on the Sendbird platform.
It is disabled by default, To enable it, please check the [README](uikit-samples/src/main/java/com/sendbird/uikit/samples/aichatbot/README.md) for details.
  * Sendbird Notification: You can try out Sendbird's Notification product in this sample.
    It is disabled by default. To enable it, please check the [README](uikit-samples/src/main/java/com/sendbird/uikit/samples/notification/README.md) for details.
    Caution: This sample is not related to push notifications. It is a demonstration of Sendbird's Notification product.

### More about Sendbird UIKIT for Android

Find out more about Sendbird UIKit for Android at [UIKit for Android doc](https://sendbird.com/docs/uikit/v3/android/overview). If you need any help in resolving any issues or have questions, visit [our community](https://community.sendbird.com).

<br />

## Before getting started

This section shows you the prerequisites you need for testing Sendbird UIKit for Android sample apps.

### Requirements

The minimum requirements for UIKit for Android are:

- Android 5.0 (API level 21) or higher
- Java 8 or higher
- Support androidx only
- Android Gradle plugin 4.0.1 or higher
- Sendbird Chat SDK for Android 4.0.3 and later

### Try the sample app using your data

To try messaging with the shared sample app, sign in as `sample-alice` on one device and `sample-bob` on another. Enter a nickname and leave **Access token** empty. When creating a group channel, you can only select other users listed in `SENDBIRD_SAMPLE_USER_IDS`. Use test data only. Other people can access these accounts and messages.

For your own app, create a test application in the [Sendbird Dashboard](https://dashboard.sendbird.com). Enter your test application ID on the sample selection screen and choose **Basic Usages**.

**Keep sign-in without a token off.** This is the default (**Settings > Application > Security > Access token permission > Deny login**). The sample signs in with a user ID and an access token. Create two test users, `sample-alice` and `sample-bob`, with an access token in a test application:

- **With the dashboard**: open your test application in the [Sendbird Dashboard](https://dashboard.sendbird.com), go to **Users**, create the two users, and issue an access token for each user.
- **With the [Sendbird Client Plugin](https://tools.docs.sendbird.com/plugins/client)** for Claude Code or Codex, [install the plugins and sign in](#build-with-claude-code-or-codex). Replace `YOUR_APP_ID` with your test app ID, then ask the plugin in an interactive session:

  > In test app `YOUR_APP_ID`, create `sample-alice` and `sample-bob`. For existing users, ask before issuing new tokens. Save each access token to a separate private file under `.sendbird-client/sample-users/` and tell me the paths. Keep tokens out of chat and Git. Leave the code and app settings unchanged.

  Confirm the target app before approving. Copy the `access_token` field from each file to the matching device and delete the files after testing.
- **With the [Sendbird CLI](https://tools.docs.sendbird.com/readme/quickstart)** 0.7.0 or later: sign in, and then find the ID of your organization and of your test application. The email address of your Sendbird account must be verified. The CLI requires Node.js 22.23.4+ (22.x) or 24.22.1+ (24.x).

```bash
npm install -g @sendbird/cli@latest

sendbird login
sendbird org list
sendbird app list
```

If you chose the CLI, create only missing users. If a user already exists, use their saved token or issue a new one in the dashboard. Each output path must be new. Replace `YOUR_ORG_ID` and `YOUR_APP_ID` in the next commands. Use a test app. Each command saves the new user’s `access_token` in a private file. Delete the files after testing.

```bash
sendbird chat user create --org-id YOUR_ORG_ID --app-id YOUR_APP_ID --user-id sample-alice --nickname sample-alice --issue-access-token true --secret-output ~/sample-alice.json --yes
sendbird chat user create --org-id YOUR_ORG_ID --app-id YOUR_APP_ID --user-id sample-bob --nickname sample-bob --issue-access-token true --secret-output ~/sample-bob.json --yes
```

Enter one user’s ID, access token, and nickname on the sign-in screen. To chat between the two, sign in as the other user on a second device or emulator. The sample saves the token on the device and signs in automatically after the app restarts. Signing out deletes it.

The sample stores the access token in app-private preferences for convenience. **In production, obtain user tokens from your server**, which issues them through the Platform API. Follow your app’s secure storage policy and renew expired tokens through your server. Never embed a Platform API token in the app.

**Keep retrieving the user list from the SDK off.** This is also the default (**Settings > Application > Security > Access control list > Allow retrieving user list**). When you create a channel or invite users, the sample shows only the test users in `SENDBIRD_SAMPLE_USER_IDS` in [`gradle.properties`](gradle.properties), not all users of the application. The default is `sample-alice,sample-bob`. To use other test users, list their user IDs, separated by commas, and build the app again. The users must exist in your application. Never put an access token in this file.

In production, get the users that a user can chat with from your own server.

> **Note**: Before you launch your app, make sure that **Access token permission** is **Deny login**, **Allow retrieving user list** is off unless your app needs it, and [authenticate users with a token](https://sendbird.com/docs/security/documentation/app/user-authentication).

<br />

### Troubleshooting

- **Sign-in fails.** Check that the user belongs to the application you selected. Copy only the value of `access_token` from that user’s file, without the quotes. If the token was revoked, enter a new one.
- **The CLI cannot save the token.** Choose a new file path for `--secret-output` in a private directory outside the repository. If the user already exists, use the saved token or issue a new one in the dashboard.
- **The user list is empty.** Check the IDs in `SENDBIRD_SAMPLE_USER_IDS` in `gradle.properties` and rebuild. The picker excludes your own ID.
- **You want to invite a third user.** Create `sample-charlie` in the same test app, set `SENDBIRD_SAMPLE_USER_IDS=sample-alice,sample-bob,sample-charlie`, and rebuild. Create a channel with Alice and Bob, then invite Charlie.

## Build with Claude Code or Codex

> **Already added the Sendbird marketplace?** If it points to `sendbird/sendbird-plugins`, skip the marketplace add command below. If it points to an older source, remove that source with `claude plugin marketplace remove sendbird` or `codex plugin marketplace remove sendbird` before adding the current one. See the [plugin installation guide](https://tools.docs.sendbird.com/plugins/client).

The [Client plugin](https://tools.docs.sendbird.com/plugins/client) helps you work with the Android SDK. The [CLI plugin](https://tools.docs.sendbird.com/plugins/cli) sets up the Sendbird CLI and connects it to your test application. Installing the CLI with npm alone does not install either plugin.

Review [the scripts and hooks that run locally](https://github.com/sendbird/sendbird-client-plugin#what-runs-on-your-machine) before installing. Choose one of the following tools.

**Claude Code**

```bash
claude plugin marketplace add sendbird/sendbird-plugins
claude plugin install sendbird-client@sendbird
claude plugin install sendbird-cli@sendbird
```

Start a new session in the sample folder and run `/sendbird-cli:sendbird-setup`.

**Codex**

```bash
codex plugin marketplace add sendbird/sendbird-plugins
codex plugin add sendbird-client@sendbird
codex plugin add sendbird-cli@sendbird
```

Start a new session in the sample folder. When **Hooks need review** appears, choose **Review hooks**. Review each hook and press `t` only if you trust it. Run `$sendbird-cli:sendbird-setup`.

Sign in, select your organization and test application, and confirm the App ID. To create the sample users, use the prompt in the sign-in instructions above.

## Getting started

This section explains the steps you need to take before testing the sample apps.

### Create a project

Go to your `Android Studio` and create a project for UIKit for Android in the **Project window** as follows:

1. In the **Welcome to Android Studio** window, click **Start a new Android Studio project**.
2. In the **Select a Project Template** window, select **Empty Activity**, and click **Next**.
3. Enter your project name in the **Name** field in the **Configure your project** window.
4. Select your language as either **Java** or **Kotlin** from the **Language** drop-down menu.
5. Enable `Use androidx.*artifacts`.
6. Select minimum API level as 21 or higher.

### Install UIKit for Android

UIKit for Android is installed via `Gradle`. Begin by opening the project's top-level `build.gradle` file and adding code blocks as below:

> Note: Add the code blocks in your root `build.gradle` file, not your module `build.gradle` file.

```gradle
allprojects {
    repositories {
        maven { url "https://jitpack.io" }
        maven { url "https://repo.sendbird.com/public/maven" }
    }
}
```

If using Gradle 6.8 or higher, add the following to your `settings.gradle` file:

```gradle
dependencyResolutionManagement {
    repositories {
        maven { url "https://jitpack.io" }
        maven { url "https://repo.sendbird.com/public/maven" }
    }
}
```



Then, open the `build.gradle` file at the application level. For `Java` and `Kotlin`, add code blocks and dependencies as below:

> Note: View binding should be enabled in your `build.gradle` file.

```gradle
apply plugin: 'com.android.application'

android {
    buildFeatures {
        viewBinding true
    }

    compileOptions {
        sourceCompatibility JavaVersion.VERSION_1_8
        targetCompatibility JavaVersion.VERSION_1_8
    }
}

dependencies {
    implementation 'com.sendbird.sdk:uikit:LATEST_VERSION'
}
```

After saving your `build.gradle` file, click the **Sync** button to apply all the changes.

<br />
