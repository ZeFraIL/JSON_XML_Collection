# وصف الكلاس: SynagoguesActivity

## 1. معلومات عامة
*   **اسم الكلاس:** `SynagoguesActivity`
*   **النوع:** Activity (`AppCompatActivity`)
*   **الغرض:** يعرض قائمة بأسماء 270 كنيسًا في بئر السبع مع مفتاح تبديل التنسيق (**JSON / XML / GeoJSON**) وقياس زمن التحليل وتصفية فورية، ولوحة سفلية (`BottomSheetDialog`) تُغلق بالنقر عليها وتحتوي على التفاصيل الكاملة وخريطة مصغرة دون اتصال (`SynagogueMiniMapView`) وزر لفتح Google Maps.
*   **التفاعل:** يبدأ من `MainActivity` ويربط بين `SynagogueParsers` و`Synagogue` و`SynagogueMiniMapView`.

## 2. الدوال الرئيسية
*   **`loadSynagogues(Format)`** و**`preloadRoadNetworkAsync()`** و**`showSynagogueBottomSheet(Synagogue)`** و**`openInGoogleMaps(...)`** و**`onDestroy()`**.
