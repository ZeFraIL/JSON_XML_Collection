package zeev.fraiman.json_xml_collection;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class SynagogueUnitTest {

    @Test
    public void displayName_usesSmartFallbacks() {
        Synagogue regular = new Synagogue(
                "1", "בית כנסת רמות הר חברון", "", "רמות", "הר תבור", "6", 31.2767, 34.8112
        );
        assertEquals("בית כנסת רמות הר חברון", regular.getDisplayName());

        Synagogue shelterWithOtherName = new Synagogue(
                "104", "מקלט", "אפיקי תימן", "רמות", "גינצבורג", "15", 31.2744, 34.8064
        );
        assertEquals("אפיקי תימן (מקלט)", shelterWithOtherName.getDisplayName());

        Synagogue emptyNameUsesOtherName = new Synagogue(
                "66", "", "הכוכב", "א", "מונטיפיור", "5", 31.2486, 34.7964
        );
        assertEquals("הכוכב", emptyNameUsesOtherName.getDisplayName());

        Synagogue emptyNamesUseStreet = new Synagogue(
                "65", "", "", "א", "שפירא", "6", 31.2486, 34.7946
        );
        assertEquals("בית כנסת — שפירא 6", emptyNamesUseStreet.getDisplayName());
    }

    @Test
    public void coordinates_filterNonFiniteValues() {
        assertTrue(Double.isNaN(SynagogueParsers.parseCoordinate("inf")));
        assertTrue(Double.isNaN(SynagogueParsers.parseCoordinate("Infinity")));
        assertTrue(Double.isNaN(SynagogueParsers.parseCoordinate("")));
        assertEquals(31.2767, SynagogueParsers.parseCoordinate("31.2767"), 1e-6);

        Synagogue invalid = new Synagogue(
                "0", "שערי ניסים בהליך", "", "ב", "שטרוק", "26", Double.NaN, Double.NaN
        );
        assertFalse(invalid.hasValidCoordinates());

        Synagogue valid = new Synagogue(
                "1", "בית כנסת", "", "רמות", "הר תבור", "6", 31.2767, 34.8112
        );
        assertTrue(valid.hasValidCoordinates());
    }

    @Test
    public void sanitizeMunicipalXml_removesDuplicateXmlDeclarations() {
        String broken = "<?xml version=\"1.0\" encoding=\"UTF-8\" ?>\n"
                + "<root>\n"
                + "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                + "<item><name>A</name></item>\n"
                + "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n"
                + "<item><name>B</name></item>\n"
                + "</root>";

        String cleaned = SynagogueParsers.sanitizeMunicipalXml(broken);
        assertTrue(cleaned.startsWith("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n<root>"));
        int firstIdx = cleaned.indexOf("<?xml");
        int secondIdx = cleaned.indexOf("<?xml", firstIdx + 1);
        assertEquals(-1, secondIdx);
    }

    @Test
    public void matchesQuery_searchesAllTextFields() {
        Synagogue s = new Synagogue(
                "4", "בית כנסת רמות אור- בנוי", "רמות אור", "רמות", "הר רמון", "74", 31.277, 34.807
        );
        assertTrue(s.matchesQuery("רמון"));
        assertTrue(s.matchesQuery("אור"));
        assertTrue(s.matchesQuery("רמות"));
        assertFalse(s.matchesQuery("סיגליות"));
    }
}
