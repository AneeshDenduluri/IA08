
# Aneesh Denduluri

This is a simple Android drawing app built using Kotlin and Jetpack Compose. The app has a digital drawing canvas where users can create drawings using touch or mouse input. Users can customize their brush settings, select different colors, and manage their drawings with an undo button and an eraser.

## Features

### Required Features

- **Drawing Canvas:** A drawing surface implemented using Jetpack Compose Canvas.
- **Brush Size:** Adjustable brush size using a slider, ranging from 2 dp to 36 dp.
- **Brush Colors:** Nine different brush colors.
- **Clear Canvas:** Clear all strokes with one button.
- **Touch Interaction:** Freehand drawing using touch or mouse input.
- **Automatic Redrawing:** Uses Compose state management to automatically update the canvas when strokes change.

### Bonus Features

- **Undo:** Remove the most recently drawn stroke.
- **Eraser:** Erase parts of drawings using an eraser mode.

## Technologies Used

- Kotlin
- Android Studio
- Jetpack Compose
- Material 3
- Compose Canvas
- Compose Gesture APIs

## How to Run

1. Download or clone this repository.
2. Open the project in Android Studio.
3. Allow Gradle to synchronize the project and download dependencies.
4. Make sure Android SDK Platform 36 is installed.
5. Start an Android emulator or connect an Android device.
6. Select the app configuration and click Run.

### Requirements

- Android Studio
- JDK 17
- Android SDK 36
- Minimum Android version: Android 7.0 (API 24)

## Implementation Details

The application uses Jetpack Compose to create its entire user interface.

The drawing canvas is implemented using the Compose Canvas API. User interactions are captured through `detectDragGestures` and `detectTapGestures`.

Drawing information is stored in a `mutableStateListOf`, which allows Compose to automatically trigger recomposition and redraw the canvas whenever the stroke collection changes.

Each stroke stores:
- A collection of drawing coordinates.
- The selected brush color.
- The brush thickness.

The canvas iterates through the stored strokes and renders them using Compose drawing functions.

The brush settings are maintained using Compose state, allowing users to change brush size, color, and drawing mode while using the application.

## References

1. [Jetpack Compose Tutorial](https://developer.android.com/develop/ui/compose/tutorial)
2. [Lists in Jetpack Compose](https://developer.android.com/develop/ui/compose/lists)
3. [Understand Gestures in Jetpack Compose](https://developer.android.com/develop/ui/compose/touch-input/pointer-input/understand-gestures)
4. [Compose Phases](https://developer.android.com/develop/ui/compose/phases)
5. [Drawing in Compose](https://developer.android.com/develop/ui/compose/graphics/draw/overview)