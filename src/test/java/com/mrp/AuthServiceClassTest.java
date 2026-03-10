
package com.mrp;

import com.mrp.service.AuthService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class AuthServiceClassTest {
    @Test
    public void instantiates() {
        assertNotNull(new AuthService());
    }
}
