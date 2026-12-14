# Class Description: AirportsJSON

## 1. General Information
*   **Class Name:** `AirportsJSON`
*   **Type:** Activity (`AppCompatActivity`)
*   **Purpose:** Downloads airport records in JSON format from `api.travelpayouts.com` on a background thread, parses them into `Airport` objects, displays them in a `ListView`, and opens details/maps on item click.
*   **Interaction:** Launched from `MainActivity`; uses `Airport` and external map apps (`geo:` URI / Google Maps web fallback).

## 2. Fields
| Name | Type | Purpose |
| :--- | :--- | :--- |
| `INFO_URL` | `String` | Endpoint `https://api.travelpayouts.com/data/airports.json`. |
| `TIMEOUT_MS` / `MAP_ZOOM` | `int` | 15s network timeout and zoom level `10` for map intents. |
| `lv`, `bGo`, `pbAirport` | `ListView`, `Button`, `ProgressBar` | UI components. |
| `executor`, `mainHandler` | `ExecutorService`, `Handler` | Background execution and UI-thread result posting (replaced legacy `AsyncTask`). |

## 3. Key Methods
*   **`loadAirports()`**: Disables the button, shows `pbAirport`, downloads and parses on `executor`, and updates `ListView` on `mainHandler` after checking lifecycle state.
*   **`fetchUrlContent()`**: Reads UTF-8 JSON with `HttpURLConnection` + `BufferedReader` + `StringBuilder`.
*   **`parseAirports(String)`**: Extracts `name`, `time_zone`, and nested `coordinates.lat` / `coordinates.lon` via `JSONArray`.
*   **`showAirportDetailsDialog(Airport)`**: Shows time zone and coordinates in an `AlertDialog` with an **Open on map** action.
*   **`openAirportOnMap(Airport)`**: Launches `geo:lat,lon?z=10&q=...`, falling back to Google Maps HTTPS URL if no map app is installed.
*   **`onDestroy()`**: Shuts down `executor` and clears pending `mainHandler` callbacks.
