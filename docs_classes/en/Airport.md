# Class Description: Airport

## 1. General Information
*   **Class Name:** `Airport`
*   **Type:** Normal Class (Model/POJO - Plain Old Java Object)
*   **Purpose:** This class acts as a template or a data container for information about an airport. It allows the application to represent an airport as a single object with specific properties like its name and location.
*   **Interaction:** It is used by the `AirportsJSON` class to store individual airport data parsed from a JSON file and then displayed in a list.

## 2. Variables (Class Fields)
| Name | Type | Purpose | Where is it used |
| :--- | :--- | :--- | :--- |
| `AirportName` | `String` | Stores the full name of the airport. | Getters and Setters |
| `AirportWebsite` | `String` | Stores the website or time zone information (based on usage). | Getters and Setters |
| `AirportLocationLat` | `String` | Stores the latitude coordinate of the airport. | Getters and Setters |
| `AirportLocationLon` | `String` | Stores the longitude coordinate of the airport. | Getters and Setters |

## 3. Classroom Methods
### Method name: `Airport` (Constructor)
*   **Type:** `public`
*   **Return value:** None (Constructors don't return values)
*   **Parameters:**
    | Name | Type | Description |
    | :--- | :--- | :--- |
    | `airportName` | `String` | The name to be assigned to the airport. |
    | `airportWebsite` | `String` | The website/info to be assigned. |
    | `airportLocationLat` | `String` | The latitude value. |
    | `airportLocationLon` | `String` | The longitude value. |
*   **Logic:** Assigns the values passed as parameters to the class fields (this.variable = parameter).
*   **When called:** When creating a new instance of an airport using the `new` keyword (e.g., `new Airport(...)`).

### Method name: `getAirportName` / `setAirportName`
*   **Type:** `public`
*   **Return value:** `String` (for getter) / `void` (for setter)
*   **Logic:** Provides a controlled way to read (`get`) or modify (`set`) the airport's name.
*   **Important:** This is a principle called **Encapsulation**, where data is kept private and accessed through public methods.

## 4. Lifecycle
*   **Not Applicable:** This is a regular Java class, not an Android component like an Activity.

## 5. Interface Interaction (UI)
*   This class does not interact with the UI directly. Other classes read data from this class to display it on the screen.

## 6. Interaction with other components
*   Used by `AirportsJSON` to organize data fetched from the internet.

## 7. General logic of the class
It is a simple container. Think of it as a specialized "box" designed to hold four specific pieces of information about an airport. Once the data is inside this box, the program can pass the whole box around instead of four separate variables.

## 8. Simplified explanation
**Analogy:** Imagine a library card. The card itself isn't a book, but it has specific slots for "Title", "Author", and "Year". The `Airport` class is like a blank library card for an airport. When we find an airport's info, we fill out a new card (create an object) and save it.

---
**Note:** The field names like `AirportName` start with an uppercase letter. In standard Java practice, variable names should start with a lowercase letter (e.g., `airportName`) to distinguish them from class names.
