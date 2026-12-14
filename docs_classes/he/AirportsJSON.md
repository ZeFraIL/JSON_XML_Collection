# תיאור המחלקה: AirportsJSON

## 1. מידע כללי
*   **שם המחלקה:** `AirportsJSON`
*   **סוג:** Activity (`AppCompatActivity`)
*   **תפקיד:** שולפת רשימת שדות תעופה בפורמט JSON מ-`api.travelpayouts.com` ברקע באמצעות `ExecutorService`, מציגה אותה ב-`ListView`, ומציגה דיאלוג פרטים עם פתיחה במפה בלחיצה.
*   **אינטראקציה:** מופעלת מ-`MainActivity`; משתמשת במודל `Airport` וב-Intent של מפות (`geo:` / Google Maps).

## 2. שדות עיקריים
| שם | סוג | מטרה |
| :--- | :--- | :--- |
| `INFO_URL` | `String` | `https://api.travelpayouts.com/data/airports.json`. |
| `lv`, `bGo`, `pbAirport` | UI | רשימה, כפתור טעינה ומחוון התקדמות. |
| `executor`, `mainHandler` | `ExecutorService`, `Handler` | הורדה וניתוח ברקע ועדכון UI (במקום `AsyncTask` הישן). |

## 3. מתודות עיקריות
*   **`loadAirports()` / `fetchUrlContent()` / `parseAirports(String)`**: הורדה וניתוח של `JSONArray` ושדות `coordinates`.
*   **`showAirportDetailsDialog(Airport)` / `openAirportOnMap(Airport)`**: הצגת אזור זמן וקואורדינטות ופתיחה במפה בזום `10`.
*   **`onDestroy()`**: שחרור `executor` וניקוי `mainHandler`.
