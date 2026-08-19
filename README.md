# CodeTrack — DSA Tracking & Smart Spaced Repetition Mobile App

A full-stack native Android application with a FastAPI backend designed to help software engineers and students master Data Structures & Algorithms with personalized spaced-repetition schedules.

---

## 🏛️ System Architecture

```mermaid
graph TB
    subgraph AndroidApp["📱 Android Client (Kotlin + Jetpack Compose)"]
        UI["Compose UI Screens & Components\n(Material Design 3)"]
        VM["ViewModels\n(StateFlow / Coroutines)"]
        Repo["Repositories\n(Auth, Problem, Revision, Analytics)"]
        RoomDB[("Room Local DB\n(SQLite Cache)")]
        DataStore["DataStore\n(JWT Token & User Prefs)"]
        Retrofit["Retrofit Client\n+ AuthInterceptor (Bearer JWT)"]

        UI -->|User Events / State Observation| VM
        VM -->|Calls Use-cases| Repo
        Repo -->|Cache & Offline Read| RoomDB
        Repo -->|Session Token| DataStore
        Repo -->|REST API Calls| Retrofit
    end

    subgraph BackendService["⚡ Backend (FastAPI)"]
        API["FastAPI Routers\n(/auth, /problems, /revisions, /analytics)"]
        AuthMid["JWT Auth Middleware\n(Bcrypt Hashing & Jose JWT)"]
        ORM["SQLAlchemy ORM Models\n(User, Problem, UserProblem, RevisionSchedule)"]
        DB[(PostgreSQL / SQLite DB)]

        Retrofit -->|HTTP / JSON (REST)| API
        API --> AuthMid
        AuthMid --> ORM
        ORM --> DB
    end
```

---

## 🧠 Smart Spaced Repetition Engine

```mermaid
sequenceDiagram
    autonumber
    actor User as Student
    participant Android as Android App
    participant Backend as FastAPI Backend
    participant DB as Database (SQLAlchemy)

    User->>Android: Tap "Mark as Solved"
    Android->>Backend: POST /api/problems/{id}/solve (Bearer Token)
    Backend->>DB: Upsert UserProblem (solved=True, solved_at=NOW)
    Backend->>DB: Delete previous pending revisions
    Backend->>DB: Insert 4 RevisionSchedule entries:<br/>• Day +1<br/>• Day +3<br/>• Day +7<br/>• Day +14
    Backend-->>Android: 200 OK ("Revision schedule created")
    Android-->>User: Show Spaced Schedule Timeline

    Note over User,DB: Next Day: Daily Revision Trigger
    User->>Android: Opens App / Dashboard
    Android->>Backend: GET /api/revisions/today
    Backend->>DB: SELECT WHERE revision_date <= today AND completed = false
    Backend-->>Android: List of Due Problems
    Android-->>User: Displays "Today's Revision (N Problems)"

    User->>Android: Tap "Mark Completed" on Problem
    Android->>Backend: POST /api/revisions/{id}/complete
    Backend->>DB: UPDATE RevisionSchedule SET completed = true
    Backend-->>Android: 200 OK ("Revision completed")
    Android-->>User: Update Streak & Target Progress
```

---

## 🗄️ Database Entity-Relationship Diagram (ERD)

```mermaid
erDiagram
    USER ||--o{ USER_PROBLEM : tracks
    USER ||--o{ REVISION_SCHEDULE : schedules
    PROBLEM ||--o{ USER_PROBLEM : categorized_in
    PROBLEM ||--o{ REVISION_SCHEDULE : targeted_for

    USER {
        int id PK
        string name
        string email UK
        string hashed_password
        datetime created_at
    }

    PROBLEM {
        int id PK
        string title
        string difficulty "Easy | Medium | Hard"
        string topic "Arrays | DP | Trees | ..."
        text description
        string link
    }

    USER_PROBLEM {
        int id PK
        int user_id FK
        int problem_id FK
        boolean solved
        boolean bookmarked
        text notes
        datetime last_attempted
        datetime solved_at
    }

    REVISION_SCHEDULE {
        int id PK
        int user_id FK
        int problem_id FK
        date revision_date
        boolean completed
        datetime created_at
    }
```

