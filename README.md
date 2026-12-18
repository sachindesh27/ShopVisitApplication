# Shop Visit

Android starter project using Kotlin, Jetpack Compose, Hilt, WorkManager, and Room.

## Open and run

Open this folder in Android Studio, allow Gradle sync to finish, then run the `app` configuration on an emulator or device. The project uses JDK 17, Android Gradle Plugin 8.13.2, and compile/target SDK 36.

The visit form requires a shop name and outcome, and accepts optional notes. Room persists the visit timestamp, sync status, and retry count with each visit. A Room migration preserves existing records when upgrading from database version 1. A unique periodic WorkManager job syncs pending visits through an in-memory fake remote gateway. It requires a connected network and retries failures with exponential backoff. Replace `FakeShopVisitRemoteGateway` with a real API implementation when a backend is available.

The sync and retry behavior has unit tests in `app/src/test/java/com/example/shopvisit/domain/usecase/SyncPendingShopVisitsTest.kt`.

## Structure

- `presentation`: Compose screen and ViewModel
- `domain`: visit model, repository contract, and use cases
- `data`: Room entities, DAO, database, and repository implementation
- `di`: Hilt database and repository bindings
- `work`: Hilt-enabled WorkManager worker

Dependency versions are centralized in `gradle/libs.versions.toml`.



| Empty Screen | Visit List Screen | Add Visit Screen |
| :---: | :---: | :---: |
| <img src="https://github.com/user-attachments/assets/82c013d6-e9fb-4664-9d85-384dec876fc6" width="250" alt="Empty Screen" /> | <img src="https://github.com/user-attachments/assets/700b5537-5a39-4fa6-bc7f-1342000a4558" width="250" alt=" Visit List Screen" /> | <img src="https://github.com/user-attachments/assets/b49ea4c8-ec1e-4ef2-99e9-26b7157b65fd" width="250" alt="Add Visit Screen" /> |



https://github.com/user-attachments/assets/750a97c0-c620-4d88-a8ce-217cc0286cbf


