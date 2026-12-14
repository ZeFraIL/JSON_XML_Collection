# תיאור המחלקה: JSON_Fragment

## 1. מידע כללי
*   **שם המחלקה:** `JSON_Fragment`
*   **סוג:** Fragment (`androidx.fragment.app.Fragment`)
*   **תפקיד:** טוענת את `categories.json` (קטגוריות פיזיקה של Phylator) בתוך Fragment, מציגה רשימה נקייה, פותחת דיאלוג עם תיאור באנגלית ובגרמנית (`locals.de`), וכוללת כפתור להצגה/הסתרה של ה-JSON הגולמי.
*   **אינטראקציה:** מתארחת ב-`JSON_in_fragment` ומשתמשת במודל `PhysicsCategory`.

## 2. מתודות עיקריות
*   **`onCreateView(...)` / `loadData()` / `parseCategories(String)`**: הורדה וניתוח ברקע (`ExecutorService`) עם בדיקת `isAdded()`.
*   **`showCategoryDialog(PhysicsCategory)` / `toggleRawJson()`**: הצגת פרטי קטגוריה והחלפת נראות ה-JSON הגולמי.
*   **`onDestroyView()`**: שחרור משאבים למניעת דליפות זיכרון.
