# وصف الكلاس: AirportsJSON

## 1. معلومات عامة
*   **اسم الكلاس:** `AirportsJSON`
*   **النوع:** Activity (`AppCompatActivity`)
*   **الغرض:** يجلب قائمة المطارات بتنسيق JSON من `api.travelpayouts.com` في الخلفية عبر `ExecutorService`، يعرضها في `ListView`، وعند النقر يعرض نافذة تفاصيل مع زر لفتح الموقع في الخرائط (`geo:` / Google Maps).
*   **التفاعل:** يبدأ من `MainActivity` ويستخدم `Airport`.

## 2. الدوال الرئيسية
*   **`loadAirports()` / `fetchUrlContent()` / `parseAirports(String)`**: التنزيل والتحليل في الخلفية مع التحقق من دورة الحياة (بدلاً من `AsyncTask`).
*   **`showAirportDetailsDialog(Airport)` / `openAirportOnMap(Airport)`**: عرض التفاصيل وفتح الخريطة بمستوى تكبير `10`.
*   **`onDestroy()`**: إيقاف `executor` ومسح مهام `mainHandler`.
