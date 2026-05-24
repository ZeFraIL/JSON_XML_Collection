# Class Description: Member

## 1. General Information
*   **Class Name:** `Member`
*   **Type:** Normal Class (Model/POJO)
*   **Purpose:** Represents a member of the European Parliament. It serves as a container for their personal and political details.
*   **Interaction:** Used by `EU_parlament_members` to store data parsed from the XML source.

## 2. Variables (Class Fields)
| Name | Type | Purpose | Where is it used |
| :--- | :--- | :--- | :--- |
| `fullName` | `String` | Stores the member's full name. | `toString()`, Getters/Setters |
| `country` | `String` | The country the member represents. | `toString()`, Getters/Setters |
| `politicalGroup` | `String` | The European political group they belong to. | `toString()`, Getters/Setters |
| `nationalPoliticalGroup` | `String` | Their local political party. | `toString()`, Getters/Setters |

## 3. Classroom Methods
### Method name: `Member` (Constructor)
*   **Type:** `public`
*   **Parameters:** `fullName`, `country`, `politicalGroup`, `nationalPoliticalGroup` (all `String`).
*   **Logic:** Initializes the member object with the provided data.
*   **When called:** During the XML parsing process in `EU_parlament_members`.

### Method name: `toString`
*   **Type:** `public`
*   **Return value:** `String` (A formatted string with all member info).
*   **Logic:** Combines all the class fields into a single string, separated by new lines (`\n`).
*   **When called:** Automatically called when you try to print the object or display it in a `ListView` adapter.

## 4. Lifecycle
*   **Not Applicable.**

## 5. Interface Interaction (UI)
*   Does not interact directly. Its `toString()` method provides the text that eventually appears in the `ListView`.

## 6. Interaction with other components
*   Passed into an `ArrayList<Member>` in the XML parsing activity.

## 7. General logic of the class
It's a "blueprint" for a politician's profile. It defines what data we care about for each member of parliament.

## 8. Simplified explanation
**Analogy:** Imagine a standardized form for a job application. The `Member` class is the blank form with fields like "Name" and "Department". Each time we find a new person in our database, we fill out a copy of this form.

---
**Note:** This class is well-structured with proper private fields and public getters/setters, following the **JavaBean** standard.
