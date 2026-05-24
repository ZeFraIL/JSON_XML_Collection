# Class Description: AirportsJSON

## 1. General Information
*   **Class Name:** `AirportsJSON`
*   **Type:** Activity
*   **Purpose:** This screen fetches a list of airports from a remote web server in JSON format, parses the data, and displays the names and time zones in a list.
*   **Interaction:** Started from `MainActivity`. It communicates with the internet to download data.

## 2. Variables (Class Fields)
| Name | Type | Purpose | Where is it used |
| :--- | :--- | :--- | :--- |
| `lv` | `ListView` | The UI element that displays the list of airports. | `initComponents()`, `onPostExecute()` |
| `airports` | `ArrayList<Airport>` | A list of `Airport` objects. | `onPostExecute()` |
| `info` | `ArrayList<String>` | A list of formatted strings for display. | `onPostExecute()` |
| `info_url` | `String` | The web address (URL) of the JSON file. | `initComponents()` |
| `pbAirport` | `ProgressBar` | A loading spinner shown during download. | `onPreExecute()`, `onPostExecute()` |

## 3. Classroom Methods
### Method name: `onCreate`
*   **Standard Activity setup.** Calls `initComponents()` and sets up the "Go" button click listener.

### Method name: `fromNet` (Inner Class / AsyncTask)
*   **Type:** `AsyncTask` (Allows running tasks in the background without freezing the UI).
*   **Steps:**
    1.  **`onPreExecute`**: Shows the `ProgressBar` (spinner).
    2.  **`doInBackground`**: Connects to the URL using `HttpURLConnection`, reads the data line by line, and stores it in a large string.
    3.  **`onPostExecute`**: Takes the string, converts it into a `JSONArray`, extracts fields (name, coordinates), creates `Airport` objects, and updates the `ListView` using an `ArrayAdapter`.

## 4. Lifecycle
*   **`onCreate()`**: Initializes the network URL and UI components.

## 5. Interface Interaction (UI)
*   **Button (`bGo`)**: Triggers the download.
*   **ListView (`lv`)**: Shows the results.
*   **ProgressBar**: Informs the user that "work is happening".

## 6. Interaction with other components
*   **Network (API):** Connects to `api.travelpayouts.com`.
*   **Model:** Uses the `Airport` class to organize data.

## 7. General logic of the class
1.  User clicks "Go".
2.  The app "goes behind the scenes" (background thread) to talk to a server.
3.  The server sends back a long text in JSON format (like a nested list).
4.  The app breaks down that text into individual airport objects.
5.  The app comes back to the "front" (UI thread) and fills the list on the screen.

## 8. Simplified explanation
**Analogy:** Imagine ordering pizza.
1.  You (the user) press a button to order.
2.  The delivery guy (`AsyncTask`) goes to the restaurant (the server) to get the pizza.
3.  The restaurant gives him the pizza in a box (JSON).
4.  The guy brings it back and opens the box (Parsing).
5.  You see the slices ready to eat (ListView).

---
**Warning:** `AsyncTask` is deprecated in modern Android. For new projects, it is recommended to use **Coroutines** or **ExecutorService** (like in the `ExecutorExample` class).
