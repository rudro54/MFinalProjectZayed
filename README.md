# EasyTM — Simple Time Management

EasyTM is a focused session/timer app for tracking short daily routines (morning/evening). It provides quick-start timers, editable session times and durations, session history with reflections, and lightweight persistence and networking options. This README consolidates the project purpose, architecture, API references, data models, package layout, and planned enhancements.

---

## Table of Contents
- Overview
- Problem Description
- Features Overview
- System Architecture
- Use Case Diagram
- Technology Stack
- Package Hierarchy
- API Reference
- Data Models
- How to Build & Run
- Future Enhancements & Limitations
- Wholeness / SCI Connection
- Contributing
- License

---

## Overview

EasyTM — Simple Time Management

A focused session app for tracking morning/evening sessions with editable time/duration, timers, history, and reflections. The app is implemented in Kotlin using Jetpack Compose and follows Clean Architecture (Presentation -> Domain -> Data).

---

## Problem Description

- Problem
  - People struggle to establish and maintain short daily focused sessions (e.g., morning/evening routines): inconsistent scheduling, forgotten sessions, unclear duration tracking, and limited reflection capture.

- Target users
  - Busy professionals, students, habit builders, and mindfulness practitioners who want a lightweight, low-friction way to time and track short sessions.

- Why this solution is relevant
  - EasyTM provides quick start timers, editable session time/duration, and a simple history/reflection flow — lowering barriers to consistent practice and enabling measurable habit formation.

---

## Features Overview

1. CRUD for Sessions
   - Create, edit, delete, and start timed sessions; local UI state + ViewModel wiring.

2. Local persistence (Room)
   - Session entity, DAO, repository; stores history, durations, timestamps, and reflections.

3. Networking (Retrofit)
   - Fetch daily quotes, authenticate users, and optionally sync session history with a backend.

4. Background tasks (WorkManager)
   - Schedule daily reminders, periodic syncs or backups, and background uploads.

5. Preferences (DataStore)
   - Persist user settings: default durations, preferred times, theme, and onboarding flags.

6. Generative AI (optional)
   - Generate reflection prompts, summarize session history, or suggest durations (experimental).

7. Navigation 3 (Jetpack Compose)
   - Typed routes for Home, Timer, History, SignIn; navigation arguments for session type/duration.

---

## System Architecture

Clean Architecture split into three main layers with clear dependencies: Presentation -> Domain -> Data.

- Presentation (UI)
  - Responsibility: UI state, Compose screens, ViewModels, navigation, input validation, and formatting for display.
  - Examples: `HomeScreen.kt`, `HomeViewModel`

- Domain (Business rules)
  - Responsibility: Pure business logic, use cases (interactors), entities, repository interfaces.
  - Examples: `CreateSessionUseCase`, `GetSessionsUseCase`, `Session` entity, `SessionRepository` interface.

- Data (Implementation)
  - Responsibility: Concrete implementations of repository interfaces, persistence (Room), network (Retrofit), mappers/DTOs.
  - Examples: `RoomSessionDao`, `SessionRepositoryImpl`, `RetrofitApi`, `PreferencesDataStore`.

Diagram (relationships):

```
Presentation (Compose UIs, ViewModels)
   ↓
Domain (UseCases, Entities, Repository interfaces)
   ↓
Data (Room, Retrofit, RepositoryImpl, DTOs)
```

Sequence example (user edits session time/duration):
1. UI: User taps Edit on `HomeScreen` -> ViewModel handles intent.
2. ViewModel calls `UpdateSessionUseCase` in Domain.
3. Use case validates and calls `SessionRepository.updateSession(...)` (interface).
4. Data: `SessionRepositoryImpl` updates Room via `SessionDao`.
5. Repository emits updated sessions; ViewModel observes and UI recomposes.

---

## Use Case Diagram

Actors:
- User
- System (EasyTM app)
- Backend (optional sync)
- Notification Service (WorkManager / OS)

Primary use cases:
- Sign In / Sign Out
- View Dashboard / Quote
- Start Session (timer)
- Edit Session (time/duration)
- Schedule Reminder
- Store Session / Save Reflection
- View History
- Refresh Quote
- Sync Data (optional)

PlantUML representation (renderable):

