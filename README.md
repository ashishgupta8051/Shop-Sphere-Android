# Shop Sphere – Jetpack Compose Learning Project

## About the Project

Hey! This project is created to gain hands-on experience with **Jetpack Compose** and modern Android development.

We will use an existing Flutter application, **Shop Sphere**, located inside the `FlutterProjects` folder, as a reference and recreate its functionality and UI using native Android development with Kotlin and Jetpack Compose.

The primary goal is to understand how to build a modern Android application from scratch, explore the latest Android development tools and libraries, and follow recommended architecture and coding practices.

## Goals

- **Learn Jetpack Compose:** Understand declarative UI development, composable functions, layouts, modifiers, state management, and recomposition.
- **Recreate the Flutter App:** Use the existing Shop Sphere Flutter application as a reference to implement the same screens, features, and user experience in native Android.
- **Integrate APIs Using Ktor:** Learn to make network requests, handle API responses, serialize and deserialize JSON, and manage network errors using Ktor Client.
- **Implement Modern Android Architecture:** Follow clean architecture principles and use the MVVM (Model-View-ViewModel) pattern.
- **Manage UI State:** Explore Compose state management, ViewModel, Kotlin Coroutines, and Kotlin Flow.
- **Handle Navigation:** Implement screen navigation using Navigation Compose.
- **Implement Dependency Injection:** Use Hilt to manage dependencies and improve modularity and testability.
- **Work with Local Storage:** Explore Room Database and DataStore for local data persistence.
- **Handle Loading and Error States:** Build responsive UI states for loading, success, empty data, and API failures.
- **Write Clean and Maintainable Code:** Follow SOLID principles, separation of concerns, and modern Android development best practices.
- **Explore Testing:** Write unit tests for ViewModels, repositories, and business logic.

## Technologies & Libraries

| Area                     | Choice                            |
| ------------------------ | --------------------------------- |
| Language                 | Kotlin                            |
| UI Framework             | Jetpack Compose                   |
| Architecture             | MVVM, Clean Architecture          |
| Networking               | Ktor Client                       |
| Asynchronous Programming | Kotlin Coroutines & Flow          |
| Navigation               | Navigation Compose                |
| Dependency Injection     | Hilt                              |
| Local Database           | Room                              |
| Preferences Storage      | DataStore                         |
| Serialization            | Kotlinx Serialization             |
| Image Loading            | Coil                              |
| Build System             | Gradle with Kotlin DSL            |
| Testing                  | JUnit, MockK, Compose UI Testing  |

## Development Approach

1. Analyze the existing Shop Sphere Flutter application and understand its screens, features, and API integrations.
2. Set up a new native Android project using Kotlin and Jetpack Compose.
3. Recreate the Flutter application's UI using reusable Compose components.
4. Configure Ktor Client and integrate the required APIs.
5. Implement the repository and ViewModel layers to manage data and UI state.
6. Add navigation between screens and handle application state.
7. Implement local data storage wherever required.
8. Test the application, fix bugs, and optimize performance.
9. Refactor the code to follow modern Android development practices.

## Getting Started

1. Clone the repository and open the project in Android Studio.
2. Let Gradle sync and download the required dependencies.
3. Run the `app` module on an emulator or a physical device.

You can also build from the command line:

```bash
./gradlew assembleDebug
```

## Expected Outcome

By the end of this project, I aim to have a fully functional native Android version of Shop Sphere, built using Jetpack Compose and modern Android libraries.

More importantly, this project will serve as a practical learning experience to understand how modern Android applications are designed, developed, structured, and maintained.

**The main focus is learning by building, exploring modern Android development, and applying that knowledge to a real-world application.**
