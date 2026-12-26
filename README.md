# Lume — Native Android Personal Tracker

All-in-one minimal frosted-glass Android app (**Kotlin + Jetpack Compose**) styled in your exact palette:
- **Dark Jungle Green** `#071E22`
- **Myrtle Green** `#1D7874`
- **Wintergreen Dream** `#679289`
- **Peach Crayola** `#F4C095`
- **Red Pigment** `#EE2E31`

## What's Inside (100% On-Device)
- **Real Per-App Screen Time & Original Icons**: Uses `UsageStatsManager` + `PackageManager.getApplicationIcon()` to display exact time and real icons for YouTube, Instagram, WhatsApp, Chrome, and every installed app, with daily limit **cooldown nudges**.
- **Automatic Payment Capture**: `PaymentNotificationListener` listens locally to UPI (GPay, PhonePe, Paytm, BHIM, Amazon Pay, WhatsApp Pay), Card, and Bank SMS alerts.
  - 5-minute **deduplication** prevents double logging when UPI + bank SMS both fire.
  - Detects **self-transfers** (excluded from totals) and **refunds**.
  - **1-tap review notification** lets you correct a sector straight from the shade and **learns a permanent rule** (`merchant → sector`).
  - Separates **Fixed / Recurring Bills** from **Daily Flexible** spend and flags **80%+ sector budget alerts**.
- **Sleep & Habits**: Summary card with stage bar (manual slider hidden behind **Edit**), 7-day trend, and **one-tap** daily habits with 7-day dot matrix.
- **To-Do List**: Categories, priority dots, quick-add, check, and delete.
- **Privacy & Export**: Local Room SQLite DB (no cloud servers), **Biometric / PIN App Lock**, **Export CSV**, and **JSON Backup**.

---

## How to Build the `.apk` & Install on Your Phone

Since Android Studio / JDK aren't installed on this PC yet, pick whichever option is easiest for you:

### Option A — Build in Android Studio (Best if you want to edit code later)
1. Download and install **Android Studio** from `https://developer.android.com/studio`.
2. Open Android Studio → click **Open** → select this folder:
   `C:\Users\tejap\.gemini\antigravity\scratch\LumeAndroid`
3. Wait 2–3 minutes for Gradle Sync to finish.
4. Click **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
5. Click **locate** in the popup to find `app/build/outputs/apk/debug/app-debug.apk`.
6. Copy `app-debug.apk` to your Android phone (USB cable, WhatsApp/Telegram to self, or Google Drive).
7. Tap it on your phone → allow **Install unknown apps** → tap **Install**.

### Option B — Build in the Cloud with GitHub Actions (No 5 GB download!)
1. Create a free repository on GitHub (e.g., `lume-app`).
2. Upload the contents of this `LumeAndroid` folder (including `.github/workflows/build-apk.yml`).
3. Open the **Actions** tab on GitHub → click **Build Lume APK** → **Run workflow**.
4. Wait ~3 minutes → download the **`lume-debug-apk`** artifact zip → unzip `app-debug.apk` → install on your phone!

---

## First-Time Setup on Your Phone (Takes 30 seconds)
1. Open **Lume**.
2. Tap **Usage Access** → enable **Lume** (for real app usage & original icons).
3. Tap **Payment Alerts** → enable **Lume Payment Auto-Tracker** (on Android 13+, if greyed out as *"Restricted setting"*, open **Settings → Apps → Lume → ⋮ (top right) → Allow restricted settings**, then turn it on).
4. Optional: Open the **Settings gear** icon inside Lume to test **Test Auto-Payment (Swiggy ₹350)**, adjust **Frost Opacity**, toggle **Dark/Light Glass**, turn on **Fingerprint Lock**, or **Export CSV / JSON Backup**.
