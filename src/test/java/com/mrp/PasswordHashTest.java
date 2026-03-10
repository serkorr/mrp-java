
package com.mrp;

import com.mrp.util.Passwords;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PasswordHashTest {
    @Test
    public void testHashDeterminism() {
        assertEquals(Passwords.hash("secret"), Passwords.hash("secret"));
    }
}
