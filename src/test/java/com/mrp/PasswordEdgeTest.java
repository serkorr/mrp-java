
package com.mrp;

import com.mrp.util.Passwords;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PasswordEdgeTest {
    @Test
    public void emptyStringHash() {
        String h = Passwords.hash("");
        assertNotNull(h);
        assertEquals(64, h.length());
    }
}
