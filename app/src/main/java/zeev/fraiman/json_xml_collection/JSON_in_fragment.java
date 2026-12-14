package zeev.fraiman.json_xml_collection;

import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;

public class JSON_in_fragment extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_json_in_fragment);

        Button bAirports = findViewById(R.id.bAirports);
        bAirports.setOnClickListener(v -> {
            JSON_Fragment jsonFragment = new JSON_Fragment();
            FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
            ft.replace(R.id.FL_ForAirports, jsonFragment);
            ft.commit();
        });
    }
}
