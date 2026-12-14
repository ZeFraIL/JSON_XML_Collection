# תיאור המחלקה: SynagogueParsers

## 1. מידע כללי
*   **שם המחלקה:** `SynagogueParsers`
*   **סוג:** מחלקת עזר (`final`)
*   **תפקיד:** מנתחת את שלושת קובצי המקור (`synagogues1.json`, `synagogues2.xml`, `synagogues3.geojson`) לאותם 270 אובייקטי `Synagogue` תוך הדגמת ניקוי ותיקון של קובצי נתונים אמיתיים.
*   **אינטראקציה:** בשימוש `SynagoguesActivity` ומאומתת בבדיקות `SynagogueUnitTest` ו-`SynagogueParsersInstrumentedTest`.

## 2. שלושת הפורמטים (`SynagogueParsers.Format`)
*   **`JSON`** (`parseJson`): ניתוח `org.json.JSONArray` וסינון קואורדינטות `"inf"`.
*   **`XML`** (`parseXml`): ניתוח `XmlPullParser` לאחר `sanitizeMunicipalXml(...)` המסירה כותרות `<?xml ...?>` כפולות לפני כל `<item>`.
*   **`GEOJSON`** (`parseGeoJson`): קריאה זורמת של `FeatureCollection` עם `JsonReader.setLenient(true)` לטיפול ב-`Infinity` ללא מירכאות.
