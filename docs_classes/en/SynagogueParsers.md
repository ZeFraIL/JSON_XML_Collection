# Class Description: SynagogueParsers

## 1. General Information
*   **Class Name:** `SynagogueParsers`
*   **Type:** Utility Class (`final`)
*   **Purpose:** Parses Beer-Sheva synagogue records from three different municipal export formats (`res/raw/synagogues1.json`, `synagogues2.xml`, `synagogues3.geojson`) into identical `List<Synagogue>` outputs while demonstrating real-world data sanitization.
*   **Interaction:** Used by `SynagoguesActivity` and verified by `SynagogueUnitTest` and `SynagogueParsersInstrumentedTest`.

## 2. Supported Formats (`SynagogueParsers.Format`)
*   **`JSON`** (`parseJson(InputStream)`): Parses flat JSON array using Android's `org.json.JSONArray` / `JSONObject`; filters `"inf"` coordinates via `parseCoordinate(...)`.
*   **`XML`** (`parseXml(InputStream)`): Parses with `XmlPullParser` after calling `sanitizeMunicipalXml(String)` to strip duplicate `<?xml version="1.0" encoding="UTF-8"?>` declarations emitted before every `<item>` by the municipal portal.
*   **`GEOJSON`** (`parseGeoJson(InputStream)`): Streams `FeatureCollection` via `android.util.JsonReader` with `setLenient(true)` so unquoted `Infinity` values in `geometry.coordinates` / `properties` do not trigger strict JSON syntax exceptions.

## 3. Key Methods
*   **`parse(Resources, Format)`**: Dispatches to the selected raw resource and parser.
*   **`sanitizeMunicipalXml(String)`**: Removes embedded XML declarations and prepends a single valid XML header.
*   **`parseCoordinate(String)`**: Converts string coordinates to `double`, returning `Double.NaN` for non-finite values (`inf`, `Infinity`, empty).
