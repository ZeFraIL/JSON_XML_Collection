package zeev.fraiman.json_xml_collection;

import android.content.Intent;
import android.os.Bundle;
import android.util.TypedValue;
import android.widget.Button;
import android.widget.LinearLayout;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private final String[] names = {
            "AirportsJSON",
            "EU_parlament_members",
            "JSON_in_fragment",
            "ExecutorExample",
            "CityMap (Offline JSON)",
            "Synagogues (JSON / XML / GeoJSON)"
    };
    private final Class<?>[] classes = {
            AirportsJSON.class,
            EU_parlament_members.class,
            JSON_in_fragment.class,
            ExecutorExample.class,
            CityMapActivity.class,
            SynagoguesActivity.class
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initComponents();
    }

    private void initComponents() {
        LinearLayout llAllButtons = findViewById(R.id.LLallButtons);

        int buttonHeightPx = dpToPx(56);
        int marginHorizontalPx = dpToPx(4);
        int marginTopPx = dpToPx(4);
        int marginBottomPx = dpToPx(16);
        int paddingPx = dpToPx(8);

        for (int i = 0; i < names.length; i++) {
            Button button = new Button(this);
            button.setText(names[i]);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    buttonHeightPx
            );
            layoutParams.setMargins(marginHorizontalPx, marginTopPx, marginHorizontalPx, marginBottomPx);
            button.setLayoutParams(layoutParams);
            button.setPadding(paddingPx, paddingPx, paddingPx, paddingPx);
            button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);

            Class<?> targetActivity = classes[i];
            button.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, targetActivity)));
            llAllButtons.addView(button);
        }
    }

    private int dpToPx(int dp) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dp,
                getResources().getDisplayMetrics()
        ));
    }
}
