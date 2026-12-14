# תיאור המחלקה: Synagogue

## 1. מידע כללי
*   **שם המחלקה:** `Synagogue`
*   **סוג:** מודל נתונים (Immutable)
*   **תפקיד:** מייצגת בית כנסת בבאר-שבע בצורה אחידה עבור שלושת המנתחים (JSON, XML, GeoJSON).
*   **אינטראקציה:** נוצרת ב-`SynagogueParsers`, מוצגת ב-`SynagoguesActivity` וב-`SynagogueMiniMapView`.

## 2. שדות ומתודות עיקריות
*   שדות: `id`, `name`, `otherName`, `neighborhood`, `street`, `houseNumber`, `lat`, `lon`.
*   **`hasValidCoordinates()`**: בודקת תקינות קואורדינטות (ומסננת `inf` / `Infinity`).
*   **`getDisplayName()`**: מחזירה שם תצוגה נקי עם מנגנון גיבוי חכם (`OtherName` / רחוב / שכונה) כך שאין שורות ריקות.
*   **`getFormattedStreet()` / `getFullAddress()` / `matchesQuery(String)`**: עיצוב כתובת וחיפוש חופשי.
