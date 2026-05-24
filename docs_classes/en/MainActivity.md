# Class Description: MainActivity

## 1. General Information
*   **Class Name:** `MainActivity`
*   **Type:** Activity (The main screen of the app)
*   **Purpose:** Acts as a navigation menu. It dynamically creates buttons to launch different parts of the application that demonstrate various data parsing techniques.
*   **Interaction:** It launches other Activities like `AirportsJSON`, `EU_parlament_members`, `JSON_in_fragment`, and `ExecutorExample` using **Intents**.

## 2. Variables (Class Fields)
| Name | Type | Purpose | Where is it used |
| :--- | :--- | :--- | :--- |
| `names` | `String[]` | Stores the labels for the buttons. | `initComponents()` |
| `classes` | `Class[]` | Stores the target Activity classes to open. | `initComponents()` |
| `buttons` | `Button[]` | An array to hold the dynamically created button objects. | `initComponents()` |
| `LLallButtons` | `LinearLayout` | The container in the XML layout where buttons are added. | `initComponents()` |
| `context` | `Context` | Holds the environment data for the Activity. | Throughout the class |

## 3. Classroom Methods
### Method name: `onCreate`
*   **Type:** `protected`
*   **Return value:** `void` (nothing)
*   **Parameters:** `Bundle savedInstanceState` (Saved state of the app)
*   **Logic:**
    1.  Calls the parent `super.onCreate()`.
    2.  Sets the visual layout from `activity_main.xml`.
    3.  Calls `initComponents()` to build the UI.
*   **When called:** When the Activity is first created.

### Method name: `initComponents`
*   **Type:** `private`
*   **Return value:** `void`
*   **Parameters:** None
*   **Logic:**
    1.  Finds the `LinearLayout` container from the layout.
    2.  Loops through the `names` array.
    3.  For each name, it creates a new `Button` object.
    4.  Sets the button's text, size, and margins.
    5.  Creates an **Intent** pointing to the corresponding class in the `classes` array.
    6.  Sets an `OnClickListener` to start the new Activity when the button is clicked.
    7.  Adds the button to the `LinearLayout`.
*   **When called:** Manually inside `onCreate()`.

## 4. Lifecycle
*   **`onCreate()`**: Called when the activity starts. It initializes the UI components.

## 5. Interface Interaction (UI)
*   **Components:** `LinearLayout` (container), `Button` (interactive elements).
*   **Connection:** `findViewById` is used to get the `LinearLayout`. Buttons are created programmatically.
*   **Events:** `setOnClickListener` handles clicks on the dynamically created buttons.

## 6. Interaction with other components
*   **Intents:** Used to transition to other screens. An `Intent` is like a message saying "I want to open this specific Activity".

## 7. General logic of the class
The class looks at a list of names and classes, creates a button for each, and sets them up so that clicking a button takes the user to a specific demonstration (like JSON or XML parsing).

## 8. Simplified explanation
**Analogy:** Imagine a TV remote. The `MainActivity` is the remote body, and it looks at what channels are available. It then glues "buttons" onto itself for each channel. When you press a button, it switches the TV to that specific "channel" (another screen).

---
**Note for improvement:** The class uses a raw `Class[]` array. While it works, using a more structured object or a `RecyclerView` would be more professional for larger lists.
