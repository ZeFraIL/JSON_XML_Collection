package zeev.fraiman.json_xml_collection;

import android.content.res.Resources;
import android.util.JsonReader;
import android.util.JsonToken;

import androidx.annotation.NonNull;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

public final class SynagogueParsers {

    public enum Format {
        JSON,
        XML,
        GEOJSON
    }

    private static final Pattern XML_DECLARATION_PATTERN =
            Pattern.compile("<\\?xml\\b[^>]*\\?>", Pattern.CASE_INSENSITIVE);

    private SynagogueParsers() {
    }

    @NonNull
    public static List<Synagogue> parse(@NonNull Resources resources, @NonNull Format format)
            throws IOException, JSONException, XmlPullParserException {
        switch (format) {
            case JSON:
                try (InputStream is = resources.openRawResource(R.raw.synagogues1)) {
                    return parseJson(is);
                }
            case XML:
                try (InputStream is = resources.openRawResource(R.raw.synagogues2)) {
                    return parseXml(is);
                }
            case GEOJSON:
                try (InputStream is = resources.openRawResource(R.raw.synagogues3)) {
                    return parseGeoJson(is);
                }
            default:
                throw new IllegalArgumentException("Unsupported format: " + format);
        }
    }

    /**
     * Parses flat JSON array from synagogues1.json using Android's org.json DOM API.
     */
    @NonNull
    public static List<Synagogue> parseJson(@NonNull InputStream inputStream)
            throws IOException, JSONException {
        String content = readAllText(inputStream);
        JSONArray array = new JSONArray(content);
        List<Synagogue> result = new ArrayList<>(array.length());

        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = array.getJSONObject(i);
            result.add(new Synagogue(
                    obj.optString("Id", ""),
                    obj.optString("name", ""),
                    obj.optString("OtherName", ""),
                    obj.optString("neighborho", ""),
                    obj.optString("street", ""),
                    obj.optString("HouseNumbe", ""),
                    parseCoordinate(obj.optString("lat", "")),
                    parseCoordinate(obj.optString("lon", ""))
            ));
        }
        return result;
    }

    /**
     * Parses synagogues2.xml using XmlPullParser after removing repeated <?xml ...?> headers
     * injected before every <item> by the municipal portal exporter.
     */
    @NonNull
    public static List<Synagogue> parseXml(@NonNull InputStream inputStream)
            throws IOException, XmlPullParserException {
        String rawXml = readAllText(inputStream);
        String sanitizedXml = sanitizeMunicipalXml(rawXml);

        XmlPullParserFactory factory = XmlPullParserFactory.newInstance();
        factory.setNamespaceAware(false);
        XmlPullParser parser = factory.newPullParser();
        parser.setInput(new StringReader(sanitizedXml));

        List<Synagogue> result = new ArrayList<>();
        boolean inItem = false;
        String currentTag = null;

        String id = "";
        String name = "";
        String otherName = "";
        String neighborhood = "";
        String street = "";
        String houseNumber = "";
        double lat = Double.NaN;
        double lon = Double.NaN;

        int eventType = parser.getEventType();
        while (eventType != XmlPullParser.END_DOCUMENT) {
            if (eventType == XmlPullParser.START_TAG) {
                String tag = parser.getName();
                if ("item".equals(tag)) {
                    inItem = true;
                    id = "";
                    name = "";
                    otherName = "";
                    neighborhood = "";
                    street = "";
                    houseNumber = "";
                    lat = Double.NaN;
                    lon = Double.NaN;
                } else if (inItem) {
                    currentTag = tag;
                }
            } else if (eventType == XmlPullParser.TEXT && inItem && currentTag != null) {
                String text = parser.getText();
                switch (currentTag) {
                    case "Id":
                        id = text;
                        break;
                    case "name":
                        name = text;
                        break;
                    case "OtherName":
                        otherName = text;
                        break;
                    case "neighborho":
                        neighborhood = text;
                        break;
                    case "street":
                        street = text;
                        break;
                    case "HouseNumbe":
                        houseNumber = text;
                        break;
                    case "lat":
                        lat = parseCoordinate(text);
                        break;
                    case "lon":
                        lon = parseCoordinate(text);
                        break;
                    default:
                        break;
                }
            } else if (eventType == XmlPullParser.END_TAG) {
                String tag = parser.getName();
                if ("item".equals(tag) && inItem) {
                    result.add(new Synagogue(
                            id, name, otherName, neighborhood, street, houseNumber, lat, lon
                    ));
                    inItem = false;
                }
                currentTag = null;
            }
            eventType = parser.next();
        }
        return result;
    }

    /**
     * Parses GeoJSON FeatureCollection from synagogues3.geojson using streaming JsonReader
     * in lenient mode so unquoted Infinity coordinate values do not fail strict RFC 8259 parsing.
     */
    @NonNull
    public static List<Synagogue> parseGeoJson(@NonNull InputStream inputStream) throws IOException {
        List<Synagogue> result = new ArrayList<>();
        try (JsonReader reader = new JsonReader(
                new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8), 32 * 1024)
        )) {
            reader.setLenient(true);
            reader.beginObject();
            while (reader.hasNext()) {
                String rootKey = reader.nextName();
                if ("features".equals(rootKey) && reader.peek() == JsonToken.BEGIN_ARRAY) {
                    reader.beginArray();
                    while (reader.hasNext()) {
                        Synagogue synagogue = readGeoJsonFeature(reader);
                        if (synagogue != null) {
                            result.add(synagogue);
                        }
                    }
                    reader.endArray();
                } else {
                    reader.skipValue();
                }
            }
            reader.endObject();
        }
        return result;
    }

    private static Synagogue readGeoJsonFeature(@NonNull JsonReader reader) throws IOException {
        if (reader.peek() != JsonToken.BEGIN_OBJECT) {
            reader.skipValue();
            return null;
        }
        String id = "";
        String name = "";
        String otherName = "";
        String neighborhood = "";
        String street = "";
        String houseNumber = "";
        double geomLat = Double.NaN;
        double geomLon = Double.NaN;
        double propLat = Double.NaN;
        double propLon = Double.NaN;

        reader.beginObject();
        while (reader.hasNext()) {
            String key = reader.nextName();
            if ("geometry".equals(key) && reader.peek() == JsonToken.BEGIN_OBJECT) {
                reader.beginObject();
                while (reader.hasNext()) {
                    String gKey = reader.nextName();
                    if ("coordinates".equals(gKey) && reader.peek() == JsonToken.BEGIN_ARRAY) {
                        reader.beginArray();
                        if (reader.hasNext()) {
                            geomLon = readLenientDouble(reader);
                        }
                        if (reader.hasNext()) {
                            geomLat = readLenientDouble(reader);
                        }
                        while (reader.hasNext()) {
                            reader.skipValue();
                        }
                        reader.endArray();
                    } else {
                        reader.skipValue();
                    }
                }
                reader.endObject();
            } else if ("properties".equals(key) && reader.peek() == JsonToken.BEGIN_OBJECT) {
                reader.beginObject();
                while (reader.hasNext()) {
                    String pKey = reader.nextName();
                    switch (pKey) {
                        case "Id":
                            id = readScalarAsString(reader);
                            break;
                        case "name":
                            name = readScalarAsString(reader);
                            break;
                        case "OtherName":
                            otherName = readScalarAsString(reader);
                            break;
                        case "neighborho":
                            neighborhood = readScalarAsString(reader);
                            break;
                        case "street":
                            street = readScalarAsString(reader);
                            break;
                        case "HouseNumbe":
                            houseNumber = readScalarAsString(reader);
                            break;
                        case "lat":
                            propLat = readLenientDouble(reader);
                            break;
                        case "lon":
                            propLon = readLenientDouble(reader);
                            break;
                        default:
                            reader.skipValue();
                            break;
                    }
                }
                reader.endObject();
            } else {
                reader.skipValue();
            }
        }
        reader.endObject();

        double finalLat = Double.isFinite(geomLat) ? geomLat : propLat;
        double finalLon = Double.isFinite(geomLon) ? geomLon : propLon;
        return new Synagogue(id, name, otherName, neighborhood, street, houseNumber, finalLat, finalLon);
    }

    @NonNull
    static String sanitizeMunicipalXml(@NonNull String rawXml) {
        String withoutDeclarations = XML_DECLARATION_PATTERN.matcher(rawXml).replaceAll("");
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" + withoutDeclarations.trim();
    }

    static double parseCoordinate(String value) {
        if (value == null) {
            return Double.NaN;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return Double.NaN;
        }
        try {
            double parsed = Double.parseDouble(trimmed);
            return Double.isFinite(parsed) ? parsed : Double.NaN;
        } catch (NumberFormatException e) {
            return Double.NaN;
        }
    }

    private static double readLenientDouble(@NonNull JsonReader reader) throws IOException {
        JsonToken token = reader.peek();
        if (token == JsonToken.NULL) {
            reader.nextNull();
            return Double.NaN;
        }
        if (token == JsonToken.NUMBER) {
            double value = reader.nextDouble();
            return Double.isFinite(value) ? value : Double.NaN;
        }
        if (token == JsonToken.STRING) {
            return parseCoordinate(reader.nextString());
        }
        reader.skipValue();
        return Double.NaN;
    }

    @NonNull
    private static String readScalarAsString(@NonNull JsonReader reader) throws IOException {
        JsonToken token = reader.peek();
        if (token == JsonToken.NULL) {
            reader.nextNull();
            return "";
        }
        if (token == JsonToken.STRING || token == JsonToken.NUMBER) {
            return reader.nextString();
        }
        if (token == JsonToken.BOOLEAN) {
            return String.valueOf(reader.nextBoolean());
        }
        reader.skipValue();
        return "";
    }

    @NonNull
    private static String readAllText(@NonNull InputStream inputStream) throws IOException {
        StringBuilder sb = new StringBuilder(16 * 1024);
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8), 16 * 1024
        )) {
            char[] buffer = new char[8192];
            int read;
            while ((read = reader.read(buffer)) != -1) {
                sb.append(buffer, 0, read);
            }
        }
        return sb.toString();
    }
}
