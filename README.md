# MaaShakti MultiLang Keyboard v2

Desh-style transparent Android `InputMethodService` keyboard supporting **English (EN)**, **ગુજરાતી (GU)**, **हिन्दी (HI)**, **Symbols (`?123`)**, and **Emoji (`☺`)**.

## Custom Photo Background
To use your own photo (e.g. Maa Shakti) as the keyboard background:
1. Place your image at `app/src/main/res/drawable/keyboard_bg.jpg`.
2. In `app/src/main/res/layout/keyboard_view.xml`, change:
   `android:background="@drawable/keyboard_default_bg"`
   to:
   `android:background="@drawable/keyboard_bg"`

## Build APK on GitHub Actions
1. Unzip and upload/push all files to your GitHub repository (`main` branch).
2. Open the **Actions** tab and wait for **Build Android Keyboard APK** to finish.
3. Download the APK from **Artifacts → MaaShakti-MultiLang-Keyboard-v2-debug**.
