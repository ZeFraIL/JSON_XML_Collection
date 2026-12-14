# 📱 توثيق تطبيق أندرويد (المستوى 10/10)

---

## 🧾 معلومات عامة
**اسم المشروع:**  
JSON_XML_Collection  
**المؤلف(ون):**  
زئيف فرايمان (Zeev Fraiman)  
**آخر تحديث:**  
ديسمبر 2026  
**اللغة:**  
Java 11  
**بيئة التطوير:**  
Android Studio  
**إصدار أندرويد (minSdk / compileSdk / targetSdk):**  
26 / 37 / 37  

---

## 🎯 هدف المشروع
*   **ما المشكلة التي يحلها التطبيق؟**  
    يوضح طرقًا عملية لجلب وقراءة وتنظيف وتحليل (Parsing) وعرض البيانات **عبر الشبكة** و**محليًا دون اتصال (`res/raw`)** بتنسيقات **JSON و XML و GeoJSON** على نظام أندرويد.
*   **لماذا هذه المهمة مهمة؟**  
    يتطلب التعامل مع واجهات برمجة التطبيقات الحقيقية وملفات البيانات البلدية الكبيرة تنفيذًا غير حاجب في الخلفية (`ExecutorService`)، وقراءة متدفقة موفرة للذاكرة (`JsonReader`)، ومعالجة التصدير غير القياسي (ترويسات XML مكررة وقيم `Infinity` غير محاطة بعلامات اقتباس)، وواجهات تفاعلية حديثة.
*   **الجمهور المستهدف:**  
    طلاب تطوير أندرويد والمطورون الباحثون عن أمثلة مرجعية واضحة بلغة Java لتحليل JSON و XML و GeoJSON.

---

## 📌 متطلبات التطبيق
### المتطلبات الوظيفية
*   **المطارات (JSON عن بُعد):** جلب بيانات المطارات من `api.travelpayouts.com`، عرضها في `ListView`، نافذة تفاصيل وفتح الموقع في تطبيق الخرائط.
*   **أعضاء البرلمان الأوروبي (XML عن بُعد):** جلب قائمة XML مع ترويسة `Accept: application/xml`، التحليل باستخدام `XmlPullParser` وفتح الملف الشخصي الرسمي عبر Chrome Custom Tabs.
*   **فئات الفيزياء داخل Fragment (JSON عن بُعد):** تحميل `categories.json` داخل `JSON_Fragment`، عرض الوصف والترجمة الألمانية، ولوحة قابلة للطي لعرض نص JSON الخام.
*   **الثوابت الفيزيائية (JSON عن بُعد):** تحليل `constants.json` عبر `ExecutorService` مع محول مخصص (`ViewHolder`) يدعم الرموز السفلية والعلوية بـ HTML (`c₀`, `Gₙ`).
*   **خريطة بئر السبع دون اتصال (JSON محلي كبير):** قراءة متدفقة لملفي `res/raw/roads.json` (129,098 نقطة) و`res/raw/trees.json` (59,571 نقطة) عبر `JsonReader`، خريطة GIS ثنائية الأبعاد (`CityMapView`) مع التكبير والسحب وتصفية الأحياء والبحث الحي مع التظليل والتركيز التلقائي ومعرفة أقرب شجرة بالضغط المطول.
*   **الكنس في بئر السبع (JSON / XML / GeoJSON محليًا):** التبديل المباشر بين ثلاثة محللات لنفس الـ 270 سجلًا (`JSONArray` و`XmlPullParser` مع تنظيف الترويسات المكررة و`JsonReader.setLenient(true)` لـ GeoJSON)، تصفية فورية للقائمة، ولوحة سفلية (`BottomSheetDialog`) تُغلق بالنقر عليها وتعرض التفاصيل وخريطة مصغرة دون اتصال (`SynagogueMiniMapView`) وزرًا لفتح Google Maps.

### المتطلبات غير الوظيفية
*   **الأداء:** جميع عمليات الشبكة وتحليل الملفات الكبيرة تتم في الخلفية عبر `ExecutorService`، وتُخزن بيانات الخرائط في مصفوفات بدائية (`float[]`, `short[]`) مع تخزين مؤقت في `Bitmap`.
*   **سلامة دورة الحياة:** التحقق من `!isFinishing() && !isDestroyed()` و`Fragment.isAdded()` وتحرير الموارد في `onDestroy()`.
*   **الموثوقية:** مهلات HTTP محددة (`15 ثانية`)، تصفية الإحداثيات غير المنتهية (`inf` / `Infinity`)، وبدائل آمنة عند غياب التطبيقات الخارجية.

---

## 🧠 الهيكل العام
*   **النهج المختار:**  
    Activity-Centric MVC مع محللات مستقلة ومكونات عرض مخصصة (`Custom View`).
