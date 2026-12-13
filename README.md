
# 🌍 Edu Lingo

### Learn Languages. Discover Words. Connect the World.

**Edu Lingo** is a modern, multilingual native Android learning and dictionary application designed to make language learning more interactive, accessible, and enjoyable.

Supporting **Bangla (বাংলা), English, Arabic (العربية), and Urdu (اردو)**, Edu Lingo brings together multilingual dictionary search, structured language learning, interactive exercises, pronunciation assistance, AI-powered voice tutoring, and offline-first learning experiences in one application.

Built with **Kotlin, Jetpack Compose, Material 3, Firebase, and modern Android technologies**, Edu Lingo combines an engaging learning experience with a scalable Android architecture.

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android"/>
  <img src="https://img.shields.io/badge/Language-Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin"/>
  <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose"/>
  <img src="https://img.shields.io/badge/Backend-Firebase-FFCA28?style=for-the-badge&logo=firebase&logoColor=black" alt="Firebase"/>
</p>

<p align="center">
  <a href="https://drive.google.com/uc?export=download&id=1fKQqJMqW0UOpaE0lNYmkBzh3RIUnz0Ri">
    <img src="https://img.shields.io/badge/Download-Edu%20Lingo%20APK-2EA44F?style=for-the-badge&logo=android&logoColor=white" alt="Download Edu Lingo APK"/>
  </a>
</p>

---

## 📖 Table of Contents

