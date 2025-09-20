# 📢 AppFiction Ads Utils

A lightweight ad utilities module for managing **Interstitial** and **Rewarded** ads in your Android apps, with optional hosting via `AdHostActivity`.  
Keeps ad logic consistent and configurable across multiple projects.

---

## ✨ Features
- 🔄 Frequency-based ad showing (avoid spamming users)  
- 🎯 Event-based tracking (e.g. `EVENT_CALL_END`)  
- 🛠️ Configurable `adUnitId`, frequency, cancelability, and background color  
- 📱 Host ads in a safe, isolated `AdHostActivity` (auto closes if ad not available)  
- ✅ Simple APIs with sensible defaults  

---

## 🖼️ Interstitial Ads

### Initialize
```kotlin
InterstitialAdManager.initialize(application)
```

### Show ad if frequency allows
```kotlin
InterstitialAdManager.showAdIfNeeded(
    activity = this,
    eventKey = InterstitialAdEvents.EVENT_CALL_END,
    adUnitId = getString(R.string.end_call_interstitial),
    frequency = 3,
    notyCancelable = false
) {
    // ✅ Ad finished or skipped
    finishCallScreen()
}
```

### Show ad immediately
```kotlin
InterstitialAdManager.showAdImmediately(
    activity = this,
    adUnitId = getString(R.string.some_interstitial),
    notyCancelable = true
) {
    // ✅ Ad closed
}
```

---

## 🎁 Rewarded Ads

### Initialize
```kotlin
RewardedAdManager.initialize(application)
```

### Show ad if frequency allows
```kotlin
RewardedAdManager.showAdIfNeeded(
    activity = this,
    eventKey = "EVENT_REWARD",
    adUnitId = getString(R.string.rewarded_ad_unit),
    frequency = 2,
    strict = false,
    notyCancelable = false
) { rewardItem ->
    // ✅ User watched and earned reward
    grantCoins(rewardItem)
}
```

### Show ad immediately
```kotlin
RewardedAdManager.showAdImmediately(
    activity = this,
    adUnitId = getString(R.string.rewarded_ad_unit),
    notyCancelable = false
) { rewardItem ->
    grantCoins(rewardItem)
}
```

---

## 🏠 AdHostActivity

A helper fullscreen activity that cleanly hosts ads outside your current screen flow.  
Useful for cases like closing a call screen before showing an interstitial.

### Launch with parameters
```kotlin
AdHostActivity.launch(
    context = this,
    event = InterstitialAdEvents.EVENT_CALL_END,
    adUnitId = getString(R.string.end_call_interstitial),
    frequency = 3,
    bgColor = Color.WHITE
)
```

The activity:
- Shows a quick fade animation  
- Calls `InterstitialAdManager.showAdIfNeeded(...)`  
- Auto-closes if the ad is skipped or unavailable  
- Background color is configurable (`bgColor`, default = white)  

---

## 📊 Extras

All extras for `AdHostActivity` are constants in `AdHostExtras`:
```kotlin
object AdHostExtras {
    const val EVENT = "EVENT"
    const val AD_UNIT_ID = "AD_UNIT_ID"
    const val FREQUENCY = "FREQUENCY"
    const val BG_COLOR = "BG_COLOR"
}
```

---

## ✅ Best Practices
- Initialize ad managers early in `Application.onCreate()`  
- Always wrap ad calls with `showAdIfNeeded` unless it’s a **must-show** flow  
- Use `AdHostActivity` when the current UI should not stay open while showing ads  
- Keep `frequency` sensible (e.g. 2–3 per session action) to avoid annoying users  

---

## 📄 License
MIT (or your preferred license here).
