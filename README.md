<div align="center">

# Hide Lockscreen Lock

**A lightweight Xposed module that cleanly hides the bottom padlock / device-entry icon on the lockscreen without breaking notification layout.**

`Android 12 – 17` • `LSPosed / Vector API` • `LineageOS 19 / 24` • `Status: Passing`

</div>

---

## ✨ Features

* **Clean Lockscreen Aesthetic:**
  * Completely hides the bottom padlock / fingerprint entry icon (`device_entry_icon_view` & `lock_icon_view`) on the lockscreen.
  * Pairs seamlessly with centered status bar lockscreen tweaks (such as **iOS 8 Status Bar**).
* **Layout-Safe Implementation:**
  * Uses `View.INVISIBLE` + zero alpha interception instead of `View.GONE` so `ConstraintLayout` preserves anchor bounds and lockscreen notifications stay properly aligned below the clock and date.
* **Cross-Version Compatibility:**
  * Supports both modern Android 14–16 `KeyguardRootView` binders and legacy Android 13 `LockIconView` layouts.

---

## 📸 Preview

| Stock Lockscreen | With Hide Lockscreen Lock |
| :---: | :---: |
| <img src="screenshot/before.jpg" width="240"/> | <img src="screenshot/after.jpg" width="240"/> |

*(Optional: upload `before.jpg` and `after.jpg` into a `screenshot/` folder in this repository to display side-by-side comparison screenshots.)*

---

## 📲 Installation

1. Ensure **Magisk** (with Zygisk enabled) and **LSPosed** (or **Vector**) are installed on your device.
2. Download the latest APK from the **Releases** page (or **Actions** build artifacts).
3. Install the APK on your device.
4. Open **LSPosed / Vector** → **Modules** → Enable **Hide Lockscreen Lock**.
5. Make sure **`System UI` (`com.android.systemui`)** is selected in the module scope.
6. Reboot your device (or soft-reboot SystemUI).

---

## 🛠️ Building from Source

This repository uses **GitHub Actions** to compile the APK automatically on every push without requiring local Android Studio setup.

1. Fork this repository.
2. Go to **Actions** → **Build HideLock Module** → **Run workflow**.
3. Download `HideLockscreenLock-Module` from the **Artifacts** section once the workflow completes.

---

<div align="center">
<sub>Built for clean AOSP / LineageOS lockscreen setups.</sub>
</div>
