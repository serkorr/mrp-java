
package com.mrp;

import com.mrp.util.JSON;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class JsonMapperTest {
    @Test
    public void mapperNotNull() {
        assertNotNull(JSON.MAPPER);
    }
}
