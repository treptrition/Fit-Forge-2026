# ⚡ FitForge

<p align="center">
  <img src="docs/images/readme-banner.jpg" alt="FitForge horizontal banner" width="100%">
</p>

<h3 align="center">Forge Your Ultimate Self</h3>

<p align="center">
  A local-first Android fitness companion for strength progression, recovery readiness, nutrition tracking and AI-assisted coaching.
</p>

<p align="center">
  <a href="https://github.com/treptrition/Fit-Forge-2026/tree/treptrition-patch-1.1.0"><img src="https://img.shields.io/badge/Source%20Code-Second%20Branch-b8ef46?style=for-the-badge&logo=github&logoColor=black" alt="Second branch source code"></a>
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android">
  <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
</p>

<p align="center">
  <img src="https://img.shields.io/badge/AI-Gemini%203.5%20Flash-8E75B2?style=flat-square&logo=googlegemini&logoColor=white" alt="Gemini 3.5 Flash">
  <img src="https://img.shields.io/badge/Architecture-Local--first-35C7D6?style=flat-square" alt="Local first">
  <img src="https://img.shields.io/badge/Build-Gradle-02303A?style=flat-square&logo=gradle&logoColor=white" alt="Gradle">
  <img src="https://img.shields.io/badge/Networking-OkHttp%20%7C%20Retrofit-3E4348?style=flat-square" alt="OkHttp and Retrofit">
  <img src="https://img.shields.io/badge/Storage-SharedPreferences-6C8EBF?style=flat-square" alt="SharedPreferences">
  <img src="https://img.shields.io/badge/Async-Coroutines-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin Coroutines">
  <img src="https://img.shields.io/badge/Testing-JUnit%20%7C%20Robolectric-25A162?style=flat-square" alt="Testing">
</p>

---

## 📌 Overview

**FitForge** is an Android fitness and performance-tracking application built with Kotlin and Jetpack Compose. It brings together strength logging, recovery assessment, nutrition tracking and AI-generated fitness guidance in one mobile experience.

The application is designed around a **local-first tracking model**: profile information, workout logs, nutrition entries, recovery records and daily summaries are stored on-device. AI-assisted plan generation and meal-photo analysis use the Gemini API and therefore require network access and a configured API key.

## 📱 App Preview

<p align="center">
  <img src="docs/images/dashboard-overview.jpg" alt="FitForge dashboard overview" width="31%">
  <img src="docs/images/progress-calendar.jpg" alt="FitForge progress calendar" width="31%">
  <img src="docs/images/monthly-progress.jpg" alt="FitForge monthly progress summary" width="31%">
</p>
<p align="center"><sub>Dashboard · Daily progress calendar · Monthly aggregate summary</sub></p>

<p align="center">
  <img src="docs/images/nutrition-fuel.jpg" alt="FitForge nutrition and meal photo logging" width="31%">
  <img src="docs/images/recovery-assessment.jpg" alt="FitForge recovery assessment" width="31%">
</p>
<p align="center"><sub>Fuel and macro tracking · Recovery assessment and adaptive recommendations</sub></p>

---

## ✨ Core Features

| Area | What it does |
|---|---|
| **Dashboard** | Brings daily readiness, nutrition targets, routine preview, supplement checklist and strength progress into one view. |
| **Train** | Records exercise, weight, reps and RPE; estimates e1RM and plots strength progression. |
| **Recover** | Scores recovery from sleep, soreness, nervous fatigue and hydration, then suggests a training-readiness state. |
| **Fuel** | Tracks calories, protein, carbohydrates and fats; supports manual food entry, quick-log foods and meal-image analysis. |
| **AI coaching** | Generates training and diet plans from the user's profile, goals, available equipment, experience and current recovery. |
| **Progress history** | Shows a daily calendar, per-day logs and monthly aggregates. |
| **Supplement reminders** | Lets users check off supplements and schedule local reminder notifications. |
| **Profile setup** | Collects profile details, goals, diet style, training experience, frequency, equipment and limitations. |
| **Backup & restore** | Exports and imports app records as a JSON backup string. |

### Training
<p align="center"><img src="docs/images/dashboard-overview.jpg" alt="Dashboard with training overview" width="420"></p>

