
package com.mrp;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MRPServerExistsTest {
    @Test
    public void exists() {
        assertNotNull(MRPServer.class);
    }
}
