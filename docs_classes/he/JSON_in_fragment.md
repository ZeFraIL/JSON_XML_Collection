# תיאור המחלקה: JSON_in_fragment

## 1. מידע כללי
*   **שם המחלקה:** `JSON_in_fragment`
*   **סוג:** Activity (`AppCompatActivity`)
*   **תפקיד:** Activity מארחת המדגימה הטמעה דינמית של `JSON_Fragment` בתוך `FrameLayout` (`R.id.FL_ForAirports`) באמצעות `FragmentTransaction`.
*   **אינטראקציה:** מופעלת מ-`MainActivity` ומארחת את `JSON_Fragment`.

## 2. מתודות עיקריות
*   **`onCreate(Bundle)`**: מגדירה את כפתור `bAirports` להחלפת התוכן ב-`FL_ForAirports` במופע חדש של `JSON_Fragment`.
