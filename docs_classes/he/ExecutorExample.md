# תיאור המחלקה: ExecutorExample

## 1. מידע כללי
*   **שם המחלקה:** `ExecutorExample`
*   **סוג:** Activity (`AppCompatActivity`)
*   **תפקיד:** מדגימה שימוש ב-`ExecutorService` לטעינת `constants.json` (קבועים פיזיקליים), הצגתם במתאם מותאם אישית (`ConstantsAdapter` עם `ViewHolder`) התומך ב-HTML (`c₀`, `Gₙ`), הצגת כמות פריטים, דיאלוג פרטים ופאנל JSON גולמי.
*   **אינטראקציה:** מופעלת מ-`MainActivity` ומשתמשת ב-`PhysicsConstant`.

## 2. מתודות ומחלקות פנימיות
*   **`startParse()` / `fetchUrlContent()` / `parseConstants(String)`**: הורדה וניתוח של הקבועים כולל תרגום גרמני.
*   **`showConstantDetailsDialog(PhysicsConstant)` / `showItemsCount()` / `toggleRawJson()`**: אינטראקציות משתמש.
*   **`ConstantsAdapter` ו-`ViewHolder`**: מיחזור יעיל של שורות ועיבוד HTML באמצעות `HtmlCompat.fromHtml`.
*   **`onDestroy()`**: סגירת `executor` וניקוי `mainHandler`.
