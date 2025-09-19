package com.example.studentapp.model;

/**
 * كلاس Student لتمثيل بيانات الطالب
 * يحتوي على المعرف الفريد، الاسم، والعمر
 */
public class Student {
    private int id;
    private String name;
    private int age;

    /**
     * Constructor لإنشاء طالب جديد مع جميع البيانات
     * @param id المعرف الفريد للطالب
     * @param name اسم الطالب
     * @param age عمر الطالب
     */
    public Student(int id, String name, int age) {
        this.id = id;
        this.name = name;
        this.age = age;
    }

    /**
     * Constructor لإنشاء طالب جديد بدون معرف (للإدراج في قاعدة البيانات)
     * @param name اسم الطالب
     * @param age عمر الطالب
     */
    public Student(String name, int age) {
        this.name = name;
        this.age = age;
    }

    /**
     * الحصول على معرف الطالب
     * @return معرف الطالب
     */
    public int getId() {
        return id;
    }

    /**
     * تعيين معرف الطالب
     * @param id معرف الطالب
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * الحصول على اسم الطالب
     * @return اسم الطالب
     */
    public String getName() {
        return name;
    }

    /**
     * تعيين اسم الطالب
     * @param name اسم الطالب
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * الحصول على عمر الطالب
     * @return عمر الطالب
     */
    public int getAge() {
        return age;
    }

    /**
     * تعيين عمر الطالب
     * @param age عمر الطالب
     */
    public void setAge(int age) {
        this.age = age;
    }

    @Override
    public String toString() {
        return "Student{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", age=" + age +
                '}';
    }
}