
package com.mrp;

import com.mrp.util.Config;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ConfigDefaultsTest {
    @Test
    public void hasDefaultPort() {
        assertEquals("8080", com.mrp.util.Config.get("server.port","8080"));
    }
}
