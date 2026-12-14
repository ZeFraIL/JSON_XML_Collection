package zeev.fraiman.json_xml_collection;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.JsonReader;
import android.util.JsonToken;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CityMapActivity extends AppCompatActivity {

    private static final String TAG = "CityMapActivity";
    private static final int STREAM_BUFFER_SIZE = 65_536;
    private static final int POINT_MAP_ZOOM = 17;

    private CityMapView cityMapView;
    private TextView tvCityStats;
    private TextView tvMatchCount;
    private View llMapLoading;
    private CheckBox cbRoads;
    private CheckBox cbTrees;
    private Spinner spNeighborhood;
    private AutoCompleteTextView etTreeSearch;
    private Button bClearSearch;
    private Button bFocusMatch;
    private ExecutorService executor;
    private Handler mainHandler;

    private final List<NeighborhoodOption> neighborhoodOptions = new ArrayList<>();
    private int selectedNeighborhoodId = 0;
    private String currentQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_city_map);

        cityMapView = findViewById(R.id.cityMapView);
        tvCityStats = findViewById(R.id.tvCityStats);
        tvMatchCount = findViewById(R.id.tvMatchCount);
        llMapLoading = findViewById(R.id.llMapLoading);
        cbRoads = findViewById(R.id.cbRoads);
        cbTrees = findViewById(R.id.cbTrees);
        spNeighborhood = findViewById(R.id.spNeighborhood);
        etTreeSearch = findViewById(R.id.etTreeSearch);
        bClearSearch = findViewById(R.id.bClearSearch);
        bFocusMatch = findViewById(R.id.bFocusMatch);
        Button bResetZoom = findViewById(R.id.bResetZoom);

        executor = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());

        cbRoads.setOnCheckedChangeListener((buttonView, isChecked) -> applyFilterOptions());
        cbTrees.setOnCheckedChangeListener((buttonView, isChecked) -> applyFilterOptions());
        bResetZoom.setOnClickListener(v -> cityMapView.resetZoom());
        bFocusMatch.setOnClickListener(v -> cityMapView.zoomToHighlighted());
        bClearSearch.setOnClickListener(v -> etTreeSearch.setText(""));

        cityMapView.setOnMapLongPressListener(this::showSelectedPointDialog);

        spNeighborhood.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < neighborhoodOptions.size()) {
                    selectedNeighborhoodId = neighborhoodOptions.get(position).id;
                    applyFilterOptions();
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // No-op
            }
        });

        etTreeSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // No-op
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentQuery = s != null ? s.toString().trim() : "";
                bClearSearch.setVisibility(currentQuery.isEmpty() ? View.GONE : View.VISIBLE);
                applyFilterOptions();
            }

            @Override
            public void afterTextChanged(Editable s) {
                // No-op
            }
        });

        etTreeSearch.setOnItemClickListener((parent, view, position, id) -> {
            etTreeSearch.dismissDropDown();
            cityMapView.zoomToHighlighted();
        });

        loadOfflineCityData();
    }

    private void applyFilterOptions() {
        int matched = cityMapView.setFilterOptions(
                cbRoads.isChecked(),
                cbTrees.isChecked(),
                selectedNeighborhoodId,
                currentQuery
        );

        if (matched < 0) {
            tvMatchCount.setVisibility(View.GONE);
            bFocusMatch.setVisibility(View.GONE);
            bFocusMatch.setEnabled(false);
        } else if (matched == 0) {
            tvMatchCount.setVisibility(View.VISIBLE);
            tvMatchCount.setText(R.string.city_match_none);
            bFocusMatch.setVisibility(View.GONE);
            bFocusMatch.setEnabled(false);
        } else {
            tvMatchCount.setVisibility(View.VISIBLE);
            tvMatchCount.setText(getString(R.string.city_match_count, matched));
            bFocusMatch.setVisibility(View.VISIBLE);
            bFocusMatch.setEnabled(true);
        }
    }

    private void showSelectedPointDialog(double lat, double lon, @Nullable CityMapView.NearestTree nearestTree) {
        String message;
        double targetLat = lat;
        double targetLon = lon;
        String label = "";

        if (nearestTree != null) {
            String na = getString(R.string.airport_unknown_value);
            String sp = nearestTree.species.isEmpty() ? na : nearestTree.species;
            String st = nearestTree.street.isEmpty() ? na : nearestTree.street;
            String nb = nearestTree.neighborhood.isEmpty() ? na : nearestTree.neighborhood;
            targetLat = nearestTree.lat;
            targetLon = nearestTree.lon;
            label = !nearestTree.species.isEmpty() ? nearestTree.species : nearestTree.street;
            message = getString(R.string.city_tree_point_message, sp, st, nb, targetLat, targetLon);
        } else {
            message = getString(R.string.city_point_message, lat, lon);
        }

        final double finalLat = targetLat;
        final double finalLon = targetLon;
        final String finalLabel = label;

        new AlertDialog.Builder(this)
                .setTitle(R.string.city_point_title)
                .setMessage(message)
                .setPositiveButton(R.string.btn_open_map, (dialog, which) -> openPointOnMap(finalLat, finalLon, finalLabel))
                .setNegativeButton(R.string.btn_close, null)
                .show();
    }

    private void openPointOnMap(double lat, double lon, String label) {
        String latStr = String.format(Locale.US, "%.6f", lat);
        String lonStr = String.format(Locale.US, "%.6f", lon);
        String rawQuery = label.isEmpty() ? (latStr + "," + lonStr) : (latStr + "," + lonStr + "(" + label + ")");
        String encodedQuery = Uri.encode(rawQuery);
        Uri geoUri = Uri.parse("geo:" + latStr + "," + lonStr + "?z=" + POINT_MAP_ZOOM + "&q=" + encodedQuery);
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, geoUri));
        } catch (ActivityNotFoundException e) {
            Uri webUri = Uri.parse(
                    "https://www.google.com/maps/@?api=1&map_action=map&center="
                            + latStr + "," + lonStr + "&zoom=" + POINT_MAP_ZOOM
            );
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, webUri));
            } catch (ActivityNotFoundException ex) {
                Toast.makeText(this, R.string.error_no_map_app, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void loadOfflineCityData() {
        llMapLoading.setVisibility(View.VISIBLE);
        executor.execute(() -> {
            try {
                LoadedCityData loaded = parseRawCityFiles();
                mainHandler.post(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    llMapLoading.setVisibility(View.GONE);
                    tvCityStats.setText(getString(
                            R.string.city_map_stats,
                            loaded.mapData.roadLats.length,
                            loaded.totalRoadLengthKm,
                            loaded.mapData.treeLats.length
                    ));

                    neighborhoodOptions.clear();
                    neighborhoodOptions.add(new NeighborhoodOption(0, getString(R.string.city_all_neighborhoods)));
                    neighborhoodOptions.addAll(loaded.neighborhoodOptions);

                    ArrayAdapter<NeighborhoodOption> spinnerAdapter = new ArrayAdapter<>(
                            CityMapActivity.this,
                            android.R.layout.simple_spinner_item,
                            neighborhoodOptions
                    );
                    spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spNeighborhood.setAdapter(spinnerAdapter);
                    spNeighborhood.setEnabled(true);

                    ArrayAdapter<String> searchAdapter = new ArrayAdapter<>(
                            CityMapActivity.this,
                            android.R.layout.simple_dropdown_item_1line,
                            loaded.searchSuggestions
                    );
                    etTreeSearch.setAdapter(searchAdapter);
                    etTreeSearch.setEnabled(true);

                    cityMapView.setMapData(loaded.mapData);
                });
            } catch (IOException e) {
                Log.e(TAG, "Failed to parse raw city JSON files", e);
                String errorMessage = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
                mainHandler.post(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    llMapLoading.setVisibility(View.GONE);
                    tvCityStats.setText(getString(R.string.error_loading_data, errorMessage));
                    Toast.makeText(
                            CityMapActivity.this,
                            getString(R.string.error_loading_data, errorMessage),
                            Toast.LENGTH_LONG
                    ).show();
                });
            }
        });
    }

    private LoadedCityData parseRawCityFiles() throws IOException {
        double minLat = Double.POSITIVE_INFINITY;
        double maxLat = Double.NEGATIVE_INFINITY;
        double minLon = Double.POSITIVE_INFINITY;
        double maxLon = Double.NEGATIVE_INFINITY;

        // 1. Stream roads.json with JsonReader
        FloatArray roadLats = new FloatArray(130_000);
        FloatArray roadLons = new FloatArray(130_000);
        double totalRoadLengthMeters = 0.0;

        try (InputStream is = getResources().openRawResource(R.raw.roads);
             JsonReader reader = new JsonReader(new BufferedReader(
                     new InputStreamReader(is, StandardCharsets.UTF_8), STREAM_BUFFER_SIZE))) {
            reader.beginArray();
            while (reader.hasNext()) {
                double lat = Double.NaN;
                double lon = Double.NaN;
                double length = 0.0;

                reader.beginObject();
                while (reader.hasNext()) {
                    String key = reader.nextName();
                    if ("lat".equals(key)) {
                        lat = readDoubleSafely(reader);
                    } else if ("lon".equals(key)) {
                        lon = readDoubleSafely(reader);
                    } else if ("Shape_Leng".equals(key)) {
                        double parsedLen = readDoubleSafely(reader);
                        if (!Double.isNaN(parsedLen)) {
                            length = parsedLen;
                        }
                    } else {
                        reader.skipValue();
                    }
                }
                reader.endObject();

                if (!Double.isNaN(lat) && !Double.isNaN(lon)) {
                    roadLats.add((float) lat);
                    roadLons.add((float) lon);
                    totalRoadLengthMeters += length;
                    if (lat < minLat) minLat = lat;
                    if (lat > maxLat) maxLat = lat;
                    if (lon < minLon) minLon = lon;
                    if (lon > maxLon) maxLon = lon;
                }
            }
            reader.endArray();
        }

        // 2. Stream trees.json with JsonReader
        FloatArray treeLats = new FloatArray(60_000);
        FloatArray treeLons = new FloatArray(60_000);
        ShortArray treeNeighborhoodIds = new ShortArray(60_000);
        ShortArray treeSpeciesIds = new ShortArray(60_000);
        ShortArray treeStreetIds = new ShortArray(60_000);

        StringPool neighborhoodPool = new StringPool();
        StringPool speciesPool = new StringPool();
        StringPool streetPool = new StringPool();

        try (InputStream is = getResources().openRawResource(R.raw.trees);
             JsonReader reader = new JsonReader(new BufferedReader(
                     new InputStreamReader(is, StandardCharsets.UTF_8), STREAM_BUFFER_SIZE))) {
            reader.beginArray();
            while (reader.hasNext()) {
                double lat = Double.NaN;
                double lon = Double.NaN;
                String neighborhood = "";
                String species = "";
                String street = "";

                reader.beginObject();
                while (reader.hasNext()) {
                    String key = reader.nextName();
                    if ("lat".equals(key)) {
                        lat = readDoubleSafely(reader);
                    } else if ("lon".equals(key)) {
                        lon = readDoubleSafely(reader);
                    } else if ("neighborho".equals(key)) {
                        neighborhood = readStringSafely(reader).trim();
                    } else if ("tree_speci".equals(key)) {
                        species = readStringSafely(reader).trim();
                    } else if ("street_nam".equals(key)) {
                        street = readStringSafely(reader).trim();
                    } else {
                        reader.skipValue();
                    }
                }
                reader.endObject();

                if (!Double.isNaN(lat) && !Double.isNaN(lon)) {
                    treeLats.add((float) lat);
                    treeLons.add((float) lon);
                    treeNeighborhoodIds.add(neighborhoodPool.intern(neighborhood));
                    treeSpeciesIds.add(speciesPool.intern(species));
                    treeStreetIds.add(streetPool.intern(street));
                    if (lat < minLat) minLat = lat;
                    if (lat > maxLat) maxLat = lat;
                    if (lon < minLon) minLon = lon;
                    if (lon > maxLon) maxLon = lon;
                }
            }
            reader.endArray();
        }

        List<NeighborhoodOption> sortedNeighborhoods = neighborhoodPool.toSortedNeighborhoodOptions();

        Set<String> suggestionSet = new LinkedHashSet<>();
        suggestionSet.addAll(speciesPool.toSortedNames());
        suggestionSet.addAll(streetPool.toSortedNames());
        List<String> searchSuggestions = new ArrayList<>(suggestionSet);

        CityMapView.MapData mapData = new CityMapView.MapData(
                roadLats.toArray(),
                roadLons.toArray(),
                treeLats.toArray(),
                treeLons.toArray(),
                treeNeighborhoodIds.toArray(),
                treeSpeciesIds.toArray(),
                treeStreetIds.toArray(),
                neighborhoodPool.toNameArray(),
                speciesPool.toNameArray(),
                streetPool.toNameArray(),
                minLat,
                maxLat,
                minLon,
                maxLon
        );

        return new LoadedCityData(mapData, totalRoadLengthMeters / 1000.0, sortedNeighborhoods, searchSuggestions);
    }

    private static double readDoubleSafely(JsonReader reader) throws IOException {
        JsonToken token = reader.peek();
        if (token == JsonToken.NULL) {
            reader.nextNull();
            return Double.NaN;
        }
        if (token == JsonToken.NUMBER) {
            return reader.nextDouble();
        }
        if (token == JsonToken.STRING) {
            String raw = reader.nextString().trim();
            if (raw.isEmpty()) {
                return Double.NaN;
            }
            try {
                return Double.parseDouble(raw);
            } catch (NumberFormatException e) {
                return Double.NaN;
            }
        }
        reader.skipValue();
        return Double.NaN;
    }

    private static String readStringSafely(JsonReader reader) throws IOException {
        JsonToken token = reader.peek();
        if (token == JsonToken.NULL) {
            reader.nextNull();
            return "";
        }
        if (token == JsonToken.STRING) {
            return reader.nextString();
        }
        reader.skipValue();
        return "";
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executor != null) {
            executor.shutdownNow();
        }
        if (cityMapView != null) {
            cityMapView.release();
        }
    }

    private static class StringPool {
        private final Map<String, Integer> valueToId = new HashMap<>();
        private final List<String> idToValue = new ArrayList<>();
        private final List<Integer> idToCount = new ArrayList<>();

        StringPool() {
            idToValue.add(""); // index 0 = empty/unknown
            idToCount.add(0);
        }

        short intern(String value) {
            if (value == null || value.isEmpty()) {
                return 0;
            }
            Integer existing = valueToId.get(value);
            if (existing != null) {
                idToCount.set(existing, idToCount.get(existing) + 1);
                return existing.shortValue();
            }
            int newId = idToValue.size();
            if (newId > Short.MAX_VALUE) {
                return 0;
            }
            valueToId.put(value, newId);
            idToValue.add(value);
            idToCount.add(1);
            return (short) newId;
        }

        String[] toNameArray() {
            return idToValue.toArray(new String[0]);
        }

        List<NeighborhoodOption> toSortedNeighborhoodOptions() {
            List<NeighborhoodOption> list = new ArrayList<>(Math.max(0, idToValue.size() - 1));
            for (int i = 1; i < idToValue.size(); i++) {
                int count = idToCount.get(i);
                list.add(new NeighborhoodOption(i, idToValue.get(i) + " (" + count + ")", count));
            }
            list.sort((a, b) -> Integer.compare(b.count, a.count));
            return list;
        }

        List<String> toSortedNames() {
            List<Integer> ids = new ArrayList<>(Math.max(0, idToValue.size() - 1));
            for (int i = 1; i < idToValue.size(); i++) {
                ids.add(i);
            }
            ids.sort((a, b) -> Integer.compare(idToCount.get(b), idToCount.get(a)));
            List<String> names = new ArrayList<>(ids.size());
            for (int id : ids) {
                names.add(idToValue.get(id));
            }
            return names;
        }
    }

    private static class NeighborhoodOption {
        final int id;
        final String label;
        final int count;

        NeighborhoodOption(int id, String label) {
            this(id, label, 0);
        }

        NeighborhoodOption(int id, String label, int count) {
            this.id = id;
            this.label = label;
            this.count = count;
        }

        @NonNull
        @Override
        public String toString() {
            return label;
        }
    }

    private static class LoadedCityData {
        final CityMapView.MapData mapData;
        final double totalRoadLengthKm;
        final List<NeighborhoodOption> neighborhoodOptions;
        final List<String> searchSuggestions;

        LoadedCityData(
                CityMapView.MapData mapData,
                double totalRoadLengthKm,
                List<NeighborhoodOption> neighborhoodOptions,
                List<String> searchSuggestions
        ) {
            this.mapData = mapData;
            this.totalRoadLengthKm = totalRoadLengthKm;
            this.neighborhoodOptions = neighborhoodOptions;
            this.searchSuggestions = searchSuggestions;
        }
    }

    private static class FloatArray {
        private float[] data;
        private int size = 0;

        FloatArray(int initialCapacity) {
            data = new float[initialCapacity];
        }

        void add(float value) {
            if (size == data.length) {
                data = Arrays.copyOf(data, data.length + (data.length >> 1) + 1);
            }
            data[size++] = value;
        }

        float[] toArray() {
            return Arrays.copyOf(data, size);
        }
    }

    private static class ShortArray {
        private short[] data;
        private int size = 0;

        ShortArray(int initialCapacity) {
            data = new short[initialCapacity];
        }

        void add(short value) {
            if (size == data.length) {
                data = Arrays.copyOf(data, data.length + (data.length >> 1) + 1);
            }
            data[size++] = value;
        }

        short[] toArray() {
            return Arrays.copyOf(data, size);
        }
    }
}
