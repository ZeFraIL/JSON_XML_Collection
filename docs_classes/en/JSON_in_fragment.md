# Class Description: JSON_in_fragment

## 1. General Information
*   **Class Name:** `JSON_in_fragment`
*   **Type:** Activity (`AppCompatActivity`)
*   **Purpose:** Host Activity that demonstrates dynamically attaching `JSON_Fragment` into a `FrameLayout` container (`R.id.FL_ForAirports`) via `FragmentTransaction`.
*   **Interaction:** Launched from `MainActivity`; hosts `JSON_Fragment`.

## 2. Key Methods
*   **`onCreate(Bundle)`**: Sets `R.layout.activity_json_in_fragment` and wires button `bAirports` ("Load categories") to replace `R.id.FL_ForAirports` with a fresh `JSON_Fragment` instance.
