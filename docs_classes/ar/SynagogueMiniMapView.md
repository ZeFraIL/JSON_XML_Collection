# وصف الكلاس: SynagogueMiniMapView

## 1. معلومات عامة
*   **اسم الكلاس:** `SynagogueMiniMapView`
*   **النوع:** مكون عرض مخصص (`View`)
*   **الغرض:** خريطة GIS مصغرة دون اتصال داخل اللوحة السفلية (`BottomSheetDialog`) تعرض شبكة الشوارع المحلية (~1.7 كم) والكنس المجاورة ودبوسًا ذهبيًا ومقياس مسافة `500 m` وخريطة شاملة مصغرة للمدينة في الزاوية.
*   **التفاعل:** مضمّن في `bottom_sheet_synagogue.xml` ويستخدم شبكة الطرق المخزنة مؤقتًا (`RoadNetwork`) من `R.raw.roads`.

## 2. الدوال الرئيسية
*   **`loadRoadNetwork(Resources)` / `getCachedRoadNetwork()`** و**`setMapData(...)`** و**`onDraw(Canvas)`**.
