# Rustite Modules

The community module repository for the [Rustite browser](https://github.com/mohammedlway3-coder/Rustite).

Third-party developers contribute modules by opening pull requests here. After review and merge, Rustite discovers them when the Marketplace is refreshed and downloads only the selected module's release files from this repository.

## HTML-first policy

Small, lightweight modules should run as HTML, CSS, and JavaScript inside Rustite rather than being shipped as separate Android apps.

A new module must use the HTML format when its complete packaged release is under **3 MB (3,000,000 bytes)**, has lightweight processing and memory needs, and can operate safely in the browser sandbox without privileged Android APIs or native background services.

Android APKs are reserved for modules with a genuine native Android requirement or workloads that are unsuitable for the browser runtime. See [CONTRIBUTING.md](CONTRIBUTING.md) for the full decision rule and the current runtime-availability limitation.

The existing Calculator APK is a grandfathered proof-of-concept. New simple modules should use HTML once Rustite's restricted HTML module runtime is released.

## HTML module examples

The examples below show the intended authoring style: ordinary HTML, CSS, and JavaScript with no build system or external library required. They are **starter source examples**, not currently publishable Marketplace packages. The repository's current manifest validator and in-app runtime still need the HTML-module implementation before these can be submitted as live modules.

### Example 1: A simple counter

Save as `index.html`:

```html
<!doctype html>
<html lang="en">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Counter</title>
  <style>
    body { font: 18px system-ui; max-width: 420px; margin: 3rem auto; padding: 1rem; }
    output { display: block; font-size: 3rem; margin: 1rem 0; }
    button { padding: .7rem 1rem; margin-right: .4rem; }
  </style>
</head>
<body>
  <h1>Counter</h1>
  <output id="count" aria-live="polite">0</output>
  <button id="minus" type="button">−</button>
  <button id="plus" type="button">+</button>
  <button id="reset" type="button">Reset</button>

  <script>
    let value = 0;
    const display = document.querySelector("#count");

    function render() {
      display.textContent = String(value);
    }

    document.querySelector("#minus").addEventListener("click", () => {
      value--;
      render();
    });
    document.querySelector("#plus").addEventListener("click", () => {
      value++;
      render();
    });
    document.querySelector("#reset").addEventListener("click", () => {
      value = 0;
      render();
    });
  </script>
</body>
</html>
```

### Example 2: A Celsius/Fahrenheit converter

This example demonstrates input validation and a small amount of local calculation:

```html
<label for="celsius">Temperature in Celsius</label>
<input id="celsius" type="number" step="any" value="20">
<button id="convert" type="button">Convert</button>
<p id="result" role="status"></p>

<script>
  const input = document.querySelector("#celsius");
  const result = document.querySelector("#result");

  document.querySelector("#convert").addEventListener("click", () => {
    const celsius = Number(input.value);

    if (input.value.trim() === "" || !Number.isFinite(celsius)) {
      result.textContent = "Enter a valid temperature.";
      return;
    }

    const fahrenheit = (celsius * 9 / 5) + 32;
    result.textContent = `${celsius} °C = ${fahrenheit.toFixed(1)} °F`;
  });
</script>
```

For a complete module, place this inside a normal HTML document with a doctype, metadata, and styling.

### Example 3: A tiny notes pad

This example stores notes only in the page while it is open. It deliberately does not use browser storage or request access to personal files:

```html
<label for="note">Your note</label>
<textarea id="note" rows="6"></textarea>
<p id="length">0 characters</p>

<script>
  const note = document.querySelector("#note");
  const length = document.querySelector("#length");

  note.addEventListener("input", () => {
    length.textContent = `${note.value.length} characters`;
  });
</script>
```

If a future module needs persistent storage, network access, notifications, or another capability, declare the need and wait for Rustite's documented permission interface. Do not assume a web module can access native Android APIs.

## Suggested project layout

A small self-contained HTML module could be organized like this:

```text
my-tool/
  index.html
  styles.css
  app.js
  README.md
  assets/
    icon.svg
```

Keep assets local, avoid unnecessary libraries, and keep the complete packaged release below 3,000,000 bytes for the HTML-first category. Use relative paths such as `./styles.css` and `./app.js`.

## Layout

```
index.json
modules/<publisher>.<module-id>/
  manifest.json
  releases/<version>/<artifact>
```

The index is generated and signed by the repository maintainer workflow. Contributors submit their module folder, not the index or signing material.

## Publishing

Read [CONTRIBUTING.md](CONTRIBUTING.md). Every module needs a unique stable ID, valid manifest, versioned release artifact, exact size and SHA-256, compatibility declarations, and publisher identity.

Pull requests are validated automatically. Maintainers review submissions and the protected signing workflow adds trusted signatures after merge.

## Security

- Never submit private keys, passwords, access tokens, or personal data.
- Do not add unrelated application source code or modify another publisher's module.
- Rustite verifies signed metadata and artifact hashes before opening a web bundle in its restricted runtime or handing an APK to Android's installer.
- A valid signature proves approved provenance and integrity, not that software is harmless. Review permissions and publisher details before installing.
- Do not use `eval()`, inject untrusted HTML, or load scripts from unknown third-party hosts. Treat all external data as untrusted.

The repository-level GPL-3.0 license covers the repository's own infrastructure and documentation where applicable. Each submitted module must declare its own license in its manifest; publishers are responsible for having the rights to distribute that module.


## Android APK example

Use an Android APK only when the module genuinely needs native Android functionality that the HTML sandbox does not provide. For example, this minimal Kotlin module demonstrates a native screen with a button and a counter. It is an educational starter project, not a complete Marketplace submission; the module manifest, signing, package metadata, and release artifact must still follow the repository's current schema and validation rules.

### Minimal project layout

```text
native-counter/
  app/
    build.gradle.kts
    src/main/
      AndroidManifest.xml
      java/dev/example/nativecounter/MainActivity.kt
```

### `app/src/main/java/dev/example/nativecounter/MainActivity.kt`

```kotlin
package dev.example.nativecounter

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private var count = 0
    private lateinit var countLabel: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        countLabel = TextView(this).apply {
            textSize = 32f
            gravity = Gravity.CENTER
            text = count.toString()
        }

        val incrementButton = Button(this).apply {
            text = "Add one"
            setOnClickListener {
                count += 1
                countLabel.text = count.toString()
            }
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 24, 24, 24)
            addView(
                countLabel,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )
            addView(
                incrementButton,
                LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            )
        }

        setContentView(layout)
    }
}
```

### `app/src/main/AndroidManifest.xml`

```xml
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <application
        android:label="Native Counter"
        android:theme="@android:style/Theme.Material.Light.NoActionBar">
        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

### `app/build.gradle.kts`

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "dev.example.nativecounter"
    compileSdk = 35

    defaultConfig {
        applicationId = "dev.example.nativecounter"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }
}
```

This sample needs no special permissions. Do not add permissions just in case: request only the minimum permissions a real native feature requires, document why they are needed, and never include signing keys in the module source or pull request. Build and sign the APK through the repository's approved release workflow.

**Choosing the format:** if this counter were a real Marketplace module, it should be HTML, not an APK. Use this native example as a starting point only when the feature truly requires Android APIs or native services.
