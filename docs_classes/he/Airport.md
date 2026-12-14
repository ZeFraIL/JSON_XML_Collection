# תיאור המחלקה: Airport

## 1. מידע כללי
*   **שם המחלקה:** `Airport`
*   **סוג:** מודל נתונים (POJO)
*   **תפקיד:** מייצגת שדה תעופה יחיד שנקרא מתוך `airports.json`.
*   **אינטראקציה:** נוצרת ומוצגת על ידי `AirportsJSON`.

## 2. שדות המחלקה
| שם | סוג | מטרה |
| :--- | :--- | :--- |
| `airportName` | `String` | שם שדה התעופה. |
| `airportTimeZone` | `String` | אזור זמן (למשל `Asia/Jerusalem`). |
| `airportLocationLat` | `String` | קו רוחב גאוגרפי. |
| `airportLocationLon` | `String` | קו אורך גאוגרפי. |

## 3. מתודות עיקריות
*   בנאי `Airport(String, String, String, String)`, גטרים/סטרים ו-`toString()` עבור `ArrayAdapter`.
