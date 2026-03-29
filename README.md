# Eco-Facts & Recycling App 🌍♻️

Eco-Facts is an Android mobile application dedicated to addressing the **United Nations Sustainable Development Goal 11: Sustainable Cities and Communities (Target 11.6)** by improving household waste sorting, reducing contamination, and mitigating landfill dependence. 

By leveraging AI, gamification, and bite-sized learning, this app provides real-time waste identification and actionable disposal instructions, turning the chore of recycling into an engaging and educational habit.

## Features ✨

- **📸 AI Waste Scanning:** Snap a photo of your waste to instantly get the category (e.g., recyclable, compost, general waste) and actionable disposal instructions powered by **Google Gemini 2.5 Flash**.
- **🧠 Daily Eco-Facts & Mistake Gallery:** Learn something new every day and see common recycling mistakes to build better habits.
- **🎮 Gamification (Level Up & Streaks):** Earn Eco Points for making correct disposal choices, view daily streaks, and increase your level.
- **👤 User Profiles & Cloud Sync:** Guest access for quick scans, or Sign In with **Firebase Auth** to save and sync progress across devices.
- **📴 Offline Support:** Uses **Room Database** to cache data, so you can still check your progress and tips without internet connectivity.

## Tech Stack 🛠️

- **Language:** Kotlin
- **UI:** Jetpack Compose (Material 3) with Navigation Compose
- **Architecture:** MVVM, Single-Activity Architecture
- **Dependency Injection:** Dagger Hilt
- **Local Storage:** Room Database
- **Cloud/Backend:** Firebase Authentication & Firestore
- **AI/ML:** Google Generative AI (Gemini)
- **Camera Integration:** CameraX

## Getting Started 🚀

### Prerequisites
- Android Studio Ladybug or later
- Android SDK (Min SDK 24, Target SDK 34+)
- A [Google Gemini API Key](https://aistudio.google.com/app/apikey)

### Installation & Setup

1. **Clone the repository:**
   ```bash
   git clone https://github.com/your-username/eco-facts-recycling-app.git
   ```

2. **Open the project in Android Studio:**
   Navigate into the `android/` directory and open it with Android Studio.

3. **Configure API Keys:**
   Create a `local.properties` file in the `android/` directory (if it doesn't already exist) and add your Gemini API Key:
   ```properties
   GEMINI_API_KEY=YOUR_GEMINI_API_KEY_HERE
   ```
   *Note: This file is ignored by git to keep your credentials secure.*

4. **Firebase Setup:**
   - Create a project on [Firebase Console](https://console.firebase.google.com/).
   - Add an Android app with the package name `com.ecofacts.app`.
   - Download the `google-services.json` file and place it inside `android/app/`.
   - Enable Authentication (Email/Password) and Firestore Database.
   - *Note: You must provide your own google-services.json, as it is excluded from source control.*

5. **Build and Run:**
   Sync the project with Gradle files and run the application on an emulator or physical device.

## Contributing 🤝
Contributions, issues, and feature requests are welcome!

## License 📝
This project is open-source and available under the MIT License.
