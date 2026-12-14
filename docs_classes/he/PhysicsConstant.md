# תיאור המחלקה: PhysicsConstant

## 1. מידע כללי
*   **שם המחלקה:** `PhysicsConstant`
*   **סוג:** מודל נתונים (Immutable)
*   **תפקיד:** מייצגת קבוע פיזיקלי מתוך `constants.json` וממירה כתיב מדעי (`*10^...`) לתגיות HTML (`× 10<sup>...</sup>`).
*   **אינטראקציה:** משמשת את `ExecutorExample` ואת `ConstantsAdapter`.

## 2. שדות ומתודות
*   `symbol`, `name`, `value`, `unit`, `category`, `pack`, `germanName`.
*   **`getFormattedValueHtml()`**: מחזירה את הערך המעוצב ב-HTML יחד עם יחידת המידה.
