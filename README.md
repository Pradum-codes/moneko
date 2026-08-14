<img src="/assets/moneko_colored_v2.svg" width="500" height="600">

# Moneko - Personal Finance Android App

[![Android](https://img.shields.io/badge/Platform-Android-green.svg)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Language-Kotlin-blue.svg)](https://kotlinlang.org)
[![Compose](https://img.shields.io/badge/UI-Jetpack%20Compose-orange.svg)](https://developer.android.com/jetpack/compose)

A **local-first personal finance application** that works completely offline and syncs seamlessly when connected. Built with modern Android development practices and a robust offline-first architecture.

## Features

### Core Functionality
- **Expense Tracking** - Record and categorize your expenses
- **Income Management** - Track income from multiple sources  
- **Lending & Borrowing** - Manage money lent to or borrowed from others
- **Financial Overview** - Real-time balance calculations and insights

### Technical Highlights
- **Offline-First Architecture** - Works completely offline with background sync
- **Mobile-First Design** - Optimized for mobile experience
- **Optimistic UI Updates** - Instant feedback with conflict resolution
- **Robust Data Sync** - Built-in state machine for reliable synchronization
- **Local Database** - SQLite/Room for fast, reliable local storage

## Architecture

Moneko follows a **local-first, mobile-first** architecture:

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   Android App   │    │    Backend      │    │   Web Portal    │
│  (Primary UI)   │◄──►│   (Sync Hub)    │◄──►│   (Optional)    │
└─────────────────┘    └─────────────────┘    └─────────────────┘
         │                       │                       │
         ▼                       ▼                       ▼
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│ SQLite/Room DB  │    │   PostgreSQL    │    │    Browser      │
│   (Local)       │    │ (Authoritative) │    │    Cache        │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

### Design Principles
- **Mobile proposes, Backend disposes** - Mobile creates data, backend validates
- **Offline-first** - All functionality available without internet
- **Conflict resolution** - Server acts as authoritative source for conflicts
- **No derived data** - Balances computed in real-time, never stored

## Tech Stack

### Android App
- **Language:** Kotlin
- **UI Framework:** Jetpack Compose
- **Database:** Room (SQLite)
- **Architecture:** MVVM + Local-First
- **Minimum SDK:** 24 (Android 7.0)
- **Target SDK:** 36

### Backend (Planned)
- **Language:** TBD (Kotlin/Java/Go/Python)
- **Database:** PostgreSQL
- **API:** REST/GraphQL
- **Authentication:** TBD

### Web Portal (Planned)
- **Framework:** TBD (React/Vue/Angular)
- **Purpose:** Optional web access to data

## Getting Started

### Prerequisites
- Android Studio Arctic Fox or later
- JDK 11 or later
- Android SDK with API level 36

### Setup
1. **Clone the repository**
   ```bash
   git clone https://github.com/your-username/moneko.git
   cd moneko
   ```

2. **Open in Android Studio**
   - Open the `moneko-android` directory in Android Studio
   - Let Gradle sync complete

3. **Run the app**
   - Connect an Android device or start an emulator
   - Click Run or use `Ctrl+R`

### Project Structure
```
moneko/
├── moneko-android/          # Android application
│   ├── app/                 # Main app module
│   │   ├── src/main/        # Source code
│   │   └── build.gradle.kts # App-level build config
│   └── gradle/              # Gradle configuration
├── backend/                 # Future backend implementation
├── web/                     # Future web portal
├── FOUNDATION_SYSTEM_DESIGN.md  # System architecture
├── LOCAL_SCHEMA.md          # Database schema documentation
└── README.md               # This file
```

## Documentation

- [**Foundation System Design**](FOUNDATION_SYSTEM_DESIGN.md) - Complete system architecture and design decisions
- [**Local Schema**](LOCAL_SCHEMA.md) - Detailed database schema and entity relationships

## Authors

- **pradumcodes** - Initial work and architecture

## Acknowledgments

- Inspired by local-first software principles
- Built with modern Android development practices
- Designed for real-world offline usage scenarios

---

**Made with ❤️ for better personal finance management**
