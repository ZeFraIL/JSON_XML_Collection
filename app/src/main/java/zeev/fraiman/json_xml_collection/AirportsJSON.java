package zeev.fraiman.json_xml_collection;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AirportsJSON extends AppCompatActivity {

    private static final String TAG = "AirportsJSON";
    private static final String INFO_URL = "https://api.travelpayouts.com/data/airports.json";
    private static final int TIMEOUT_MS = 15_000;
    private static final int MAP_ZOOM = 10;

    private ListView lv;
    private Button bGo;
    private ProgressBar pbAirport;
    private ExecutorService executor;
    private Handler mainHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_airports_json);

        initComponents();

        bGo.setOnClickListener(v -> loadAirports());
        lv.setOnItemClickListener((parent, view, position, id) -> {
            Object item = parent.getItemAtPosition(position);
            if (item instanceof Airport) {
                showAirportDetailsDialog((Airport) item);
            }
        });
    }

    private void initComponents() {
        lv = findViewById(R.id.lv);
        bGo = findViewById(R.id.bGo);
        pbAirport = findViewById(R.id.pbAirport);
        executor = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    private void showAirportDetailsDialog(Airport airport) {
        String name = airport.getAirportName().isEmpty()
                ? getString(R.string.airport_unknown_value)
                : airport.getAirportName();
        String timeZone = airport.getAirportTimeZone().isEmpty()
                ? getString(R.string.airport_unknown_value)
                : airport.getAirportTimeZone();
        String lat = airport.getAirportLocationLat();
        String lon = airport.getAirportLocationLon();
        boolean hasCoordinates = !lat.isEmpty() && !lon.isEmpty();

        String message = getString(
                R.string.airport_details_message,
                timeZone,
                hasCoordinates ? lat : getString(R.string.airport_unknown_value),
                hasCoordinates ? lon : getString(R.string.airport_unknown_value)
        );

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
                .setTitle(name)
                .setMessage(message)
                .setNegativeButton(R.string.btn_close, null);

        if (hasCoordinates) {
            builder.setPositiveButton(R.string.btn_open_map, (dialog, which) -> openAirportOnMap(airport));
        }

        builder.show();
    }

    private void openAirportOnMap(Airport airport) {
        String lat = airport.getAirportLocationLat();
        String lon = airport.getAirportLocationLon();
        if (lat.isEmpty() || lon.isEmpty()) {
            Toast.makeText(this, R.string.error_no_coordinates, Toast.LENGTH_SHORT).show();
            return;
        }

        String encodedQuery = Uri.encode(lat + "," + lon + "(" + airport.getAirportName() + ")");
        Uri geoUri = Uri.parse("geo:" + lat + "," + lon + "?z=" + MAP_ZOOM + "&q=" + encodedQuery);
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, geoUri);
        try {
            startActivity(mapIntent);
        } catch (ActivityNotFoundException e) {
            Uri webUri = Uri.parse(
                    "https://www.google.com/maps/@?api=1&map_action=map&center="
                            + lat + "," + lon + "&zoom=" + MAP_ZOOM
            );
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, webUri));
            } catch (ActivityNotFoundException ex) {
                Toast.makeText(this, R.string.error_no_map_app, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void loadAirports() {
        pbAirport.setVisibility(View.VISIBLE);
        bGo.setEnabled(false);

        executor.execute(() -> {
            try {
                String jsonResponse = fetchUrlContent();
                List<Airport> airports = parseAirports(jsonResponse);
                mainHandler.post(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    pbAirport.setVisibility(View.GONE);
                    bGo.setEnabled(true);
                    ArrayAdapter<Airport> adapter = new ArrayAdapter<>(
                            AirportsJSON.this,
                            android.R.layout.simple_list_item_1,
                            airports
                    );
                    lv.setAdapter(adapter);
                });
            } catch (IOException | JSONException e) {
                Log.e(TAG, "Failed to load airports", e);
                String errorMessage = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
                mainHandler.post(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    pbAirport.setVisibility(View.GONE);
                    bGo.setEnabled(true);
                    Toast.makeText(
                            AirportsJSON.this,
                            getString(R.string.error_loading_data, errorMessage),
                            Toast.LENGTH_LONG
                    ).show();
                });
            }
        });
    }

    private String fetchUrlContent() throws IOException {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(INFO_URL);
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.connect();

            int status = connection.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) {
                throw new IOException("HTTP error code: " + status);
            }

            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) {
                    sb.append(line).append('\n');
                }
            }
            return sb.toString();
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private List<Airport> parseAirports(String json) throws JSONException {
        JSONArray jsonArray = new JSONArray(json);
        List<Airport> airports = new ArrayList<>(jsonArray.length());
        for (int i = 0; i < jsonArray.length(); i++) {
            JSONObject element = jsonArray.optJSONObject(i);
            if (element == null) {
                continue;
            }
            String name = element.optString("name", "");
            String timeZone = element.optString("time_zone", "");
            JSONObject coordinates = element.optJSONObject("coordinates");
            String lat = coordinates != null ? coordinates.optString("lat", "") : "";
            String lon = coordinates != null ? coordinates.optString("lon", "") : "";
            airports.add(new Airport(name, timeZone, lat, lon));
        }
        return airports;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executor != null) {
            executor.shutdownNow();
        }
    }
}
