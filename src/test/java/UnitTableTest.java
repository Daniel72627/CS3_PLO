import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class UnitTableTest {
    private Unit unit(String id) { return new Unit(id, "ambulance", "available", 0); }
    @Test void missingId() { UnitTable t = new UnitTable(); assertNull(t.find("missing")); assertFalse(t.remove("missing")); }
    @Test void insertAndUpdate() { UnitTable t = new UnitTable(); t.insert("A", unit("A")); assertEquals(unit("A"), t.find("A")); assertTrue(t.updateStatus("A", "en route")); assertEquals("en route", t.find("A").status()); }
    @Test void updateAfterDelete() { UnitTable t = new UnitTable(); t.insert("A", unit("A")); assertTrue(t.remove("A")); assertFalse(t.updateStatus("A", "en route")); assertNull(t.find("A")); }
    @Test void collisionChain() {
        UnitTable t = new UnitTable(); String[] keys = new String[32];
        for (int i = 0; i < keys.length; i++) {
            String id = ""; for (int j = 0; j < 5; j++) id += ((i >> j) & 1) == 0 ? "Aa" : "BB";
            keys[i] = id; t.insert(id, unit(id));
        }
        for (String id : keys) { assertEquals(keys[0].hashCode(), id.hashCode()); assertEquals(unit(id), t.find(id)); }
        assertTrue(t.remove(keys[12])); assertNull(t.find(keys[12])); assertEquals(unit(keys[11]), t.find(keys[11]));
    }
    @Test void resizeKeepsContents() { UnitTable t = new UnitTable(); for (int i = 0; i < 1000; i++) t.insert("U" + i, unit("U" + i)); assertTrue(t.loadFactor() <= .75); assertEquals(1000, t.size()); for (int i = 0; i < 1000; i++) assertEquals(unit("U" + i), t.find("U" + i)); }
    @Test void duplicateReplaces() { UnitTable t = new UnitTable(); t.insert("A", unit("A")); t.insert("A", new Unit("A", "ambulance", "on scene", 2)); assertEquals(1, t.size()); assertEquals(2, t.find("A").station()); }
}
