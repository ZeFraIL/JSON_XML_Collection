# Class Description: Airport

## 1. General Information
*   **Class Name:** `Airport`
*   **Type:** Data Model (POJO)
*   **Purpose:** Represents a single airport parsed from `airports.json`.
*   **Interaction:** Created and displayed by `AirportsJSON`.

## 2. Fields
| Name | Type | Purpose |
| :--- | :--- | :--- |
| `airportName` | `String` | Airport display name. |
| `airportTimeZone` | `String` | IANA time zone identifier (e.g., `Asia/Jerusalem`). |
| `airportLocationLat` | `String` | Geographic latitude as string. |
| `airportLocationLon` | `String` | Geographic longitude as string. |

## 3. Key Methods
*   Constructor `Airport(String, String, String, String)` and getters/setters for all 4 properties.
*   **`toString()`**: Returns `"<airportName>\n<airportTimeZone>"` for display in `ArrayAdapter`.
