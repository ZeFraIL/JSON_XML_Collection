# Class Description: SynagogueMiniMapView

## 1. General Information
*   **Class Name:** `SynagogueMiniMapView`
*   **Type:** Custom Android `View`
*   **Purpose:** Compact offline GIS mini-map displayed inside the synagogue `BottomSheetDialog`. Shows the local street network (~1.7 km span) around the selected synagogue, nearby synagogues, a golden target marker, a `500 m` scale bar, and a city-wide overview inset in the top-left corner.
*   **Interaction:** Embedded in `bottom_sheet_synagogue.xml`; shares a cached `RoadNetwork` loaded asynchronously from `R.raw.roads`.

## 2. Key Nested Types & Caching
*   **`RoadNetwork`**: Holds compact `float[]` road coordinates, Beer-Sheva bounds, and a lazily rendered cached `overviewBitmap` (`160 × 136`) for instant inset drawing.
*   **`loadRoadNetwork(Resources)` / `getCachedRoadNetwork()`**: Streams `roads.json` once via `JsonReader` and caches it in memory across sheet openings.

## 3. Key Methods
*   **`setMapData(Synagogue target, List<Synagogue> allSynagogues, RoadNetwork roadNetwork)`**: Binds the selected synagogue and triggers `invalidate()`.
*   **`onDraw(Canvas)`**: Clips rounded corners, renders grid, local roads, neighboring synagogues, highlighted pin, city-wide inset with location dot, and metric scale bar (or a friendly notice when coordinates are unavailable).
