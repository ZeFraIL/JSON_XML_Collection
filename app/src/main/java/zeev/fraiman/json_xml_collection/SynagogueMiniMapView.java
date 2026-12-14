package zeev.fraiman.json_xml_collection;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.JsonReader;
import android.util.JsonToken;
import android.util.TypedValue;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * Compact offline GIS mini-map rendered inside the synagogue BottomSheet.
 * Draws the local Beer-Sheva street network around the selected synagogue plus a small
 * city-wide inset in the corner showing where the point sits in the city.
 */
public class SynagogueMiniMapView extends View {

    private static final double LOCAL_HALF_SPAN_METERS = 850.0;
    private static final double METERS_PER_DEGREE_LAT = 111_320.0;
    private static final int OVERVIEW_BITMAP_WIDTH = 160;
    private static final int OVERVIEW_BITMAP_HEIGHT = 136;

    private static volatile RoadNetwork cachedRoadNetwork;

    public static final class RoadNetwork {
        final float[] lats;
        final float[] lons;
        final double minLat;
        final double maxLat;
        final double minLon;
        final double maxLon;
        final double cosLat;
        private Bitmap overviewBitmap;

        RoadNetwork(
                float[] lats,
                float[] lons,
                double minLat,
                double maxLat,
                double minLon,
                double maxLon
        ) {
            this.lats = lats;
            this.lons = lons;
            this.minLat = minLat;
            this.maxLat = maxLat;
            this.minLon = minLon;
            this.maxLon = maxLon;
            this.cosLat = Math.cos(Math.toRadians((minLat + maxLat) * 0.5));
        }

        synchronized Bitmap getOverviewBitmap() {
            if (overviewBitmap != null && !overviewBitmap.isRecycled()) {
                return overviewBitmap;
            }
            Bitmap bmp = Bitmap.createBitmap(
                    OVERVIEW_BITMAP_WIDTH, OVERVIEW_BITMAP_HEIGHT, Bitmap.Config.ARGB_8888
            );
            Canvas c = new Canvas(bmp);
            c.drawColor(Color.parseColor("#E60D1320"));

            double latSpan = Math.max(1e-6, maxLat - minLat);
            double lonSpan = Math.max(1e-6, (maxLon - minLon) * cosLat);
            float pad = 8f;
            float availW = OVERVIEW_BITMAP_WIDTH - 2f * pad;
            float availH = OVERVIEW_BITMAP_HEIGHT - 2f * pad;
            float scale = (float) Math.min(availW / lonSpan, availH / latSpan);
            float usedW = (float) (lonSpan * scale);
            float usedH = (float) (latSpan * scale);
            float offsetX = pad + (availW - usedW) * 0.5f;
            float offsetY = pad + (availH - usedH) * 0.5f;

            Paint roadPaint = new Paint();
            roadPaint.setColor(Color.parseColor("#9064B5F6"));
            roadPaint.setStrokeWidth(1.2f);

            int n = lats.length;
            float[] pts = new float[Math.min(n, 16384) * 2];
            int idx = 0;
            // Sample every 2nd point for tiny inset overview for instant rendering.
            for (int i = 0; i < n; i += 2) {
                float x = offsetX + (float) ((lons[i] - minLon) * cosLat * scale);
                float y = offsetY + (float) ((maxLat - lats[i]) * scale);
                pts[idx++] = x;
                pts[idx++] = y;
                if (idx == pts.length) {
                    c.drawPoints(pts, 0, idx, roadPaint);
                    idx = 0;
                }
            }
            if (idx > 0) {
                c.drawPoints(pts, 0, idx, roadPaint);
            }
            overviewBitmap = bmp;
            return overviewBitmap;
        }

        float projectOverviewX(double lon) {
            double latSpan = Math.max(1e-6, maxLat - minLat);
            double lonSpan = Math.max(1e-6, (maxLon - minLon) * cosLat);
            float pad = 8f;
            float availW = OVERVIEW_BITMAP_WIDTH - 2f * pad;
            float availH = OVERVIEW_BITMAP_HEIGHT - 2f * pad;
            float scale = (float) Math.min(availW / lonSpan, availH / latSpan);
            float usedW = (float) (lonSpan * scale);
            float offsetX = pad + (availW - usedW) * 0.5f;
            return offsetX + (float) ((lon - minLon) * cosLat * scale);
        }

        float projectOverviewY(double lat) {
            double latSpan = Math.max(1e-6, maxLat - minLat);
            double lonSpan = Math.max(1e-6, (maxLon - minLon) * cosLat);
            float pad = 8f;
            float availW = OVERVIEW_BITMAP_WIDTH - 2f * pad;
            float availH = OVERVIEW_BITMAP_HEIGHT - 2f * pad;
            float scale = (float) Math.min(availW / lonSpan, availH / latSpan);
            float usedH = (float) (latSpan * scale);
            float offsetY = pad + (availH - usedH) * 0.5f;
            return offsetY + (float) ((maxLat - lat) * scale);
        }
    }

