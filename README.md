# የኢትዮጵያ ኦርቶዶክስ ቀንና ሰዓት መቁጠሪያ (Android App + PWA)

ቀላል፣ ያልተጨናነቀ (page-by-page) የኢትዮጵያ ኦርቶዶክስ ቀንና ሰዓት መቁጠሪያ መተግበሪያ — ከ **Resizable Android Home-Screen Widget** እና **GitHub Actions APK Build** ጋር።

## ዋና ገጾች (5 ንጹህ ገጾች)
1. **ዛሬ (`home`)** — የኢትዮጵያ አናሎግና ዲጂታል ሰዓት (`UTC+3`)፣ የዛሬ ጾምና የProgress Bar፣ ወርኃዊ መታሰቢያ፣ ፀሐይ መውጫ/መጥለቂያ እና ቀጣይ በዓል።
2. **ቀን (`calendar`)** — የ13 ወራት ኦርቶዶክስ ቀን መቁጠሪያ (`ጳጉሜ` 5/6)፣ በዓል/ጾም/ማስታወሻ ምልክቶች፣ ዝርዝር የዕለት Modal Sheet እና የ**ባሕረ ሐሳብ** ሰንጠረዥ።
3. **መቀየሪያ (`converter`)** — ንጹህ `EC → GC` እና `GC → EC` ቀን መቀየሪያ።
4. **ተግባር (`tools`)** — Stopwatch / Countdown Timer (ከድምፅ ጋር)፣ የግል ማስታወሻ (`localStorage` + `.ics` Export) እና የዳያስፖራ የዓለም ሰዓት።
5. **ቅንብር (`settings`)** — ግዕዝ/አረብኛ ቁጥሮች፣ አማርኛ/EN፣ ከተማ ምርጫ፣ ብርሃን/ጨለማ Theme፣ የዓመቱን በዓላት `.ics` Export እና **Resizable Widget Studio**።

## በ GitHub Actions ወደ APK መቀየር
1. ይህን አቃፊ (`ethiopian-orthodox-calendar-app`) ወደ አዲስ GitHub Repository ይጫኑ (`git push`)።
2. ወደ GitHub **Actions** ትር ይሂዱ።
3. **Build Ethiopian Orthodox Calendar APK** workflow በራስ-ሰር ይጀምራል (ወይም `Run workflow` ይጫኑ)።
4. ሲያልቅ ከ **Artifacts** ስር **`ethiopian-orthodox-calendar-debug-apk`** ያውርዱና በAndroid ስልክዎ ላይ ይጫኑ።

## እውነተኛ Android Home-Screen Widget
APKን ከጫኑ በኋላ በስልክዎ Home Screen ላይ ረዘም አድርገው በመጫን፦
`Widgets` → **`የኢትዮጵያ ሰዓት`** በመምረጥ መጠኑን (`resizeMode="horizontal|vertical"`) እንደፈለጉ ማስፋት/ማሳነስ ይችላሉ።

## Local Development & Build
```bash
npm install
npm run dev           # Web preview (Vite)
npm run build         # Production PWA build -> dist/
npm run android:debug # Build APK -> android/app/build/outputs/apk/debug/app-debug.apk
```
