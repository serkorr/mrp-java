
package com.mrp;

import com.mrp.service.UserService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class UserServiceClassTest {
    @Test
    public void instantiates() {
        assertNotNull(new UserService());
    }

    @Test
    public void registerRejectsNullUser() {
        UserService service = new UserService();
        assertThrows(UserService.BadRequest.class, () -> service.register(null));
    }

    @Test
    public void registerRejectsShortPassword() {
        UserService service = new UserService();
        com.mrp.model.User u = new com.mrp.model.User();
        u.username = "test";
        u.password = "ab";
        assertThrows(UserService.BadRequest.class, () -> service.register(u));
    }
}
