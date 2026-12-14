# 📱 Android Application Documentation (LEVEL 10/10)

---

## 🧾 General Information
**Project Name:**  
JSON_XML_Collection  
**Author(s):**  
Zeev Fraiman  
**Last Updated:**  
December 2026  
**Language:**  
Java 11  
**Development Environment:**  
Android Studio  
**Android Version (minSdk / compileSdk / targetSdk):**  
26 / 37 / 37  

---

## 🎯 Project Goal
*   **What problem does the app solve?**  
    Demonstrates practical approaches to fetching, streaming, parsing, sanitizing, and visualizing both **remote** and **offline (`res/raw`)** datasets in **JSON, XML, and GeoJSON** formats on Android.
*   **Why is this task important?**  
    Working with real-world network APIs and large municipal open-data files requires non-blocking background execution, memory-efficient streaming (`JsonReader`), resilient handling of malformed vendor exports (duplicate XML headers, unquoted `Infinity` coordinates), and responsive UI presentation (lists, custom Canvas maps, BottomSheet dialogs, Chrome Custom Tabs).
*   **Target Audience:**  
    Android development students and developers looking for clean, self-contained Java reference implementations of JSON, XML, and GeoJSON parsing.

---

## 📌 Application Requirements
### Functional Requirements
*   **Airports (Remote JSON):** Fetch world airport data from `api.travelpayouts.com`, display in a `ListView`, show details in an `AlertDialog`, and open coordinates in a map app.
*   **European Parliament Members (Remote XML):** Fetch MEP directory via `Accept: application/xml` header, parse with `XmlPullParser`, and open official MEP profiles via Chrome Custom Tabs.
*   **Physics Categories in a Fragment (Remote JSON):** Load `categories.json` inside a `Fragment`, inspect English and German localizations in a dialog, and toggle a collapsible raw JSON viewer.
*   **Physics Constants Reference (Remote JSON):** Parse `constants.json` using `ExecutorService`, render HTML subscripts/superscripts (`c₀`, `Gₙ`) in a `ViewHolder` `ArrayAdapter`, inspect item count, details, and raw JSON.
*   **Beer-Sheva Offline City Map (Large Local JSON):** Stream `res/raw/roads.json` (~129k points) and `res/raw/trees.json` (~60k points) with `JsonReader`, render an interactive 2D GIS map (`CityMapView`) with pinch-to-zoom, pan, layer toggles, neighborhood filter, live species/street autocomplete search with highlighting and auto-focus, and long-press nearest-tree inspection.
*   **Beer-Sheva Synagogues (Local JSON / XML / GeoJSON Comparison):** Parse the exact same 270 municipal records using three selectable parsers (`JSONArray`, `XmlPullParser` with header sanitization, and lenient streaming `JsonReader` for GeoJSON), filter the list in real time, and open a tap-to-close `BottomSheetDialog` with full details, an embedded offline `SynagogueMiniMapView`, and a Google Maps link.

### Non-functional Requirements
*   **Performance:** All network I/O, large-file JSON streaming, and XML/GeoJSON parsing execute off the main thread (`ExecutorService`). Large geospatial datasets use primitive arrays (`float[]`, `short[]`) and offscreen `Bitmap` caching.
*   **Lifecycle Safety:** Background callbacks verify `!isFinishing() && !isDestroyed()` (or `Fragment.isAdded()`), and executors/handlers are cleaned up in `onDestroy()` / `onDestroyView()`.
*   **Reliability:** Explicit HTTP timeouts (`15s`), content negotiation headers, graceful handling of non-finite (`inf` / `Infinity`) coordinates, and fallback intents when external apps are unavailable.

---

## 🧠 General Architecture
*   **Chosen Approach:**  
    Activity-Centric MVC with dedicated Parser and Custom View components.
*   **Why this approach was chosen:**  
    The project is educational: each screen isolates a clear technical concept (remote JSON, remote XML, Fragment JSON, `ViewHolder` list, streaming GIS `Canvas`, multi-format parser comparison with `BottomSheetDialog`) without heavy third-party framework overhead.
