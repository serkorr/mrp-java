
package com.mrp;

import com.mrp.model.Media;
import com.mrp.util.JSON;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class JSONRoundtripTest {
    @Test
    public void serializeDeserialize() throws Exception {
        Media m = new Media();
        m.title = "X";
        m.mediaType = "MOVIE";
        String s = JSON.MAPPER.writeValueAsString(m);
        Media m2 = JSON.MAPPER.readValue(s, Media.class);
        assertEquals("X", m2.title);
    }
}