*   **مكونات النظام الأساسية (16 فئة):**
    *   **التنقل:** `MainActivity`
    *   **الشاشة 1 (JSON عن بُعد):** `AirportsJSON`, `Airport`
    *   **الشاشة 2 (XML عن بُعد):** `EU_parlament_members`, `Member`
    *   **الشاشة 3 (JSON داخل Fragment):** `JSON_in_fragment`, `JSON_Fragment`, `PhysicsCategory`
    *   **الشاشة 4 (`ExecutorService` + `ViewHolder`):** `ExecutorExample`, `PhysicsConstant`
    *   **الشاشة 5 (خريطة GIS دون اتصال):** `CityMapActivity`, `CityMapView`
    *   **الشاشة 6 (JSON / XML / GeoJSON + BottomSheet):** `SynagoguesActivity`, `Synagogue`, `SynagogueParsers`, `SynagogueMiniMapView`

---

## 🧩 مخطط UML
```text
[MainActivity]
 ├──> [AirportsJSON] ─────────> [Airport]
 ├──> [EU_parlament_members] ─> [Member] + Chrome Custom Tabs
 ├──> [JSON_in_fragment] ─────> [JSON_Fragment] ──> [PhysicsCategory]
 ├──> [ExecutorExample] ──────> [PhysicsConstant]
 ├──> [CityMapActivity] ──────> [CityMapView] (res/raw/roads.json, trees.json)
 └──> [SynagoguesActivity] ───> [SynagogueParsers] ──> [Synagogue]
                          └───> [SynagogueMiniMapView] (BottomSheetDialog + roads.json)
```

---

## 🧩 وصف تفصيلي للفئات
يتوفر التوثيق التفصيلي لجميع الفئات الـ 16 في [`docs_classes/ar/`](../docs_classes/ar/):
*   [`MainActivity`](../docs_classes/ar/MainActivity.md) — القائمة الرئيسية الديناميكية للشاشات الـ 6.
*   [`AirportsJSON`](../docs_classes/ar/AirportsJSON.md) و[`Airport`](../docs_classes/ar/Airport.md) — جلب JSON عبر `ExecutorService` مع نافذة التفاصيل وفتح الخريطة.
*   [`EU_parlament_members`](../docs_classes/ar/EU_parlament_members.md) و[`Member`](../docs_classes/ar/Member.md) — تحليل XML عبر `XmlPullParser` وفتح الملفات الشخصية في Chrome Custom Tabs.
*   [`JSON_in_fragment`](../docs_classes/ar/JSON_in_fragment.md) و[`JSON_Fragment`](../docs_classes/ar/JSON_Fragment.md) و[`PhysicsCategory`](../docs_classes/ar/PhysicsCategory.md) — تحليل JSON داخل Fragment مع لوحة JSON الخام.
*   [`ExecutorExample`](../docs_classes/ar/ExecutorExample.md) و[`PhysicsConstant`](../docs_classes/ar/PhysicsConstant.md) — محمل ثوابت الفيزياء مع محول `ViewHolder` وتنسيق HTML.
*   [`CityMapActivity`](../docs_classes/ar/CityMapActivity.md) و[`CityMapView`](../docs_classes/ar/CityMapView.md) — قراءة `JsonReader` المتدفقة وخريطة GIS التفاعلية لبئر السبع مع البحث والتظليل.
*   [`SynagoguesActivity`](../docs_classes/ar/SynagoguesActivity.md) و[`Synagogue`](../docs_classes/ar/Synagogue.md) و[`SynagogueParsers`](../docs_classes/ar/SynagogueParsers.md) و[`SynagogueMiniMapView`](../docs_classes/ar/SynagogueMiniMapView.md) — مقارنة ثلاثة محللات (JSON / XML / GeoJSON) ولوحة سفلية بخريطة مصغرة دون اتصال.

---

## ⚙️ الخيوط والبيانات والاختبارات
*   **الخيوط:** `ExecutorService` مع `Handler(Looper.getMainLooper())` بدلاً من `AsyncTask` و`Thread.join()`.
*   **الملفات المحلية (`res/raw`):** `roads.json`, `trees.json`, `synagogues1.json`, `synagogues2.xml`, `synagogues3.geojson`.
*   **الاختبارات:** اختبارات وحدة (`SynagogueUnitTest`) واختبار على الجهاز (`SynagogueParsersInstrumentedTest`) للتحقق من تطابق الـ 270 سجلًا عبر التنسيقات الثلاثة.

---

## 📊 التقييم الذاتي للمشروع
| المعيار | التقييم (1–10) |
| :--- | :--- |
| الهندسة المعمارية | 9 |
| الكود والخيوط | 9.5 |
| واجهة المستخدم والتصور | 9 |
| الموثوقية والاختبارات | 9 |
| **المستوى العام** | **9.1** |

---

## 📎 الملاحق
*   [كود المصدر](../app/src/main/java/zeev/fraiman/json_xml_collection/)
*   [توثيق الفئات (AR)](../docs_classes/ar/)
