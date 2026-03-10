
package com.mrp;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import java.util.Map;

public class QueriesEmptyTest {
    @Test
    public void emptyReturnsEmptyMap() throws Exception {
        Class<?> c = Class.forName("com.mrp.http.handlers.Queries");
        Method m = c.getDeclaredMethod("parse", String.class);
        m.setAccessible(true);
        Map<?,?> res = (Map<?,?>) m.invoke(null, "");
        assertTrue(res.isEmpty());
    }
}