*   **Core System Components (16 classes):**
    *   **Navigation:** `MainActivity`
    *   **Screen 1 (Remote JSON):** `AirportsJSON`, `Airport`
    *   **Screen 2 (Remote XML):** `EU_parlament_members`, `Member`
    *   **Screen 3 (Fragment JSON):** `JSON_in_fragment`, `JSON_Fragment`, `PhysicsCategory`
    *   **Screen 4 (Executor & Custom Adapter):** `ExecutorExample`, `PhysicsConstant`
    *   **Screen 5 (Offline 2D GIS Map):** `CityMapActivity`, `CityMapView`
    *   **Screen 6 (Multi-Format JSON/XML/GeoJSON + BottomSheet Mini-Map):** `SynagoguesActivity`, `Synagogue`, `SynagogueParsers`, `SynagogueMiniMapView`

---

## 🧩 UML Diagram
**Class Interaction:**
```text
[MainActivity]
 ├──> [AirportsJSON] ─────────> [Airport]
 ├──> [EU_parlament_members] ─> [Member] + Chrome Custom Tabs
 ├──> [JSON_in_fragment] ─────> [JSON_Fragment] ──> [PhysicsCategory]
 ├──> [ExecutorExample] ──────> [PhysicsConstant]
 ├──> [CityMapActivity] ──────> [CityMapView] (res/raw/roads.json, trees.json)
 └──> [SynagoguesActivity] ───> [SynagogueParsers] ──> [Synagogue]
                          └───> [SynagogueMiniMapView] (BottomSheetDialog + roads.json)
```

---

## 🧩 Detailed Class Summary
Detailed per-class documentation is available in [`docs_classes/en/`](../docs_classes/en/):
*   [`MainActivity`](../docs_classes/en/MainActivity.md) — Dynamic main launcher menu for all 6 screens.
*   [`AirportsJSON`](../docs_classes/en/AirportsJSON.md) & [`Airport`](../docs_classes/en/Airport.md) — Remote JSON fetching via `ExecutorService`, details dialog, and map launch (`geo:` / web fallback).
*   [`EU_parlament_members`](../docs_classes/en/EU_parlament_members.md) & [`Member`](../docs_classes/en/Member.md) — Remote XML `XmlPullParser` with `Accept` header and Chrome Custom Tabs profile opening.
*   [`JSON_in_fragment`](../docs_classes/en/JSON_in_fragment.md), [`JSON_Fragment`](../docs_classes/en/JSON_Fragment.md) & [`PhysicsCategory`](../docs_classes/en/PhysicsCategory.md) — Fragment-hosted JSON parsing with collapsible raw JSON panel and bilingual dialog.
*   [`ExecutorExample`](../docs_classes/en/ExecutorExample.md) & [`PhysicsConstant`](../docs_classes/en/PhysicsConstant.md) — `ExecutorService` JSON loader with HTML-formatted `ViewHolder` `ArrayAdapter`.
*   [`CityMapActivity`](../docs_classes/en/CityMapActivity.md) & [`CityMapView`](../docs_classes/en/CityMapView.md) — Streaming `JsonReader` parser + interactive offline 2D GIS map with search, highlighting, and nearest-tree inspection.
*   [`SynagoguesActivity`](../docs_classes/en/SynagoguesActivity.md), [`Synagogue`](../docs_classes/en/Synagogue.md), [`SynagogueParsers`](../docs_classes/en/SynagogueParsers.md) & [`SynagogueMiniMapView`](../docs_classes/en/SynagogueMiniMapView.md) — Three-format (`JSON`/`XML`/`GeoJSON`) parser showcase with real-time search and `BottomSheetDialog` mini-map.

---

## 🔄 Application Workflow
1.  User opens `MainActivity` and chooses one of the 6 demo modules.
2.  The selected Activity (or Fragment) starts a background task on an `ExecutorService`.
3.  Data is loaded either over HTTPS (`HttpURLConnection`) or locally from `res/raw` (`InputStream` / `JsonReader`).
4.  The parser transforms raw JSON, XML, or GeoJSON into strongly typed models or compact primitive arrays.
5.  Results are posted back to the main thread (`Handler(Looper.getMainLooper())`) to update lists, custom Canvas maps, dialogs, or bottom sheets.

---

## 🎨 UI/UX Analysis
*   **Design Principles:**
    *   **Progressive disclosure:** Primary lists stay clean and readable while rich details open on click (`AlertDialog`, Chrome Custom Tabs, or `BottomSheetDialog`).
    *   **Offline GIS clarity:** Dark GIS palette (`#121826`) with high-contrast road networks (`#64B5F6`), tree dots, and golden search highlights (`#FFB300`).
    *   **Direct manipulation:** Pinch-to-zoom, pan, double-tap reset, long-press point inspection, and tap-to-dismiss bottom sheet.

