
package com.mrp;

import com.mrp.http.Router;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class RouterClassLoadTest {
    @Test
    public void routerWiresWithAppContext() throws Exception {
        AppContext ctx = new AppContext();
        Router router = new Router(0, ctx);
        assertNotNull(router);
    }
}
