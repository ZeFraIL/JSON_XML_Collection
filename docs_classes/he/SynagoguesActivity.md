# תיאור המחלקה: SynagoguesActivity

## 1. מידע כללי
*   **שם המחלקה:** `SynagoguesActivity`
*   **סוג:** Activity (`AppCompatActivity`)
*   **תפקיד:** מציגה רשימת שמות של 270 בתי כנסת בבאר-שבע עם מתג בחירת פורמט (**JSON / XML / GeoJSON**), מדידת זמן ניתוח, סינון חי וחלונית תחתונה (`BottomSheetDialog`) הנפתחת בלחיצה, נסגרת בלחיצה עליה, וכוללת פרטים מלאים, מיני-מפה לא מקוונת (`SynagogueMiniMapView`) וכפתור לפתיחה ב-Google Maps.
*   **אינטראקציה:** מופעלת מ-`MainActivity` ומחברת בין `SynagogueParsers`, `Synagogue` ו-`SynagogueMiniMapView`.

## 2. מתודות עיקריות
*   **`loadSynagogues(Format)`**: טוענת וממיינת את הרשימה ברקע לפי הפורמט הנבחר ומעדכנת את הסטטוס וההערה הטכנית.
*   **`preloadRoadNetworkAsync()`**: טוענת את רשת הכבישים במקביל כדי שהמיני-מפה תופיע מיידית.
*   **`showSynagogueBottomSheet(Synagogue)`**: פותחת `BottomSheetDialog` מורחב עם המיני-מפה, כפתור **Open on map** וסגירה בלחיצה על החלונית.
*   **`onDestroy()`**: סוגרת את החלונית הפעילה ומשחררת את `executor` ו-`mainHandler`.