---

## 📱 Features

1. **JWT Authentication & Profile**
   - Clean email/password sign-up and login
   - Secure token storage with Jetpack DataStore Preferences
   - Automatic session restore on app start

2. **Home Dashboard**
   - Time-aware personal greeting (*"Good evening, Bhaumik 👋"*)
   - **🔥 Active Day Streak** banner with fire animations
   - Overall DSA completion progress ring & linear progress indicator
   - Quick metric cards: *Problems Solved*, *Attempted*, and *Revisions Due*
   - Today's pending revision cards with one-tap completion
   - Fast **"Continue Learning"** launcher

3. **Curated DSA Problem Library (75 Problems)**
   - 8 Core Categories: *Arrays, Strings, Binary Search, Linked List, Stack & Queue, Trees, Graphs, Dynamic Programming*
   - Difficulty distribution: 23 Easy, 32 Medium, 20 Hard
   - Search bar with debounced query execution
   - Topic filter chips and difficulty pill selectors
   - Bookmark toggle and instant solved checkmark status

4. **Problem Detail View**
   - Clean problem descriptions and LeetCode reference links
   - One-tap **"Mark as Solved"** toggle
   - **Smart Spaced-Repetition Schedule display** (Day 1, Day 3, Day 7, Day 14)
   - Personal notes & complexity breakdown with local/remote syncing
   - Bookmark indicator

5. **Smart Spaced Repetition Engine**
   - Automatically schedules revision sessions when a problem is solved:
     $$\text{Solved Today} \longrightarrow +1\text{ day} \longrightarrow +3\text{ days} \longrightarrow +7\text{ days} \longrightarrow +14\text{ days}$$
   - Dedicated Revision Screen with daily progress tracker and swipe/tap completion
   - Celebration state when all revisions are caught up

6. **Progress Analytics**
   - Active streak counter
   - Difficulty breakdown progress bars (Easy / Medium / Hard)
   - 7-day weekly activity bar chart
   - Topic mastery progress for all 8 categories

---

## 🧭 Android Navigation & Screen Flow

```mermaid
graph LR
    subgraph AuthFlow["Auth Flow"]
        Login["Login Screen"] <-->|Toggle| Signup["Sign Up Screen"]
    end

    subgraph MainContainer["Main Container (Bottom NavigationBar)"]
        Home["🏠 Dashboard Screen"]
        Library["📚 Problem Library"]
        Revision["🔄 Revision Screen"]
        Stats["📊 Analytics Screen"]
    end

    Detail["📝 Problem Detail Screen"]

    Login -->|JWT Success| Home
    Signup -->|JWT Success| Home
    Home -->|Tap "Continue Learning"| Library
    Home -->|Tap Revision Item| Detail
    Library -->|Select Problem| Detail
    Revision -->|Select Problem| Detail
    Detail -->|Back| MainContainer
```

---

## 🛠️ Architecture & Tech Stack

### Android App
- **Language**: Kotlin 2.0
- **UI Framework**: Jetpack Compose + Material Design 3 (Material You)
- **Architecture**: MVVM + Repository Pattern + Reactive `StateFlow`
- **Navigation**: Jetpack Navigation Compose with `NavigationBar` (state saving/restoring)
- **Networking**: Retrofit 2 + OkHttp + Gson + Auth Interceptor
- **Local Persistence**: Room Database (SQLite caching) + Jetpack DataStore
- **Async**: Kotlin Coroutines & Flow

### Backend
- **Framework**: FastAPI (Python 3.10+)
- **ORM**: SQLAlchemy
- **Database**: SQLite (local dev) / PostgreSQL (production-ready)
- **Authentication**: JWT (JSON Web Tokens) + Bcrypt password hashing
- **Server**: Uvicorn ASGI

---

## 🚀 How to Run

### 1. Start the Backend API

```bash
cd backend
pip install -r requirements.txt

# Seed the 75 curated DSA problems into the database
python seed_data.py

# Start the FastAPI server
uvicorn main:app --reload --host 0.0.0.0 --port 8000
```