---

## ⚙️ Threading
*   **Used Technologies:** `ExecutorService` (`Executors.newSingleThreadExecutor()` / `newFixedThreadPool(2)`) paired with `Handler(Looper.getMainLooper())`.
*   **Modernization:** Deprecated `AsyncTask` and UI-blocking `Thread.join()` from earlier revisions were completely replaced with lifecycle-safe executors.
*   **Prevention of Issues:**
    *   **ANR:** Zero network or multi-megabyte file I/O on the main thread.
    *   **Memory Leaks:** `executor.shutdownNow()` and `mainHandler.removeCallbacksAndMessages(null)` in `onDestroy()` / `onDestroyView()`.

---

## 💾 Data Management
*   **In-Memory Models:** Typed lists (`Airport`, `Member`, `PhysicsCategory`, `PhysicsConstant`, `Synagogue`).
*   **Compact GIS Buffers:** `CityMapActivity` interns repeated Hebrew strings (`StringPool`) into `short[]` IDs and stores ~189k coordinates in primitive `float[]` arrays.
*   **Bundled Offline Datasets (`app/src/main/res/raw/`):**
    *   `roads.json` (129,098 road points)
    *   `trees.json` (59,571 tree points across 23 neighborhoods, 130 species, 670 streets)
    *   `synagogues1.json`, `synagogues2.xml`, `synagogues3.geojson` (270 Beer-Sheva synagogues in 3 formats)

---

## 🌐 Networking & External Integration
*   **HTTP Client:** `HttpURLConnection` with 15-second connect/read timeouts, status-code validation, UTF-8 `BufferedReader`, and explicit `Accept: application/xml, text/xml` header where needed.
*   **Chrome Custom Tabs:** `androidx.browser:browser:1.10.0` used to display Europarl MEP pages with Chrome's up-to-date TLS root certificate store and native responsive styling.
*   **Maps Intent:** `geo:lat,lon?z=...&q=...` with automatic Google Maps HTTPS fallback.

---

## 🔐 Security
*   **Sensitive Data:** None (all datasets are public open data).
*   **Transport Security:** HTTPS for all network endpoints; Chrome Custom Tabs avoids legacy device `WebView` trust-store certificate failures.

---

## 🧪 Testing
*   **JVM Unit Tests (`app/src/test/`):**
    *   `ExampleUnitTest` — baseline JUnit verification.
    *   `SynagogueUnitTest` — display-name fallbacks, non-finite coordinate filtering (`inf`/`Infinity`), municipal XML header sanitization, and query matching.
*   **Instrumented Tests (`app/src/androidTest/`):**
    *   `ExampleInstrumentedTest` — package context verification.
    *   `SynagogueParsersInstrumentedTest` — runs on device to verify all 3 raw files (`synagogues1.json`, `synagogues2.xml`, `synagogues3.geojson`) produce identical 270 `Synagogue` records (269 valid coordinates + 1 filtered `inf`).

---

## 🐞 Error Handling
*   **Anticipated Errors:** Network timeouts, HTTP errors, malformed XML headers, non-standard JSON `Infinity` tokens, missing coordinates, missing browser/map apps.
*   **Response:** Clean user-facing `Toast` / status messages, `Log.e` diagnostics, automatic data sanitization, and safe intent fallbacks.

---

## 📊 Project Self-Assessment
| Criterion | Rating (1–10) |
| :--- | :--- |
| Architecture | 9 |
| Code Quality & Threading | 9.5 |
| UI/UX & Visualization | 9 |
| Reliability & Tests | 9 |
| **Overall Level** | **9.1** |

---

## 🏁 Conclusion
*   **Successes:** Evolved from basic legacy demos into a comprehensive 6-module showcase covering remote JSON/XML, Fragment lifecycles, large-scale offline GIS streaming (`JsonReader` + custom `Canvas`), and 3-way format comparison (`JSON` / `XML` / `GeoJSON`) with an interactive `BottomSheetDialog` mini-map.
*   **Key Skills Demonstrated:** DOM & streaming JSON parsing, `XmlPullParser`, data sanitization for messy real-world exports, `ExecutorService`, custom Android 2D `View` rendering, Material 3 components, Chrome Custom Tabs, and automated parity testing.

---

## 📎 Appendices
*   [Source Code](../app/src/main/java/zeev/fraiman/json_xml_collection/)
*   [Class Documentation (EN)](../docs_classes/en/)
