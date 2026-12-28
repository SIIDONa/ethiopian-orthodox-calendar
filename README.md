# የኢትዮጵያ ኦርቶዶክስ ቀንና ሰዓት መቁጠሪያ — 100% Pure Native Android

በ **Kotlin + Jetpack Compose + Material 3** የተገነባ **100% እውነተኛ Native Android** መተግበሪያ — ምንም WebView፣ JavaScript ወይም Capacitor የሌለበት፣ ሙሉ በሙሉ **Offline** (ያለ `INTERNET` permission!) የሚሠራ።

*(የቀድሞው Hybrid Capacitor/PWA ስሪት በ `v1-hybrid-capacitor` Git tag ላይ ተቀምጧል።)*

## 5 ንጹህ Native ገጾች
1. **ዛሬ (`HomeClockScreen.kt`)** — Native `Canvas` የኢትዮጵያ አናሎግና ዲጂታል ሰዓት (`UTC+3`)፣ የዛሬ ጾም ከProgress Bar ጋር፣ ወርኃዊ መታሰቢያ፣ ፀሐይ መውጫ/መጥለቂያ (8 የኢትዮጵያ ከተሞች) እና ቀጣይ በዓል።
2. **ቀን (`CalendarScreen.kt`)** — የ13 ወራት ኦርቶዶክስ ቀን መቁጠሪያ (`ጳጉሜ` 5/6)፣ በዓል/ጾም/ማስታወሻ ምልክቶች፣ Native `ModalBottomSheet` የዕለት ዝርዝር እና **ባሕረ ሐሳብ** ሰንጠረዥ።
3. **መቀየሪያ (`ConverterScreen.kt`)** — ንጹህ `EC → GC` እና `GC → EC` ቀን መቀየሪያ (ከNative `DatePickerDialog` እና ፈጣን በዓል ምርጫዎች ጋር)።
4. **ተግባር (`ToolsScreen.kt`)** — Stopwatch/Countdown (`ToneGenerator` ድምፅ)፣ የግል ማስታወሻ (`SharedPreferences` + `.ics` Share Sheet) እና የዳያስፖራ ዓለም ሰዓት።
5. **ቅንብር (`SettingsScreen.kt`)** — ግዕዝ/123፣ አማርኛ/EN፣ ገጽታ (`Auto`/`Light`/`Dark`)፣ ከተማ፣ **Live-Synced Native Widget Preview + One-Tap "Pin Widget"** (`requestPinAppWidget`) እና የዓመቱ በዓላት `.ics` Export።

## Native Resizable Home-Screen Widget (`EthClockWidgetProvider.kt`)
- ከApp ቅንብሮች ጋር በቀጥታ የተገናኘ (ግዕዝ/123፣ ብርሃን/ጨለማ Theme፣ ቀለም መስመር፣ GC ቀን፣ በዓል/ጾም ወዲያውኑ Widget ላይ ይቀየራል!)።
- መጠኑ በአግድምና በቁመት የሚስተካከል (`resizeMode="horizontal|vertical"`)።

## Build via GitHub Actions
Push ሲያደርጉ `.github/workflows/build-android.yml` በራስ-ሰር **`ethiopian-orthodox-calendar-native-apk`** (`app-debug.apk`) ያዘጋጃል።

## Local Build
```bash
./gradlew assembleDebug
```

## About & Developer
- **Developer:** መላኩ አብርሃም (Melaku Abraham)
- **Organization:** MELAX DIGITALS
- **Community (Telegram):** [t.me/melaxdigitals](https://t.me/melaxdigitals)
- **Location:** ሆሣዕና፣ ኢትዮጵያ (Hosaena, Ethiopia)

