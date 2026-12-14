# תיאור המחלקה: Member

## 1. מידע כללי
*   **שם המחלקה:** `Member`
*   **סוג:** מודל נתונים (POJO)
*   **תפקיד:** מייצגת חבר בפרלמנט האירופי שנקרא מרשימת ה-XML הרשמית.
*   **אינטראקציה:** משמשת את `EU_parlament_members`.

## 2. שדות המחלקה
| שם | סוג | מטרה |
| :--- | :--- | :--- |
| `id` | `String` | מזהה רשמי לבניית קישור דף הפרופיל. |
| `fullName` | `String` | שם מלא. |
| `country` | `String` | מדינה באיחוד האירופי. |
| `politicalGroup` | `String` | סיעה בפרלמנט האירופי. |
| `nationalPoliticalGroup` | `String` | מפלגה לאומית. |

## 3. מתודות עיקריות
*   בנאי `Member(String, String, String, String, String)`, גטרים/סטרים ו-`toString()`.