The training flow records an exercise name, load, repetitions and perceived exertion (RPE). The app calculates an estimated one-repetition maximum (e1RM) and uses recorded e1RM points to estimate the next-session trend.

### Recovery
<p align="center"><img src="docs/images/recovery-assessment.jpg" alt="Recovery inputs and readiness output" width="420"></p>

Daily inputs include sleep duration, muscle soreness, nervous fatigue and water intake. The local analytics engine turns those inputs into a percentage, readiness label, suggested volume multiplier and safety precautions.

### Nutrition
<p align="center"><img src="docs/images/nutrition-fuel.jpg" alt="Fuel screen with macro balance and AI meal analyzer" width="420"></p>

Users can enter food manually, select quick-log foods, or upload a meal image. The app maintains daily calorie and macro totals against targets calculated from the profile and fitness goal.

---


## 🔄 End-to-End Data Flow

```mermaid
flowchart TD
    A[User profile and daily inputs] --> B[Jetpack Compose screens]
    B --> C{Feature}
    C --> D[Train: exercise, weight, reps, RPE]
    C --> E[Recover: sleep, soreness, fatigue, hydration]
    C --> F[Fuel: food and meal image]
    D --> G[Epley e1RM]
    G --> H[Least-squares strength forecast]
    E --> I[Weighted recovery score]
    F --> J[Macro and calorie totals]
    F --> K[Gemini meal-image analysis]
    B --> L[Gemini workout / diet plan request]
    H --> M[LocalDataStore]
    I --> M
    J --> M
    K --> M
    L --> N[AI recommendations cache]
    M --> O[Daily and monthly summaries]
    N --> P[Dashboard and plan views]
    O --> P
```

## 🏗️ Architecture

<p align="center">
  <img src="docs/architecture.svg" alt="FitForge app architecture diagram" width="100%">
</p>

| Layer | Responsibility | Main implementation |
|---|---|---|
| UI | Screens, state and interaction | Jetpack Compose in `MainActivity.kt` |
| Analytics | e1RM, strength forecast and recovery scoring | `analytics/LocalPredictiveEngine.kt` |
| Persistence | Local profile and fitness records | `data/LocalDataStore.kt` |
| AI / network | Gemini prompts, image request and response parsing | `api/GeminiClient.kt` |
| Notifications | Supplement reminder receiver and scheduling | `AlarmReceiver.kt` and notification helpers |

**Local persistence:** `LocalDataStore` uses Android `SharedPreferences` and JSON serialization to store profile, workout, recovery, food, AI recommendation and daily-progress data. This allows core logs and local analytics to work without a continuous network connection.

**AI connectivity:** Gemini calls use OkHttp, JSON request/response handling and Kotlin coroutines. Network-dependent AI features need connectivity and a configured key.

---

## 🧠 How the Algorithms Work

### 1. Strength estimate — Epley formula

For a logged set, FitForge calculates estimated one-rep max:

\[
\text{e1RM} = W \times \left(1 + \frac{R}{30}\right)
\]

Where:
- \(W\) = lifted weight in kilograms
- \(R\) = repetitions completed

A single rep returns the entered weight; non-positive repetition counts return zero.

**Example:** 60 kg × 8 reps:

\[
60 \times (1 + 8/30) = 76\text{ kg e1RM}
\]

### 2. Strength trajectory — least-squares linear regression

FitForge converts historical e1RM workout logs into data points \((x, y)\), where \(x\) is the workout index and \(y\) is the estimated 1RM.

It fits a straight line:

\[
y = mx + b
\]

The regression slope is:

\[
m = \frac{\sum xy - n\bar{x}\bar{y}}{\sum x^2 - n\bar{x}^2}
\]

The next-session estimate is calculated at one step beyond the latest \(x\):

\[
\text{Predicted e1RM}_{next} = \max(0, m(x_{latest}+1)+b)
\]

The displayed weekly progress rate is `slope × 3`, based on the code's assumption of approximately three training sessions per week. Trend labels use the following thresholds:

| Slope | Trend |
|---:|---|
| Greater than `0.1` | `UP` |
| Less than `-0.1` | `DOWN` |
| Between `-0.1` and `0.1` | `FLAT` |

With no logs, the engine returns zero values; with one data point, it reports a flat trend and asks for more workouts.

### 3. Recovery score — weighted multi-factor model

FitForge assigns up to 100 points across four inputs:

