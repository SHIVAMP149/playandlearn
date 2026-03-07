# 🎓 Play and Learn for Kids

An educational Android application designed for children aged 3–8 years. Children learn **alphabets, numbers, colors, and animals** through images, sounds, and interactive quizzes — now with rich animations, smooth transitions, and engaging new features!

---

## 📱 Screenshots

| Splash | Home | Learning | Quiz |
|--------|------|----------|------|
| _(splash screen)_ | _(home screen)_ | _(learning screen)_ | _(quiz screen)_ |

---

## 🚀 Features

- 🔤 **Alphabet Learning** — A-Z with emoji images and TextToSpeech pronunciation
- 🔢 **Numbers Learning** — 1-20 with sounds
- 🎨 **Colors Learning** — Color swatches with names
- 🐾 **Animals Learning** — 16 animals with sounds
- 🎯 **Quiz Module** — 10 random multiple-choice questions, instant feedback, streak counter
- 🏆 **Result Screen** — Score display with star rating, confetti celebration, count-up animations
- 📊 **Progress Screen** — Firebase-backed learning progress, animated progress bars, and quiz scores
- 🔐 **Login / Signup** — Firebase Authentication
- 🎬 **Smooth Animations** — Slide, fade, bounce, zoom, shake, and pulse animations throughout
- 🌈 **Vibrant Color Palette** — Gradient backgrounds, pastel and vibrant color variants
- ⏰ **Daily Greeting** — Time-aware greeting (Good Morning/Afternoon/Evening) on the home screen
- 🔊 **Sound Effects** — Cheerful tones for correct/incorrect answers and button taps
- 🎉 **Confetti View** — Animated confetti particles for high scores on the result screen

---

---

## 🎬 Animation Features

### Activity Transitions
All screen navigations use smooth slide transitions:
- **Forward navigation**: slide in from right + slide out to left
- **Back navigation**: slide in from left + slide out to right
- **Splash → Home**: fade transition

### Animation Library (`res/anim/`)
| Animation | Description | Usage |
|-----------|-------------|-------|
| `slide_in_right` / `slide_out_left` | Forward navigation | All activity starts |
| `slide_in_left` / `slide_out_right` | Back navigation | All finish() calls |
| `fade_in` / `fade_out` | Opacity transitions | Text reveals, splash |
| `bounce` | Overshoot spring effect | Card taps, button taps |
| `scale_up` | Scale from 0.8→1.0 with overshoot | RecyclerView items |
| `zoom_in` / `zoom_out` | Scale from center | Logo/mascot entrance |
| `shake` | Oscillating translate | Wrong answer feedback |
| `pulse` | Scale 1.0→1.2→1.0 | Correct answer feedback |
| `slide_up` | Slide from bottom | Form fields, buttons |
| `rotate_star` | 0→360° rotation + scale | Result stars |

### Screen-Specific Animations
- **Splash**: Logo zooms in → title slides up → subtitle fades in (staggered)
- **Login**: Mascot zooms in → title/fields/button slide up sequentially
- **Home**: Greeting fades → cards scale up staggered (120ms delay each) → buttons slide up
- **Learning Screens**: Header slides up → RecyclerView items cascade in with `LayoutAnimationController`
- **Quiz**: Emoji bounces per question → options fade in staggered → correct=pulse, wrong=shake → progress bar animates via `ObjectAnimator`
- **Result**: Title zooms → stars rotate in → score counts up (0→final) via `ValueAnimator` → message fades → confetti starts for 70%+ scores
- **Progress**: Cards alternate slide-in from left/right → progress bars animate from 0 to value

---

## 🏗️ Architecture

```
PDA Modules:
├── Alphabet Learning Module
├── Numbers Learning Module
├── Colors Learning Module
├── Animals Learning Module
├── Quiz / Game Module
└── User Progress Module (Firebase Realtime Database)
```

---

## 🗂️ Project Structure

```
app/src/main/java/com/playandlearn/kids/
├── SplashActivity.kt
├── LoginActivity.kt
├── HomeActivity.kt
├── AlphabetActivity.kt
├── NumbersActivity.kt
├── ColorsActivity.kt
├── AnimalsActivity.kt
├── QuizActivity.kt
├── ResultActivity.kt
├── ProgressActivity.kt
├── FirebaseHelper.kt
├── SoundHelper.kt          ← NEW: ToneGenerator-based sound effects
├── ConfettiView.kt         ← NEW: Canvas-drawn falling confetti particles
├── adapters/
│   └── LearningItemAdapter.kt
└── models/
    ├── LearningItem.kt
    ├── QuizQuestion.kt
    ├── UserProgress.kt
    └── QuizScore.kt
```

