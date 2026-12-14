package zeev.fraiman.json_xml_collection;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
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

import androidx.appcompat.app.AppCompatActivity;
import androidx.browser.customtabs.CustomTabColorSchemeParams;
import androidx.browser.customtabs.CustomTabsIntent;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;
import org.xmlpull.v1.XmlPullParserFactory;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EU_parlament_members extends AppCompatActivity {

    private static final String TAG = "EU_parlament_members";
    private static final String MEMBERS_URL = "https://www.europarl.europa.eu/meps/en/full-list/xml";
    private static final String PROFILE_BASE_URL = "https://www.europarl.europa.eu/meps/en/";
    private static final int TIMEOUT_MS = 15_000;

    private ListView lvMembers;
    private Button bMembers;
    private ProgressBar pbMembers;
    private ExecutorService executor;
    private Handler mainHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_eu_parlament_members);

        initComponents();

        bMembers.setOnClickListener(v -> startParse());
        lvMembers.setOnItemClickListener((parent, view, position, id) -> {
            Object item = parent.getItemAtPosition(position);
            if (item instanceof Member) {
                openMemberProfile((Member) item);
            }
        });
    }

    private void initComponents() {
        bMembers = findViewById(R.id.bMembers);
        lvMembers = findViewById(R.id.lvMembers);
        pbMembers = findViewById(R.id.pbMembers);
        executor = Executors.newSingleThreadExecutor();
        mainHandler = new Handler(Looper.getMainLooper());
    }

    private void openMemberProfile(Member member) {
        if (member.getId().isEmpty()) {
            Toast.makeText(this, R.string.error_no_profile_id, Toast.LENGTH_SHORT).show();
            return;
        }
        Uri profileUri = Uri.parse(PROFILE_BASE_URL + Uri.encode(member.getId().trim()));
        CustomTabColorSchemeParams colorParams = new CustomTabColorSchemeParams.Builder()
                .setToolbarColor(Color.parseColor("#3F51B5"))
                .build();
        CustomTabsIntent customTabsIntent = new CustomTabsIntent.Builder()
                .setDefaultColorSchemeParams(colorParams)
                .setShowTitle(true)
                .build();
        try {
            customTabsIntent.launchUrl(this, profileUri);
        } catch (ActivityNotFoundException e) {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, profileUri));
            } catch (ActivityNotFoundException ex) {
                Toast.makeText(this, R.string.error_no_browser_app, Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void startParse() {
        pbMembers.setVisibility(View.VISIBLE);
        bMembers.setEnabled(false);

        executor.execute(() -> {
            try {
                List<Member> members = fetchAndParseMembers();
                mainHandler.post(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    pbMembers.setVisibility(View.GONE);
                    bMembers.setEnabled(true);
                    ArrayAdapter<Member> adapter = new ArrayAdapter<>(
                            EU_parlament_members.this,
                            android.R.layout.simple_list_item_1,
                            members
                    );
                    lvMembers.setAdapter(adapter);
                });
            } catch (IOException | XmlPullParserException e) {
                Log.e(TAG, "Failed to parse EU parliament members", e);
                String errorMessage = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
                mainHandler.post(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    pbMembers.setVisibility(View.GONE);
                    bMembers.setEnabled(true);
                    Toast.makeText(
                            EU_parlament_members.this,
                            getString(R.string.error_loading_data, errorMessage),
                            Toast.LENGTH_LONG
                    ).show();
                });
            }
        });
    }

    private List<Member> fetchAndParseMembers() throws IOException, XmlPullParserException {
        HttpURLConnection connection = null;
        try {
            URL url = new URL(MEMBERS_URL);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestProperty("Accept", "application/xml, text/xml");
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.connect();

            int status = connection.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) {
                throw new IOException("HTTP error code: " + status);
            }

            try (InputStream is = connection.getInputStream()) {
                return parseXml(is);
            }
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private List<Member> parseXml(InputStream inputStream) throws XmlPullParserException, IOException {
        List<Member> members = new ArrayList<>();
        XmlPullParser parser = XmlPullParserFactory.newInstance().newPullParser();
        parser.setInput(inputStream, null);

        String id = "";
        String fullName = "";
        String country = "";
        String politicalGroup = "";
        String nationalPoliticalGroup = "";

        int eventType = parser.getEventType();
        while (eventType != XmlPullParser.END_DOCUMENT) {
            if (eventType == XmlPullParser.START_TAG) {
                String tagName = parser.getName();
                if ("mep".equals(tagName)) {
                    id = "";
                    fullName = "";
                    country = "";
                    politicalGroup = "";
                    nationalPoliticalGroup = "";
                } else if ("id".equals(tagName)) {
                    id = parser.nextText();
                } else if ("fullName".equals(tagName)) {
                    fullName = parser.nextText();
                } else if ("country".equals(tagName)) {
                    country = parser.nextText();
                } else if ("politicalGroup".equals(tagName)) {
                    politicalGroup = parser.nextText();
                } else if ("nationalPoliticalGroup".equals(tagName)) {
                    nationalPoliticalGroup = parser.nextText();
                }
            } else if (eventType == XmlPullParser.END_TAG && "mep".equals(parser.getName())) {
                members.add(new Member(id, fullName, country, politicalGroup, nationalPoliticalGroup));
            }
            eventType = parser.next();
        }
        return members;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (executor != null) {
            executor.shutdownNow();
        }
    }
}
