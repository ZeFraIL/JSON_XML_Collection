# תיאור המחלקה: CityMapActivity

## 1. מידע כללי
*   **שם המחלקה:** `CityMapActivity`
*   **סוג:** Activity (`AppCompatActivity`)
*   **תפקיד:** מפת GIS דו-ממדית לא מקוונת של באר-שבע המבוססת על קובצי `res/raw/roads.json` (129,098 נקודות) ו-`res/raw/trees.json` (59,571 נקודות).
*   **אינטראקציה:** מופעלת מ-`MainActivity`, טוענת נתונים ל-`CityMapView` ומאפשרת פתיחת נקודות ב-Google Maps.

## 2. יכולות ומתודות עיקריות
*   **`parseRawCityFiles()`**: קוראת את שני הקבצים באופן זורם בעזרת `JsonReader` + `BufferedReader` (64KB) למערכים פרימיטיביים (`FloatArray`, `ShortArray`) ומאגר מחרוזות (`StringPool`).
*   **`applyFilterOptions()`**: מחברת את שכבות כבישים/עצים, סינון 23 שכונות וחיפוש חי (`AutoCompleteTextView`) לפי 130 מיני עצים ו-670 רחובות עם כפתור **Focus**.
*   **`showSelectedPointDialog(...)` / `openPointOnMap(...)`**: מציגה מידע על העץ הקרוב בלחיצה ארוכה (מין, רחוב, שכונה, קואורדינטות).
