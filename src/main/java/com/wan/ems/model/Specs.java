package com.wan.ems.model;

import static com.wan.ems.model.ColumnSpec.Type.*;

public final class Specs {
    private Specs() {}

    private static ColumnSpec c(String name, String label, ColumnSpec.Type type, boolean required) {
        return new ColumnSpec(name, label, type, required);
    }

    public static final TableSpec COLLEGES = new TableSpec("colleges", "学院管理", "id",
            c("code", "学院代码", TEXT, true), c("name", "学院名称", TEXT, true),
            c("dean", "院长", TEXT, false), c("phone", "联系电话", TEXT, false));

    public static final TableSpec MAJORS = new TableSpec("majors", "专业管理", "id",
            c("college_id", "所属学院ID", INTEGER, true), c("code", "专业代码", TEXT, true),
            c("name", "专业名称", TEXT, true), c("duration_years", "学制(年)", INTEGER, true));

    public static final TableSpec DEPARTMENTS = new TableSpec("departments", "教研室管理", "id",
            c("college_id", "所属学院ID", INTEGER, true), c("name", "教研室名称", TEXT, true),
            c("office", "办公室", TEXT, false));

    public static final TableSpec CLASSES = new TableSpec("classes", "班级管理", "id",
            c("major_id", "所属专业ID", INTEGER, true), c("name", "班级名称", TEXT, true),
            c("entry_year", "入学年份", INTEGER, true));

    public static final TableSpec TEACHERS = new TableSpec("teachers", "教师管理", "id",
            c("teacher_no", "教师工号", TEXT, true), c("name", "姓名", TEXT, true),
            c("gender", "性别", TEXT, false), c("department_id", "教研室ID", INTEGER, true),
            c("title", "职称", TEXT, false), c("phone", "联系电话", TEXT, false));

    public static final TableSpec STUDENTS = new TableSpec("students", "学生管理", "id",
            c("student_no", "学号", TEXT, true), c("name", "姓名", TEXT, true),
            c("gender", "性别", TEXT, false), c("major_id", "专业ID", INTEGER, true),
            c("class_id", "班级ID", INTEGER, true), c("advisor_id", "指导教师ID", INTEGER, false),
            c("phone", "联系电话", TEXT, false));

    public static final TableSpec COURSES = new TableSpec("courses", "课程管理", "id",
            c("course_no", "课程号", TEXT, true), c("name", "课程名称", TEXT, true),
            c("credits", "学分", DECIMAL, true), c("hours", "学时", INTEGER, true),
            c("course_type", "课程类型", TEXT, false));

    public static final TableSpec TEACHING = new TableSpec("course_teachers", "教师任课管理", "id",
            c("course_id", "课程ID", INTEGER, true), c("teacher_id", "教师ID", INTEGER, true),
            c("semester", "学期", TEXT, true), c("schedule_time", "上课时间", TEXT, true),
            c("classroom", "上课地点", TEXT, false));

    public static final TableSpec ENROLLMENTS = new TableSpec("enrollments", "选课与成绩管理", "id",
            c("student_id", "学生ID", INTEGER, true), c("course_id", "课程ID", INTEGER, true),
            c("semester", "学期", TEXT, true), c("score", "成绩", DECIMAL, false));

    public static final TableSpec USERS = new TableSpec("users", "用户与权限管理", "id",
            c("username", "登录名", TEXT, true), c("password_hash", "密码", PASSWORD, true),
            c("display_name", "显示姓名", TEXT, true), c("role", "角色", ROLE, true),
            c("enabled", "启用(1/0)", INTEGER, true));
}