- [Project Overview](#-project-overview)
- [Project Vision](#-project-vision)
- [Supported Languages](#-supported-languages)
- [Key Features](#-key-features)
- [Multilingual Dictionary](#-multilingual-dictionary)
- [Language Learning System](#-language-learning-system)
- [Interactive Exercises](#-interactive-exercises)
- [AI Voice Tutor](#-ai-voice-tutor)
- [Pronunciation and Speech](#-pronunciation-and-speech)
- [Offline-First Architecture](#-offline-first-architecture)
- [Authentication and User Accounts](#-authentication-and-user-accounts)
- [Learning Progress and Gamification](#-learning-progress-and-gamification)
- [Admin Mode](#-admin-mode)
- [Application Architecture](#-application-architecture)
- [Technology Stack](#-technology-stack)
- [Data Architecture](#-data-architecture)
- [Security and Privacy](#-security-and-privacy)
- [Project Structure](#-project-structure)
- [Getting Started](#-getting-started)
- [Firebase Configuration](#-firebase-configuration)
- [Build and Installation](#-build-and-installation)
- [Testing](#-testing)
- [Production Readiness](#-production-readiness)
- [Future Development](#-future-development)
- [Contributing](#-contributing)
- [Disclaimer](#-disclaimer)
- [Developer](#-developer)
- [License](#-license)

---

## 🚀 Project Overview

Edu Lingo is a four-language educational ecosystem built specifically for people who want to learn, understand, translate, and practice different languages.

Unlike a traditional dictionary application, Edu Lingo combines dictionary functionality with structured language learning and interactive practice.

The application supports four major languages:

- 🇧🇩 Bangla
- 🇬🇧 English
- 🇸🇦 Arabic
- 🇵🇰 Urdu

Users can explore vocabulary, understand word meanings, discover grammatical classifications, practice pronunciation, complete learning exercises, and improve their language skills.

### Core Application Modules

| Module | Purpose |
|---|---|
| Home | Learning overview and quick access |
| Learn | Structured language learning |
| Dictionary | Multilingual word discovery |
| Practice | Interactive exercises and challenges |
| Profile | Personal learning progress and settings |
| AI Voice Tutor | AI-assisted language practice |
| Admin Mode | Authorized application management |

### Project Vision

To create an accessible, intelligent, and engaging multilingual learning platform that helps users overcome language barriers through vocabulary discovery, structured education, interactive practice, and AI-assisted learning.

---

## 🎯 Project Vision and Objectives

Edu Lingo is designed around the following principles:

1. **Multilingual Accessibility:** Support four languages within one unified application.
2. **Practical Learning:** Help users learn through interactive exercises rather than passive reading.
3. **Dictionary Intelligence:** Provide useful meanings, translations, and grammatical information.
4. **Offline Accessibility:** Make previously available dictionary and learning content accessible without an internet connection.
5. **Pronunciation Assistance:** Help users understand and practice spoken language.
6. **Personalized Learning:** Track vocabulary, learning progress, XP, and streaks.
7. **AI-Assisted Education:** Provide conversational language-learning assistance.
8. **User-Friendly Experience:** Deliver a consistent and accessible Android interface.
9. **Data Security:** Protect user accounts and personal learning information.
10. **Scalability:** Support future language, vocabulary, and learning-content expansion.

---

## 🌐 Supported Languages

Edu Lingo supports four languages with directional language selection.

| Language | Native Name | Language Code | Text Direction |
|---|---|---|---|
| Bangla | বাংলা | bn | LTR |
| English | English | en | LTR |
| Arabic | العربية | ar | RTL |
| Urdu | اردو | ur | RTL |

### 12 Directional Language Combinations

Four supported languages provide twelve possible source-to-target combinations.

| Source Language | Available Target Languages |
|---|---|
| Bangla | English, Arabic, Urdu |
| English | Bangla, Arabic, Urdu |
| Arabic | Bangla, English, Urdu |
| Urdu | Bangla, English, Arabic |

This allows users to learn in either direction.

For example:

- Bangla → English
- English → Bangla
- Bangla → Arabic
- Arabic → Bangla
- English → Urdu
- Urdu → English

### Multilingual Interface Requirements

The application is designed to support:

- Language-specific typography.
- Right-to-left Arabic and Urdu layouts.
- Left-to-right Bangla and English layouts.
- Appropriate text alignment.
- Multilingual vocabulary presentation.
- Language-aware search.
- Consistent localization.
- Proper handling of mixed-language text.

---

## ✨ Key Features

### 📚 1. Universal Multilingual Dictionary

The dictionary is one of the central components of Edu Lingo.

Users can search for words and explore their meanings across all four supported languages.

Features include:

- Search words in supported languages.
- Multilingual word meanings.
- Cross-language translations.
- Grammatical classifications.
- Word definitions.
- Vocabulary exploration.
- Word pronunciation.
- Saved vocabulary.
- Recent search history.
- Offline dictionary access.
- Online dictionary lookup where available.

### 🔎 2. Intelligent Word Search

The dictionary is designed around universal word discovery.

A user should be able to search for a word regardless of whether it is written in Bangla, English, Arabic, or Urdu.

Search results can include:

- Original word.
- Language identification.
- Translations in other supported languages.
- Word meanings.
- Parts of speech.
- Grammatical classifications.
- Pronunciation information.
- Related vocabulary.

**Example:**

Searching for `Book` should allow the user to explore its available translations and linguistic information in Bangla, Arabic, and Urdu.

The actual availability of meanings depends on the dictionary data source.

### 📖 3. Structured Learning Path

Edu Lingo includes a five-world learning journey designed to organize lessons into progressive learning stages.

Learning content can be organized around:

- Basic vocabulary.
- Everyday communication.
- Common expressions.
- Grammar foundations.
- Practical language usage.

The learning path is intended to help users progress gradually rather than study unrelated vocabulary.

### 🎮 4. Interactive Learning Experience

Learning is supported through multiple exercise formats.

The application includes 14 exercise types designed to encourage active participation and knowledge retention.

### 🔊 5. Pronunciation Assistance

Users can access pronunciation support through Android speech capabilities.

Features include:

- Text-to-Speech.
- Spoken vocabulary.
- Pronunciation practice.
- Speech recognition where supported.
- Language-specific speech configuration.

### 🤖 6. AI Voice Tutor

The AI Voice Tutor is designed to provide an interactive language-learning experience.

Its intended capabilities include:

- Conversational language practice.
- Vocabulary explanations.
- Grammar assistance.
- Learning-related questions.
- Contextual language guidance.
- Spoken interaction where supported.

AI responses are generated through the configured Firebase AI Logic integration.

### 🔐 7. Authentication and Guest Mode

Edu Lingo supports two main application access experiences:

- Guest Mode.
- Google Sign-In.

Guest Mode allows users to access supported learning and dictionary functionality without requiring an account.

Google Sign-In provides an authenticated experience for account-based synchronization.

### ☁️ 8. Cloud Synchronization

Authenticated users can synchronize supported learning information through Firebase.

Potential synchronized information includes:

- XP.
- Learning streaks.
- Saved vocabulary.
- Learning progress.
- Leaderboard information.

### 🛡️ 9. Secure Admin Mode

Edu Lingo includes an in-app administrative experience intended for authorized administrators.

Administrative responsibilities can include:

- Vocabulary management.
- Dictionary content management.
- Learning content management.
- Exercise management.
- User-related moderation.
- Learning-content maintenance.
- Application administration.

Administrative access must be enforced through trusted authorization and Firebase Security Rules.

---

## 📖 Multilingual Dictionary

The dictionary is designed as a universal word-discovery system.

### Search Experience

The search workflow:

```text
Open Dictionary
      |
      v
Enter Any Supported Word
      |
      v
Identify Source Language
      |
      v
Search Local Dictionary
      |
      v
Retrieve Available Meanings
      |
      v
Display Multilingual Results
      |
      v
Explore Grammar and Pronunciation
      |
      v
Save Vocabulary or Continue Learning
```

### Dictionary Result Structure

A dictionary entry may contain:

| Field | Description |
|---|---|
| Word | Original vocabulary |
| Language | Source language |
| Translation | Available translations |
| Meaning | Definition or explanation |
| Part of Speech | Grammatical classification |
| Pronunciation | Spoken representation |
| Examples | Usage examples where available |
| Related Words | Related vocabulary where available |

### Grammatical Classification

Dictionary entries should support relevant grammatical classifications, including:

- Noun.
- Verb.
- Adjective.
- Adverb.
- Pronoun.
- Preposition.
- Conjunction.
- Interjection.

Language-specific grammatical information should be displayed only when supported by the underlying dictionary data.

### Offline and Online Lookup

Edu Lingo follows an offline-first dictionary approach.

**Offline:**

- Search locally available vocabulary.
- Display cached dictionary entries.
- Access previously stored learning content.
- Review saved vocabulary.

**Online:**

- Retrieve additional dictionary information.
- Perform live Wiktionary lookups where configured.
- Synchronize supported user data.
- Access AI-powered learning assistance.

Online lookup should supplement local dictionary functionality rather than become a requirement for basic offline dictionary access.

---

## 🎓 Language Learning System

Edu Lingo uses a structured learning experience to help users develop language skills progressively.

### Five-World Learning Path

The learning experience is organized into five learning worlds.

Each world can contain:

- Learning units.
- Lessons.
- Vocabulary collections.
- Exercises.
- Progress indicators.
- Completion states.
- Learning milestones.

The learning structure is intended to make progress understandable and encourage consistent practice.

### Learning Progression

```text
Learning Home
      |
      v
Select Target Language
      |
      v
Choose Learning Path
      |
      v
Enter Learning World
      |
      v
Select Unit
      |
      v
Complete Lessons
      |
      v
Practice Exercises
      |
      v
Earn Learning XP
      |
      v
Track Progress
      |
      v
Unlock Next Learning Stage
```

### Learning Content

Learning material can cover:

- Everyday vocabulary.
- Common phrases.
- Greetings.
- Numbers.
- Time and dates.
- Food and daily activities.
- Travel expressions.
- Conversations.
- Grammar foundations.

---

## 🎮 Interactive Exercises

Edu Lingo includes 14 exercise types.

These exercises are intended to make learning more engaging and reinforce vocabulary and language understanding.

The exercise system should provide appropriate feedback, answer validation, and learning progress updates.

### Exercise Design Principles

- Clear instructions.
- Understandable questions.
- Immediate feedback.
- Correct-answer validation.
- Progress tracking.
- Consistent difficulty.
- Accessible interaction.
- Reusable exercise components.

Each exercise should be connected to the appropriate learning unit and language direction.

---

## 🤖 AI Voice Tutor

The AI Voice Tutor introduces conversational assistance into the learning experience.

### AI Learning Capabilities

- Explain vocabulary.
- Explain grammatical concepts.
- Answer language-learning questions.
- Provide contextual explanations.
- Support conversational practice.
- Assist with language understanding.
- Provide learning-related feedback.

### AI Integration Architecture

```text
User
 |
 v
AI Voice Tutor Interface
 |
 v
Input and Speech Processing
 |
 v
Firebase AI Logic
 |
 v
Configured Gemini Model
 |
 v
Generated Learning Response
 |
 v
Response Presentation
 |
 v
Text or Spoken Output
```

### AI Reliability

AI-generated information should be treated as educational assistance rather than guaranteed authoritative linguistic information.

The application should:

- Handle network failures.
- Handle unavailable AI services.
- Display understandable error messages.
- Avoid exposing private credentials.
- Apply appropriate usage limits.
- Protect user information.

Firebase AI Logic documentation:

https://firebase.google.com/docs/ai-logic/get-started

---

## 🔊 Pronunciation and Speech

Edu Lingo uses Android speech capabilities to support language learning.

### Text-to-Speech

Text-to-Speech can be used to:

- Hear vocabulary pronunciation.
- Listen to learning phrases.
- Review spoken examples.
- Support listening practice.

### Speech Recognition

Where available and configured, speech recognition can support:

- Spoken vocabulary input.
- Voice-based interaction.
- Pronunciation practice.
- Conversational learning.

Speech functionality depends on Android device capabilities, supported language configurations, and the availability of the relevant speech services.

---

## 📡 Offline-First Architecture

Offline accessibility is an important part of Edu Lingo.

The application is designed so that users can continue accessing locally available dictionary and learning content without requiring a permanent internet connection.

### Offline Capabilities

- Local dictionary search.
- Previously stored word meanings.
- Saved vocabulary.
- Cached learning content.
- Available lesson data.
- Local learning progress.
- Guest Mode access to supported features.

### Online-Dependent Capabilities

Certain services require an internet connection:

- Live Wiktionary lookup.
- Firebase cloud synchronization.
- Google Sign-In authentication.
- Firebase AI Logic requests.
- Online leaderboard updates.
- Retrieval of content that has not been cached.

### Synchronization Workflow

```text
Local Application Data
         |
         v
User Performs Action
         |
         v
Save Locally
         |
         v
Check Network Availability
         |
    +----+----+
    |         |
    v         v
 Offline    Online
    |         |
    v         v
Queue or   Sync with
Retain     Firebase
Changes       |
    |         v
    |      Update Local
    |      Application State
    |         |
    +----+----+
         |
         v
   Consistent UI State
```

Synchronization should account for conflicting updates and failed requests.

Firebase Firestore provides offline persistence and synchronization capabilities for Android applications:

https://firebase.google.com/docs/firestore/manage-data/enable-offline

---

## 🔐 Authentication and User Accounts

Edu Lingo supports Guest Mode and authenticated account access.

### Guest Mode

Guest Mode is designed to make the application accessible without requiring registration.

Supported functionality depends on locally available application content.

Guest data should remain distinguishable from authenticated cloud-synchronized data.

### Google Sign-In

Authenticated users can sign in using Google authentication.

Account-based features may include:

- Cloud learning progress.
- XP synchronization.
- Learning streak synchronization.
- Saved vocabulary synchronization.
- Leaderboard participation.

### Authentication Principles

- Validate authenticated sessions.
- Protect private user information.
- Restrict access to account-owned data.
- Handle authentication failures.
- Support secure sign-out.
- Apply role-based authorization for administrative access.

---

## 🏆 Learning Progress and Gamification

Edu Lingo uses learning progress and gamification to encourage regular practice.

### Experience Points (XP)

XP can represent learning activity and completed exercises.

### Learning Streaks

Streaks help users monitor learning consistency over time.

### Saved Vocabulary

Users can save important words for future review.

### Leaderboards

Authenticated users can participate in supported leaderboard experiences.

### Progress Tracking

Learning progress can include:

- Completed lessons.
- Completed exercises.
- Earned XP.
- Learning streaks.
- Saved vocabulary.
- Learning milestones.

Progress should be calculated consistently and validated before cloud synchronization.

---

## 🛡️ Admin Mode

Edu Lingo includes a secure in-app Admin Mode.

This is an Android application administration experience, not a separate web-based admin dashboard.

### Administrative Responsibilities

Depending on the configured permissions, administrators may manage:

- Dictionary vocabulary.
- Word meanings.
- Translation records.
- Grammatical classifications.
- Learning worlds.
- Learning units.
- Lessons.
- Exercise content.
- Educational resources.
- User-related moderation.

### Administrative Security

- Verify administrator identity.
- Enforce role-based permissions.
- Protect privileged operations.
- Restrict unauthorized database modifications.
- Validate administrative input.
- Maintain administrative activity records where configured.

**Important:** Hiding administrative screens in the Android UI is not sufficient security. Privileged database operations must also be protected by Firebase Security Rules or trusted backend services.

---

## 🏗️ Application Architecture

Edu Lingo is a native Android application built around modular application responsibilities.

### Architecture Principles

- Separation of concerns.
- Reusable UI components.
- Repository-based data access.
- Reactive UI state management.
- Offline-first data access.
- Modular feature organization.
- Centralized error handling.
- Secure authentication.
- Maintainable business logic.

### Architectural Layers

```text
┌──────────────────────────────────────┐
│             Presentation             │
│                                      │
│        Jetpack Compose UI            │
│        Screens and Components        │
│        ViewModels                    │
│        UI State                      │
└──────────────────┬───────────────────┘
                   |
                   v
┌──────────────────────────────────────┐
│                Domain                │
│                                      │
│        Business Logic                │
│        Use Cases                     │
│        Domain Models                 │
│        Learning Rules                │
└──────────────────┬───────────────────┘
                   |
                   v
┌──────────────────────────────────────┐
│                 Data                 │
│                                      │
│        Repository Layer              │
│        Local Data Sources             │
│        Remote Data Sources            │
│        Data Models                    │
└──────────────────┬───────────────────┘
                   |
          ┌────────┴────────┐
          |                 |
          v                 v
┌──────────────────┐  ┌──────────────────┐
│   Local Storage  │  │  Firebase Cloud  │
│                  │  │                  │
│  Dictionary      │  │ Authentication   │
│  Learning Data   │  │ Cloud Firestore  │
│  Saved Words     │  │ AI Logic         │
│  Cached Content  │  │ User Sync        │
└──────────────────┘  └──────────────────┘
```

### Data Management Strategy

The application should maintain a clear separation between:

- Local dictionary data.
- Remote dictionary information.
- Learning content.
- User-specific learning progress.
- Authentication state.
- AI-generated responses.
- Administrative data.

This separation helps prevent unnecessary coupling between application features.

---

## 🛠️ Technology Stack

| Category | Technology |
|---|---|
| Platform | Native Android |
| Programming Language | Kotlin |
| UI Framework | Jetpack Compose |
| Design System | Material 3 |
| Architecture | Modular Android Architecture |
| State Management | ViewModel / Reactive UI State |
| Authentication | Firebase Authentication |
| Google Authentication | Google Sign-In |
| Cloud Database | Cloud Firestore |
| AI Integration | Firebase AI Logic |
| AI Model | Configured Gemini Model |
| Dictionary Source | Local Dictionary / Wiktionary Lookup |
| Text-to-Speech | Android TextToSpeech |
| Speech Recognition | Android Speech Recognition APIs |
| Asynchronous Operations | Kotlin Coroutines and Flow |
| Build System | Gradle |
| Development Environment | Android Studio |

Actual dependency versions and integrations are defined by the project configuration.

---

## 🗄️ Data Architecture

Edu Lingo handles multiple categories of application data.

### Logical Data Entities

| Entity | Responsibility |
|---|---|
| Languages | Supported language definitions |
| Dictionary Entries | Word information and meanings |
| Translations | Cross-language vocabulary |
| Grammar | Grammatical classifications |
| Learning Worlds | Learning path organization |
| Learning Units | Structured learning stages |
| Lessons | Educational content |
| Exercises | Interactive learning activities |
| User Profiles | Account information |
| User Progress | Learning history and completion |
| Saved Vocabulary | Personal word collections |
| XP Records | Learning achievements |
| Streak Records | Learning consistency |
| Leaderboards | Supported user rankings |
| Admin Roles | Administrative authorization |

### Dictionary Data Model

A dictionary entry can conceptually contain:

```json
{
  "word": "Book",
  "language": "en",
  "translations": {
    "bn": "বই",
    "ar": "كتاب",
    "ur": "کتاب"
  },
  "partOfSpeech": "noun",
  "meanings": [],
  "pronunciation": "",
  "examples": []
}
```

This is an illustrative data structure, not a representation of a guaranteed production Firestore document.

### User Progress Model

A user progress record may contain:

```json
{
  "userId": "USER_ID",
  "xp": 0,
  "currentStreak": 0,
  "longestStreak": 0,
  "completedLessons": [],
  "savedVocabulary": [],
  "lastLearningDate": null
}
```

Production user records should use authenticated identifiers and trusted validation.

---

## 🔒 Security and Privacy

Edu Lingo is designed around secure account management and responsible data access.

### Security Requirements

- Firebase Authentication for account identity.
- Restrictive Firestore Security Rules.
- User-specific data ownership.
- Protected administrative operations.
- Secure role verification.
- Input validation.
- Safe synchronization.
- Controlled access to private user information.
- Secure handling of AI service requests.

### Privacy Principles

- Do not expose private user information.
- Do not expose authentication credentials.
- Do not place privileged service account keys inside the APK.
- Request microphone permissions only when required.
- Explain speech-related permission usage.
- Protect personal learning records.
- Avoid unnecessary collection of personal information.

### Firebase Security References

- Firebase Android Setup: https://firebase.google.com/docs/android/setup
- Firebase Authentication: https://firebase.google.com/docs/auth/android/start
- Cloud Firestore Security Rules: https://firebase.google.com/docs/firestore/security/get-started
- Firebase AI Logic: https://firebase.google.com/docs/ai-logic/get-started

---

## 📂 Project Structure

The following structure illustrates a recommended modular organization for Edu Lingo.

Actual source directories may differ according to the implemented project.

```text
EduLingo/
│
├── app/
│   └── src/
│       ├── main/
│       │   ├── java/
│       │   │   └── com/
│       │   │       └── edulingo/
│       │   │           │
│       │   │           ├── core/
│       │   │           │   ├── common/
│       │   │           │   ├── constants/
│       │   │           │   ├── navigation/
│       │   │           │   ├── permissions/
│       │   │           │   ├── theme/
│       │   │           │   └── utils/
│       │   │           │
│       │   │           ├── data/
│       │   │           │   ├── local/
│       │   │           │   ├── remote/
│       │   │           │   ├── repository/
│       │   │           │   └── models/
│       │   │           │
│       │   │           ├── domain/
│       │   │           │   ├── models/
│       │   │           │   ├── usecase/
│       │   │           │   └── repository/
│       │   │           │
│       │   │           ├── feature/
│       │   │           │   ├── home/
│       │   │           │   ├── learn/
│       │   │           │   ├── dictionary/
│       │   │           │   ├── practice/
│       │   │           │   ├── tutor/
│       │   │           │   ├── pronunciation/
│       │   │           │   ├── profile/
│       │   │           │   ├── auth/
│       │   │           │   └── admin/
│       │   │           │
│       │   │           ├── service/
│       │   │           ├── di/
│       │   │           ├── MainActivity.kt
│       │   │           └── EduLingoApplication.kt
│       │   │
│       │   ├── res/
│       │   └── AndroidManifest.xml
│       │
│       ├── test/
│       └── androidTest/
│
├── gradle/
│   └── libs.versions.toml
│
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
├── .gitignore
└── README.md
```

---

## ⚙️ Getting Started

Follow these steps to configure and run Edu Lingo locally.

### Prerequisites

Make sure you have:

- Android Studio.
- Compatible JDK.
- Android SDK.
- Git.
- Android device or emulator.
- Firebase account for cloud-dependent features.

### 1. Clone the Repository

```bash
git clone YOUR_EDU_LINGO_REPOSITORY_URL
```

```bash
cd EduLingo
```

Replace the repository URL with your actual GitHub repository URL.

### 2. Open the Project

1. Open Android Studio.
2. Select **Open**.
3. Choose the Edu Lingo project directory.
4. Wait for Gradle synchronization.
5. Resolve any environment-specific configuration requirements.

### 3. Configure Firebase

Open:

https://console.firebase.google.com/

1. Create a Firebase project or select an existing one.
2. Register the Android application.
3. Use the exact application ID configured in Gradle.
4. Download `google-services.json`.
5. Place the file inside the app module.

Expected location:

```text
EduLingo/
└── app/
    └── google-services.json
```

### 4. Enable Firebase Services

Enable the services required by the project:

- Firebase Authentication.
- Google Sign-In.
- Cloud Firestore.
- Firebase AI Logic.
- Firebase App Check, where configured.

Configure the necessary authentication providers and database security rules.

### 5. Configure Firebase AI Logic

For AI-powered features:

1. Open Firebase Console.
2. Select the Firebase project.
3. Navigate to AI Services → AI Logic.
4. Complete the provider setup.
5. Configure the required Android SDK dependencies.
6. Configure App Check.
7. Verify AI requests from the application.

Firebase AI Logic setup documentation:

https://firebase.google.com/docs/ai-logic/get-started

### 6. Configure Application Permissions

Review the Android manifest and configure only the permissions required by the application.

Depending on the implemented features, these may include:

- Internet access.
- Microphone access for voice interactions.

Speech and audio functionality should request permissions at the appropriate time rather than unnecessarily during application startup.

### 7. Sync Gradle

In Android Studio:

**File → Sync Project with Gradle Files**

Wait for synchronization to complete.

---

## ▶️ Build and Installation

### Build Debug APK

Linux/macOS:

```bash
./gradlew assembleDebug
```

Windows:

```powershell
.\gradlew.bat assembleDebug
```

### Install on Android Device

Linux/macOS:

```bash
./gradlew installDebug
```

Windows:

```powershell
.\gradlew.bat installDebug
```

### Run from Android Studio

1. Connect an Android device or start an emulator.
2. Select the Edu Lingo application configuration.
3. Click **Run**.
4. Wait for installation.
5. Open Edu Lingo.

### Generated APK Location

```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## 🧪 Testing

Testing should cover the critical learning, dictionary, synchronization, and security workflows.

### Unit Testing

Test:

- Language selection.
- Language direction handling.
- Dictionary search.
- Translation lookup.
- Grammatical classification.
- Learning progression.
- Exercise validation.
- XP calculations.
- Streak calculations.
- Repository operations.
- ViewModel state management.

Run:

```bash
./gradlew test
```

### Android Instrumentation Testing

Test:

- Application navigation.
- Guest Mode.
- Google Sign-In.
- Dictionary search.
- Offline dictionary access.
- Learning lessons.
- Exercise interactions.
- Pronunciation features.
- AI Voice Tutor.
- Profile management.
- Administrative access restrictions.

Run:

```bash
./gradlew connectedAndroidTest
```

### Firebase Security Testing

Verify:

- Unauthorized users cannot access private data.
- Users cannot modify other users' learning records.
- Administrative operations require authorization.
- Invalid data is rejected.
- Cloud synchronization handles failures.
- Authentication and role changes are handled correctly.

---

## 🚀 Production Readiness

Before distributing Edu Lingo as a production Android application, review the following requirements.

### Application Quality

- [ ] Verify all main application screens.
- [ ] Verify all four supported languages.
- [ ] Verify all 12 directional language combinations.
- [ ] Verify Arabic and Urdu RTL layouts.
- [ ] Verify universal dictionary search.
- [ ] Verify grammatical classifications.
- [ ] Verify offline dictionary functionality.
- [ ] Verify online dictionary lookup.
- [ ] Verify all five learning worlds.
- [ ] Verify the 14 exercise types.
- [ ] Verify pronunciation functionality.
- [ ] Verify AI Voice Tutor behavior.
- [ ] Verify Guest Mode.
- [ ] Verify Google Sign-In.
- [ ] Verify learning progress synchronization.
- [ ] Verify Admin Mode authorization.
- [ ] Verify application behavior without internet access.

### Firebase Readiness

- [ ] Configure the production Firebase project.
- [ ] Configure authentication providers.
- [ ] Deploy restrictive Firestore Security Rules.
- [ ] Verify user data ownership.
- [ ] Verify administrative permissions.
- [ ] Configure Firebase AI Logic.
- [ ] Configure App Check where required.
- [ ] Verify production cloud synchronization.

### Performance and Reliability

- [ ] Optimize dictionary search.
- [ ] Avoid unnecessary database reads.
- [ ] Handle network failures.
- [ ] Handle unavailable AI services.
- [ ] Handle empty search results.
- [ ] Handle speech-service errors.
- [ ] Verify offline functionality.
- [ ] Verify synchronization recovery.
- [ ] Test on different Android screen sizes.

### Release Build

Generate a release APK:

```bash
./gradlew assembleRelease
```

Generate an Android App Bundle:

```bash
./gradlew bundleRelease
```

Configure secure release signing before distribution.

Never commit private signing keys, keystore passwords, or privileged Firebase credentials to GitHub.

---

## 🛣️ Future Development

Potential improvements for Edu Lingo include:

### Advanced Dictionary

- Expanded multilingual vocabulary.
- More detailed grammatical analysis.
- Additional example sentences.
- Improved contextual translations.
- Advanced vocabulary filtering.
- Personalized word collections.

### Advanced Learning

- Additional learning worlds.
- More lesson categories.
- Adaptive difficulty.
- Personalized learning recommendations.
- Expanded exercise formats.
- Advanced vocabulary revision.
- Spaced repetition.

### AI Improvements

- More advanced conversational tutoring.
- Context-aware vocabulary assistance.
- Improved pronunciation feedback.
- Personalized AI learning plans.
- More language-specific explanations.

### Platform Improvements

- Enhanced offline synchronization.
- Improved accessibility.
- More advanced progress analytics.
- Expanded localization.
- Better learning notifications.
- Improved performance.

These are potential enhancements and should not be interpreted as currently implemented features.

---

## 🤝 Contributing

Contributions, suggestions, and bug reports are welcome.

### Contribution Guidelines

1. Fork the repository.
2. Create a feature branch.
3. Implement your changes.
4. Add or update relevant tests.
5. Verify existing functionality.
6. Submit a pull request.

Example:

```bash
git checkout -b feature/your-feature-name
```

Please keep contributions:

- Focused.
- Maintainable.
- Secure.
- Well-documented.
- Consistent with the existing architecture.

---

## ⚠️ Disclaimer

Edu Lingo is an independent educational software project.

It is not officially affiliated with or endorsed by Duolingo, Wiktionary, Google, or any other third-party educational or language platform.

Dictionary definitions, translations, and grammatical information may depend on the underlying data sources.

AI-generated educational responses may contain inaccuracies and should not be treated as guaranteed authoritative linguistic information.

Some application features require an internet connection, while offline functionality depends on previously available local or cached content.

Third-party services are subject to their respective terms, availability, and usage policies.

---

## 👨‍💻 Developer

**Developed by Mohammad Arman**

- GitHub: [@Mohammadarman1357](https://github.com/Mohammadarman1357)
- GitHub Projects: [Explore My Repositories](https://github.com/Mohammadarman1357)

---

## 📄 License

No license has been specified yet.

Unless a license is added to this repository, all rights are reserved by the copyright holder. Please contact the repository owner before redistributing or using the source code outside the permissions granted by GitHub.

---

<p align="center">
  <strong>🌍 Edu Lingo</strong>
  <br/>
  Learn Languages. Discover Words. Connect the World.
  <br/><br/>
  Built with ❤️ by Mohammad Arman.
</p>
