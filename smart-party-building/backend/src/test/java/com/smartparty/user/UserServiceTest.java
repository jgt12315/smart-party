package com.smartparty.user;

import org.junit.jupiter.api.Test;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import static org.junit.jupiter.api.Assertions.*;

public class UserServiceTest {
    private String sha256(String s) throws Exception {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] b = md.digest(s.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte x : b) sb.append(String.format("%02x", x));
        return sb.toString();
    }

    @Test
    void testStudentNumberHash() throws Exception {
        String h1 = sha256("12345678901");
        String h2 = sha256("12345678901");
        assertEquals(h1, h2);
        String h3 = sha256("12345678902");
        assertNotEquals(h1, h3);
        assertEquals(64, h1.length());
    }
}
