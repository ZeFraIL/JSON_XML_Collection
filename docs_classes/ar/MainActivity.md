# وصف الكلاس: MainActivity

## 1. معلومات عامة
*   **اسم الكلاس:** `MainActivity`
*   **النوع:** Activity (`AppCompatActivity`)
*   **الغرض:** نقطة الدخول الرئيسية وقائمة التنقل. ينشئ برمجيًا أزرارًا لتشغيل جميع شاشات العرض الـ 6.
*   **التفاعل:** يطلق `AirportsJSON` و`EU_parlament_members` و`JSON_in_fragment` و`ExecutorExample` و`CityMapActivity` و`SynagoguesActivity`.

## 2. الحقول والدوال الرئيسية
*   `names` و`classes`: أسماء الأزرار وفئات الأنشطة المقابلة.
*   **`onCreate(Bundle)`** و**`initComponents()`** و**`dpToPx(int)`**: تهيئة القائمة داخل `ScrollView` وإرفاق مستمعي النقر.
