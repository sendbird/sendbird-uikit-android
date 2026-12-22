# UIKit Sample

UIKit is a collection of pre-built UI components that devlopers can use to quickly implement user-friendly chat interfaces.
This sample consists of four use cases of UIKit.
You can navigate to each use case through the four menus that appear when you run it.
For more details, please refer to the README file of each item.

- Basic Usage - A sample that contains the basic usage of UIKit. Please check the [README](src/main/java/com/sendbird/uikit/samples/basic/README.md) for details.
- Customizations - Examples that have applied customization to UIKit. Please check the [README](src/main/java/com/sendbird/uikit/samples/customization/README.md) for details.
- AI Chatbot: You can chat with the AI Chatbot running on the Sendbird platform.
It is disabled by default, To enable it, please check the [README](src/main/java/com/sendbird/uikit/samples/aichatbot/README.md) for details.
- Sendbird Notification: You can try out Sendbird's Notification product in this sample.
  It is disabled by default. To enable it, please check the [README](src/main/java/com/sendbird/uikit/samples/notification/README.md) for details.
  Caution: This sample is not related to push notifications. It is a demonstration of Sendbird's Notification product.

## Prerequisites
- Android Studio Giraffe
- JDK 11

## Sendbird Application ID

To streamline the implementation process, a sample Application ID has been provided for codes in this repository. However, you need a unique Sendbird Application ID to properly initialize the Chat SDK and enable its features in your production application. Sendbird Application ID can be found in the Overview page on [Sendbird Dashboard](https://dashboard.sendbird.com). To learn more about how and when to use the Application ID, see our documentation on [initialization](https://sendbird.com/docs/chat/uikit/v3/android/introduction/send-first-message#2-before-you-start).

To run the sample app with your own application, see [Try the sample app using your data](../README.md#try-the-sample-app-using-your-data) for the security settings that it needs.

## How to run
The following series of steps illustrate how to run the sample app.
1. Clone the repository.
```
git clone git@github.com:sendbird/sendbird-uikit-android.git
```
2. Open a directory in Android Studio.
3. Change the run configuration to "uikit-samples".
<img src="images/run.png" alt="Run configuration">
4. Run the sample app.

## Global UIKit settings

Use this editor to check UIKit feature combinations during QA or sample development without changing code.
Open **Global UIKit settings** below the App ID field on the sample selection screen.
It is available before choosing a sample or signing in.
This is the only editor entry point; the signed-in Basic Usage home does not contain a separate entry.
The editor exposes 32 publicly writable `UIKitConfig` properties across Common, Channel list,
Group channel, Channel settings, and Open channel. Group channel settings are grouped into
Messages, Replies, and Input. Search matches labels, descriptions, and property names.

- Settings edited here are global to the sample app. Switching between Basic Usage, AI Chatbot,
  Notification, and Customization, or logging out, does not restore or replace them.
- Options that differ from SDK constructor defaults show a small purple dot beside the title; category rows
  and tabs count those options. The global settings entry on the sample selection screen shows the same count
  for currently applied values and refreshes when you return. Its badge is hidden at zero.
  The footer separately counts unsaved changes, including removal of saved values.
- Edits remain in a draft until **Save changes** is selected. **Discard** restores the last saved values.
- **Reset to sample defaults** previews the common Basic preset and SDK defaults for the other options.
  Saving the Reset deletes saved user edits and applies these concrete defaults for the current process.
  The reset defaults are not persisted. Edits made after Reset are saved as new user edits.
- To follow Dashboard values again, save the Reset, force-stop the app, and relaunch it. Closing the editor,
  logging out, or switching samples is not a process restart. The explicit sample preset still takes priority
  over Dashboard, as it does on a fresh launch.
- On startup, the app applies the common Basic preset, then the globally saved user edits. Untouched options
  follow Dashboard values, falling back to SDK defaults. For example, the preset uses both BUBBLE and TEXT
  typing styles. AI Chatbot no longer replaces this setting with its own preset on entry.
- The shared startup preset intentionally applies to all four samples: default user profiles, channel-list
  typing indicators and message receipts, mentions, voice messages, THREAD replies, THREAD reply navigation,
  BUBBLE+TEXT typing styles, and feedback. Saved user edits take priority over this preset.
- Reply navigation, typing styles, and suggested reply options are enabled only when their parent feature
  is enabled. Disabling a parent preserves its child selections.
- Typing styles allow text, bubble, both, or neither. Saving neither stores an empty set and hides typing
  indicators in the conversation even if the parent switch is on. Channel-list typing indicators are a separate option.
- Only user-edited properties are persisted. Preferences are shared across sample types, users, and application
  IDs.
- Actual feature availability also depends on application/channel support. Supergroup reactions are not
  exposed because their setter is hidden in the current SDK.

`GlobalConfigOptions` defines the common startup preset and the concrete values for Reset.
No SDK reset API, private SDK field access, or previous-value restoration is used by the sample app.
The former Basic-exit restoration blocker no longer applies because that restoration path was removed.
Reset deliberately keeps concrete overrides until process restart, as described above.
Indicators always compare against SDK constructor defaults.

The UI uses the existing `EntryButton`, `StateHeaderComponent`, UIKit bottom dialogs, colors, and switch
styles. Editor state (draft and saved values, pending Reset, category, tab, and search) is restored after activity recreation.

Validation:
```sh
./gradlew :uikit-samples:testDebugUnitTest :uikit-samples:assembleDebug
```
The repository includes 30 Robolectric tests, with JUnit 4.13.2, Robolectric 4.13, and Android resources
enabled in `uikit-samples/build.gradle`. Tests cover all 32 property mappings, controls, global persistence,
Reset, activity recreation, navigation, and count boundaries. Dashboard checks use synthetic data through
the SDK cache/merge path; process restart is simulated by clearing in-memory overrides in test fixtures.
These checks do not verify a physical-device force-stop or a live Dashboard connection.

## Security

The security settings that the sample app needs in [Sendbird Dashboard](https://dashboard.sendbird.com) are for testing only. Don't use them in production.

When launching a production application, make sure to review the security settings beforehand in **Settings > Application > Security** on the dashboard and set **Access token permission** to **Deny login** because **Read & Write** is not secure and will allow a new user to be automatically created in the SDK if none exists. Ensure that users are authenticated with a Sendbird generated Session Token. Also review the **Access Control** lists. Most apps will want to disable **"Allow retrieving user list"** as that could expose sensitivie information such as usage numbers.
