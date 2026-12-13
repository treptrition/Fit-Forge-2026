# ⚡ FitForge

> **FitForge** is a modern, offline-first athletic coaching and strength-tracking application. It bridges the gap between raw data and high-performance coaching by combining **on-device regression forecasting** with **Gemini 3.5 Flash multi-modal intelligence** to deliver structured workouts, physical recovery diagnostics, and real-time nutritional tracking.

---

## 🚀 Key Architectural Pillars

### 1. 📊 On-Device Predictive Telemetry
FitForge does not just record your lifts; it calculates your trajectory.
* **Epley e1RM Formulation**: Computes daily Estimated 1-Rep Maxes utilizing the standard formula:
  $$\text{e1RM} = \text{Weight} \times \left(1 + \frac{\text{Reps}}{30}\right)$$
* **Least-Squares Linear Regression**: FitForge fits a linear progression curve over your lifting logs to calculate your weekly strength acceleration rate (in kg/week) and predict your next session's capacity.
* **Subjects to Safeguards**: If the slope shows regression or flattening, the system automatically suggests adaptive load management to avoid injuries.

### 2. 🧠 Multi-Factor Recovery Diagnostics
The app calculates central nervous system (CNS) and muscular readiness via objective and subjective metrics:
* Evaluates **Sleep Duration**, **Muscle Soreness (1–10)**, **Nervous Fatigue (1–10)**, and **Hydration Volume (Liters)**.
* Allocates weighted scores (45% sleep, 25% muscle soreness, 20% central fatigue, 10% hydration) to output a unified **Recovery percentage**.
* Generates **Adaptive Volume Multipliers** (e.g., Deload at 50% volume, Peak at 115% volume) and emits critical safety notices (e.g., avoiding unspotted barbell lifts under severe sleep deprivation).

### 3. 🥗 Vision-Based AI Nutrition
FitForge integrates multi-modal vision to simplify diet logging.
* **Gemini 3.5 Flash Integration**: Take or upload pictures of meals. The multi-modal prompt estimates portion sizes, identifies ingredients, and yields precise macronutrient weights (Protein, Carbs, Fats) and Calories.
* **Dynamic Diet Plans**: Generates customized meals matching specific caloric targets, dietary styles (Vegetarian, Eggetarian, Vegan, Non-Vegetarian), and physical experience levels.

---

## 🛠️ Built with Modern Android Stack

* **Language**: 100% Kotlin with structured asynchronous Flows and Coroutines.
* **UI Engine**: Jetpack Compose styled strictly under **Material Design 3 (M3)** guidelines.
* **Edge-to-Edge Execution**: Implemented natively via `enableEdgeToEdge()` and flexible `WindowInsets` handling.
* **Design & Theme**: Elegant dark slate layout, featuring a bespoke, sharp vector-designed brand monogram.
* **Local Persistence**: JSON-serialized offline state engine using private SharedPreferences to guarantee immediate, low-latency launches.
* **Network Infrastructure**: High-performance HTTP client using OkHttp 3 with structured request candidate mapping.

---

## 🚦 Getting Started & API Configuration

To keep keys out of source control, FitForge references keys securely at build-time using gradle environment variables.

### 1. Configure the API Key
Add your key to the platform configuration or create a local environment file:
```env
GEMINI_API_KEY=your_actual_gemini_api_key_here
```

The app's compiler will automatically inject this value into the final `BuildConfig` namespace:
```kotlin
val apiKey = BuildConfig.GEMINI_API_KEY
```

### 2. Compiling the Project
Build the application with Gradle:
```bash
gradle assembleDebug
```

---

## 📱 User Interface Highlights

* **Setup Wizard**: Tailored onboarding for experience level, dietary preferences, injuries, and core athletic goals.
* **Dashboard Summary**: Immediate look at daily calories, active logs, current recovery scores, and workout outlines.
* **Strength Progression Visualizer**: Responsive lifting charts drawn dynamically in the Compose layout, mapping regression trends.
* **Nutrition Hub**: Log meals manually or analyze pictures with single-tap camera overlays.
