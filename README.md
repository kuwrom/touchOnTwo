# Touch On Two - Gaming Touch Assistant 🎮

A gaming touch assistant app for Android, similar to gaming phone features. Configure two touch points for any game, and when you tap one point, both points are touched simultaneously in the game.

## 🎯 Features

- **Game Configuration**: Add and configure touch points for multiple games
- **Translucent Overlay**: Touch points appear as semi-transparent circles over your games
- **Simultaneous Touch**: Tap one point, both points register instantly
- **In-Game Overlay**: Touch points only show when configured games are running
- **Easy Positioning**: Drag touch points to exact locations in configuration mode
- **Enable/Disable Per Game**: Toggle touch assist for each game individually
- **Persistent Service**: Runs in the background, monitoring for your games

## 📱 How It Works

### Configuration Phase (In the App)
1. **Add Games**: Enter game name and package name
2. **Position Touch Points**: Drag two circles to where you want touches in-game
3. **Save Configuration**: Touch points are saved per game

### Gaming Phase (In the Game)
1. **Automatic Detection**: App detects when your configured game starts
2. **Overlay Appears**: Two translucent touch points appear at configured positions
3. **Touch One, Both Respond**: Tap either circle → both points touch simultaneously
4. **Perfect for**: FPS games, MOBA games, action games requiring multi-touch

## 🚀 Setup Instructions

### 1. Install the App
- Build and install the app on your Android device
- Launch "Touch On Two"

### 2. Grant Permissions (Required)

#### a) Overlay Permission
- Tap "Settings" icon → "Draw Over Other Apps"
- Or the app will prompt you on first run
- **Why needed**: To show touch points over games

#### b) Accessibility Service  
- Go to: Settings → Accessibility → Touch On Two
- Enable the service
- **Why needed**: To inject touch events into games

#### c) Usage Stats Permission
- Go to: Settings → Apps → Special Access → Usage Access
- Enable for "Touch On Two"
- **Why needed**: To detect which game is currently running

### 3. Configure Your First Game

1. **Tap the + button** in the main screen
2. **Enter game details**:
   - Game Name: (e.g., "PUBG Mobile")
   - Package Name: (e.g., "com.tencent.ig")
   
   > **Finding Package Names**: 
   > - Use "Package Name Viewer" apps from Play Store
   > - Or search "[Game Name] package name" online

3. **Position touch points**:
   - You'll see a preview screen
   - Drag the pink (1) and blue (2) circles
   - Position them where you want touches in the game
   - Tap **Save**

4. **Enable the service**:
   - Toggle "Overlay Service" ON in the main screen

### 4. Play Your Game!
- Launch your configured game
- Touch points will automatically appear
- Tap either point to trigger both
- The points stay in position while you play

## 🎮 Use Cases

### FPS Games (PUBG, COD Mobile, Free Fire)
- Position one point on "fire" button
- Position other point on "aim" button
- Tap one to fire and aim simultaneously

### MOBA Games (Mobile Legends, Arena of Valor)
- Set points on skill buttons
- Execute skill combos with single taps

### Action/Fighting Games
- Configure for special move combinations
- Perfect timing for dual-button moves

### Racing Games
- Simultaneous nitro + drift
- Combined brake + handbrake

## 🛠️ Technical Details

### Architecture
- **MainActivity**: Game list and service management
- **ConfigureGameActivity**: Touch point positioning
- **OverlayService**: Monitors apps and shows overlay
- **TouchAccessibilityService**: Injects multi-touch events
- **GameConfigManager**: Stores configurations (SharedPreferences + Gson)

### Built With
- **Language**: Kotlin
- **UI Framework**: Jetpack Compose with Material3
- **Storage**: SharedPreferences with Gson serialization
- **Services**: Foreground Service + Accessibility Service
- **Minimum SDK**: 26 (Android 8.0)
- **Target SDK**: 36

### Permissions Required
- `SYSTEM_ALERT_WINDOW` - Overlay permission
- `BIND_ACCESSIBILITY_SERVICE` - Touch injection
- `PACKAGE_USAGE_STATS` - App detection
- `FOREGROUND_SERVICE` - Background service
- `POST_NOTIFICATIONS` - Service notifications

### Dependencies
```gradle
- Compose BOM 2025.09.01
- Material3
- Material Icons Extended
- Gson 2.11.0
- Activity Compose 1.11.0
- Lifecycle ViewModel Compose 2.8.5
```

## 📖 How to Use

### Managing Games
- **Add**: Tap the + button
- **Edit**: Tap edit icon on any game card
- **Delete**: Tap delete icon
- **Toggle**: Use switch to enable/disable per game

### Service Control
- **Start Service**: Toggle "Overlay Service" ON
- **Stop Service**: Toggle OFF
- Status shown in colored indicator (green = active)

### Troubleshooting

**Touch points don't appear**:
- Check all 3 permissions are granted
- Verify game package name is correct
- Ensure the game is enabled in the list
- Toggle service OFF then ON

**Touches don't work**:
- Verify Accessibility Service is enabled
- Restart the accessibility service
- Re-position touch points (they might be off-screen)

**Service stops**:
- Check battery optimization is disabled for the app
- Ensure app has permission to run in background

## 🎨 UI Features

- **Dark Theme**: Gaming-friendly dark interface
- **Material Design 3**: Modern, clean UI
- **Color-Coded Touch Points**: 
  - Pink/Red: Point 1
  - Blue/Cyan: Point 2
- **Translucent Overlay**: 50% opacity, won't block game view
- **Visual Feedback**: Points brighten when pressed

## 📝 Project Structure

```
app/src/main/java/com/example/touchontwo/
├── MainActivity.kt                 # Main game list screen
├── ConfigureGameActivity.kt       # Touch point configuration
├── OverlayService.kt              # Overlay management + app monitoring
├── TouchAccessibilityService.kt   # Touch event injection
├── data/
│   ├── GameConfig.kt             # Data model
│   └── GameConfigManager.kt      # Storage manager
└── ui/theme/                     # Compose theme files
```

## 🔒 Privacy & Safety

- **No Internet Permission**: App works completely offline
- **Local Storage Only**: All data stays on your device
- **No Analytics**: Zero data collection or tracking
- **Open Source**: Review the code yourself

## ⚠️ Limitations

- Requires Android 8.0+ (API 26)
- Some games may detect and block accessibility services
- Touch points are static (don't move during gameplay)
- Maximum 2 simultaneous touch points
- Accessibility service may have slight delay (~50ms)

## 🎯 Tips for Best Results

1. **Test touch point positions** in a practice/training mode first
2. **Adjust for different screen orientations** if needed
3. **Keep points visible** - don't place under game UI elements
4. **Use descriptive game names** for easy identification
5. **Disable for games you don't need it** to save resources

## 📄 License

This project is open source and available for educational purposes.

## 🤝 Support

If you encounter issues:
1. Check all permissions are granted
2. Verify game package name
3. Try repositioning touch points
4. Restart the app and service

## 💡 Future Enhancements

Potential features for future versions:
- More than 2 touch points
- Swipe gesture support
- Custom touch durations
- Touch point profiles per game
- Import/export configurations
- Game package name browser

---

**Made for gamers, by gamers** 🎮✨
