# Class Description: PhysicsConstant

## 1. General Information
*   **Class Name:** `PhysicsConstant`
*   **Type:** Immutable Data Model
*   **Purpose:** Represents a physical constant from Phylator's `constants.json` and formats scientific notation (`*10^...`) into HTML (`× 10<sup>...</sup>`).
*   **Interaction:** Used by `ExecutorExample` and its `ConstantsAdapter`.

## 2. Fields
| Name | Type | Purpose |
| :--- | :--- | :--- |
| `symbol` | `String` | Constant symbol (may contain HTML `<sub>`/`<sup>`, e.g., `c<sub>0</sub>`). |
| `name`, `germanName` | `String` | English and German names. |
| `value`, `unit` | `String` | Numeric expression and physical unit. |
| `category`, `pack` | `String` | Physics domain and Phylator pack name. |

## 3. Key Methods
*   Getters for all properties.
*   **`getFormattedValueHtml()`**: Converts `*10^n` into HTML `× 10<sup>n</sup>` and appends the unit when present.