| Input | Maximum points | Scoring behaviour |
|---|---:|---|
| Sleep | 45 | Scales linearly up to 8 hours; capped at 45. |
| Muscle soreness | 25 | Lower soreness earns more points; 1/10 maps to 25 and 10/10 to 0. |
| Nervous fatigue | 20 | Lower fatigue earns more points; 1/10 maps to 20 and 10/10 to 0. |
| Hydration | 10 | Scales linearly up to 3 litres; capped at 10. |

The sum is rounded and bounded to 0–100:

\[
\text{Recovery} = \operatorname{clamp}_{0}^{100}
(\text{Sleep}+\text{Soreness}+\text{Fatigue}+\text{Hydration})
\]

**Readiness mapping in the current implementation:**

| Recovery score | State | Volume multiplier | Guidance |
|---:|---|---:|---|
| `85–100` | **PEAK** | `1.15×` | High-intensity day; recommendation mentions a possible 10–15% volume increase. |
| `65–84` | **OPTIMAL** | `1.00×` | Standard planned volume and intensity. |
| `45–64` | **FATIGUED** | `0.80×` | Reduce volume by 15–20%; keep intensity moderate. |
| `0–44` | **DELOAD** | `0.50×` | Active recovery or rest is recommended. |

Additional precautions are generated for sleep below 6 hours, soreness or nervous fatigue at 6/10 or higher, and hydration below 2 litres. These are app-generated training prompts, not medical diagnoses.

### 4. Nutrition targets — profile and goal based

The app calculates nutrition targets from profile data and goal settings. In the current source, the high-level flow is:

1. Calculate basal metabolic rate (BMR) from the profile inputs.
2. Multiply by the selected activity factor to estimate non-exercise activity expenditure (`NEAT`).
3. Add an estimated workout expenditure based on body weight and training days:
   `weight × 1.0 × 4.5 × trainingDays / 7`.
4. Apply a goal multiplier to the resulting daily energy estimate (`TDEE`).
5. Calculate protein and fat targets, then derive carbohydrate grams from the remaining calories.

Goal calorie multipliers currently defined in the code:

| Goal | Multiplier |
|---|---:|
| Fat loss | `0.82` |
| Lean gain | `1.08` |
| Strength | `1.04` |
| Recomposition / other | `0.96` |

The calorie target has a 1,200 kcal lower bound in the implementation. Protein grams per kg depend on goal and training frequency; fat is set to `0.8 g/kg`; carbohydrate is calculated using 4 kcal/g after subtracting protein (4 kcal/g) and fat (9 kcal/g).

> Nutrition values are estimates generated by the app's formulas and food entries. They are not a substitute for individualized advice from a qualified dietitian or clinician.

### 5. Gemini AI flow — plan generation and meal-image analysis

Gemini is used for three AI-assisted tasks:

- **Workout plan:** Receives user goal, equipment, experience, training days, activity/sleep context, recovery score and declared limitations. The prompt requests a weekly split with exercises, sets, reps and target RPE, adjusted to recovery.
- **Diet plan:** Receives diet preference, goal, calorie and macro targets, and limitations/allergies. The prompt requests a one-day meal structure with portions, macro estimates and actionable tips.
- **Meal-photo analysis:** The selected image is JPEG-compressed, Base64-encoded and sent with a prompt asking Gemini to identify the food and return JSON fields: `name`, `calories`, `protein`, `carbs`, and `fat`.

AI requests use the Gemini `generateContent` endpoint through an OkHttp client on an IO coroutine dispatcher. API failures or missing keys are surfaced to the app rather than silently treated as successful results.

---


## 🧰 Technology Stack

<p>
  <img src="https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/Material%203-6750A4?style=for-the-badge&logo=materialdesign&logoColor=white" alt="Material 3">
  <img src="https://img.shields.io/badge/Gradle-02303A?style=for-the-badge&logo=gradle&logoColor=white" alt="Gradle">
</p>
<p>
  <img src="https://img.shields.io/badge/Gemini%20API-8E75B2?style=for-the-badge&logo=googlegemini&logoColor=white" alt="Gemini API">
  <img src="https://img.shields.io/badge/OkHttp-3E4348?style=for-the-badge" alt="OkHttp">
  <img src="https://img.shields.io/badge/Retrofit-48A868?style=for-the-badge" alt="Retrofit">
  <img src="https://img.shields.io/badge/Kotlin%20Coroutines-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Coroutines">
  <img src="https://img.shields.io/badge/SharedPreferences-59666C?style=for-the-badge" alt="SharedPreferences">