    @Nullable
    public static RoadNetwork getCachedRoadNetwork() {
        return cachedRoadNetwork;
    }

    @NonNull
    public static RoadNetwork loadRoadNetwork(@NonNull Resources resources) throws IOException {
        RoadNetwork existing = cachedRoadNetwork;
        if (existing != null) {
            return existing;
        }
        float[] lats = new float[135_000];
        float[] lons = new float[135_000];
        int count = 0;
        double minLat = Double.MAX_VALUE;
        double maxLat = -Double.MAX_VALUE;
        double minLon = Double.MAX_VALUE;
        double maxLon = -Double.MAX_VALUE;

        try (InputStream is = resources.openRawResource(R.raw.roads);
             JsonReader reader = new JsonReader(
                     new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8), 64 * 1024)
             )) {
            reader.beginArray();
            while (reader.hasNext()) {
                double lat = Double.NaN;
                double lon = Double.NaN;
                reader.beginObject();
                while (reader.hasNext()) {
                    String key = reader.nextName();
                    if ("lat".equals(key)) {
                        lat = readDoubleOrNaN(reader);
                    } else if ("lon".equals(key)) {
                        lon = readDoubleOrNaN(reader);
                    } else {
                        reader.skipValue();
                    }
                }
                reader.endObject();

                if (Double.isFinite(lat) && Double.isFinite(lon)
                        && Math.abs(lat) <= 90.0 && Math.abs(lon) <= 180.0
                        && (lat != 0.0 || lon != 0.0)) {
                    if (count == lats.length) {
                        int nextCap = lats.length + (lats.length >> 1);
                        lats = Arrays.copyOf(lats, nextCap);
                        lons = Arrays.copyOf(lons, nextCap);
                    }
                    lats[count] = (float) lat;
                    lons[count] = (float) lon;
                    count++;
                    if (lat < minLat) minLat = lat;
                    if (lat > maxLat) maxLat = lat;
                    if (lon < minLon) minLon = lon;
                    if (lon > maxLon) maxLon = lon;
                }
            }
            reader.endArray();
        }

        RoadNetwork network = new RoadNetwork(
                Arrays.copyOf(lats, count),
                Arrays.copyOf(lons, count),
                minLat, maxLat, minLon, maxLon
        );
        network.getOverviewBitmap();
        cachedRoadNetwork = network;
        return network;
    }

    private static double readDoubleOrNaN(@NonNull JsonReader reader) throws IOException {
        JsonToken token = reader.peek();
        if (token == JsonToken.NULL) {
            reader.nextNull();
            return Double.NaN;
        }
        if (token == JsonToken.NUMBER) {
            return reader.nextDouble();
        }
        if (token == JsonToken.STRING) {
            try {
                return Double.parseDouble(reader.nextString().trim());
            } catch (NumberFormatException e) {
                return Double.NaN;
            }
        }
        reader.skipValue();
        return Double.NaN;
    }

    private final Paint bgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint borderPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint roadPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint otherSynagoguePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint haloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinFillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinStrokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pinCenterPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint scalePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final Path clipPath = new Path();
    private final RectF viewRect = new RectF();
    private final RectF insetRect = new RectF();
    private final float[] roadPointBuffer = new float[8192];

    @Nullable
    private Synagogue target;
    @Nullable
    private List<Synagogue> allSynagogues;
    @Nullable
    private RoadNetwork roadNetwork;

    public SynagogueMiniMapView(Context context) {
        super(context);
        init();
    }

    public SynagogueMiniMapView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SynagogueMiniMapView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        bgPaint.setColor(Color.parseColor("#121826"));

        borderPaint.setColor(Color.parseColor("#334766"));
        borderPaint.setStyle(Paint.Style.STROKE);
        borderPaint.setStrokeWidth(dp(1.2f));

        gridPaint.setColor(Color.parseColor("#1F2A40"));
        gridPaint.setStrokeWidth(dp(0.8f));

        roadPaint.setColor(Color.parseColor("#A064B5F6"));
        roadPaint.setStrokeWidth(dp(2.2f));
        roadPaint.setStrokeCap(Paint.Cap.ROUND);

        otherSynagoguePaint.setColor(Color.parseColor("#9980CBC4"));
        otherSynagoguePaint.setStyle(Paint.Style.FILL);

        haloPaint.setColor(Color.parseColor("#44FFB300"));
        haloPaint.setStyle(Paint.Style.FILL);

        pinFillPaint.setColor(Color.parseColor("#FFB300"));
        pinFillPaint.setStyle(Paint.Style.FILL);

        pinStrokePaint.setColor(Color.WHITE);
        pinStrokePaint.setStyle(Paint.Style.STROKE);
        pinStrokePaint.setStrokeWidth(dp(2.2f));

        pinCenterPaint.setColor(Color.parseColor("#121826"));
        pinCenterPaint.setStyle(Paint.Style.FILL);

        labelBgPaint.setColor(Color.parseColor("#CC0D1320"));

        labelTextPaint.setColor(Color.parseColor("#E3ECFF"));
        labelTextPaint.setTextSize(sp(11f));

        scalePaint.setColor(Color.parseColor("#CBD6EE"));
        scalePaint.setStrokeWidth(dp(1.6f));
    }

    public void setMapData(
            @Nullable Synagogue target,
            @Nullable List<Synagogue> allSynagogues,
            @Nullable RoadNetwork roadNetwork
    ) {
        this.target = target;
        this.allSynagogues = allSynagogues;
        this.roadNetwork = roadNetwork != null ? roadNetwork : cachedRoadNetwork;
        invalidate();
    }

    public void setRoadNetwork(@Nullable RoadNetwork roadNetwork) {
        this.roadNetwork = roadNetwork;
        invalidate();
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }

        float radius = dp(12f);
        viewRect.set(0f, 0f, width, height);
        clipPath.reset();
        clipPath.addRoundRect(viewRect, radius, radius, Path.Direction.CW);

        int saveCount = canvas.save();
        canvas.clipPath(clipPath);

        canvas.drawRect(viewRect, bgPaint);
        drawSubtleGrid(canvas, width, height);

        if (target == null || !target.hasValidCoordinates()) {
            drawCenteredNotice(canvas, width, height);
            canvas.restoreToCount(saveCount);
            canvas.drawRoundRect(viewRect, radius, radius, borderPaint);
            return;
        }

        double centerLat = target.getLat();
        double centerLon = target.getLon();
        double cosLat = Math.cos(Math.toRadians(centerLat));

        double halfLatDeg = LOCAL_HALF_SPAN_METERS / METERS_PER_DEGREE_LAT;
        double aspect = width / (double) height;
        double halfLonDeg = (halfLatDeg * aspect) / Math.max(0.1, cosLat);

        double minLat = centerLat - halfLatDeg;
        double maxLat = centerLat + halfLatDeg;
        double minLon = centerLon - halfLonDeg;
        double maxLon = centerLon + halfLonDeg;

        double pxPerDegLat = height / (2.0 * halfLatDeg);
        double pxPerDegLon = width / (2.0 * halfLonDeg);

        RoadNetwork roads = this.roadNetwork != null ? this.roadNetwork : cachedRoadNetwork;
        if (roads != null) {
            drawLocalRoads(canvas, roads, minLat, maxLat, minLon, maxLon, pxPerDegLat, pxPerDegLon);
        }

        drawNearbySynagogues(canvas, minLat, maxLat, minLon, maxLon, pxPerDegLat, pxPerDegLon);

        float cx = width * 0.5f;
        float cy = height * 0.5f;
        canvas.drawCircle(cx, cy, dp(18f), haloPaint);
        canvas.drawCircle(cx, cy, dp(8.5f), pinFillPaint);
        canvas.drawCircle(cx, cy, dp(8.5f), pinStrokePaint);
        canvas.drawCircle(cx, cy, dp(2.8f), pinCenterPaint);

        if (roads != null) {
            drawCityOverviewInset(canvas, roads, centerLat, centerLon);
        } else {
            drawLoadingBadge(canvas, width);
        }

        drawScaleBar(canvas, height, pxPerDegLat);

        canvas.restoreToCount(saveCount);
        canvas.drawRoundRect(viewRect, radius, radius, borderPaint);
    }

    private void drawSubtleGrid(Canvas canvas, int width, int height) {
        float step = dp(36f);
        for (float x = step; x < width; x += step) {
            canvas.drawLine(x, 0f, x, height, gridPaint);
        }
        for (float y = step; y < height; y += step) {
            canvas.drawLine(0f, y, width, y, gridPaint);
        }
    }

    private void drawLocalRoads(
            Canvas canvas,
            RoadNetwork roads,
            double minLat,
            double maxLat,
            double minLon,
            double maxLon,
            double pxPerDegLat,
            double pxPerDegLon
    ) {
        float[] lats = roads.lats;
        float[] lons = roads.lons;
        int idx = 0;
        for (int i = 0; i < lats.length; i++) {
            float lat = lats[i];
            if (lat < minLat || lat > maxLat) {
                continue;
            }
            float lon = lons[i];
            if (lon < minLon || lon > maxLon) {
                continue;
            }
            roadPointBuffer[idx++] = (float) ((lon - minLon) * pxPerDegLon);
            roadPointBuffer[idx++] = (float) ((maxLat - lat) * pxPerDegLat);
            if (idx == roadPointBuffer.length) {
                canvas.drawPoints(roadPointBuffer, 0, idx, roadPaint);
                idx = 0;
            }
        }
        if (idx > 0) {
            canvas.drawPoints(roadPointBuffer, 0, idx, roadPaint);
        }
    }

    private void drawNearbySynagogues(
            Canvas canvas,
            double minLat,
            double maxLat,
            double minLon,
            double maxLon,
            double pxPerDegLat,
            double pxPerDegLon
    ) {
        if (allSynagogues == null) {
            return;
        }
        float dotRadius = dp(3.2f);
        for (int i = 0; i < allSynagogues.size(); i++) {
            Synagogue item = allSynagogues.get(i);
            if (item == target || !item.hasValidCoordinates()) {
                continue;
            }
            double lat = item.getLat();
            double lon = item.getLon();
            if (lat < minLat || lat > maxLat || lon < minLon || lon > maxLon) {
                continue;
            }
            float x = (float) ((lon - minLon) * pxPerDegLon);
            float y = (float) ((maxLat - lat) * pxPerDegLat);
            canvas.drawCircle(x, y, dotRadius, otherSynagoguePaint);
        }
    }

    private void drawCityOverviewInset(Canvas canvas, RoadNetwork roads, double lat, double lon) {
        Bitmap overview = roads.getOverviewBitmap();
        float margin = dp(10f);
        float insetW = dp(84f);
        float insetH = insetW * (OVERVIEW_BITMAP_HEIGHT / (float) OVERVIEW_BITMAP_WIDTH);
        insetRect.set(margin, margin, margin + insetW, margin + insetH);

        canvas.drawBitmap(overview, null, insetRect, null);
        canvas.drawRect(insetRect, borderPaint);

        float rx = roads.projectOverviewX(lon) / OVERVIEW_BITMAP_WIDTH;
        float ry = roads.projectOverviewY(lat) / OVERVIEW_BITMAP_HEIGHT;
        float dotX = insetRect.left + rx * insetW;
        float dotY = insetRect.top + ry * insetH;

        canvas.drawCircle(dotX, dotY, dp(5.5f), haloPaint);
        canvas.drawCircle(dotX, dotY, dp(3.0f), pinFillPaint);
    }

    private void drawLoadingBadge(Canvas canvas, int width) {
        String text = getContext().getString(R.string.synagogue_map_loading_roads);
        float textW = labelTextPaint.measureText(text);
        float padH = dp(8f);
        float padV = dp(5f);
        float left = width - textW - padH * 2f - dp(10f);
        float top = dp(10f);
        RectF pill = new RectF(left, top, left + textW + padH * 2f, top + sp(14f) + padV * 2f);
        canvas.drawRoundRect(pill, dp(6f), dp(6f), labelBgPaint);
        canvas.drawText(text, pill.left + padH, pill.bottom - padV - dp(2f), labelTextPaint);
    }

    private void drawScaleBar(Canvas canvas, int height, double pxPerDegLat) {
        double meters500Deg = 500.0 / METERS_PER_DEGREE_LAT;
        float barPx = (float) (meters500Deg * pxPerDegLat);
        float left = dp(12f);
        float bottom = height - dp(12f);
        float tickH = dp(4f);

        RectF pill = new RectF(left - dp(6f), bottom - dp(22f), left + Math.max(barPx, dp(48f)) + dp(6f), bottom + dp(6f));
        canvas.drawRoundRect(pill, dp(6f), dp(6f), labelBgPaint);

        canvas.drawLine(left, bottom, left + barPx, bottom, scalePaint);
        canvas.drawLine(left, bottom - tickH, left, bottom, scalePaint);
        canvas.drawLine(left + barPx, bottom - tickH, left + barPx, bottom, scalePaint);
        canvas.drawText("500 m", left, bottom - dp(7f), labelTextPaint);
    }

    private void drawCenteredNotice(Canvas canvas, int width, int height) {
        String msg = getContext().getString(R.string.synagogue_no_coords_map);
        float textW = labelTextPaint.measureText(msg);
        canvas.drawText(msg, (width - textW) * 0.5f, height * 0.5f, labelTextPaint);
    }

    private float dp(float value) {
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()
        );
    }

    private float sp(float value) {
        return TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_SP, value, getResources().getDisplayMetrics()
        );
    }
}
