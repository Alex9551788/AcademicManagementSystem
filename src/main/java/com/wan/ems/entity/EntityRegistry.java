package com.wan.ems.entity;

import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class EntityRegistry {
    private final Map<String, EntityDefinition> definitions;

    public EntityRegistry() {
        Map<String, EntityDefinition> map = new LinkedHashMap<>();
        add(map, entity("colleges", "学院管理",
                f("code", "学院代码", "text", true), f("name", "学院名称", "text", true),
                f("dean", "院长", "text", false), f("phone", "联系电话", "text", false)));
        add(map, entity("majors", "专业管理",
                f("college_id", "学院ID", "number", true), f("code", "专业代码", "text", true),
                f("name", "专业名称", "text", true), f("duration_years", "学制", "number", true)));
        add(map, entity("departments", "教研室管理",
                f("college_id", "学院ID", "number", true), f("name", "教研室名称", "text", true),
                f("office", "办公室", "text", false)));
        add(map, entity("classes", "班级管理",
                f("major_id", "专业ID", "number", true), f("name", "班级名称", "text", true),
                f("entry_year", "入学年份", "number", true)));
        add(map, entity("teachers", "教师管理",
                f("teacher_no", "教师工号", "text", true), f("name", "姓名", "text", true),
                f("gender", "性别", "text", false), f("department_id", "教研室ID", "number", true),
                f("title", "职称", "text", false), f("phone", "联系电话", "text", false)));
        add(map, entity("students", "学生管理",
                f("student_no", "学号", "text", true), f("name", "姓名", "text", true),
                f("gender", "性别", "text", false), f("major_id", "专业ID", "number", true),
                f("class_id", "班级ID", "number", true), f("advisor_id", "指导教师ID", "number", false),
                f("phone", "联系电话", "text", false)));
        add(map, entity("courses", "课程管理",
                f("course_no", "课程号", "text", true), f("name", "课程名称", "text", true),
                f("credits", "学分", "number", true), f("hours", "学时", "number", true),
                f("course_type", "课程类型", "text", false)));
        add(map, entity("course_teachers", "教师任课管理",
                f("course_id", "课程ID", "number", true), f("teacher_id", "教师ID", "number", true),
                f("semester", "学期", "text", true), f("schedule_time", "上课时间", "text", true),
                f("classroom", "上课地点", "text", false)));
        add(map, entity("enrollments", "选课与成绩管理",
                f("student_id", "学生ID", "number", true), f("course_id", "课程ID", "number", true),
                f("semester", "学期", "text", true), f("score", "成绩", "number", false)));
        add(map, entity("users", "用户与权限管理",
                f("username", "登录名", "text", true), f("password_hash", "密码", "password", true),
                f("display_name", "显示姓名", "text", true), f("role", "角色", "role", true),
                f("enabled", "启用(1/0)", "number", true)));
        definitions = Collections.unmodifiableMap(map);
    }

    public Collection<EntityDefinition> all() {
        return definitions.values();
    }

    public EntityDefinition require(String name) {
        EntityDefinition definition = definitions.get(name);
        if (definition == null) {
            throw new IllegalArgumentException("不支持的业务实体：" + name);
        }
        return definition;
    }

    private static void add(Map<String, EntityDefinition> map, EntityDefinition definition) {
        map.put(definition.name(), definition);
    }

    private static EntityDefinition entity(String name, String title, FieldDefinition... fields) {
        return new EntityDefinition(name, title, name, List.of(fields));
    }

    private static FieldDefinition f(String name, String label, String type, boolean required) {
        return new FieldDefinition(name, label, type, required);
    }
}
