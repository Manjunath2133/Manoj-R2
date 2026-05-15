# Reshme-Namma Pride 🐛 (Sericulture Guard)

Karnataka is the silk capital of India, but silkworms are extremely sensitive to temperature and humidity. A minor change can kill an entire batch. Small-scale farmers need a way to easily log and monitor their rearing houses.

**Reshme-Namma Pride** is a "Sericulture Guard"—a digital supervisor for the silkworm rearing house. The farmer enters the temperature and humidity, and the app instantly analyzes it against the "Ideal Growth Curve" for the specific stage of the silkworm, giving immediate, actionable advice.

## Features ✨

*   **Batch Tracker:** Start a new batch by selecting a breed (Bivoltine, Crossbreed, Multivoltine). The app automatically tracks the age of the batch.
*   **Cocoon Harvest Timer:** Alerts the farmer when it's time to transfer silkworms to the spinning trays (typically around day 28).
*   **Climate Entry & Smart Advice:** Log temperature (10°C - 45°C) and humidity (0% - 100%). A logic engine analyzes these inputs based on the 5 *Instar Stages* of silkworm growth and provides tailored advice (e.g., "Temp is critically high! Open windows and spread wet gunny bags immediately.").
*   **Climate Dial Visualizer:** A dynamic color-coded visualizer (Green: Safe, Orange: Caution, Red: Danger) that changes based on how much the climate deviates from ideal conditions.
*   **Historical Data:** Uses **Room Database** to securely store all batches and every single climate log entered, visible right from the Home Screen.

## Tech Stack 🛠️

*   **Language:** Kotlin
*   **UI Toolkit:** Jetpack Compose (Material 3)
*   **Architecture:** MVVM (Model-View-ViewModel)
*   **Local Database:** Room Database & Flow
*   **Build System:** Gradle (KTS)

## How to Run locally 🚀

1. Clone the repository: `git clone https://github.com/Manjunath2133/Manoj-R2.git`
2. Open the project folder in **Android Studio**.
3. Let Gradle sync automatically (it will download necessary dependencies like Jetpack Compose and Room).
4. Build and Run the app on an Android Emulator or a physical device.

## Instar Stage Logic Engine 📊

The app includes built-in sericulture logic to adjust the ideal temperature and humidity based on the age of the silkworms:
- **Instar 1 & 2 (Day 0-6):** Ideal Temp ~27-28°C, Humidity ~85-90%
- **Instar 3 (Day 7-11):** Ideal Temp ~26-27°C, Humidity ~80-85%
- **Instar 4 (Day 12-17):** Ideal Temp ~25-26°C, Humidity ~75-80%
- **Instar 5 (Day 18+):** Ideal Temp ~24-25°C, Humidity ~70-75%

Deviations trigger specific actionable advice tailored for small-scale farmers in Karnataka.
