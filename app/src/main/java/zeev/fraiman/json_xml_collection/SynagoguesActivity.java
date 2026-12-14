package zeev.fraiman.json_xml_collection;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SynagoguesActivity extends AppCompatActivity {

    private static final int MAP_ZOOM = 16;

    private TextView tvStatus;
    private TextView tvParserNote;
    private EditText etFilter;
    private Button btnClearFilter;
    private ProgressBar pbLoading;

    private ArrayAdapter<String> listAdapter;
    private final List<Synagogue> allSynagogues = new ArrayList<>();
    private final List<Synagogue> filteredSynagogues = new ArrayList<>();
    private final List<String> displayNames = new ArrayList<>();

    private final ExecutorService executor = Executors.newFixedThreadPool(2);
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    private SynagogueParsers.Format currentFormat = SynagogueParsers.Format.JSON;
    private long lastParseDurationMs = 0L;
    private int loadRequestId = 0;

    @Nullable
    private SynagogueMiniMapView.RoadNetwork roadNetwork;
    @Nullable
    private SynagogueMiniMapView activeMiniMap;
    @Nullable
    private BottomSheetDialog activeSheetDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_synagogues);

        tvStatus = findViewById(R.id.tvSynagoguesStatus);
        tvParserNote = findViewById(R.id.tvParserNote);
        etFilter = findViewById(R.id.etSynagogueFilter);
        btnClearFilter = findViewById(R.id.btnClearSynagogueFilter);
        pbLoading = findViewById(R.id.pbSynagogues);
        ListView lvSynagogues = findViewById(R.id.lvSynagogues);
        MaterialButtonToggleGroup toggleFormatGroup = findViewById(R.id.toggleFormatGroup);

        listAdapter = new ArrayAdapter<>(
                this,
                R.layout.item_synagogue_name,
                R.id.tvSynagogueName,
                displayNames
        );
        lvSynagogues.setAdapter(listAdapter);
        lvSynagogues.setOnItemClickListener((parent, view, position, id) -> {
            if (position >= 0 && position < filteredSynagogues.size()) {
                showSynagogueBottomSheet(filteredSynagogues.get(position));
            }
        });

        toggleFormatGroup.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) {
                return;
            }
            SynagogueParsers.Format selected;
            if (checkedId == R.id.btnFormatXml) {
                selected = SynagogueParsers.Format.XML;
            } else if (checkedId == R.id.btnFormatGeoJson) {
                selected = SynagogueParsers.Format.GEOJSON;
            } else {
                selected = SynagogueParsers.Format.JSON;
            }
            if (selected != currentFormat) {
                loadSynagogues(selected);
            }
        });

        etFilter.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilter(s == null ? "" : s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        btnClearFilter.setOnClickListener(v -> etFilter.setText(""));

        roadNetwork = SynagogueMiniMapView.getCachedRoadNetwork();
        if (roadNetwork == null) {
            preloadRoadNetworkAsync();
        }

        loadSynagogues(SynagogueParsers.Format.JSON);
    }

    private void preloadRoadNetworkAsync() {
        executor.execute(() -> {
            try {
                SynagogueMiniMapView.RoadNetwork loaded =
                        SynagogueMiniMapView.loadRoadNetwork(getResources());
                mainHandler.post(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    roadNetwork = loaded;
                    if (activeMiniMap != null) {
                        activeMiniMap.setRoadNetwork(loaded);
                    }
                });
            } catch (Exception ignored) {
                // Mini-map gracefully stays functional with synagogue points even if roads fail.
            }
        });
    }

    private void loadSynagogues(@NonNull SynagogueParsers.Format format) {
        currentFormat = format;
        int requestId = ++loadRequestId;
        pbLoading.setVisibility(View.VISIBLE);
        tvStatus.setText(R.string.synagogues_loading);
        updateParserNote(format);

        executor.execute(() -> {
            long startNs = System.nanoTime();
            try {
                List<Synagogue> parsed = SynagogueParsers.parse(getResources(), format);
                Collections.sort(parsed, (a, b) ->
                        a.getDisplayName().compareToIgnoreCase(b.getDisplayName()));
                long elapsedMs = Math.max(1L, (System.nanoTime() - startNs) / 1_000_000L);

                mainHandler.post(() -> {
                    if (isFinishing() || isDestroyed() || requestId != loadRequestId) {
                        return;
                    }
                    pbLoading.setVisibility(View.GONE);
                    lastParseDurationMs = elapsedMs;
                    allSynagogues.clear();
                    allSynagogues.addAll(parsed);
                    applyFilter(etFilter.getText() == null ? "" : etFilter.getText().toString());
                });
            } catch (Exception e) {
                mainHandler.post(() -> {
                    if (isFinishing() || isDestroyed() || requestId != loadRequestId) {
                        return;
                    }
                    pbLoading.setVisibility(View.GONE);
                    String msg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
                    tvStatus.setText(getString(R.string.error_parsing_data, msg));
                    Toast.makeText(
                            SynagoguesActivity.this,
                            getString(R.string.error_parsing_data, msg),
                            Toast.LENGTH_LONG
                    ).show();
                });
            }
        });
    }

    private void applyFilter(@NonNull String rawQuery) {
        String trimmed = rawQuery.trim();
        btnClearFilter.setVisibility(trimmed.isEmpty() ? View.GONE : View.VISIBLE);
        String lowerQuery = trimmed.toLowerCase(Locale.ROOT);

        filteredSynagogues.clear();
        displayNames.clear();
        for (int i = 0; i < allSynagogues.size(); i++) {
            Synagogue synagogue = allSynagogues.get(i);
            if (synagogue.matchesQuery(lowerQuery)) {
                filteredSynagogues.add(synagogue);
                displayNames.add(synagogue.getDisplayName());
            }
        }
        listAdapter.notifyDataSetChanged();
        updateStatusLine();
    }

    private void updateStatusLine() {
        tvStatus.setText(getString(
                R.string.synagogues_status,
                allSynagogues.size(),
                filteredSynagogues.size(),
                formatLabel(currentFormat),
                lastParseDurationMs
        ));
    }

    private void updateParserNote(@NonNull SynagogueParsers.Format format) {
        switch (format) {
            case XML:
                tvParserNote.setText(R.string.synagogues_note_xml);
                break;
            case GEOJSON:
                tvParserNote.setText(R.string.synagogues_note_geojson);
                break;
            case JSON:
            default:
                tvParserNote.setText(R.string.synagogues_note_json);
                break;
        }
    }

    private String formatLabel(@NonNull SynagogueParsers.Format format) {
        switch (format) {
            case XML:
                return getString(R.string.synagogues_format_xml);
            case GEOJSON:
                return getString(R.string.synagogues_format_geojson);
            case JSON:
            default:
                return getString(R.string.synagogues_format_json);
        }
    }

    private void showSynagogueBottomSheet(@NonNull Synagogue synagogue) {
        if (activeSheetDialog != null && activeSheetDialog.isShowing()) {
            activeSheetDialog.dismiss();
        }

        BottomSheetDialog dialog = new BottomSheetDialog(this);
        View sheetView = LayoutInflater.from(this)
                .inflate(R.layout.bottom_sheet_synagogue, null, false);
        dialog.setContentView(sheetView);

        TextView tvTitle = sheetView.findViewById(R.id.tvSheetTitle);
        TextView tvOtherName = sheetView.findViewById(R.id.tvSheetOtherName);
        TextView tvDetails = sheetView.findViewById(R.id.tvSheetDetails);
        SynagogueMiniMapView miniMap = sheetView.findViewById(R.id.synagogueMiniMap);
        MaterialButton btnGoogleMaps = sheetView.findViewById(R.id.btnSheetGoogleMaps);

        tvTitle.setText(synagogue.getDisplayName());

        String otherName = synagogue.getOtherName();
        if (!otherName.isEmpty() && !otherName.equals(synagogue.getDisplayName())) {
            tvOtherName.setVisibility(View.VISIBLE);
            tvOtherName.setText(getString(R.string.synagogue_other_name, otherName));
        } else {
            tvOtherName.setVisibility(View.GONE);
        }

        String unknown = getString(R.string.airport_unknown_value);
        String neighborhood = synagogue.getNeighborhood().isEmpty() ? unknown : synagogue.getNeighborhood();
        String street = synagogue.getFormattedStreet().isEmpty() ? unknown : synagogue.getFormattedStreet();
        String idText = synagogue.getId().isEmpty() ? unknown : synagogue.getId();
        String coordsText = synagogue.hasValidCoordinates()
                ? getString(R.string.synagogue_coords_format, synagogue.getLat(), synagogue.getLon())
                : getString(R.string.synagogue_coords_missing);

        tvDetails.setText(getString(
                R.string.synagogue_sheet_details,
                neighborhood,
                street,
                idText,
                coordsText
        ));

        miniMap.setMapData(synagogue, allSynagogues, roadNetwork);
        activeMiniMap = miniMap;

        if (synagogue.hasValidCoordinates()) {
            btnGoogleMaps.setVisibility(View.VISIBLE);
            btnGoogleMaps.setOnClickListener(v -> {
                openInGoogleMaps(synagogue.getLat(), synagogue.getLon(), synagogue.getDisplayName());
                dialog.dismiss();
            });
        } else {
            btnGoogleMaps.setVisibility(View.GONE);
        }

        // Tapping anywhere on the sheet closes it as requested.
        sheetView.setOnClickListener(v -> dialog.dismiss());

        dialog.setOnDismissListener(d -> {
            if (activeMiniMap == miniMap) {
                activeMiniMap = null;
            }
            if (activeSheetDialog == dialog) {
                activeSheetDialog = null;
            }
        });

        BottomSheetBehavior<?> behavior = dialog.getBehavior();
        behavior.setSkipCollapsed(true);
        behavior.setState(BottomSheetBehavior.STATE_EXPANDED);

        activeSheetDialog = dialog;
        dialog.show();
    }

    private void openInGoogleMaps(double lat, double lon, @NonNull String label) {
        String encodedLabel = Uri.encode(label);
        Uri geoUri = Uri.parse(String.format(
                Locale.US,
                "geo:%.6f,%.6f?z=%d&q=%.6f,%.6f(%s)",
                lat, lon, MAP_ZOOM, lat, lon, encodedLabel
        ));
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, geoUri);
        try {
            startActivity(mapIntent);
        } catch (ActivityNotFoundException e) {
            Uri webUri = Uri.parse(String.format(
                    Locale.US,
                    "https://www.google.com/maps/search/?api=1&query=%.6f,%.6f",
                    lat, lon
            ));
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, webUri));
            } catch (ActivityNotFoundException ex) {
                Toast.makeText(this, R.string.error_no_map_app, Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (activeSheetDialog != null && activeSheetDialog.isShowing()) {
            activeSheetDialog.dismiss();
        }
        executor.shutdownNow();
        mainHandler.removeCallbacksAndMessages(null);
    }
}
