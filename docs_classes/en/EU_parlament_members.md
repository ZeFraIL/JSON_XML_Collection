# Class Description: EU_parlament_members

## 1. General Information
*   **Class Name:** `EU_parlament_members`
*   **Type:** Activity
*   **Purpose:** Fetches and parses an XML list of European Parliament members from an official URL.
*   **Interaction:** Uses a manual `Thread` and `XmlPullParser` to handle data.

## 2. Variables (Class Fields)
| Name | Type | Purpose | Where is it used |
| :--- | :--- | :--- | :--- |
| `lvMembers` | `ListView` | Displays the members. | `startParse()` |
| `go_xml` | `Thread` | The background worker that handles the network. | `startParse()` |
| `members_url` | `String` | URL of the XML file. | `initComponents()` |

## 3. Classroom Methods
### Method name: `startParse`
*   **Logic:**
    1.  Creates a new `Thread`.
    2.  Inside the thread, it uses `XmlPullParserFactory` to create a parser.
    3.  It opens a stream to the URL.
    4.  It loops through the XML tags. When it finds tags like `<fullName>` or `<country>`, it reads the text.
    5.  Once it has a full set of data, it creates a `Member` object.
    6.  **Critical Point:** It uses `go_xml.join()`.
*   **Warning:** `join()` is a **bad practice** here because it forces the UI thread to wait for the background thread, which can cause the app to freeze (ANR).

## 4. Lifecycle
*   **`onCreate()`**: Standard initialization.

## 5. Interface Interaction (UI)
*   Uses a `ProgressBar` to show activity.
*   Uses a `Button` to trigger the XML parsing process.

## 6. Interaction with other components
*   Connects to `europarl.europa.eu`.
*   Uses the `Member` model class.

## 7. General logic of the class
It reads an XML document tag by tag (like reading a book one word at a time). When it finds specific "keywords" (tags), it writes down the information until it has a complete profile of a person.

## 8. Simplified explanation
**Analogy:** Imagine a clerk reading a long paper form. He looks for specific labels like "Name:" and "Country:". Every time he finishes reading a section for one person, he adds their name to a master list on his desk.

---
**Note:** The use of `go_xml.join()` on the main thread is a major technical flaw. In a real project, one should use a `Handler` or `runOnUiThread` to update the UI without blocking it.
