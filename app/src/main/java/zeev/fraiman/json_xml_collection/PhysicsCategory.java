package zeev.fraiman.json_xml_collection;

import androidx.annotation.NonNull;

public class PhysicsCategory {
    private final String name;
    private final String description;
    private final String germanName;
    private final String germanDescription;

    public PhysicsCategory(String name, String description, String germanName, String germanDescription) {
        this.name = name != null ? name : "";
        this.description = description != null ? description : "";
        this.germanName = germanName != null ? germanName : "";
        this.germanDescription = germanDescription != null ? germanDescription : "";
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getGermanName() {
        return germanName;
    }

    public String getGermanDescription() {
        return germanDescription;
    }

    @NonNull
    @Override
    public String toString() {
        return name;
    }
}
