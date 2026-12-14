# Class Description: PhysicsCategory

## 1. General Information
*   **Class Name:** `PhysicsCategory`
*   **Type:** Immutable Data Model
*   **Purpose:** Represents a physics subject category parsed from Phylator's `categories.json` including its German localization (`locals.de`).
*   **Interaction:** Created and displayed by `JSON_Fragment`.

## 2. Fields
| Name | Type | Purpose |
| :--- | :--- | :--- |
| `name` | `String` | Category name in English. |
| `description` | `String` | English description. |
| `germanName` | `String` | German localized name (`locals.de.name`). |
| `germanDescription` | `String` | German localized description (`locals.de.description`). |

## 3. Key Methods
*   Getters for all 4 fields and `toString()` returning `name` for `ArrayAdapter`.
