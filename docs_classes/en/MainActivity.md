# Class Description: MainActivity

## 1. General Information
*   **Class Name:** `MainActivity`
*   **Type:** Activity (`AppCompatActivity`)
*   **Purpose:** Application entry point and navigation hub. Dynamically creates menu buttons for all 6 demo screens.
*   **Interaction:** Launches `AirportsJSON`, `EU_parlament_members`, `JSON_in_fragment`, `ExecutorExample`, `CityMapActivity`, and `SynagoguesActivity`.

## 2. Fields
| Name | Type | Purpose |
| :--- | :--- | :--- |
| `names` | `String[]` | Display labels for the 6 demo screens. |
| `classes` | `Class<?>[]` | Target Activity classes corresponding to `names`. |

## 3. Key Methods
*   **`onCreate(Bundle)`**: Sets `R.layout.activity_main` and calls `initComponents()`.
*   **`initComponents()`**: Iterates through `names` and `classes`, programmatically builds styled `Button` instances inside `LLallButtons`, and attaches `Intent` click listeners.
*   **`dpToPx(int)`**: Converts density-independent pixels (`dp`) to physical pixels for consistent button sizing across screens.

## 4. UI & Workflow
The main layout wraps `LLallButtons` in a `ScrollView`, allowing new examples to be added simply by appending one entry to `names` and `classes`.
