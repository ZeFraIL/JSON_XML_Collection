# Class Description: Synagogue

## 1. General Information
*   **Class Name:** `Synagogue`
*   **Type:** Immutable Data Model
*   **Purpose:** Represents a Beer-Sheva synagogue record shared identically across the JSON, XML, and GeoJSON parsers.
*   **Interaction:** Created by `SynagogueParsers`, listed by `SynagoguesActivity`, and rendered by `SynagogueMiniMapView`.

## 2. Fields
| Name | Type | Purpose |
| :--- | :--- | :--- |
| `id` | `String` | Municipal dataset record ID. |
| `name`, `otherName` | `String` | Primary name and optional alternate name (`OtherName`). |
| `neighborhood`, `street`, `houseNumber` | `String` | Location address components. |
| `lat`, `lon` | `double` | WGS84 coordinates (`Double.NaN` if dataset contains `inf`/`Infinity`). |

## 3. Key Methods
*   **`hasValidCoordinates()`**: Verifies `Double.isFinite(lat/lon)` and valid WGS84 range.
*   **`getDisplayName()`**: Applies smart fallback rules (`name`, `"<otherName> (מקלט)"` for generic shelter entries, `otherName`, `"בית כנסת — <street>"`, or neighborhood/ID) so no blank rows appear.
*   **`getFormattedStreet()` / `getFullAddress()`**: Cleanly joins street, house number (ignoring `"0"`), and neighborhood.
*   **`matchesQuery(String)`**: Case-insensitive substring search across name, alternate name, street, and neighborhood.
