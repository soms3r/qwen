# Step Monitor App

An Android application that monitors your daily steps and sends you an alarm notification if you haven't reached your step goal by the end of the day.

## Features

- **Real-time Step Tracking**: Uses the device's built-in step counter sensor to track your steps in real-time
- **Customizable Step Goal**: Set your daily step goal (default: 10,000 steps)
- **Persistent Monitoring**: Runs as a foreground service to continuously monitor your steps
- **Daily Alarm**: Sends you an alarm notification at 10 PM if you haven't reached your step goal
- **Achievement Notification**: Celebrates when you reach your step goal
- **Auto-restart**: Automatically restarts monitoring after device reboot

## Requirements

- Android 8.0 (API level 26) or higher
- Device with step counter sensor (most modern smartphones)
- Permissions:
  - Activity Recognition (for step counting)
  - Foreground Service (for background monitoring)
  - Notifications (for alerts and alarms)
  - Boot Completed (to restart service after reboot)

## Project Structure

```
StepMonitorApp/
├── app/
│   ├── src/main/
│   │   ├── java/com/stepmonitor/app/
│   │   │   ├── MainActivity.kt              # Main UI and user interaction
│   │   │   ├── StepMonitorViewModel.kt      # Step counting logic and sensor management
│   │   │   ├── service/
│   │   │   │   └── StepCounterService.kt    # Foreground service for step monitoring
│   │   │   └── receiver/
│   │   │       ├── BootReceiver.kt          # Handles device boot to restart service
│   │   │       └── StepAlarmReceiver.kt     # Handles daily step goal check alarm
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   └── activity_main.xml        # Main UI layout
│   │   │   ├── values/
│   │   │   │   ├── colors.xml               # App colors
│   │   │   │   ├── strings.xml              # String resources
│   │   │   │   └── themes.xml               # App theme
│   │   │   └── drawable/
│   │   │       └── ic_launcher_foreground.xml  # App icon
│   │   └── AndroidManifest.xml              # App configuration and permissions
│   └── build.gradle.kts                     # App-level build configuration
├── build.gradle.kts                         # Project-level build configuration
├── settings.gradle.kts                      # Project settings
└── gradle.properties                        # Gradle properties
```

## How It Works

1. **Step Detection**: The app uses Android's `Sensor.TYPE_STEP_COUNTER` and `Sensor.TYPE_STEP_DETECTOR` sensors to accurately count steps.

2. **Foreground Service**: The `StepCounterService` runs as a foreground service with a persistent notification showing your current step count.

3. **Daily Alarm**: At 10 PM each day, the `StepAlarmReceiver` checks if you've reached your step goal. If not, it sends an alarm notification.

4. **Persistence**: The `BootReceiver` ensures the monitoring service restarts automatically after device reboot.

## Building the App

1. Open the project in Android Studio
2. Sync Gradle files
3. Build and run on your device or emulator

```bash
./gradlew assembleDebug
```

## Usage

1. Launch the app
2. Grant necessary permissions when prompted
3. Set your daily step goal (default: 10,000)
4. Tap "Start Monitoring" to begin tracking
5. The app will show your current step count and remaining steps
6. You'll receive a notification at 10 PM if you haven't reached your goal

## Notes

- The app requires a device with a hardware step counter sensor for accurate tracking
- Keep the app running in the background for continuous monitoring
- Battery optimization should be disabled for best results

## License

This project is open source and available for educational purposes.
