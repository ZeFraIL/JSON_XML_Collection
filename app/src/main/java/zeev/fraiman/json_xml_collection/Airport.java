package zeev.fraiman.json_xml_collection;

import androidx.annotation.NonNull;

public class Airport {
    private String airportName;
    private String airportTimeZone;
    private String airportLocationLat;
    private String airportLocationLon;

    public Airport(String airportName, String airportTimeZone, String airportLocationLat, String airportLocationLon) {
        this.airportName = airportName != null ? airportName : "";
        this.airportTimeZone = airportTimeZone != null ? airportTimeZone : "";
        this.airportLocationLat = airportLocationLat != null ? airportLocationLat : "";
        this.airportLocationLon = airportLocationLon != null ? airportLocationLon : "";
    }

    public String getAirportName() {
        return airportName;
    }

    public void setAirportName(String airportName) {
        this.airportName = airportName != null ? airportName : "";
    }

    public String getAirportTimeZone() {
        return airportTimeZone;
    }

    public void setAirportTimeZone(String airportTimeZone) {
        this.airportTimeZone = airportTimeZone != null ? airportTimeZone : "";
    }

    public String getAirportLocationLat() {
        return airportLocationLat;
    }

    public void setAirportLocationLat(String airportLocationLat) {
        this.airportLocationLat = airportLocationLat != null ? airportLocationLat : "";
    }

    public String getAirportLocationLon() {
        return airportLocationLon;
    }

    public void setAirportLocationLon(String airportLocationLon) {
        this.airportLocationLon = airportLocationLon != null ? airportLocationLon : "";
    }

    @NonNull
    @Override
    public String toString() {
        return airportName + "\n" + airportTimeZone;
    }
}
