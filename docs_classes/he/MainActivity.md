# תיאור המחלקה: MainActivity

## 1. מידע כללי
*   **שם המחלקה:** `MainActivity`
*   **סוג:** Activity (`AppCompatActivity`)
*   **תפקיד:** נקודת הכניסה ותפריט הניווט הראשי של האפליקציה. יוצרת באופן דינמי כפתורים לפתיחת כל 6 מסכי ההדגמה.
*   **אינטראקציה:** מפעילה את `AirportsJSON`, `EU_parlament_members`, `JSON_in_fragment`, `ExecutorExample`, `CityMapActivity` ו-`SynagoguesActivity`.

## 2. שדות המחלקה
| שם | סוג | מטרה |
| :--- | :--- | :--- |
| `names` | `String[]` | תוויות התצוגה עבור 6 המסכים. |
| `classes` | `Class<?>[]` | מחלקות ה-Activity המתאימות לכל כפתור. |

## 3. מתודות עיקריות
*   **`onCreate(Bundle)`**: טוענת את `activity_main.xml` וקוראת ל-`initComponents()`.
*   **`initComponents()`**: יוצרת כפתורים בתוך `LLallButtons` (בתוך `ScrollView`) ומקשרת לכל אחד `Intent`.
*   **`dpToPx(int)`**: ממירה יחידות `dp` לפיקסלים בהתאם לצפיפות המסך.