```plantuml
@startuml
left to right direction
skinparam packageStyle rectangle

actor User
actor "Notification\nService" as Notification
actor Backend

package "EasyTM App" {
  usecase "Sign In / Sign Out" as UC_Auth
  usecase "View Dashboard / Quote" as UC_View
  usecase "Start Session (Timer)" as UC_Start
  usecase "Edit Session" as UC_Edit
  usecase "Schedule Reminder" as UC_Remind
  usecase "Store Session" as UC_Store
  usecase "Save Reflection" as UC_Reflect
  usecase "View History" as UC_History
  usecase "Refresh Quote" as UC_Quote
  usecase "Sync Data (optional)" as UC_Sync
}

User --> UC_Auth
User --> UC_View
User --> UC_Start
User --> UC_Edit
User --> UC_History
User --> UC_Reflect
User --> UC_Quote

UC_Start --> UC_Store : stores session on completion
UC_Start .> UC_Remind : may include scheduling
UC_Store --> UC_Reflect : prompts for reflection
UC_Store --> UC_Sync : <<optional>> sync via backend
UC_Remind <-- Notification : triggers reminders

UC_Sync ..> Backend : communicates with
UC_Auth ..> Backend : authentication

note right of UC_Store
  Persistence: Room (local)
  Background: WorkManager (reminders/sync)
  Network: Retrofit (optional sync)
end note
@enduml
```

---

## Technology Stack

| Technology | Purpose | Usage in project |
|---|---|---|
| Kotlin | Primary language | App code across Presentation, Domain, Data; coroutines for async |
| Jetpack Compose | UI toolkit | Compose screens (Home, Timer, History), dialogs, SessionCard, QuoteBox |
| Room | Local database | Persist sessions, DAOs, entities, history queries |
| DataStore | Preferences | Persist default durations, preferred times, theme, onboarding flags |
| Retrofit | Networking | Fetch daily quotes, auth, optional backend sync |
| WorkManager | Background tasks | Schedule reminders, periodic syncs/backups, background uploads |
| Navigation 3 | In-app navigation | Typed routes for Home, Timer, History, SignIn; navigation args for session type/duration |
| Clean Architecture | Project structure | Presentation -> Domain -> Data layers, use cases, repository interfaces |
| Testing | QA & reliability | Unit tests for use cases, instrumentation/UI tests for Compose screens |
| Generative AI tools | Optional features | Generate reflection prompts, summarize history, suggest durations (experimental) |

---

## Package Hierarchy

A concise layout aligned with Clean Architecture:

```
app/src/main/java/com/example/finalprojectzayed
├── core
│   ├── model
│   │   └── Session.kt
│   └── util
│       ├── DateUtils.kt
│       └── Extensions.kt
├── domain
│   ├── model
│   │   └── SessionModel.kt
│   ├── repository
│   │   └── SessionRepository.kt
│   └── usecase
│       ├── GetSessionsUseCase.kt
│       ├── CreateSessionUseCase.kt
│       ├── UpdateSessionUseCase.kt
│       └── DeleteSessionUseCase.kt
├── data
│   ├── local
│   │   └── room
│   │       ├── SessionEntity.kt
│   │       ├── SessionDao.kt
│   │       └── AppDatabase.kt
│   ├── remote
│   │   └── retrofit
│   │       ├── ApiService.kt
│   │       └── NetworkModels.kt
│   ├── prefs
│   │   └── PreferencesDataStore.kt
│   ├── repository
│   │   └── SessionRepositoryImpl.kt
│   └── mapper
│       └── SessionMapper.kt
├── presentation
│   ├── navigation
│   │   ├── Screen.kt
│   │   └── NavGraph.kt
│   ├── screens
│   │   ├── home
│   │   │   ├── HomeScreen.kt
│   │   │   └── HomeViewModel.kt
│   │   ├── timer
│   │   │   ├── TimerScreen.kt
│   │   │   └── TimerViewModel.kt
│   │   └── history
│   │       ├── HistoryScreen.kt
│   │       └── HistoryViewModel.kt
│   ├── components
│   │   ├── SessionCard.kt
│   │   └── QuoteBox.kt
│   └── ui
│       └── Theme.kt
├── di
│   ├── AppModule.kt
│   ├── DatabaseModule.kt
│   ├── NetworkModule.kt
│   └── RepositoryModule.kt
└── worker
    └── ReminderWorker.kt
```

---

## API Reference

Base URLs
- Backend (replace with your server): `https://api.example.com/`
- Generative AI (example OpenAI): `https://api.openai.com/v1/` or custom GenAI `https://genai.example.com/`