- **Interactive API Documentation (Swagger)**: Open [http://localhost:8000/docs](http://localhost:8000/docs) in your browser.

---

### 2. Build & Run the Android App

1. Open **Android Studio** (Hedgehog / Iguana / Jellyfish / Ladybug or newer).
2. Select **Open** and choose the `codtrack/android` folder.
3. Android Studio will automatically sync Gradle and resolve dependencies using `gradle/libs.versions.toml`.
4. **API Base URL Configuration**:
   - **Android Emulator**: Uses `http://10.0.2.2:8000/` (configured by default in `AppModule.kt`).
   - **Physical Device**: Update `BASE_URL` in `com.codtrack.app.di.AppModule.kt` to your computer's local Wi-Fi IP (e.g., `http://192.168.1.100:8000/`).
5. Click **Run 'app'** (or press `Shift + F10`) to deploy to your emulator or physical Android phone.

---

## 📁 Repository Structure

```
codtrack/
├── backend/
│   ├── database.py              # SQLAlchemy engine & session factory
│   ├── models.py                # Database ORM models
│   ├── schemas.py               # Pydantic schemas for API requests/responses
│   ├── auth.py                  # JWT creation/verification & bcrypt hashing
│   ├── seed_data.py             # 75 Curated DSA problems
│   ├── test_api.py              # Automated endpoint validation script
│   ├── main.py                  # FastAPI app entry point & router mounting
│   ├── requirements.txt         # Python dependencies
│   └── routers/
│       ├── auth_router.py       # Signup, Login, Profile
│       ├── problems_router.py   # Problem listing, details, solve, bookmark, notes
│       ├── revision_router.py   # Spaced repetition revision queries & completion
│       └── analytics_router.py  # Overview stats, streak, topic & difficulty analytics
│
└── android/
    ├── settings.gradle.kts
    ├── build.gradle.kts
    ├── gradle/
    │   └── libs.versions.toml   # Modern version catalog
    └── app/
        ├── build.gradle.kts
        └── src/main/
            ├── AndroidManifest.xml
            └── java/com/codtrack/app/
                ├── CodeTrackApp.kt
                ├── MainActivity.kt
                ├── di/
                │   └── AppModule.kt             # Dependency Injection
                ├── util/
                │   ├── Resource.kt              # State wrapper
                │   └── TokenManager.kt          # DataStore Preferences
                ├── data/
                │   ├── remote/
                │   │   ├── ApiService.kt        # Retrofit API interface
                │   │   ├── AuthInterceptor.kt   # JWT header injector
                │   │   └── dto/                 # Request/response models
                │   ├── local/
                │   │   ├── AppDatabase.kt       # Room Database
                │   │   ├── dao/ProblemDao.kt    # Room DAO
                │   │   └── entity/ProblemEntity.kt
                │   └── repository/              # Clean architecture repositories
                │       ├── AuthRepository.kt
                │       ├── ProblemRepository.kt
                │       ├── RevisionRepository.kt
                │       └── AnalyticsRepository.kt
                └── ui/
                    ├── theme/                   # Material Design 3 theme
                    │   ├── Color.kt
                    │   ├── Type.kt
                    │   └── Theme.kt
                    ├── components/              # Reusable Composables
                    │   ├── DifficultyBadge.kt
                    │   ├── TopicChip.kt
                    │   ├── ProblemCard.kt       # ItemListCard pattern
                    │   ├── StatCard.kt
                    │   ├── ProgressRing.kt      # Custom Canvas Arc
                    │   └── StreakCounter.kt     # Fire streak banner
                    ├── navigation/
                    │   ├── Screen.kt            # Sealed routes & destinations
                    │   └── NavGraph.kt          # Navigation Compose + BottomNav
                    └── screens/
                        ├── auth/                # Login & Signup Screens + ViewModel
                        ├── dashboard/           # Home Dashboard + ViewModel
                        ├── problems/            # Problem Library & Detail + ViewModels
                        ├── revision/            # Spaced Repetition Screen + ViewModel
                        └── analytics/           # Progress Analytics Screen + ViewModel
```
