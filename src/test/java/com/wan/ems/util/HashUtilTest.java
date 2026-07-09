package com.wan.ems.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HashUtilTest {
    @Test
    void sha256IsStableAndHasExpectedLength() {
        String first = HashUtil.sha256("admin123");
        String second = HashUtil.sha256("admin123");
        assertEquals(64, first.length());
        assertEquals(first, second);
        assertTrue(first.matches("[0-9a-f]{64}"));
    }
}
