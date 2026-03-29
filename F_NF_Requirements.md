# F/NF Requirements
**Project:** Eco-Facts & Recycling App  
**SDG Target:** 12.5 (Reduce waste generation) & 12.8 (Awareness for sustainable development)

### Secondary SDG Alignment
*   **SDG 11 (Sustainable Cities) - Target 11.6:** Reduce adverse environmental impact of cities through waste management. The app directly improves municipal waste sorting efficiency.
*   **SDG 13 (Climate Action) - Target 13.3:** Improve education and awareness on climate mitigation. The app educates users on the carbon impact of waste and landfills.

---

## A. Functional Requirements
*The system is divided into 5 core modules. Each module has specific behaviors the system must perform.*

### Module 1: Waste Analysis Agent (AI Vision)
1. **Image Capture & Processing**: The system shall allow users to capture an image of waste using the camera and preprocess it (resize/compress) for API transmission within 1 second.
2. **Material Identification**: The system shall utilize the Gemini AI API to analyze the image and return a JSON object containing the item name, material type (e.g., PET Plastic), and waste category (Recyclable/Landfill).
3. **Disposal Guidance**: The system shall display specific disposal instructions and "eco-tips" based on the identified material to the user immediately after analysis.

### Module 2: Gamification Engine
1. **XP & Leveling**: The system shall calculate and award Experience Points (XP) for every user action (e.g., +10 XP for scanning, +5 XP for reading a fact) and update the user's level in real-time.
2. **Streak Tracking**: The system shall track daily engagement and increment a "streak counter" if the user opens the app on consecutive days, resetting it to zero if a day is missed.
3. **Badge System**: The system shall unlock and display digital badges (e.g., "Recycling Rookie") when specific milestones are met (e.g., 10 successful scans).

### Module 3: Education & Content (Curator Agent)
1. **Daily Fact Generation**: The system shall fetch or generate a new "Eco-Fact of the Day" every 24 hours and cache it locally for offline viewing.
2. **Mistake Gallery**: The system shall provide a scrollable gallery of "Common Recycling Mistakes" that users can interact with to reveal correct practices.
3. **Quiz System**: The system shall generate multiple-choice quizzes based on the user's scanning history to reinforce learning.

### Module 4: User Profile & Persistence
1. **Progress Visualization**: The system shall display a dashboard showing total scans, total XP, current level, and streak history using visual charts or progress bars.
2. **Profile Management**: The system shall allow users to update their display name and profile picture, persisting these changes to both the local database and remote server.
3. **History Log**: The system shall maintain a persistent list of all previously analyzed items, allowing users to review their past scans sorted by date.

### Module 5: Authentication & Sync
1. **Hybrid Login**: The system shall provide "Guest Mode" for immediate access without credentials and "Registered Mode" (Email/Password) for data backup.
2. **Data Synchronization**: The system shall automatically sync local gamification data (XP, Level) with the cloud (Firestore) when an internet connection is available.
3. **Session Management**: The system shall maintain user login state across app restarts until explicitly logged out.

---

## B. Non-Functional Requirements (NFRs)
*Quality attributes describing how well the system performs.*

### NFR 1: AI Response Performance
**Requirement**: "The waste analysis scan shall provide feedback to the user within 5 seconds under standard 4G network conditions."
*   **Justification**: Waste sorting happens in real-time (e.g., standing in front of a bin). If the app takes too long to identify an item, users will abandon the app and simply throw the item away, defeating the purpose of SDG 12.5.
*   **Implementation**: We utilize `gemini-2.5-flash` (optimized for speed) and resize images to <1MB before uploading to minimize latency.

### NFR 2: Offline Reliability
**Requirement**: "The system shall allow users to view their profile, history, and the daily fact even without an active internet connection."
*   **Justification**: Recycling bins are often located in basements or areas with poor signal. To ensure consistent behavior (SDG 12.8 awareness), the app must remain functional for core tasks regardless of connectivity.
*   **Implementation**: We use the **Room Database** (local caching) as the "single source of truth" for the UI, which syncs with Firebase only when a network is available (Offline-First Architecture).

### NFR 3: Usability & Accessibility
**Requirement**: "The scanning interface shall require no more than 2 taps from the home screen to initiate and complete a waste analysis."
*   **Justification**: To encourage habit formation among general public users (who may not be tech-savvy), the friction to perform the primary action must be minimized.
*   **Implementation**: A floating action button (FAB) is placed centrally on the bottom navigation bar, accessible from any main screen.
