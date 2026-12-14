# Class Description: CityMapActivity

## 1. General Information
*   **Class Name:** `CityMapActivity`
*   **Type:** Activity (`AppCompatActivity`)
*   **Purpose:** Offline 2D GIS explorer of Beer-Sheva built from bundled municipal datasets `res/raw/roads.json` (129,098 points) and `res/raw/trees.json` (59,571 points).
*   **Interaction:** Launched from `MainActivity`; feeds compact `CityMapView.MapData` into `CityMapView` and opens Google Maps on long-press dialog action.

## 2. Fields & Controls
| Name | Type | Purpose |
| :--- | :--- | :--- |
| `cityMapView` | `CityMapView` | Interactive 2D Canvas map view. |
| `cbRoads`, `cbTrees` | `CheckBox` | Toggle road and tree layers. |
| `spNeighborhood` | `Spinner` | Filter trees by neighborhood (23 neighborhoods + "All"). |
| `etTreeSearch`, `bClearSearch`, `bFocusMatch`, `tvMatchCount` | Search controls | Live `AutoCompleteTextView` search across 130 tree species and 670 streets, clear button, zoom-to-matches button, and match counter. |
| `executor`, `mainHandler` | `ExecutorService`, `Handler` | Background streaming JSON parsing and UI delivery. |

## 3. Key Methods & Helper Classes
*   **`parseRawCityFiles()`**: Streams `R.raw.roads` and `R.raw.trees` with `android.util.JsonReader` + 64 KB `BufferedReader`, accumulating total road length (`Shape_Leng`), bounding box, primitive coordinate arrays, and interned string pools.
*   **`applyFilterOptions()`**: Pushes layer toggles, neighborhood ID, and search query to `CityMapView` and updates `tvMatchCount` / `bFocusMatch`.
*   **`showSelectedPointDialog(...)` / `openPointOnMap(...)`**: Displays nearest tree info (species, street, neighborhood, lat/lon) on long press with an external map button.
*   **Inner Helpers:** `StringPool` (interns repeated Hebrew strings to `short` IDs with frequency sorting), `FloatArray`, `ShortArray`, `NeighborhoodOption`, `LoadedCityData`.
