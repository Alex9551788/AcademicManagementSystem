package com.wan.ems.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EntityRegistryTest {
    @Test
    void registryContainsAllCourseDesignEntities() {
        EntityRegistry registry = new EntityRegistry();
        assertEquals(10, registry.all().size());
        assertEquals("学生管理", registry.require("students").title());
        assertThrows(IllegalArgumentException.class, () -> registry.require("unknown_table"));
    }
}
