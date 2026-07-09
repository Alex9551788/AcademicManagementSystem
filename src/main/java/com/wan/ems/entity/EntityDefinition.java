package com.wan.ems.entity;

import java.util.List;

public record EntityDefinition(String name, String title, String table, List<FieldDefinition> fields) {
}
