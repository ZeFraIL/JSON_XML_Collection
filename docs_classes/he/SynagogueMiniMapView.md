# תיאור המחלקה: SynagogueMiniMapView

## 1. מידע כללי
*   **שם המחלקה:** `SynagogueMiniMapView`
*   **סוג:** Custom Android `View`
*   **תפקיד:** מיני-מפת GIS לא מקוונת המוטמעת בתוך החלונית התחתונה (`BottomSheetDialog`) של בית הכנסת. מציגה את רשת הרחובות המקומית (~1.7 ק"מ), בתי כנסת סמוכים, סמן זהב, סרגל קנה מידה (`500 m`) ומפת התמצאות כללית של העיר בפינה.
*   **אינטראקציה:** משובצת ב-`bottom_sheet_synagogue.xml` ומשתמשת ברשת כבישים שמורה במטמון (`RoadNetwork`) מתוך `R.raw.roads`.

## 2. מתודות עיקריות
*   **`loadRoadNetwork(Resources)` / `getCachedRoadNetwork()`**: טעינה חד-פעמית של `roads.json` ושמירת מפת ההתמצאות במטמון.
*   **`setMapData(...)` / `onDraw(Canvas)`**: ציור המפה המקומית, הסמן והודעה חלופית אם אין קואורדינטות תקינות.
