
package com.mrp;

import com.mrp.util.Config;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class ConfigGetUnknownTest {
    @Test
    public void returnsDefault() {
        assertEquals("zzz", Config.get("does.not.exist","zzz"));
    }
}
