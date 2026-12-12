# Maa Shakti MultiLang Keyboard

Android `InputMethodService` (IME) keyboard supporting **English**, **ગુજરાતી (Gujarati)**, and **हिन्दी (Hindi)**, built under **Maa Shakti App Studio** and compiled via GitHub Actions.

## Features
- **3-Language Switching:** Switch between English, Gujarati, and Hindi layouts from a single toggle key.
- **Number & Symbol Support:** Quick numeric and punctuation input alongside standard text keys.
- **System-Wide Input:** Works across messaging, browser, spreadsheet, and note apps once enabled in Android settings.
- **Automated APK Build:** Compiles debug APK automatically using GitHub Actions.

## Repository Structure
```text
MaaShakti-MultiLang-Keyboard/
├── .github/workflows/build.yml
├── app/
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/maashakti/keyboard/
│       │   ├── MultiLangIME.java
│       │   └── MainActivity.java
│       └── res/
│           ├── xml/method.xml
│           └── layout/
│               ├── keyboard_view.xml
│               └── activity_main.xml
├── build.gradle
├── settings.gradle
└── README.md
