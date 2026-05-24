# Class Description: JSON_Fragment

## 1. General Information
*   **Class Name:** `JSON_Fragment`
*   **Type:** Fragment
*   **Purpose:** A reusable sub-screen that downloads and parses JSON data. It's essentially a version of the `AirportsJSON` logic designed to live inside an Activity.
*   **Interaction:** Hosted by `JSON_in_fragment`.

## 2. Variables (Class Fields)
| Name | Type | Purpose | Where is it used |
| :--- | :--- | :--- | :--- |
| `lvAirports` | `ListView` | Displays the parsed data list. | `onPostExecute()` |
| `tvAirports` | `TextView` | Shows the raw JSON text. | `onPostExecute()` |
| `info_url` | `String` | The data source URL. | `onCreateView()` |

## 3. Classroom Methods
### Method name: `onCreateView`
*   **Type:** `public`
*   **Return value:** `View` (The UI of the fragment)
*   **Logic:**
    1.  "Inflates" the XML layout (`fragment_j_s_o_n_.xml`).
    2.  Finds UI elements.
    3.  Immediately starts the `fromNet` AsyncTask to fetch data.
*   **When called:** When the fragment is becoming visible.

### Method name: `fromNet` (Inner Class)
*   **Logic:** Same as in `AirportsJSON`. Downloads text in the background and parses it into names in the foreground.

## 4. Lifecycle
*   **`onCreateView()`**: Used instead of `onCreate` for UI setup in fragments.

## 5. Interface Interaction (UI)
*   Combines a `TextView` (for raw data) and a `ListView` (for parsed names).

## 6. Interaction with other components
*   Uses `getActivity()` to get the context needed for `Toast` and `ArrayAdapter`.

## 7. General logic of the class
It is a self-contained module. As soon as it is "born" (added to a screen), it goes to the internet, gets data, and fills its own list.

## 8. Simplified explanation
**Analogy:** Imagine a "Weather Widget" on your phone. It's not the whole home screen, but a small part of it. When it appears, it automatically updates itself to show the current temperature. This fragment does the same for airport data.
