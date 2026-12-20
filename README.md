# Games App - README

A beautiful Android app built with Jetpack Compose that offers a collection of fun games including lottery, number guessing, and horoscope.

## ✨ Features

  - 🎰 Lottery Game: Try your luck with a lottery number generator

  - 🔢 Guess the Number: Test your intuition by guessing random numbers

  - ♊ Horoscope: Discover your daily horoscope predictions

  - 🎨 Beautiful UI: Modern Material Design 3 interface with Lottie animations

  - 🧭 Navigation: Smooth navigation between different game screens

  - 🔔 Daily reminder: An optional notification reminds you to read your horoscope and opens the app straight on that screen

  - 🎰 Lottery alert: The drawn combination arrives in a notification, expanded so you can read it without opening the app

  - ✨ Animations: The lottery balls drop in one by one, and the guessing result enters with a color transition and a spring bounce when you win

## 🛠️ Built With

  * Jetpack Compose - Modern declarative UI toolkit

  * Lottie - For beautiful animations

  * Navigation Component - For screen navigation

  * Material Design 3 - For modern UI components

  * WorkManager - To schedule the daily horoscope reminder

  * NotificationCompat - Notification channels and big-text notifications

  * Compose Animation - `AnimatedVisibility`, `animateFloatAsState`, `animateColorAsState`, `spring`

## 📦 Installation

1. Clone the repository:

```bash
git clone git@github.com:lupnor5/games-mgramirez007.git
```
2. Open the project in Android Studio

3. Build and run the app on your Android device or emulator

## 🎮 How to Use

1. Launch the app on your Android device

2. Select from one of the available games:

3. Tap "Lottery" to generate random lottery numbers

4. Tap "Guess the number!" to play the guessing game

5. Tap "Horoscope" to check your daily horoscope

6. Enjoy the games and animations!


### Showing the reminder

    Waiting 24 hours is not an option for review, so the home screen has a **"Probar recordatorio"** button. It calls the same `NotificationsHelper.showDailyReminder()` the worker calls, on the same channel, so the notification you get is identical and tapping it still exercises the deep link for real.

## 🎬 The animations

  * **Lottery** (`LotteryScreen.kt`): each ball fades in on its own time slot (`index * 140 ms`) and pops to full size with a bouncy `spring`. The balls live in a plain `Row` instead of a `LazyRow` because lazy containers recycle their items and would throw away each ball's animation state.
  * **Guess the number** (`GuessScreen.kt`): the result enters with `AnimatedVisibility` (fade + scale), its colour transitions with `animateColorAsState` — green on a hit, amber on a miss — and only a hit gets the `Animatable` spring pulse.

The REST service answers `/adivina` with plain text and no "warmer/colder" hint, so a hit is detected from the winning message (`GuessViewModel.HIT_MARKER`). The secret lives on the server, is shared by everyone hitting the endpoint and is regenerated on every correct answer, so to show the bounce in a demo you just guess your way through `0-10` in the app until one lands.

## 🔧 Requirements

  * Android Studio Koala (2024.1) or newer - AGP 8.12.3

  * Android SDK: compileSdk 36, minSdk 24 (Android 7.0)

  * Kotlin 2.0.21 with the Compose compiler plugin

  * Compose BOM 2024.09.00

## 📄 License

Copyright 2023 Gramirez Games

## 🤝 Contributing

Contributions, issues and feature requests are welcome! Feel free to check issues page.

## 📞 Contact

Guadalupe Ramirez - lupnor5@gmail.com

Project Link: [games-mgramirez007](https://github.com/lupnor5/games-mgramirez007)

## 🙏 Acknowledgments

  * Lottie animations by LottieFiles

  * Icons from Material Design Icons

  * Inspired by various game implementations

#### ⭐️ Feel free to star this repository if you find it helpful!

