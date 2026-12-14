# Class Description: Member

## 1. General Information
*   **Class Name:** `Member`
*   **Type:** Data Model (POJO)
*   **Purpose:** Represents a Member of the European Parliament parsed from the official XML feed.
*   **Interaction:** Created and listed by `EU_parlament_members`.

## 2. Fields
| Name | Type | Purpose |
| :--- | :--- | :--- |
| `id` | `String` | Official MEP numeric ID used to build the profile URL. |
| `fullName` | `String` | Full name of the MEP. |
| `country` | `String` | Represented EU member state. |
| `politicalGroup` | `String` | European Parliament political group. |
| `nationalPoliticalGroup` | `String` | National political party. |

## 3. Key Methods
*   Constructor `Member(String, String, String, String, String)` and getters/setters for all fields.
*   **`toString()`**: Formats name, country, and political groups into a multi-line list entry.
