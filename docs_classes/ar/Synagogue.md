# وصف الكلاس: Synagogue

## 1. معلومات عامة
*   **اسم الكلاس:** `Synagogue`
*   **النوع:** نموذج بيانات غير قابل للتغيير
*   **الغرض:** يمثل سجل كنيس في بئر السبع بشكل موحد عبر محللات JSON و XML و GeoJSON.
*   **التفاعل:** يُنشأ بواسطة `SynagogueParsers` ويُعرض في `SynagoguesActivity` و`SynagogueMiniMapView`.

## 2. الحقول والدوال الرئيسية
*   `id`، `name`، `otherName`، `neighborhood`، `street`، `houseNumber`، `lat`، `lon`.
*   **`hasValidCoordinates()`** و**`getDisplayName()`** و**`getFormattedStreet()`** و**`matchesQuery(String)`**.
