# وصف الكلاس: CityMapActivity

## 1. معلومات عامة
*   **اسم الكلاس:** `CityMapActivity`
*   **النوع:** Activity (`AppCompatActivity`)
*   **الغرض:** خريطة GIS ثنائية الأبعاد لبئر السبع دون اتصال مبنية من ملفي `res/raw/roads.json` (129,098 نقطة) و`res/raw/trees.json` (59,571 نقطة).
*   **التفاعل:** يبدأ من `MainActivity`، يغذي `CityMapView` بالبيانات ويفتح الإحداثيات في Google Maps.

## 2. الميزات والدوال الرئيسية
*   **`parseRawCityFiles()`**: قراءة متدفقة عبر `JsonReader` إلى مصفوفات بدائية (`FloatArray`، `ShortArray`) ومجمع نصوص (`StringPool`).
*   **`applyFilterOptions()`**: تبديل طبقات الطرق والأشجار، تصفية 23 حيًا، وبحث حي (`AutoCompleteTextView`) عبر 130 نوع شجرة و670 شارعًا مع زر **Focus**.
*   **`showSelectedPointDialog(...)`**: عرض معلومات أقرب شجرة عند الضغط المطول.
