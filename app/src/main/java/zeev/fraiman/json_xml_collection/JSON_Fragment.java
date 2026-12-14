package zeev.fraiman.json_xml_collection;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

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

public class JSON_Fragment extends Fragment {

    private static final String TAG = "JSON_Fragment";
    private static final String INFO_URL = "https://raw.githubusercontent.com/Phylator/data/master/categories.json";
    private static final int TIMEOUT_MS = 15_000;

    private TextView tvRawJson;
    private ScrollView svRawJson;
    private ListView lvCategories;
    private ProgressBar pbFragment;
    private Button bToggleJson;
    private ExecutorService executor;
    private Handler mainHandler;
    private boolean isRawJsonVisible = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_j_s_o_n_, container, false);
        tvRawJson = view.findViewById(R.id.tvAirports);
        svRawJson = view.findViewById(R.id.svRawJson);
        lvCategories = view.findViewById(R.id.lvAirports);
        pbFragment = view.findViewById(R.id.pbFragment);
        bToggleJson = view.findViewById(R.id.bToggleJson);
        executor = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());

        bToggleJson.setOnClickListener(v -> toggleRawJson());
        lvCategories.setOnItemClickListener((parent, itemView, position, id) -> {
            Object item = parent.getItemAtPosition(position);
            if (item instanceof PhysicsCategory) {
                showCategoryDialog((PhysicsCategory) item);
            }
        });

        loadData();
        return view;
    }

    private void toggleRawJson() {
        isRawJsonVisible = !isRawJsonVisible;
        svRawJson.setVisibility(isRawJsonVisible ? View.VISIBLE : View.GONE);
        bToggleJson.setText(isRawJsonVisible ? R.string.btn_hide_raw_json : R.string.btn_show_raw_json);
    }

    private void showCategoryDialog(PhysicsCategory category) {
        Context ctx = getContext();
        if (!isAdded() || ctx == null) {
            return;
        }
        String description = category.getDescription().isEmpty()
                ? getString(R.string.airport_unknown_value)
                : category.getDescription();
        String germanName = category.getGermanName().isEmpty()
                ? getString(R.string.airport_unknown_value)
                : category.getGermanName();
        String germanDesc = category.getGermanDescription().isEmpty()
                ? getString(R.string.airport_unknown_value)
                : category.getGermanDescription();

        new AlertDialog.Builder(ctx)
                .setTitle(category.getName())
                .setMessage(getString(R.string.category_details_message, description, germanName, germanDesc))
                .setPositiveButton(R.string.btn_close, null)
                .show();
    }

    private void loadData() {
        pbFragment.setVisibility(View.VISIBLE);
        bToggleJson.setEnabled(false);

        executor.execute(() -> {
            try {
                String jsonResponse = fetchUrlContent();
                List<PhysicsCategory> categories = parseCategories(jsonResponse);
                mainHandler.post(() -> {
                    Context ctx = getContext();
                    if (!isAdded() || ctx == null || tvRawJson == null || lvCategories == null) {
                        return;
                    }
                    pbFragment.setVisibility(View.GONE);
                    tvRawJson.setText(jsonResponse);
                    bToggleJson.setEnabled(true);
                    Toast.makeText(ctx, getString(R.string.msg_items_size, categories.size()), Toast.LENGTH_SHORT).show();
                    ArrayAdapter<PhysicsCategory> adapter = new ArrayAdapter<>(
                            ctx,
                            android.R.layout.simple_list_item_1,
                            categories
                    );
                    lvCategories.setAdapter(adapter);
                });
            } catch (IOException | JSONException e) {
                Log.e(TAG, "Failed to load JSON data in fragment", e);
                String errorMessage = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
                mainHandler.post(() -> {
                    Context ctx = getContext();
                    if (!isAdded() || ctx == null || pbFragment == null) {
                        return;
                    }
                    pbFragment.setVisibility(View.GONE);
                    Toast.makeText(ctx, getString(R.string.error_loading_data, errorMessage), Toast.LENGTH_LONG).show();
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

    private List<PhysicsCategory> parseCategories(String json) throws JSONException {
        JSONArray jsonArray = new JSONArray(json);
        List<PhysicsCategory> categories = new ArrayList<>(jsonArray.length());
        for (int i = 0; i < jsonArray.length(); i++) {
            JSONObject element = jsonArray.optJSONObject(i);
            if (element == null) {
                continue;
            }
            String name = element.optString("name", "");
            String description = element.optString("description", "");
            JSONObject locals = element.optJSONObject("locals");
            JSONObject de = locals != null ? locals.optJSONObject("de") : null;
            String deName = de != null ? de.optString("name", "") : "";
            String deDescription = de != null ? de.optString("description", "") : "";
            categories.add(new PhysicsCategory(name, description, deName, deDescription));
        }
        return categories;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (executor != null) {
            executor.shutdownNow();
            executor = null;
        }
        tvRawJson = null;
        svRawJson = null;
        lvCategories = null;
        pbFragment = null;
        bToggleJson = null;
    }
}
