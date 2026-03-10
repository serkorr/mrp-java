
package com.mrp;

import com.mrp.model.User;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class UserModelTest {
    @Test
    public void fieldsSettable() {
        User u = new User();
        u.username = "alice";
        assertEquals("alice", u.username);
    }
}
