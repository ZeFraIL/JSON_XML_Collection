# Class Description: JSON_in_fragment

## 1. General Information
*   **Class Name:** `JSON_in_fragment`
*   **Type:** Activity
*   **Purpose:** This is a "container" Activity. Its main job is to host a `Fragment` (a sub-screen) that handles JSON parsing.
*   **Interaction:** It uses `FragmentManager` and `FragmentTransaction` to swap pieces of UI.

## 2. Variables (Class Fields)
| Name | Type | Purpose | Where is it used |
| :--- | :--- | :--- | :--- |
| `FLForAirports` | `FrameLayout` | The "placeholder" in the layout where the fragment will appear. | `initComponents()` |
| `bAirports` | `Button` | Button to load the fragment. | `onCreate()` |
| `jsonFragment` | `JSON_Fragment` | The actual fragment object to be displayed. | `onCreate()` |

## 3. Classroom Methods
### Method name: `onCreate`
*   **Logic:** Sets up a click listener for the button. When clicked, it creates a new `JSON_Fragment` and uses a `FragmentTransaction` to `replace` the content of the `FrameLayout` with this fragment.

## 4. Lifecycle
*   **`onCreate()`**: Standard initialization.

## 5. Interface Interaction (UI)
*   **FrameLayout**: Acts as an empty slot.
*   **Button**: Acts as the trigger to "fill" that slot.

## 6. Interaction with other components
*   **Fragments:** Directly manages the lifecycle of `JSON_Fragment`.

## 7. General logic of the class
It's like a picture frame. The Activity itself is the frame, and when you press the button, it puts a specific "picture" (the `JSON_Fragment`) into that frame.

## 8. Simplified explanation
**Analogy:** Imagine a game console. The `JSON_in_fragment` is the console itself. The `JSON_Fragment` is the game cartridge. When you press the "Load" button, the console "plugs in" the cartridge so you can see it on the screen.
