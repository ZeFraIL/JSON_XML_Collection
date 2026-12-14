# Class Description: SynagoguesActivity

## 1. General Information
*   **Class Name:** `SynagoguesActivity`
*   **Type:** Activity (`AppCompatActivity`)
*   **Purpose:** Displays Beer-Sheva's 270 synagogues as a clean name list with a live format switcher (**JSON / XML / GeoJSON**), parser timing and technical note banner, real-time filter box, and a tap-to-close Material `BottomSheetDialog` containing full details, an embedded offline `SynagogueMiniMapView`, and a Google Maps launcher.
*   **Interaction:** Launched from `MainActivity`; orchestrates `SynagogueParsers`, `Synagogue`, and `SynagogueMiniMapView`.

## 2. Key UI & State Fields
| Name | Type | Purpose |
| :--- | :--- | :--- |
| `toggleFormatGroup` | `MaterialButtonToggleGroup` | Switches between `JSON`, `XML`, and `GeoJSON` parsers. |
| `tvStatus`, `tvParserNote` | `TextView` | Shows record count, filtered count, active format, parse time (ms), and parser note. |
| `etFilter`, `btnClearFilter` | `EditText`, `Button` | Real-time filtering by name, street, or neighborhood. |
| `lvSynagogues` | `ListView` | Scrollable list of synagogue display names. |
| `executor`, `mainHandler` | `ExecutorService`, `Handler` | Parallel background parsing and road-network preloading. |

## 3. Key Methods
*   **`loadSynagogues(Format)`**: Parses the selected raw resource off the UI thread, sorts alphabetically by `getDisplayName()`, measures parse duration, and updates the list safely using a monotonic `loadRequestId`.
*   **`preloadRoadNetworkAsync()`**: Preloads `R.raw.roads` in parallel so the mini-map renders immediately inside the bottom sheet.
*   **`showSynagogueBottomSheet(Synagogue)`**: Inflates `bottom_sheet_synagogue.xml` in an expanded `BottomSheetDialog`, binds full details and `SynagogueMiniMapView`, dismisses the sheet when tapped anywhere, and wires the **Open on map** button.
*   **`openInGoogleMaps(double, double, String)`**: Opens `geo:` URI (zoom 16) with Google Maps HTTPS fallback.
*   **`onDestroy()`**: Dismisses active sheet, shuts down `executor`, and clears handler callbacks.
