# GitHub Client (Android)

This is a native Android application built with **Kotlin** and **Jetpack Compose** that interacts with the GitHub REST API. It demonstrates modern Android development practices, including Declarative UI, MVVM architecture, and Coroutines.

## Build and Run

### Prerequisites
*   Android Studio Ladybug or newer.
*   JDK 17 or higher.

### Steps
1.  Clone this repository.
2.  Open the project in Android Studio.
3.  Sync Gradle project.
4.  Run the application on your android device.

### Test (APK)
1.  Go to the root `release/` directory and install the release APK on a device.
2.  Use token:
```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``` 
to log in for testing.

## Features

Based on the assignment requirements, this application implements the following features:

### 1. Anonymous Browsing
*   **Popular Repositories**: By default, the app displays a list of popular repositories (stars > 10,000).
*   **Search & Filter**: Users can filter repositories by **Programming Language** and sort them by **Stars**.
*   **Pagination**: Supports "pull-to-load-more" (infinite scrolling) to browse extensive lists of repositories.
*   **Repository Details**: Users can view detailed information about a repository (Owner, Description, Stars, Forks, Language) within the app, without launching an external browser.

### 2. User Authentication
*   **Login**: Users can log in using their GitHub Personal Access Token.
*   **Persistence**: Authentication status is persisted across application launches.
*   **Logout**: Users can log out to return to the anonymous browsing state.

### 3. User Actions (Authenticated)
*   **Profile**: View logged-in user's profile information.
*   **My Repositories**: Browse the list of repositories owned by the authenticated user.
*   **Create Issue**: Authenticated users can create new issues on their own repositories directly from the app.

### 4. UI/UX
*   **Declarative UI**: Built entirely with Jetpack Compose.
*   **Responsive Design**: Supports both **Portrait** and **Landscape** modes.
*   **Error Handling**: Graceful handling of network errors and loading states.

## Technical Stack

*   **Language**: [Kotlin](https://kotlinlang.org/)
*   **Minimum SDK**: API Level 24 (Target SDK: 34)
*   **UI Framework**: [Jetpack Compose](https://developer.android.com/jetpack/compose) (Material3)
*   **Architecture**: MVVM (Model-View-ViewModel)
*   **Networking**: [Retrofit](https://square.github.io/retrofit/) + [Gson](https://github.com/google/gson)
*   **Concurrency**: [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html) + Flow
*   **Navigation**: [Navigation Compose](https://developer.android.com/jetpack/compose/navigation)

## Project Structure

```
app/src/main/java/com/example/githubclient/
├── data/
│   ├── api/          # Retrofit API interfaces
│   ├── auth/         # Token management
│   ├── model/        # Data classes (Gson entities)
│   └── repository/   # Data repositories (Business logic)
├── ui/
│   ├── home/         # Home screen (Search & List)
│   ├── detail/       # Repository detail screen
│   ├── auth/         # Login screen
│   └── user/         # User profile & repos screen
```

## Unit Tests

### Run
```
./gradlew testDebugUnitTest
```

### Reports
```
app/build/reports/tests/testDebugUnitTest/index.html
```
