# وصف الكلاس: SynagogueParsers

## 1. معلومات عامة
*   **اسم الكلاس:** `SynagogueParsers`
*   **النوع:** فئة أدوات (`final`)
*   **الغرض:** يحلل بيانات الكنس من ثلاثة ملفات مختلفة (`synagogues1.json`، `synagogues2.xml`، `synagogues3.geojson`) إلى 270 سجلًا متطابقًا من `Synagogue` مع معالجة أخطاء البيانات الواقعية.
*   **التفاعل:** يُستخدم في `SynagoguesActivity` ومختبر عبر `SynagogueUnitTest` و`SynagogueParsersInstrumentedTest`.

## 2. التنسيقات المدعومة (`SynagogueParsers.Format`)
*   **`JSON`** (`parseJson`): تحليل `org.json.JSONArray` وتصفية `"inf"`.
*   **`XML`** (`parseXml`): `XmlPullParser` بعد تنظيف الترويسات المكررة `<?xml ...?>` عبر `sanitizeMunicipalXml(...)`.
*   **`GEOJSON`** (`parseGeoJson`): قراءة متدفقة عبر `JsonReader.setLenient(true)` للتعامل مع قيم `Infinity` غير المحاطة بعلامات اقتباس.
