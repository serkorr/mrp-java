
package com.mrp;

import com.mrp.service.MediaService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class MediaServiceClassTest {
    @Test
    public void instantiates() {
        assertNotNull(new MediaService());
    }
}