---

## 🔧 Setup Instructions

### 1. Clone the repository

```bash
git clone https://github.com/SHIVAMP149/playandlearn.git
cd playandlearn
```

### 2. Firebase Configuration

This app requires Firebase. Follow these steps:

1. Go to [Firebase Console](https://console.firebase.google.com/)
2. Create a new project named **PlayAndLearn**
3. Register your Android app with package name: `com.playandlearn.kids`
4. Download the `google-services.json` file
5. Place `google-services.json` in the `app/` directory:
   ```
   app/google-services.json
   ```

### 3. Enable Firebase Services

In Firebase Console, enable:
- **Authentication** → Email/Password sign-in method
- **Realtime Database** → Create database in test mode

### 4. Firebase Realtime Database Rules

```json
{
  "rules": {
    "users": {
      "$uid": {
        ".read": "$uid === auth.uid",
        ".write": "$uid === auth.uid"
      }
    },
    "quiz_scores": {
      "$uid": {
        ".read": "$uid === auth.uid",
        ".write": "$uid === auth.uid"
      }
    },
    "progress": {
      "$uid": {
        ".read": "$uid === auth.uid",
        ".write": "$uid === auth.uid"
      }
    }
  }
}
```

### 5. Build the App

Open the project in Android Studio, then:

```bash
./gradlew assembleDebug
```

Or build the release APK:

```bash
./gradlew assembleRelease
```

---

## 🗄️ Firebase Database Structure

```
users/
  {userId}/
    name: String
    email: String
    age: Int

quiz_scores/
  {userId}/
    alphabetQuiz: Int
    numbersQuiz: Int
    animalsQuiz: Int
    colorsQuiz: Int

progress/
  {userId}/
    alphabetsCompleted: Boolean
    numbersCompleted: Boolean
    animalsCompleted: Boolean
    colorsCompleted: Boolean
```

---

## 📋 Technical Requirements

| Property | Value |
|----------|-------|
| Language | Kotlin |
| Min SDK | 24 |
| Target SDK | 34 |
| Compile SDK | 34 |
| Package | `com.playandlearn.kids` |

### Dependencies

- AndroidX Core KTX
- Material Design Components
- RecyclerView & CardView
- Firebase Authentication
- Firebase Realtime Database
- ConstraintLayout

---

## 🎮 App Screens

1. **Splash Screen** — Logo animation, auto-navigates after 2.5s
2. **Login/Signup Screen** — Firebase Auth, toggle between modes
3. **Home Screen** — Grid of 4 category cards + Quiz + Progress buttons
4. **Alphabet Screen** — 26 letters A-Z in a 2-column grid with TextToSpeech
5. **Numbers Screen** — Numbers 1-20 with pronunciation
6. **Colors Screen** — 12 colors with colored backgrounds
7. **Animals Screen** — 16 animals with emoji
8. **Quiz Screen** — 10 random multiple-choice questions
9. **Result Screen** — Score, percentage, star rating, save to Firebase
10. **Progress Screen** — Learning status + quiz scores from Firebase

---

## 🔑 Key Implementation Details

### TextToSpeech
Each learning activity uses `android.speech.tts.TextToSpeech` for pronunciation. Tap any item card to hear its name spoken aloud.

### Firebase Helper (Singleton)
`FirebaseHelper.kt` provides:
- `saveUserInfo()` — stores user profile
- `saveQuizScore()` — saves score per category
- `saveProgress()` — marks category as completed
- `getQuizScores()` — retrieves all scores
- `getProgress()` — retrieves completion status

### Quiz Logic
- 15 questions in the pool (shuffled), 10 shown per session
- Covers all 4 categories
- Auto-advances after 1.5s feedback delay
- Saves result to Firebase on completion

---

## ⚠️ Important Note

You **must** add your own `google-services.json` to the `app/` directory before building. The app will not compile with Firebase without this file.

---

## 📄 License

MIT License — feel free to use and modify for educational purposes.