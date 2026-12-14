package zeev.fraiman.json_xml_collection;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Locale;

public class CityMapView extends View {

    public static class NearestTree {
        public final String species;
        public final String street;
        public final String neighborhood;
        public final double lat;
        public final double lon;

        public NearestTree(String species, String street, String neighborhood, double lat, double lon) {
            this.species = species;
            this.street = street;
            this.neighborhood = neighborhood;
            this.lat = lat;
            this.lon = lon;
        }
    }

    public interface OnMapLongPressListener {
        void onMapLongPress(double lat, double lon, @Nullable NearestTree nearestTree);
    }

    public static class MapData {
        public final float[] roadLats;
        public final float[] roadLons;
        public final float[] treeLats;
        public final float[] treeLons;
        public final short[] treeNeighborhoodIds;
        public final short[] treeSpeciesIds;
        public final short[] treeStreetIds;
        public final String[] neighborhoodNames;
        public final String[] speciesNames;
        public final String[] streetNames;
        public final double minLat;
        public final double maxLat;
        public final double minLon;
        public final double maxLon;
        public final double cosAvgLat;

        public MapData(
                float[] roadLats,
                float[] roadLons,
                float[] treeLats,
                float[] treeLons,
                short[] treeNeighborhoodIds,
                short[] treeSpeciesIds,
                short[] treeStreetIds,
                String[] neighborhoodNames,
                String[] speciesNames,
                String[] streetNames,
                double minLat,
                double maxLat,
                double minLon,
                double maxLon
        ) {
            this.roadLats = roadLats;
            this.roadLons = roadLons;
            this.treeLats = treeLats;
            this.treeLons = treeLons;
            this.treeNeighborhoodIds = treeNeighborhoodIds;
            this.treeSpeciesIds = treeSpeciesIds;
            this.treeStreetIds = treeStreetIds;
            this.neighborhoodNames = neighborhoodNames;
            this.speciesNames = speciesNames;
            this.streetNames = streetNames;
            this.minLat = minLat;
            this.maxLat = maxLat;
            this.minLon = minLon;
            this.maxLon = maxLon;
            double avgLatRad = Math.toRadians((minLat + maxLat) / 2.0);
            this.cosAvgLat = Math.cos(avgLatRad);
        }
    }

    private static final int BITMAP_BASE_WIDTH = 1600;
    private static final float BITMAP_PADDING = 48f;
    private static final float MIN_ZOOM_FACTOR = 1.0f;
    private static final float MAX_ZOOM_FACTOR = 14.0f;
    private static final float NEAREST_TREE_MAX_BITMAP_DIST = 28f;

    private final Matrix drawMatrix = new Matrix();
    private final Matrix inverseMatrix = new Matrix();
    private final float[] matrixValues = new float[9];
    private final Paint bitmapPaint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Paint hudBgPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hudTextPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private ScaleGestureDetector scaleDetector;
    private GestureDetector gestureDetector;

    private MapData mapData;
    private Bitmap mapBitmap;
    private float[] roadPoints;
    private float[] treePoints;
    private int bitmapWidth;
    private int bitmapHeight;
    private float geoScale;
    private float offsetX;
    private float offsetY;

    private boolean showRoads = true;
    private boolean showTrees = true;
    private int highlightedNeighborhoodId = 0;
    private String searchQuery = "";

    private boolean hasHighlightBounds = false;
    private float highlightMinX;
    private float highlightMaxX;
    private float highlightMinY;
    private float highlightMaxY;

    private float baseScale = 1.0f;
    private float lastTouchX;
    private float lastTouchY;
    private boolean isDragging = false;
    private OnMapLongPressListener longPressListener;

    public CityMapView(Context context) {
        super(context);
        init(context);
    }

