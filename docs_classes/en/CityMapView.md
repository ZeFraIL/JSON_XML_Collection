# Class Description: CityMapView

## 1. General Information
*   **Class Name:** `CityMapView`
*   **Type:** Custom Android `View`
*   **Purpose:** Renders ~189,000 geospatial points of Beer-Sheva onto an offscreen `Bitmap` (`1600 × height`) using cosine-latitude projection (`cosAvgLat`), supporting smooth 60fps matrix zoom/pan, search highlighting, auto-focus, and nearest-tree lookup.
*   **Interaction:** Hosted by `CityMapActivity`; reports long presses via `OnMapLongPressListener`.

## 2. Key Nested Types
*   **`MapData`**: Compact immutable container holding `float[]` coordinates (`roadLats`, `roadLons`, `treeLats`, `treeLons`), `short[]` IDs (`treeNeighborhoodIds`, `treeSpeciesIds`, `treeStreetIds`), lookup tables (`neighborhoodNames`, `speciesNames`, `streetNames`), and bounds.
*   **`NearestTree`**: Data object returned on long press with species, street, neighborhood, and coordinates.
*   **`OnMapLongPressListener`**: Callback invoked with `(lat, lon, NearestTree)`.

## 3. Key Methods
*   **`setMapData(MapData)`**: Precomputes projected bitmap coordinates (`precomputeBitmapGeometry()`) and renders the offscreen `Bitmap`.
*   **`setFilterOptions(boolean showRoads, boolean showTrees, int highlightedNeighborhoodId, String searchQuery)`**: Re-renders the map using fast `boolean[]` lookup tables on species/street pools, highlights matched trees in gold (`#FFB300`) over dimmed context, and returns the matched tree count.
*   **`zoomToHighlighted()`**: Smoothly frames the bounding box of highlighted trees in the viewport.
*   **`findNearestTree(float bx, float by)`**: Finds the closest tree within `NEAREST_TREE_MAX_BITMAP_DIST` (28px in bitmap space) on long press.
*   **`onTouchEvent(MotionEvent)` / `resetZoom()` / `release()`**: Handles pinch-to-zoom (`ScaleGestureDetector`), drag pan, double-tap reset (`GestureDetector`), and bitmap recycling.
