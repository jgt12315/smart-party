package com.smartparty.auth;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class RegisterValidationTest {
    private boolean nameOk(String name) { return name != null && name.trim().matches("[\\p{IsHan}]{2,4}"); }
    private boolean sidOk(String sid) { return sid != null && sid.trim().matches("\\d{11}"); }
    private boolean pwdOk(String pwd) { return pwd != null && pwd.matches("(?=.*[a-z])(?=.*[A-Z])(?=.*\\d).{8,}"); }

    @Test
    void testNameValidation() {
        assertTrue(nameOk("张三"));
        assertTrue(nameOk("李四"));
        assertFalse(nameOk("张"));
        assertFalse(nameOk("ZhangSan"));
    }

    @Test
    void testSidValidation() {
        assertTrue(sidOk("12345678901"));
        assertFalse(sidOk("12345"));
        assertFalse(sidOk("abc12345678"));
    }

    @Test
    void testPasswordValidation() {
        assertTrue(pwdOk("Aa123456"));
        assertFalse(pwdOk("aaaaaaa1"));
        assertFalse(pwdOk("AAAAAAA1"));
        assertFalse(pwdOk("Aa1234"));
    }
}
