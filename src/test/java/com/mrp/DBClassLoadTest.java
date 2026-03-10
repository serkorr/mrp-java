
package com.mrp;

import com.mrp.util.DB;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class DBClassLoadTest {
    @Test
    public void load() {
        assertNotNull(DB.class);
    }
}
