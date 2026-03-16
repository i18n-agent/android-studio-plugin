# i18n Agent Plugin - Example Android Project

A minimal Android project for testing the i18n Agent Android Studio plugin.

## Prerequisites

- Android Studio Hedgehog (2023.1) or later
- Node.js (for the i18n Agent CLI)
- [i18n Agent](https://i18nagent.ai) account

## 1. Build the Plugin

From the plugin root directory (one level up):

```bash
cd ..
./gradlew buildPlugin
```

The distributable ZIP will be at `../build/distributions/android-studio-plugin-1.0.0.zip`.

## 2. Install the Plugin in Android Studio

1. Open Android Studio
2. Go to **Settings** (Cmd+, on macOS) > **Plugins**
3. Click the gear icon > **Install Plugin from Disk...**
4. Select `../build/distributions/android-studio-plugin-1.0.0.zip`
5. Restart Android Studio when prompted

## 3. Set Up the API Key

Install the CLI and log in:

```bash
npm install -g i18nagent
i18nagent login
```

This stores your API key at `~/.config/i18nagent/config.json`. The plugin reads it automatically.

Alternatively, copy `.env.example` to `.env` and set your API key there for use with the CLI directly.

## 4. Test the Plugin

1. Open this `example/` folder as a project in Android Studio
2. The plugin auto-detects `app/src/main/res/values/strings.xml`
3. **Pull Translations**: Go to **Tools > i18n Agent > Pull Translations**
   - Select target languages (e.g., French, German, Japanese)
   - Translated files are written to `app/src/main/res/values-{locale}/strings.xml`
4. **Push Translations**: Go to **Tools > i18n Agent > Push Translations**
   - Uploads existing translation files as translation memory
5. You can also right-click inside any `strings.xml` file and use the context menu options

## 5. Verify Settings

Go to **Settings > Tools > i18n Agent** to check:

- **CLI Path** - Should auto-detect from your PATH. Click "Auto-detect" if blank.
- **Status** - Shows whether `i18nagent login` has been completed.

## Source Strings

The example `strings.xml` contains:

| Key | Value |
|-----|-------|
| `app_name` | i18n Agent Example |
| `greeting` | Hello |
| `farewell` | Goodbye |
| `welcome` | Welcome to i18n Agent |
