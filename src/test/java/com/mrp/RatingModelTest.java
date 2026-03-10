
package com.mrp;

import com.mrp.model.Rating;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class RatingModelTest {
    @Test
    public void fieldsSettable() {
        Rating r = new Rating();
        r.stars = 5;
        assertEquals(5, r.stars);
    }
}
