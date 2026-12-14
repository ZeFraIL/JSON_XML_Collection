package zeev.fraiman.json_xml_collection;

import androidx.annotation.NonNull;

import java.util.Locale;

public class Synagogue {

    private final String id;
    private final String name;
    private final String otherName;
    private final String neighborhood;
    private final String street;
    private final String houseNumber;
    private final double lat;
    private final double lon;

    public Synagogue(
            String id,
            String name,
            String otherName,
            String neighborhood,
            String street,
            String houseNumber,
            double lat,
            double lon
    ) {
        this.id = clean(id);
        this.name = clean(name);
        this.otherName = clean(otherName);
        this.neighborhood = clean(neighborhood);
        this.street = clean(street);
        this.houseNumber = clean(houseNumber);
        this.lat = lat;
        this.lon = lon;
    }

    private static String clean(String value) {
        return value == null ? "" : value.trim();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getOtherName() {
        return otherName;
    }

    public String getNeighborhood() {
        return neighborhood;
    }

    public String getStreet() {
        return street;
    }

    public String getHouseNumber() {
        return houseNumber;
    }

    public double getLat() {
        return lat;
    }

    public double getLon() {
        return lon;
    }

    public boolean hasValidCoordinates() {
        return Double.isFinite(lat)
                && Double.isFinite(lon)
                && Math.abs(lat) <= 90.0
                && Math.abs(lon) <= 180.0
                && (lat != 0.0 || lon != 0.0);
    }

    @NonNull
    public String getDisplayName() {
        if (!name.isEmpty()) {
            if ("מקלט".equals(name) && !otherName.isEmpty()) {
                return otherName + " (" + name + ")";
            }
            return name;
        }
        if (!otherName.isEmpty()) {
            return otherName;
        }
        String streetLine = getFormattedStreet();
        if (!streetLine.isEmpty()) {
            return "בית כנסת — " + streetLine;
        }
        if (!neighborhood.isEmpty()) {
            return "בית כנסת — " + neighborhood;
        }
        if (!id.isEmpty() && !"0".equals(id)) {
            return "בית כנסת #" + id;
        }
        return "בית כנסת";
    }

    @NonNull
    public String getFormattedStreet() {
        if (street.isEmpty()) {
            return "";
        }
        if (houseNumber.isEmpty() || "0".equals(houseNumber)) {
            return street;
        }
        return street + " " + houseNumber;
    }

    @NonNull
    public String getFullAddress() {
        String streetLine = getFormattedStreet();
        if (!streetLine.isEmpty() && !neighborhood.isEmpty()) {
            return streetLine + ", שכונת " + neighborhood;
        }
        if (!streetLine.isEmpty()) {
            return streetLine;
        }
        if (!neighborhood.isEmpty()) {
            return "שכונת " + neighborhood;
        }
        return "";
    }

    public boolean matchesQuery(String lowerQuery) {
        if (lowerQuery == null || lowerQuery.isEmpty()) {
            return true;
        }
        return containsIgnoreCase(name, lowerQuery)
                || containsIgnoreCase(otherName, lowerQuery)
                || containsIgnoreCase(street, lowerQuery)
                || containsIgnoreCase(neighborhood, lowerQuery)
                || containsIgnoreCase(getDisplayName(), lowerQuery);
    }

    private static boolean containsIgnoreCase(String value, String lowerQuery) {
        return !value.isEmpty() && value.toLowerCase(Locale.ROOT).contains(lowerQuery);
    }

    @NonNull
    @Override
    public String toString() {
        return getDisplayName();
    }
}
