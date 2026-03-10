
package com.mrp;

import com.mrp.model.Media;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MediaModelTest {
    @Test
    public void defaults() {
        Media m = new Media();
        m.title = "Test";
        m.mediaType = "MOVIE";
        assertEquals("Test", m.title);
        assertEquals("MOVIE", m.mediaType);
    }
}
