# WellNest — Project 2

 

## Student Information

 

| Item | Details |

|---|---|

| Name | Ain Zahirah Binti Ainuddin |

| Matric Number | A216718 |

| Programme | Bachelor of Computer Science |

| Instructor | Dr Rimaniza |

| Course | TM2213 Mobile Programming |

| University | Universiti Kebangsaan Malaysia |

 

## Project Description

 

WellNest is an advanced Android wellness application that extends Project 1 and Lab 5 with persistent local records, live weather information, hardware sensor integration and a cloud-connected wellness community.

 

## SDG Theme

 

**SDG 3 — Good Health and Well-Being.** WellNest encourages healthy daily routines, informed outdoor activity planning and voluntary community encouragement.

 

## Problem Statement

 

Tracking wellness habits alone does not provide current information for planning outdoor activities or opportunities for shared encouragement. WellNest addresses these needs through local wellness tracking, live weather data, motion-based activity tracking and community achievements.

 

## Features

 

- Local login and sign-up

- Home dashboard

- Water tracker

- Sleep tracker

- Step tracker

- Mood tracker

- Wellness summary

- User profile

- Reminders

- Wellness history

- Health recommendations

- Activity weather

- Wellness community

 

## Four Technical Pillars

 

| Component | Implementation |

|---|---|

| Local persistence | Room Database stores wellness records locally using seven wellness entities. A separate local account database manages accounts. |

| REST API | Retrofit retrieves current weather data from the Open-Meteo forecast endpoint for selected locations. |

| Hardware sensor | Android SensorManager and the accelerometer detect movement and estimate steps. |

| Cloud persistence | Firebase Anonymous Authentication and Cloud Firestore support sharing wellness achievements in the `community_posts` collection. Personal wellness records remain local. |

 

## Technologies Used

 

Kotlin, Android Studio, Jetpack Compose, Material 3, Compose Navigation, ViewModel, Coroutines, Flow, Room, SQLite, KSP, Retrofit, OkHttp, Gson, Open-Meteo, Firebase Authentication, Cloud Firestore and Android SensorManager.

 

## Setup Instructions

 

### 1. Requirements

 

- Android Studio compatible with the project's Gradle configuration

- Android SDK 37 (compile and target SDK in the supplied project)

- Android device or emulator running API 24 or above

- Internet connection for weather and community features

- Firebase project with Authentication and Cloud Firestore

 

### 2. Clone and open the project

 

```bash

git clone https://github.com/ainzahirah/A216718_RIMANIZA_PROJECT2.git

```

 

Open the folder containing `settings.gradle.kts` in Android Studio. Install the SDK and Gradle components requested by the project.

 

### 3. Configure Firebase

 

1. Open the [Firebase Console](https://console.firebase.google.com/) and create or select a Firebase project.

2. Register an Android app with package name `com.example.a216718_rimaniza_lab1`.

3. Download `google-services.json` and place it inside the `app/` folder if it is not already configured.

4. Under Authentication, enable the Anonymous sign-in provider.

5. Create a Cloud Firestore database.

6. Configure Firestore security rules to allow authenticated community reads and restrict writes and deletions to the appropriate post owner. Do not use unrestricted public write rules.

7. Synchronize Gradle.

 

Never commit Firebase service account private keys, passwords or signing keys to a public repository.

 

### 4. Run the application

 

1. Start an Android emulator or connect a compatible physical Android device.

2. Select the `app` run configuration and click **Run**.

3. Create a local account, log in and open the Home screen.

 

### 5. Test the features

 

| Feature | Demonstration |

|---|---|

| Room | Add a water record and inspect the local database using Android Studio Database Inspector. |

| Weather API | Open Activity Weather, select a city and refresh. The standard Open-Meteo endpoint does not require an API key. |

| Sensor | Open Step Tracker and move a supported device or simulate motion using the emulator's Virtual Sensors controls. |

| Firebase | Share an available achievement and check the Community Feed and Firestore `community_posts` collection. |

 

## Video Demonstration and e-Portfolio

 

- [Project 2 VSR](https://youtu.be/y151Au9a6zg?si=kZHls-gw916PmENI)

- [Project 2 GitHub repository](https://github.com/ainzahirah/A216718_RIMANIZA_PROJECT2)

- [Project 1 GitHub repository](https://github.com/ainzahirah/A216718_RIMANIZA_PROJECT1)

- [Mobile Programming e-Portfolio](https://ainzahirah.github.io/A216718_RIMANIZA_EPORTFOLIO/)

 

## Lessons Learned

 

Project 2 helped me understand how to integrate local databases, external APIs, hardware sensors and cloud services into an Android application. I learned to manage asynchronous data, handle connectivity and sensor availability, and separate private wellness records from shared community information.

 

## References

 

- [Jetpack Compose](https://developer.android.com/develop/ui/compose)

- [Room Database](https://developer.android.com/training/data-storage/room)

- [Retrofit](https://square.github.io/retrofit/)

- [Open-Meteo API](https://open-meteo.com/en/docs)

- [Firebase Authentication](https://firebase.google.com/docs/auth/android/anonymous-auth)

- [Cloud Firestore](https://firebase.google.com/docs/firestore)

- [Android Sensors](https://developer.android.com/develop/sensors-and-location/sensors/sensors_overview)

- [United Nations — SDG 3](https://sdgs.un.org/goals/goal3)

 

## AI Assistance Acknowledgement

 

ChatGPT assisted with extending the Kotlin implementation, troubleshooting and preparing documentation. I am responsible for reviewing the materials, verifying the application and demonstrating my understanding of the implementation.
