# 📱 תיעוד אפליקציית אנדרואיד (רמה 10/10)

---

## 🧾 מידע כללי
**שם הפרויקט:**  
JSON_XML_Collection  
**מחבר(ים):**  
זאב פריימן (Zeev Fraiman)  
**עודכן לאחרונה:**  
דצמבר 2026  
**שפה:**  
Java 11  
**סביבת פיתוח:**  
Android Studio  
**גרסת אנדרואיד (minSdk / compileSdk / targetSdk):**  
26 / 37 / 37  

---

## 🎯 מטרת הפרויקט
*   **איזו בעיה האפליקציה פותרת?**  
    מדגימה שיטות מעשיות לשליפה, קריאה זורמת (Streaming), ניקוי, ניתוח (Parsing) והצגה של נתונים **מהרשת** וגם **מקומיים לא מקוונים (`res/raw`)** בפורמטים **JSON, XML ו-GeoJSON** באנדרואיד.
*   **מדוע משימה זו חשובה?**  
    עבודה עם ממשקי API אמיתיים וקובצי מידע עירוני גדולים דורשת עיבוד רקע לא-חוסם (`ExecutorService`), קריאה חסכונית בזיכרון (`JsonReader`), טיפול בקבצים לא תקניים (כותרות XML כפולות, ערכי `Infinity` ללא מירכאות) ותצוגה אינטראקטיבית (רשימות, מפות Canvas מותאמות אישית, חלונית תחתונה `BottomSheetDialog` ו-Chrome Custom Tabs).
*   **קהל יעד:**  
    סטודנטים ומפתחי אנדרואיד המחפשים דוגמאות נקיות ומקיפות ב-Java לניתוח JSON, XML ו-GeoJSON.

---

## 📌 דרישות האפליקציה
### דרישות פונקציונליות
*   **שדות תעופה (JSON מרוחק):** שליפת נתונים מ-`api.travelpayouts.com`, תצוגה ב-`ListView`, חלון פרטים ופתיחה באפליקציית מפות.
*   **חברי הפרלמנט האירופי (XML מרוחק):** שליפת XML עם כותרת `Accept: application/xml`, ניתוח באמצעות `XmlPullParser` ופתיחת דף הפרופיל הרשמי ב-Chrome Custom Tabs.
*   **קטגוריות פיזיקה בתוך Fragment (JSON מרוחק):** טעינת `categories.json` בתוך `JSON_Fragment`, דיאלוג עם תיאור באנגלית ובגרמנית ופאנל מתקפל להצגת ה-JSON הגולמי.
*   **קבועים פיזיקליים (JSON מרוחק):** טעינת `constants.json` עם `ExecutorService`, מתאם מותאם אישית (`ViewHolder`) עם כתיב תחתי/עילי ב-HTML (`c₀`, `Gₙ`), הצגת כמות פריטים, דיאלוג פרטים ו-JSON גולמי.
*   **מפת באר-שבע לא מקוונת (JSON מקומי גדול):** קריאה זורמת של `res/raw/roads.json` (129,098 נקודות) ו-`res/raw/trees.json` (59,571 נקודות) בעזרת `JsonReader`, מפת GIS אינטראקטיבית (`CityMapView`) עם זום, גרירה, שכבות, סינון שכונות, חיפוש חי עם השלמה אוטומטית לפי מין עץ ורחוב, הדגשה ומיקוד אוטומטי, וזיהוי העץ הקרוב בלחיצה ארוכה.
*   **בתי כנסת בבאר-שבע (JSON / XML / GeoJSON מקומיים):** השוואה חיה בין שלושה מנתחים על אותם 270 פריטים (`JSONArray`, `XmlPullParser` עם ניקוי כותרות XML, ו-`JsonReader.setLenient(true)` עבור GeoJSON), סינון חי של הרשימה, וחלונית תחתונה (`BottomSheetDialog`) הנסגרת בלחיצה וכוללת פרטים מלאים, מיני-מפה לא מקוונת (`SynagogueMiniMapView`) וכפתור לפתיחה ב-Google Maps.

### דרישות לא פונקציונליות
*   **ביצועים:** כל פעולות הרשת והניתוח רצות ברקע (`ExecutorService`). נתוני ה-GIS נשמרים במערכים פרימיטיביים (`float[]`, `short[]`) ומצוירים ל-`Bitmap` במטמון.
*   **בטיחות מחזור חיים:** בדיקות `!isFinishing() && !isDestroyed()` ו-`Fragment.isAdded()` ושחרור משאבים ב-`onDestroy()`.
*   **אמינות:** פסקי זמן ל-HTTP (`15 שניות`), סינון קואורדינטות לא סופיות (`inf` / `Infinity`) וטיפול חלופי כשאפליקציות חיצוניות חסרות.

---

## 🧠 ארכיטקטורה כללית
*   **הגישה שנבחרה:**  
    Activity-Centric MVC עם מחלקות מנתחים ורכיבי תצוגה מותאמים אישית (`Custom View`).
