# وصف الكلاس: JSON_Fragment

## 1. معلومات عامة
*   **اسم الكلاس:** `JSON_Fragment`
*   **النوع:** Fragment (`androidx.fragment.app.Fragment`)
*   **الغرض:** يحمل `categories.json` (فئات الفيزياء من Phylator) داخل Fragment، يعرض القائمة، ويفتح نافذة تفاصيل بالوصف الإنجليزي والترجمة الألمانية (`locals.de`) مع زر لإظهار/إخفاء JSON الخام.
*   **التفاعل:** يستضاف في `JSON_in_fragment` ويستخدم `PhysicsCategory`.

## 2. الدوال الرئيسية
*   **`onCreateView(...)` / `loadData()` / `parseCategories(String)`**: الجلب والتحليل عبر `ExecutorService` مع التحقق من `isAdded()`.
*   **`showCategoryDialog(PhysicsCategory)` / `toggleRawJson()` / `onDestroyView()`**.
