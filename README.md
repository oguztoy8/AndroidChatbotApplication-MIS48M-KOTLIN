# Android Chatbot Application

A conversational AI chatbot for Android, built with Jetpack Compose and powered by the Google Gemini API.

---

## Features

- Multiple independent conversations with auto-generated titles
- Full conversation history persisted locally with Room database
- Multi-turn context — the entire conversation history is sent to Gemini on each message
- Typing indicator while waiting for a response
- Error banner with tap-to-dismiss
- Blue Material 3 color scheme

## Tech Stack

| Layer | Technology |
|---|---|
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM (ViewModel + Repository) |
| Networking | Retrofit 2 + OkHttp |
| Local Storage | Room + KSP |
| Language | Kotlin |
| AI Model | Google Gemini 2.5 Flash |

## Project Structure

```
com.oguztoy.androidchatbotapplication/
├── MainActivity.kt
├── data/
│   ├── local/          # Room entities, DAOs, database
│   ├── remote/         # Retrofit service, Gemini models
│   └── repository/     # ChatRepository
└── ui/
    ├── chat/           # ChatViewModel, ChatScreen, HistoryScreen
    └── theme/          # Color, Type, Theme
```

## Setup

1. Clone the repository
2. Open in Android Studio
3. Add your Gemini API key in `app/build.gradle.kts`:
   ```kotlin
   buildConfigField("String", "GEMINI_API_KEY", "\"YOUR_KEY_HERE\"")
   ```
4. Sync Gradle and run on a device or emulator (API 24+)

> Get a free API key at [Google AI Studio](https://aistudio.google.com/)



---

**Course:** MIS48M — Mobile Application Development  
**Platform:** Android (min SDK 24)