Core endpoints (HTTP method — path — purpose)
- POST `/auth/login` — authenticate
- POST `/auth/logout` — invalidate token
- GET `/auth/me` — get current user
- GET `/quotes/daily` — fetch daily quote
- GET `/sessions` — list sessions
- GET `/sessions/{id}` — single session
- POST `/sessions` — create session
- PUT `/sessions/{id}` — update session
- DELETE `/sessions/{id}` — delete session
- POST `/sync` — optional bulk sync

Headers: `Authorization: Bearer {TOKEN}`, `Content-Type: application/json`

Retrofit interface examples are included in the `data/remote` package and can be adapted to your backend and GenAI provider.

---

## Data Models

Room Entity: `SessionEntity`

```kotlin
@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey val id: String,
    val type: String,               // e.g. "MORNING" | "EVENING"
    val durationMinutes: Int,
    val dateMillis: Long,
    val reflection: String? = null
)
```

Room Entity: `UserEntity` (Important: do NOT store plaintext passwords in production; use secure storage)

```kotlin
@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val password: String
)
```

Network DTO: `SessionDto`

```kotlin
data class SessionDto(
    val id: String?,
    val type: String,
    val durationMinutes: Int,
    val dateMillis: Long,
    val reflection: String? = null
)
```

Auth DTOs

```kotlin
data class AuthRequest(val email: String, val password: String)
data class UserDto(val id: String, val name: String, val email: String?)
data class AuthResponse(val token: String, val user: UserDto)
```

Mapping note: Map `SessionEntity <-> SessionDto` in the data layer (mappers) so domain models remain independent from persistence/network shapes.

---

## How to Build & Run

Prerequisites
- JDK 11+ or the version required by the project (check `build.gradle.kts`)
- Android SDK and a device/emulator or set up `adb` and `gradle` in PATH

Build and run from project root:

```bash
# assemble debug APK
./gradlew :app:assembleDebug

# install to a connected device/emulator (if adb is configured)
./gradlew :app:installDebug
```

Open the project in Android Studio for development, run, and Compose previews.

---

## Future Enhancements & Limitations

Enhancements
1. Add secure auth & sync (OAuth, JWT refresh, encrypted sync).
2. Replace local password storage with Android Keystore / EncryptedSharedPreferences.
3. Rich Generative AI features: summaries, personalized suggestions.
4. Smart scheduling & calendar integration, widgets, snooze.
5. Offline-first & conflict resolution strategies for multi-device.
6. Export/import and cloud backups (CSV/JSON, .ics export).
7. Improved UX & accessibility (onboarding, TalkBack, larger hit targets).
8. Analytics & A/B testing.
9. Integrations with Calendar, Google Fit, Slack, etc.
10. CI/CD, modularization, increased testing coverage.

Limitations / risks
- Local-only data without backend sync.
- Background reliability depends on OS/device.
- Privacy/cost implications for GenAI features; require opt-in.
- Plaintext password storage is insecure; migrate to secure storage.
- Battery/network impacts with frequent syncs or large models.

---

## Wholeness / SCI Connection

This project embodies the Science of Creative Intelligence (SCI) principle of wholeness by creating a coherent environment for attention, reflection, and habit formation: timed sessions, reflection prompts and summarized history help integrate discrete experiences into a unified sense of practice. Generative AI features (summaries, prompts) act as tools to reveal patterns and creative insights from personal data, supporting higher-order self-awareness without replacing lived experience. The Clean Architecture and persistent layers (Room, DataStore) reinforce structural integrity so user intentions, data, and UI remain aligned as a whole. Privacy and explicit opt-in for any AI processing preserve the integrity of the inner life the app aims to cultivate.

---

## Contributing

Contributions are welcome. Suggested workflow:
1. Fork the repository
2. Create a feature branch: `git checkout -b feat/my-feature`
3. Implement changes and add tests
4. Submit a pull request

Please avoid committing secrets or API keys. Use `.env` or Gradle properties for API keys and secure storage for tokens.

---

## License

This project is provided as-is. Add a license file (e.g., MIT) if you intend to open-source the repository.

---

## Next steps I can take for you
- Produce a slide deck (PowerPoint or Google Slides) based on the slides we outlined earlier.
- Convert this README into a more compact developer onboarding doc or contributor guide.
- Replace the plaintext password usage in `UserEntity` with a secure storage recommendation and implement code changes to avoid storing passwords in Room.

Tell me which of the above you'd like next.
