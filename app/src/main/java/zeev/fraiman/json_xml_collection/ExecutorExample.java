package zeev.fraiman.json_xml_collection;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Html;
import android.text.Spanned;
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

public class ExecutorExample extends AppCompatActivity {

    private static final String TAG = "ExecutorExample";
    private static final String CONSTANTS_URL = "https://raw.githubusercontent.com/Phylator/data/master/constants.json";
    private static final int TIMEOUT_MS = 15_000;

    private TextView tvExecutor;
    private ScrollView svRawJson;
    private ListView lvConstants;
    private ProgressBar pbExecutor;
    private Button bExecutor;
    private Button bViewSize;
    private Button bToggleJson;
    private ExecutorService executor;
    private Handler mainHandler;
    private List<PhysicsConstant> constants = new ArrayList<>();
    private boolean isRawJsonVisible = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_executor_example);

        initComponents();

        bExecutor.setOnClickListener(v -> startParse());
        bViewSize.setOnClickListener(v -> showItemsCount());
        bToggleJson.setOnClickListener(v -> toggleRawJson());
        lvConstants.setOnItemClickListener((parent, view, position, id) -> {
            Object item = parent.getItemAtPosition(position);
            if (item instanceof PhysicsConstant) {
                showConstantDetailsDialog((PhysicsConstant) item);
            }
        });
    }

    private void initComponents() {
        tvExecutor = findViewById(R.id.tvExecutor);
        svRawJson = findViewById(R.id.svExecutorRawJson);
        lvConstants = findViewById(R.id.lvConstants);
        pbExecutor = findViewById(R.id.pbExecutor);
        bExecutor = findViewById(R.id.bExecutor);
        bViewSize = findViewById(R.id.bViewSize);
        bToggleJson = findViewById(R.id.bToggleJson);
        executor = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    private void toggleRawJson() {
        isRawJsonVisible = !isRawJsonVisible;
        svRawJson.setVisibility(isRawJsonVisible ? View.VISIBLE : View.GONE);
        bToggleJson.setText(isRawJsonVisible ? R.string.btn_hide_raw_json : R.string.btn_show_raw_json);
    }

    private void showItemsCount() {
        if (constants.isEmpty()) {
            Toast.makeText(this, R.string.error_no_data, Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(this, getString(R.string.msg_items_size, constants.size()), Toast.LENGTH_SHORT).show();
    }

    private void showConstantDetailsDialog(PhysicsConstant constant) {
        String na = getString(R.string.airport_unknown_value);
        String valueHtml = constant.getFormattedValueHtml().isEmpty() ? na : constant.getFormattedValueHtml();
        String category = constant.getCategory().isEmpty() ? na : constant.getCategory();
        String pack = constant.getPack().isEmpty() ? na : constant.getPack();
        String germanName = constant.getGermanName().isEmpty() ? na : constant.getGermanName();

        Spanned title = fromHtml(constant.getSymbol() + " — " + constant.getName());
        Spanned message = fromHtml(getString(
                R.string.constant_details_html,
                valueHtml,
                category,
                pack,
                germanName
        ));

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(R.string.btn_close, null)
                .show();
    }

    private void startParse() {
        pbExecutor.setVisibility(View.VISIBLE);
        bExecutor.setEnabled(false);

        executor.execute(() -> {
            try {
                String content = fetchUrlContent();
                List<PhysicsConstant> parsed = parseConstants(content);
                mainHandler.post(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    pbExecutor.setVisibility(View.GONE);
                    bExecutor.setEnabled(true);
                    bToggleJson.setEnabled(true);
                    constants = parsed;
                    tvExecutor.setText(content);
                    lvConstants.setAdapter(new ConstantsAdapter(parsed));
                });
            } catch (IOException | JSONException e) {
                Log.e(TAG, "Failed to load JSON constants", e);
                String errorMessage = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
                mainHandler.post(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    pbExecutor.setVisibility(View.GONE);
                    bExecutor.setEnabled(true);
                    Toast.makeText(
                            ExecutorExample.this,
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
            URL url = new URL(CONSTANTS_URL);
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.connect();

            int status = connection.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) {
                throw new IOException("HTTP error code: " + status);
            }

            StringBuilder stringBuilder = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    stringBuilder.append(line).append('\n');
                }
            }
            return stringBuilder.toString();
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private List<PhysicsConstant> parseConstants(String content) throws JSONException {
        JSONArray jsonArray = new JSONArray(content);
        List<PhysicsConstant> result = new ArrayList<>(jsonArray.length());
        for (int i = 0; i < jsonArray.length(); i++) {
            JSONObject element = jsonArray.optJSONObject(i);
            if (element == null) {
                continue;
            }
            String symbol = element.optString("symbol", "");
            String name = element.optString("name", "");
            String value = element.optString("value", "");
            String unit = element.optString("unit", "");
            String category = element.optString("category", "");
            String pack = element.optString("pack", "");
            JSONObject locals = element.optJSONObject("locals");
            JSONObject de = locals != null ? locals.optJSONObject("de") : null;
            String germanName = de != null ? de.optString("name", "") : "";
            result.add(new PhysicsConstant(symbol, name, value, unit, category, pack, germanName));
        }
        return result;
    }

    private static Spanned fromHtml(String html) {
        return Html.fromHtml(html, Html.FROM_HTML_MODE_COMPACT);
    }

    private class ConstantsAdapter extends ArrayAdapter<PhysicsConstant> {

        ConstantsAdapter(List<PhysicsConstant> items) {
            super(ExecutorExample.this, R.layout.item_physics_constant, items);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            View row = convertView;
            ViewHolder holder;
            if (row == null) {
                row = LayoutInflater.from(getContext()).inflate(R.layout.item_physics_constant, parent, false);
                holder = new ViewHolder(row);
                row.setTag(holder);
            } else {
                holder = (ViewHolder) row.getTag();
            }

            PhysicsConstant item = getItem(position);
            if (item != null) {
                holder.tvSymbol.setText(fromHtml(item.getSymbol()));
                holder.tvName.setText(item.getName());
                holder.tvValue.setText(fromHtml(item.getFormattedValueHtml()));
            }
            return row;
        }
    }

    private static class ViewHolder {
        final TextView tvSymbol;
        final TextView tvName;
        final TextView tvValue;

        ViewHolder(View view) {
            tvSymbol = view.findViewById(R.id.tvConstantSymbol);
            tvName = view.findViewById(R.id.tvConstantName);
            tvValue = view.findViewById(R.id.tvConstantValue);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executor != null) {
            executor.shutdownNow();
        }
    }
}
