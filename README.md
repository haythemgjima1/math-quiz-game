# MathQuiz - Educational Math Quiz Game

An engaging Android educational game that helps students practice mathematics through interactive quizzes with multiple difficulty levels and AI-generated questions.

## 🎯 Features

### Quiz System
- **Multiple Difficulty Levels**:
  - **Child Mode**: Simple arithmetic for young learners
  - **Intermediate Mode**: Moderate difficulty with AI-generated questions
  - **Advanced Mode**: Challenging problems with AI-powered generation
- **Dynamic Question Generation**: AI-powered question creation using Gemini API
- **Real-time Scoring**: Track your performance as you play
- **Timed Challenges**: Answer questions within time limits

### User Experience
- **User Authentication**: Secure login and signup with Supabase
- **Profile Management**: Track your progress and statistics
- **Beautiful Onboarding**: Smooth introduction to the app
- **Background Music**: Immersive gaming experience with background audio
- **Animated UI**: Engaging animations and transitions
- **Custom Toasts**: Informative feedback messages

### Progress Tracking
- **Score Tracking**: Monitor your quiz performance
- **Results Analysis**: Detailed breakdown of quiz attempts
- **Personal Best**: Track your highest scores
- **Statistics**: View your overall performance metrics

## 🛠️ Technology Stack

- **Platform**: Android (Java)
- **AI Integration**: Google Gemini API for question generation
- **Backend**: Supabase
  - Authentication (Sign up/Login)
  - Database (User profiles and scores)
- **Architecture**: MVC (Model-View-Controller)
- **UI**: Material Design with custom animations
- **Audio**: MediaPlayer for background music

## 📁 Project Structure

```
mathquiz/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/mathquiz/
│   │   │   │   ├── auth/
│   │   │   │   │   ├── AuthActivity.java
│   │   │   │   │   └── AuthManager.java
│   │   │   │   ├── home/
│   │   │   │   │   ├── LevelAdapter.java
│   │   │   │   │   └── MainHomeActivity.java
│   │   │   │   ├── model/
│   │   │   │   │   ├── Profile.java
│   │   │   │   │   └── Question.java
│   │   │   │   ├── network/
│   │   │   │   │   ├── GeminiApi.java
│   │   │   │   │   ├── RetrofitClient.java
│   │   │   │   │   ├── SupabaseAuthApi.java
│   │   │   │   │   ├── SupabaseRestApi.java
│   │   │   │   │   └── TokenInterceptor.java
│   │   │   │   ├── onboarding/
│   │   │   │   │   ├── OnboardPageFragment.java
│   │   │   │   │   ├── OnboardPagerActivity.java
│   │   │   │   │   └── OnboardPagerAdapter.java
│   │   │   │   ├── quiz/
│   │   │   │   │   ├── DetailsDialogFragment.java
│   │   │   │   │   ├── QuizActivity.java
│   │   │   │   │   └── QuizEngine.java
│   │   │   │   ├── result/
│   │   │   │   │   └── ResultActivity.java
│   │   │   │   ├── service/
│   │   │   │   │   └── MusicService.java
│   │   │   │   ├── settings/
│   │   │   │   │   └── SettingsActivity.java
│   │   │   │   ├── utils/
│   │   │   │   │   ├── JsonUtils.java
│   │   │   │   │   ├── PrefsManager.java
│   │   │   │   │   ├── PromptBuilder.java
│   │   │   │   │   └── ToastHelper.java
│   │   │   │   └── MainActivity.java
│   │   │   ├── res/
│   │   │   │   ├── anim/          # Animations
│   │   │   │   ├── layout/        # UI layouts
│   │   │   │   ├── drawable/      # Images and icons
│   │   │   │   ├── raw/           # Background music
│   │   │   │   └── values/        # Colors, strings, themes
│   │   │   └── AndroidManifest.xml
│   │   └── test/
│   └── build.gradle
└── gradle/
```

## 🚀 Installation

### Prerequisites
- Android Studio Arctic Fox or later
- Android SDK (API level 24 or higher)
- Google Gemini API key
- Supabase account

### Setup Steps

1. **Clone the repository**
   ```bash
   git clone https://github.com/haythemgjima1/math-quiz-game.git
   cd math-quiz-game
   ```

2. **Open in Android Studio**
   - Launch Android Studio
   - Select "Open an Existing Project"
   - Navigate to the project directory

3. **Configure API Keys**
   
   Add to `local.properties`:
   ```properties
   GEMINI_API_KEY=your_gemini_api_key
   SUPABASE_URL=your_supabase_url
   SUPABASE_ANON_KEY=your_supabase_anon_key
   ```

4. **Sync and Build**
   - Sync Gradle files
   - Build the project
   - Resolve any dependencies

5. **Run**
   - Connect device or start emulator
   - Click Run

## 💻 Usage

### Getting Started

1. **Welcome Screen**
   - View onboarding slides
   - Learn about the app features

2. **Authentication**
   - **Sign Up**: Create a new account
   - **Login**: Access existing account
   - Credentials are securely stored

3. **Select Difficulty**
   - Choose from three difficulty levels
   - Each level offers unique challenges

### Playing a Quiz

1. **Start Quiz**
   - Select your preferred difficulty level
   - Click on the level card to begin

2. **Answer Questions**
   - Read the math problem
   - Select the correct answer from options
   - Watch the timer!

3. **View Results**
   - See your score
   - Review correct/incorrect answers
   - Compare with previous attempts

### Features

#### Child Level
- Simple addition and subtraction
- Numbers 1-20
- Perfect for young learners
- No time pressure

#### Intermediate Level
- AI-generated questions
- Mixed operations (×, ÷, +, -)
- Moderate difficulty
- Timed challenges

#### Advanced Level
- Complex AI-generated problems
- Multi-step calculations
- Advanced operations
- Competitive timing

## 🎵 Background Music

The app features background music that plays during quizzes:
- Automatically starts when quiz begins
- Continues across quiz screens
- Stops when quiz ends
- Can be controlled via device volume

## 🏗️ Architecture

### MVC Pattern
- **Models**: Data structures (Question, Profile)
- **Views**: Activities and Fragments
- **Controllers**: Business logic (QuizEngine, AuthManager)

### Key Components

#### QuizEngine
- Manages quiz flow
- Generates questions (local or AI)
- Tracks score and time
- Handles answer validation

#### AuthManager
- Handles user authentication
- Manages Supabase integration
- Stores user sessions

#### MusicService
- Background music playback
- Lifecycle management
- Audio focus handling

## 🔧 Configuration

### Gemini API
Used for generating intermediate and advanced questions:
- Requires valid API key
- Internet connection needed
- Fallback to local questions if offline

### Supabase
Backend services:
- User authentication
- Profile storage
- Score tracking

## 📝 License

This project is available for educational purposes.

## 👨‍💻 Author

**Haythem Gjima**
- GitHub: [@haythemgjima1](https://github.com/haythemgjima1)
- Email: haythemgjima5@gmail.com

## 🤝 Contributing

Contributions, issues, and feature requests are welcome!

## 🎓 Educational Value

This app is designed to:
- Make math practice fun and engaging
- Adapt to different skill levels
- Provide immediate feedback
- Track learning progress
- Encourage regular practice

---

**Note**: Internet connection required for AI-generated questions and authentication features.
