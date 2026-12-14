# وصف الكلاس: ExecutorExample

## 1. معلومات عامة
*   **اسم الكلاس:** `ExecutorExample`
*   **النوع:** Activity (`AppCompatActivity`)
*   **الغرض:** يوضح استخدام `ExecutorService` لتحميل `constants.json` (الثوابت الفيزيائية) وعرضها بمحول مخصص (`ConstantsAdapter` مع `ViewHolder`) يدعم رموز HTML (`c₀`, `Gₙ`)، مع عداد العناصر ونافذة التفاصيل وعارض JSON الخام.
*   **التفاعل:** يبدأ من `MainActivity` ويستخدم `PhysicsConstant`.

## 2. الدوال والفئات الداخلية
*   **`startParse()` / `fetchUrlContent()` / `parseConstants(String)`** و**`showConstantDetailsDialog(...)`**.
*   **`ConstantsAdapter` و`ViewHolder`**: إعادة استخدام الصفوف وعرض HTML عبر `HtmlCompat.fromHtml`.
*   **`onDestroy()`**: تحرير الموارد.
