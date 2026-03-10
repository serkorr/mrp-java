
package com.mrp;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import java.util.Map;

public class QueriesParseTest {
    @Test
    public void parseSimple() throws Exception {
        Class<?> c = Class.forName("com.mrp.http.handlers.Queries");
        Method m = c.getDeclaredMethod("parse", String.class);
        m.setAccessible(true);
        Map<?,?> res = (Map<?,?>) m.invoke(null, "title=Star%20Wars&sort=score");
        assertEquals("Star Wars", res.get("title"));
        assertEquals("score", res.get("sort"));
    }
}