*   **מרכיבי מערכת עיקריים (16 מחלקות):**
    *   **ניווט:** `MainActivity`
    *   **מסך 1 (JSON מרוחק):** `AirportsJSON`, `Airport`
    *   **מסך 2 (XML מרוחק):** `EU_parlament_members`, `Member`
    *   **מסך 3 (JSON בפרגמנט):** `JSON_in_fragment`, `JSON_Fragment`, `PhysicsCategory`
    *   **מסך 4 (`ExecutorService` ו-`ViewHolder`):** `ExecutorExample`, `PhysicsConstant`
    *   **מסך 5 (מפת GIS לא מקוונת):** `CityMapActivity`, `CityMapView`
    *   **מסך 6 (JSON / XML / GeoJSON + BottomSheet מיני-מפה):** `SynagoguesActivity`, `Synagogue`, `SynagogueParsers`, `SynagogueMiniMapView`

---

## 🧩 תרשים UML
```text
[MainActivity]
 ├──> [AirportsJSON] ─────────> [Airport]
 ├──> [EU_parlament_members] ─> [Member] + Chrome Custom Tabs
 ├──> [JSON_in_fragment] ─────> [JSON_Fragment] ──> [PhysicsCategory]
 ├──> [ExecutorExample] ──────> [PhysicsConstant]
 ├──> [CityMapActivity] ──────> [CityMapView] (res/raw/roads.json, trees.json)
 └──> [SynagoguesActivity] ───> [SynagogueParsers] ──> [Synagogue]
                          └───> [SynagogueMiniMapView] (BottomSheetDialog + roads.json)
```

---

## 🧩 תיאור מחלקות מפורט
תיעוד מפורט לכל 16 המחלקות זמין בתיקייה [`docs_classes/he/`](../docs_classes/he/):
*   [`MainActivity`](../docs_classes/he/MainActivity.md) — תפריט פתיחה דינמי לכל 6 המסכים.
*   [`AirportsJSON`](../docs_classes/he/AirportsJSON.md) ו-[`Airport`](../docs_classes/he/Airport.md) — שליפת JSON עם `ExecutorService`, דיאלוג פרטים ופתיחה במפה.
*   [`EU_parlament_members`](../docs_classes/he/EU_parlament_members.md) ו-[`Member`](../docs_classes/he/Member.md) — ניתוח XML (`XmlPullParser`) ופתיחת פרופילים ב-Chrome Custom Tabs.
*   [`JSON_in_fragment`](../docs_classes/he/JSON_in_fragment.md), [`JSON_Fragment`](../docs_classes/he/JSON_Fragment.md) ו-[`PhysicsCategory`](../docs_classes/he/PhysicsCategory.md) — ניתוח JSON בתוך Fragment עם תצוגת JSON גולמי.
*   [`ExecutorExample`](../docs_classes/he/ExecutorExample.md) ו-[`PhysicsConstant`](../docs_classes/he/PhysicsConstant.md) — טעינת קבועים פיזיקליים עם מתאם `ViewHolder` ועיצוב HTML.
*   [`CityMapActivity`](../docs_classes/he/CityMapActivity.md) ו-[`CityMapView`](../docs_classes/he/CityMapView.md) — קריאת `JsonReader` זורמת ומפת GIS אינטראקטיבית של באר-שבע עם חיפוש, הדגשה וזיהוי עצים.
*   [`SynagoguesActivity`](../docs_classes/he/SynagoguesActivity.md), [`Synagogue`](../docs_classes/he/Synagogue.md), [`SynagogueParsers`](../docs_classes/he/SynagogueParsers.md) ו-[`SynagogueMiniMapView`](../docs_classes/he/SynagogueMiniMapView.md) — השוואת 3 מנתחים (JSON / XML / GeoJSON) וחלונית תחתונה עם מיני-מפה לא מקוונת.

---

## ⚙️ עבודה עם תהליכונים ונתונים
*   **תהליכונים:** `ExecutorService` + `Handler(Looper.getMainLooper())` בכל המסכים (הוחלפו לחלוטין `AsyncTask` ו-`Thread.join()`).
*   **קבצים מקומיים (`res/raw`):** `roads.json`, `trees.json`, `synagogues1.json`, `synagogues2.xml`, `synagogues3.geojson`.
*   **בדיקות:** בדיקות יחידה (`SynagogueUnitTest`) ובדיקת מכשיר (`SynagogueParsersInstrumentedTest`) המאמתת זהות מלאה של 270 רשומות בכל שלושת הפורמטים.

---

## 📊 הערכה עצמית של הפרויקט
| קריטריון | ציון (1–10) |
| :--- | :--- |
| ארכיטקטורה | 9 |
| קוד ותהליכונים | 9.5 |
| UI/UX וויזואליזציה | 9 |
| אמינות ובדיקות | 9 |
| **רמה כללית** | **9.1** |

---

## 📎 נספחים
*   [קוד מקור](../app/src/main/java/zeev/fraiman/json_xml_collection/)
*   [תיעוד מחלקות (HE)](../docs_classes/he/)