</p>
<p>
  <img src="https://img.shields.io/badge/Room-4285F4?style=flat-square" alt="Room dependency">
  <img src="https://img.shields.io/badge/Moshi-59666C?style=flat-square" alt="Moshi">
  <img src="https://img.shields.io/badge/Firebase%20AI-FFCA28?style=flat-square&logo=firebase&logoColor=black" alt="Firebase AI dependency">
  <img src="https://img.shields.io/badge/JUnit-25A162?style=flat-square" alt="JUnit">
  <img src="https://img.shields.io/badge/Robolectric-6D9F71?style=flat-square" alt="Robolectric">
  <img src="https://img.shields.io/badge/Roborazzi-6D9F71?style=flat-square" alt="Roborazzi">
</p>

> The project includes Room, Moshi, Retrofit, Firebase AI and testing dependencies in its Gradle catalog. The core local persistence implementation inspected for this branch uses SharedPreferences with JSON serialization.

## 🚀 Getting Started

### Requirements
- Android Studio with support for the project's Android Gradle Plugin.
- JDK 11-compatible compile target.
- Android SDK matching the project configuration (compile SDK 36; minimum SDK 24).
- A Gemini API key for AI-assisted features.

### Clone the second branch

```bash
git clone --branch treptrition-patch-1.1.0 --single-branch https://github.com/treptrition/Fit-Forge-2026.git
cd Fit-Forge-2026
```

Or use the direct source link:

**[Open FitForge source code — `treptrition-patch-1.1.0`](https://github.com/treptrition/Fit-Forge-2026/tree/treptrition-patch-1.1.0)**

### Configure Gemini API key

The Android Secrets Gradle Plugin is configured to read `.env`, with `.env.example` as the default properties file.

1. Create a local `.env` file in the project root (do not commit it).
2. Add your key:

```env
GEMINI_API_KEY=your_gemini_api_key
```

3. Keep the real key private. Do not paste it into source files or commit it to GitHub.

### Build

Open the project in Android Studio and sync Gradle, or run:

```bash
./gradlew assembleDebug
```

On Windows PowerShell:

```powershell
.\gradlew.bat assembleDebug
```

If the Gradle wrapper is not present in your downloaded copy, use the Gradle installation configured in Android Studio.

---

## 📂 Project Structure

```text
Fit-Forge-2026/
├── app/
│   └── src/main/
│       ├── java/com/example/
│       │   ├── MainActivity.kt
│       │   ├── AlarmReceiver.kt
│       │   ├── analytics/
│       │   │   └── LocalPredictiveEngine.kt
│       │   ├── api/
│       │   │   └── GeminiClient.kt
│       │   ├── data/
│       │   │   └── LocalDataStore.kt
│       │   └── ui/theme/
│       └── AndroidManifest.xml
├── docs/
│   ├── architecture.svg
│   └── images/
├── gradle/
│   └── libs.versions.toml
├── .env.example
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## 🔐 Privacy & Configuration Notes

- Profile and activity logs are stored locally in the app's private preferences.
- AI features send the relevant text prompt or meal image to Google's Gemini API.
- Do not upload `.env`, API keys, keystores, signing passwords or private user backups.
- A local JSON backup can include personal profile and activity history; store exported backups securely.

## 🗺️ Roadmap

Potential areas for future development:
- Automated tests for analytics edge cases and recovery thresholds.
- More granular exercise history and comparisons across selected date ranges.
- Clearer data export options and configurable backup destinations.
- More robust API error handling, retries and user-facing quota messaging.

## 👨‍💻 Author

**Utkarsh Tiwari**  
B.Tech Computer Science student · Android / Kotlin developer

- GitHub: [@treptrition](https://github.com/treptrition)
- Repository: [Fit-Forge-2026](https://github.com/treptrition/Fit-Forge-2026)

---

<p align="center">
  <b>FITFORGE — Forge Your Ultimate Self.</b><br>
  <sub>Built with Kotlin, Android and a focus on measurable progress.</sub>
</p>
