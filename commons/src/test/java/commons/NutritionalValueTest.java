package commons;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

public class NutritionalValueTest {

    @Test
    public void checkConstructor() {
        NutritionalValue nutri = new NutritionalValue(5, 2, 3.5);
        assertEquals(5.0, nutri.getFat());
        assertEquals(2.0, nutri.getProtein());
        assertEquals(3.5, nutri.getCarbohydrates());
    }

    @Test
    public void equalsHashCode() {
        NutritionalValue nutri1 = new NutritionalValue(5, 2, 3.5);
        NutritionalValue nutri2 = new NutritionalValue(5, 2, 3.5);

        assertEquals(nutri1, nutri2);
        assertEquals(nutri1.hashCode(), nutri2.hashCode());
    }

    @Test
    public void notEqualsHashCode() {
        NutritionalValue nutri1 = new NutritionalValue(5, 2, 3.5);
        NutritionalValue nutri2 = new NutritionalValue(1, 3.0, 2.4);
        assertNotEquals(nutri1, nutri2);
        assertNotEquals(nutri1.hashCode(), nutri2.hashCode());
    }

    @Test
    public void getKcalTest() {
        NutritionalValue nutri1 = new NutritionalValue(1, 2, 4.5);
        double expectedKcal = 35.0;
        double actualKcal = nutri1.getKcal();
        assertEquals(expectedKcal, actualKcal);
    }
}