package zeev.fraiman.json_xml_collection;

import static org.junit.Assert.assertEquals;

import android.content.res.Resources;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.List;

@RunWith(AndroidJUnit4.class)
public class SynagogueParsersInstrumentedTest {

    @Test
    public void allThreeFormats_parseIdenticalRecords() throws Exception {
        Resources res = InstrumentationRegistry.getInstrumentation()
                .getTargetContext()
                .getResources();

        List<Synagogue> fromJson = SynagogueParsers.parse(res, SynagogueParsers.Format.JSON);
        List<Synagogue> fromXml = SynagogueParsers.parse(res, SynagogueParsers.Format.XML);
        List<Synagogue> fromGeoJson = SynagogueParsers.parse(res, SynagogueParsers.Format.GEOJSON);

        assertEquals(270, fromJson.size());
        assertEquals(fromJson.size(), fromXml.size());
        assertEquals(fromJson.size(), fromGeoJson.size());

        int validCoordsCount = 0;
        for (int i = 0; i < fromJson.size(); i++) {
            Synagogue a = fromJson.get(i);
            Synagogue b = fromXml.get(i);
            Synagogue c = fromGeoJson.get(i);

            assertEquals("Display name mismatch at " + i, a.getDisplayName(), b.getDisplayName());
            assertEquals("Display name mismatch at " + i, a.getDisplayName(), c.getDisplayName());
            assertEquals("Neighborhood mismatch at " + i, a.getNeighborhood(), b.getNeighborhood());
            assertEquals("Neighborhood mismatch at " + i, a.getNeighborhood(), c.getNeighborhood());
            assertEquals("Coord validity mismatch at " + i, a.hasValidCoordinates(), b.hasValidCoordinates());
            assertEquals("Coord validity mismatch at " + i, a.hasValidCoordinates(), c.hasValidCoordinates());

            if (a.hasValidCoordinates()) {
                validCoordsCount++;
                assertEquals(a.getLat(), b.getLat(), 1e-6);
                assertEquals(a.getLon(), b.getLon(), 1e-6);
                assertEquals(a.getLat(), c.getLat(), 1e-6);
                assertEquals(a.getLon(), c.getLon(), 1e-6);
            }
        }
        assertEquals(269, validCoordsCount);
    }
}
