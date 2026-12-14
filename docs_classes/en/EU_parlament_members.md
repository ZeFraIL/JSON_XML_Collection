# Class Description: EU_parlament_members

## 1. General Information
*   **Class Name:** `EU_parlament_members`
*   **Type:** Activity (`AppCompatActivity`)
*   **Purpose:** Downloads the official European Parliament MEP directory in XML format, parses it using `XmlPullParser`, displays the list, and opens the selected MEP's official web profile via **Chrome Custom Tabs**.
*   **Interaction:** Launched from `MainActivity`; uses `Member` and `androidx.browser.customtabs.CustomTabsIntent`.

## 2. Fields
| Name | Type | Purpose |
| :--- | :--- | :--- |
| `MEMBERS_URL` | `String` | `https://www.europarl.europa.eu/meps/en/full-list/xml`. |
| `PROFILE_BASE_URL` | `String` | `https://www.europarl.europa.eu/meps/en/`. |
| `lvMembers`, `bMembers`, `pbMembers` | `ListView`, `Button`, `ProgressBar` | UI components. |
| `executor`, `mainHandler` | `ExecutorService`, `Handler` | Background XML fetching/parsing and UI thread delivery. |

## 3. Key Methods
*   **`startParse()`**: Runs `fetchAndParseMembers()` off the UI thread and updates `lvMembers`.
*   **`fetchAndParseMembers()`**: Opens `HttpURLConnection` with `Accept: application/xml, text/xml` (ensuring XML rather than JSON content negotiation) and streams directly into `parseXml(InputStream)`.
*   **`parseXml(InputStream)`**: Event-driven `XmlPullParser` reading `<mep>`, `<id>`, `<fullName>`, `<country>`, `<politicalGroup>`, and `<nationalPoliticalGroup>`.
*   **`openMemberProfile(Member)`**: Opens `PROFILE_BASE_URL + id` in Chrome Custom Tabs (`#3F51B5` toolbar), falling back to a standard browser `ACTION_VIEW` intent.
*   **`onDestroy()`**: Cancels background tasks and clears handler callbacks.
