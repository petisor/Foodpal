package commons;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class UnitTest {

    @Test
    void testGetUnitAndToString() {
        assertEquals("g", Unit.Gram.getUnit());
        assertEquals("kg", Unit.Kilogram.getUnit());
        assertEquals("ml", Unit.Milliliter.getUnit());
        assertEquals("tbsp", Unit.Tablespoon.getUnit());
        assertEquals("tsp", Unit.Teaspoon.getUnit());
        assertEquals("pcs", Unit.Piece.getUnit());
        assertEquals("pinch", Unit.Pinch.getUnit());
    }

    @Test
    void testToString() {
        for (Unit unit : Unit.values()) {
            assertEquals(unit.getUnit(), unit.toString());
        }
    }
}
