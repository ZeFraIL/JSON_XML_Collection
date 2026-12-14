# وصف الكلاس: CityMapView

## 1. معلومات عامة
*   **اسم الكلاس:** `CityMapView`
*   **النوع:** مكون عرض مخصص (`View`)
*   **الغرض:** يرسم ~189,000 نقطة جغرافية لبئر السبع على `Bitmap` مخزن مؤقتًا (`1600 × height`) مع تصحيح إسقاط `cos(avgLat)`، ويدعم التكبير والسحب وإعادة الضبط وتظليل نتائج البحث والتركيز التلقائي والعثور على أقرب شجرة.
*   **التفاعل:** مستضاف في `CityMapActivity` ويرسل أحداث الضغط المطول عبر `OnMapLongPressListener`.

## 2. الدوال الرئيسية
*   **`setMapData(MapData)`** و**`setFilterOptions(...)`** (تظليل ذهبي `#FFB300`) و**`zoomToHighlighted()`** و**`findNearestTree(float, float)`**.