    public CityMapView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    public CityMapView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init(context);
    }

    private void init(Context context) {
        hudBgPaint.setColor(Color.argb(180, 18, 24, 38));
        hudTextPaint.setColor(Color.WHITE);
        hudTextPaint.setTextSize(34f);
        hudTextPaint.setFakeBoldText(true);
        hudTextPaint.setTextAlign(Paint.Align.CENTER);

        scaleDetector = new ScaleGestureDetector(context, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
            @Override
            public boolean onScale(@NonNull ScaleGestureDetector detector) {
                if (mapBitmap == null) {
                    return false;
                }
                float currentScale = getCurrentScale();
                float rawTarget = currentScale * detector.getScaleFactor();
                float minScale = baseScale * MIN_ZOOM_FACTOR;
                float maxScale = baseScale * MAX_ZOOM_FACTOR;
                float clampedScale = Math.max(minScale, Math.min(maxScale, rawTarget));
                float scaleFactor = clampedScale / currentScale;
                drawMatrix.postScale(scaleFactor, scaleFactor, detector.getFocusX(), detector.getFocusY());
                invalidate();
                return true;
            }
        });

        gestureDetector = new GestureDetector(context, new GestureDetector.SimpleOnGestureListener() {
            @Override
            public boolean onDoubleTap(@NonNull MotionEvent e) {
                resetZoom();
                return true;
            }

            @Override
            public void onLongPress(@NonNull MotionEvent e) {
                if (mapData == null || mapBitmap == null || longPressListener == null) {
                    return;
                }
                if (drawMatrix.invert(inverseMatrix)) {
                    float[] pt = new float[]{e.getX(), e.getY()};
                    inverseMatrix.mapPoints(pt);
                    float bx = pt[0];
                    float by = pt[1];
                    if (bx >= 0 && bx <= bitmapWidth && by >= 0 && by <= bitmapHeight) {
                        double lon = mapData.minLon + ((bx - offsetX) / geoScale) / mapData.cosAvgLat;
                        double lat = mapData.maxLat - ((by - offsetY) / geoScale);
                        NearestTree nearest = findNearestTree(bx, by);
                        longPressListener.onMapLongPress(lat, lon, nearest);
                    }
                }
            }
        });
    }

    @Nullable
    private NearestTree findNearestTree(float bx, float by) {
        if (mapData == null || treePoints == null || !showTrees) {
            return null;
        }
        float maxDistSq = NEAREST_TREE_MAX_BITMAP_DIST * NEAREST_TREE_MAX_BITMAP_DIST;
        float bestDistSq = maxDistSq;
        int bestIdx = -1;

        for (int i = 0; i < mapData.treeLats.length; i++) {
            float dx = treePoints[i * 2] - bx;
            float dy = treePoints[i * 2 + 1] - by;
            float distSq = dx * dx + dy * dy;
            if (distSq < bestDistSq) {
                bestDistSq = distSq;
                bestIdx = i;
            }
        }

        if (bestIdx < 0) {
            return null;
        }
        String species = safeLookup(mapData.speciesNames, mapData.treeSpeciesIds[bestIdx]);
        String street = safeLookup(mapData.streetNames, mapData.treeStreetIds[bestIdx]);
        String neighborhood = safeLookup(mapData.neighborhoodNames, mapData.treeNeighborhoodIds[bestIdx]);
        return new NearestTree(
                species,
                street,
                neighborhood,
                mapData.treeLats[bestIdx],
                mapData.treeLons[bestIdx]
        );
    }

    private static String safeLookup(String[] names, short id) {
        if (id > 0 && id < names.length && names[id] != null) {
            return names[id];
        }
        return "";
    }

    public void setOnMapLongPressListener(@Nullable OnMapLongPressListener listener) {
        this.longPressListener = listener;
    }

    public void setMapData(MapData data) {
        this.mapData = data;
        precomputeBitmapGeometry();
        renderBitmap();
        fitBitmapToView();
        invalidate();
    }

    public int setFilterOptions(
            boolean showRoads,
            boolean showTrees,
            int highlightedNeighborhoodId,
            @Nullable String searchQuery
    ) {
        this.showRoads = showRoads;
        this.showTrees = showTrees;
        this.highlightedNeighborhoodId = highlightedNeighborhoodId;
        this.searchQuery = searchQuery != null ? searchQuery.trim() : "";
        if (mapData == null) {
            return -1;
        }
        int matched = renderBitmap();
        invalidate();
        return matched;
    }

    public boolean zoomToHighlighted() {
        if (!hasHighlightBounds || mapBitmap == null || getWidth() == 0 || getHeight() == 0) {
            return false;
        }
        float boxW = Math.max(80f, (highlightMaxX - highlightMinX) + 120f);
        float boxH = Math.max(80f, (highlightMaxY - highlightMinY) + 120f);
        float scaleX = getWidth() / boxW;
        float scaleY = getHeight() / boxH;
        float targetScale = Math.min(scaleX, scaleY);
        float minScale = baseScale * MIN_ZOOM_FACTOR;
        float maxScale = baseScale * MAX_ZOOM_FACTOR;
        targetScale = Math.max(minScale, Math.min(maxScale, targetScale));

        float centerX = (highlightMinX + highlightMaxX) / 2f;
        float centerY = (highlightMinY + highlightMaxY) / 2f;

        drawMatrix.reset();
        drawMatrix.postScale(targetScale, targetScale);
        drawMatrix.postTranslate(
                getWidth() / 2f - centerX * targetScale,
                getHeight() / 2f - centerY * targetScale
        );
        invalidate();
        return true;
    }

    public void resetZoom() {
        fitBitmapToView();
        invalidate();
    }

    public void release() {
        if (mapBitmap != null && !mapBitmap.isRecycled()) {
            mapBitmap.recycle();
            mapBitmap = null;
        }
    }

    private void precomputeBitmapGeometry() {
        if (mapData == null) {
            return;
        }
        double spanLon = Math.max(1e-6, (mapData.maxLon - mapData.minLon) * mapData.cosAvgLat);
        double spanLat = Math.max(1e-6, mapData.maxLat - mapData.minLat);

        bitmapWidth = BITMAP_BASE_WIDTH;
        float drawableW = bitmapWidth - 2f * BITMAP_PADDING;
        geoScale = (float) (drawableW / spanLon);
        float drawableH = (float) (spanLat * geoScale);
        bitmapHeight = Math.max(400, Math.round(drawableH + 2f * BITMAP_PADDING));
        offsetX = BITMAP_PADDING;
        offsetY = BITMAP_PADDING;

        roadPoints = new float[mapData.roadLats.length * 2];
        for (int i = 0; i < mapData.roadLats.length; i++) {
            roadPoints[i * 2] = offsetX + (float) ((mapData.roadLons[i] - mapData.minLon) * mapData.cosAvgLat * geoScale);
            roadPoints[i * 2 + 1] = offsetY + (float) ((mapData.maxLat - mapData.roadLats[i]) * geoScale);
        }

        treePoints = new float[mapData.treeLats.length * 2];
        for (int i = 0; i < mapData.treeLats.length; i++) {
            treePoints[i * 2] = offsetX + (float) ((mapData.treeLons[i] - mapData.minLon) * mapData.cosAvgLat * geoScale);
            treePoints[i * 2 + 1] = offsetY + (float) ((mapData.maxLat - mapData.treeLats[i]) * geoScale);
        }

        if (mapBitmap != null && !mapBitmap.isRecycled()) {
            mapBitmap.recycle();
        }
        mapBitmap = Bitmap.createBitmap(bitmapWidth, bitmapHeight, Bitmap.Config.ARGB_8888);
    }

    private int renderBitmap() {
        hasHighlightBounds = false;
        if (mapBitmap == null || mapData == null) {
            return -1;
        }
        Canvas canvas = new Canvas(mapBitmap);
        canvas.drawColor(Color.parseColor("#121826"));

        if (showRoads && roadPoints != null) {
            Paint roadPaint = new Paint();
            roadPaint.setColor(Color.argb(150, 144, 164, 174));
            roadPaint.setStrokeWidth(2.0f);
            canvas.drawPoints(roadPoints, roadPaint);
        }

        boolean hasFilter = highlightedNeighborhoodId != 0 || !searchQuery.isEmpty();
        if (!showTrees || treePoints == null) {
            return hasFilter ? 0 : -1;
        }

        if (!hasFilter) {
            Paint treePaint = new Paint();
            treePaint.setColor(Color.argb(190, 76, 175, 80));
            treePaint.setStrokeWidth(2.8f);
            canvas.drawPoints(treePoints, treePaint);
            return -1;
        }

        Paint dimmedTreePaint = new Paint();
        dimmedTreePaint.setColor(Color.argb(70, 56, 142, 60));
        dimmedTreePaint.setStrokeWidth(2.0f);
        canvas.drawPoints(treePoints, dimmedTreePaint);

        boolean hasQuery = !searchQuery.isEmpty();
        boolean[] speciesMatch = null;
        boolean[] streetMatch = null;
        if (hasQuery) {
            String lowerQuery = searchQuery.toLowerCase(Locale.ROOT);
            speciesMatch = buildMatchTable(mapData.speciesNames, lowerQuery);
            streetMatch = buildMatchTable(mapData.streetNames, lowerQuery);
        }

        int totalTrees = mapData.treeLats.length;
        short targetNb = (short) highlightedNeighborhoodId;
        int matchCount = 0;

        for (int i = 0; i < totalTrees; i++) {
            if (isTreeMatched(i, targetNb, hasQuery, speciesMatch, streetMatch)) {
                matchCount++;
            }
        }

        if (matchCount > 0) {
            float[] highlightPts = new float[matchCount * 2];
            float minX = Float.POSITIVE_INFINITY;
            float maxX = Float.NEGATIVE_INFINITY;
            float minY = Float.POSITIVE_INFINITY;
            float maxY = Float.NEGATIVE_INFINITY;
            int idx = 0;

            for (int i = 0; i < totalTrees; i++) {
                if (isTreeMatched(i, targetNb, hasQuery, speciesMatch, streetMatch)) {
                    float px = treePoints[i * 2];
                    float py = treePoints[i * 2 + 1];
                    highlightPts[idx++] = px;
                    highlightPts[idx++] = py;
                    if (px < minX) minX = px;
                    if (px > maxX) maxX = px;
                    if (py < minY) minY = py;
                    if (py > maxY) maxY = py;
                }
            }

            highlightMinX = minX;
            highlightMaxX = maxX;
            highlightMinY = minY;
            highlightMaxY = maxY;
            hasHighlightBounds = true;

            Paint highlightPaint = new Paint();
            highlightPaint.setColor(Color.parseColor("#FFD54F"));
            highlightPaint.setStrokeWidth(matchCount < 500 ? 7.0f : 5.5f);
            highlightPaint.setStrokeCap(Paint.Cap.ROUND);
            canvas.drawPoints(highlightPts, highlightPaint);
        }
        return matchCount;
    }

    private boolean isTreeMatched(
            int index,
            short targetNb,
            boolean hasQuery,
            @Nullable boolean[] speciesMatch,
            @Nullable boolean[] streetMatch
    ) {
        if (targetNb != 0 && mapData.treeNeighborhoodIds[index] != targetNb) {
            return false;
        }
        if (!hasQuery) {
            return true;
        }
        short spId = mapData.treeSpeciesIds[index];
        short stId = mapData.treeStreetIds[index];
        boolean spOk = speciesMatch != null && spId > 0 && spId < speciesMatch.length && speciesMatch[spId];
        boolean stOk = streetMatch != null && stId > 0 && stId < streetMatch.length && streetMatch[stId];
        return spOk || stOk;
    }

    private static boolean[] buildMatchTable(String[] names, String lowerQuery) {
        boolean[] table = new boolean[names.length];
        for (int i = 1; i < names.length; i++) {
            if (names[i] != null && names[i].toLowerCase(Locale.ROOT).contains(lowerQuery)) {
                table[i] = true;
            }
        }
        return table;
    }

    private void fitBitmapToView() {
        if (mapBitmap == null || getWidth() == 0 || getHeight() == 0) {
            return;
        }
        float scaleX = (float) getWidth() / bitmapWidth;
        float scaleY = (float) getHeight() / bitmapHeight;
        baseScale = Math.min(scaleX, scaleY);

        float dx = (getWidth() - bitmapWidth * baseScale) / 2f;
        float dy = (getHeight() - bitmapHeight * baseScale) / 2f;

        drawMatrix.reset();
        drawMatrix.postScale(baseScale, baseScale);
        drawMatrix.postTranslate(dx, dy);
    }

    private float getCurrentScale() {
        drawMatrix.getValues(matrixValues);
        return Math.max(0.01f, matrixValues[Matrix.MSCALE_X]);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        if (mapBitmap != null) {
            fitBitmapToView();
        }
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(Color.parseColor("#121826"));
        if (mapBitmap != null && !mapBitmap.isRecycled()) {
            canvas.drawBitmap(mapBitmap, drawMatrix, bitmapPaint);
            drawNorthIndicator(canvas);
        }
    }

    private void drawNorthIndicator(Canvas canvas) {
        float cx = getWidth() - 48f;
        float cy = 48f;
        canvas.drawCircle(cx, cy, 30f, hudBgPaint);
        canvas.drawText("N", cx, cy + 12f, hudTextPaint);
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (mapBitmap == null) {
            return false;
        }
        scaleDetector.onTouchEvent(event);
        gestureDetector.onTouchEvent(event);

        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                lastTouchX = event.getX();
                lastTouchY = event.getY();
                isDragging = true;
                break;
            case MotionEvent.ACTION_MOVE:
                if (isDragging && !scaleDetector.isInProgress() && event.getPointerCount() == 1) {
                    float dx = event.getX() - lastTouchX;
                    float dy = event.getY() - lastTouchY;
                    drawMatrix.postTranslate(dx, dy);
                    lastTouchX = event.getX();
                    lastTouchY = event.getY();
                    invalidate();
                }
                break;
            case MotionEvent.ACTION_POINTER_UP:
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                isDragging = false;
                break;
            default:
                break;
        }
        return true;
    }
}
