package com.example.studentapp.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.studentapp.model.Student;

import java.util.ArrayList;

/**
 * كلاس DBHelper لإدارة عمليات قاعدة البيانات SQLite
 * يحتوي على جميع العمليات المطلوبة للتعامل مع بيانات الطلاب
 */
public class DBHelper extends SQLiteOpenHelper {
    
    // ثوابت قاعدة البيانات
    private static final String DATABASE_NAME = "StudentDB.db";
    private static final int DATABASE_VERSION = 1;
    
    // ثوابت الجدول
    private static final String TABLE_STUDENTS = "students";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_AGE = "age";
    
    // استعلام إنشاء الجدول
    private static final String CREATE_TABLE_STUDENTS = 
        "CREATE TABLE " + TABLE_STUDENTS + " (" +
        COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
        COLUMN_NAME + " TEXT NOT NULL, " +
        COLUMN_AGE + " INTEGER NOT NULL)";
    
    private static final String TAG = "DBHelper";

    /**
     * Constructor لإنشاء مساعد قاعدة البيانات
     * @param context السياق الحالي للتطبيق
     */
    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /**
     * يتم استدعاؤها عند إنشاء قاعدة البيانات لأول مرة
     * @param db قاعدة البيانات
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        try {
            db.execSQL(CREATE_TABLE_STUDENTS);
            Log.d(TAG, "تم إنشاء جدول الطلاب بنجاح");
        } catch (Exception e) {
            Log.e(TAG, "خطأ في إنشاء جدول الطلاب: " + e.getMessage());
        }
    }

    /**
     * يتم استدعاؤها عند تحديث إصدار قاعدة البيانات
     * @param db قاعدة البيانات
     * @param oldVersion الإصدار القديم
     * @param newVersion الإصدار الجديد
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        try {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_STUDENTS);
            onCreate(db);
            Log.d(TAG, "تم تحديث قاعدة البيانات من الإصدار " + oldVersion + " إلى " + newVersion);
        } catch (Exception e) {
            Log.e(TAG, "خطأ في تحديث قاعدة البيانات: " + e.getMessage());
        }
    }

    /**
     * إضافة طالب جديد إلى قاعدة البيانات
     * @param name اسم الطالب
     * @param age عمر الطالب
     * @return معرف الطالب المضاف أو -1 في حالة الفشل
     */
    public long insertStudent(String name, int age) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(COLUMN_NAME, name);
            values.put(COLUMN_AGE, age);
            
            long result = db.insert(TABLE_STUDENTS, null, values);
            
            if (result != -1) {
                Log.d(TAG, "تم إضافة الطالب بنجاح: " + name + ", العمر: " + age);
            } else {
                Log.e(TAG, "فشل في إضافة الطالب: " + name);
            }
            
            return result;
        } catch (Exception e) {
            Log.e(TAG, "خطأ في إضافة الطالب: " + e.getMessage());
            return -1;
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    /**
     * الحصول على جميع الطلاب من قاعدة البيانات
     * @return قائمة بجميع الطلاب
     */
    public ArrayList<Student> getAllStudents() {
        ArrayList<Student> studentList = new ArrayList<>();
        SQLiteDatabase db = null;
        Cursor cursor = null;
        
        try {
            db = this.getReadableDatabase();
            cursor = db.query(TABLE_STUDENTS, null, null, null, null, null, COLUMN_NAME + " ASC");
            
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME));
                    int age = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_AGE));
                    
                    Student student = new Student(id, name, age);
                    studentList.add(student);
                } while (cursor.moveToNext());
            }
            
            Log.d(TAG, "تم استرجاع " + studentList.size() + " طالب من قاعدة البيانات");
            
        } catch (Exception e) {
            Log.e(TAG, "خطأ في استرجاع الطلاب: " + e.getMessage());
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
        
        return studentList;
    }

    /**
     * حذف طالب من قاعدة البيانات
     * @param id معرف الطالب المراد حذفه
     * @return عدد الصفوف المحذوفة
     */
    public int deleteStudent(int id) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            int deletedRows = db.delete(TABLE_STUDENTS, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
            
            if (deletedRows > 0) {
                Log.d(TAG, "تم حذف الطالب بمعرف: " + id);
            } else {
                Log.w(TAG, "لم يتم العثور على طالب بمعرف: " + id);
            }
            
            return deletedRows;
        } catch (Exception e) {
            Log.e(TAG, "خطأ في حذف الطالب: " + e.getMessage());
            return 0;
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    /**
     * تحديث بيانات طالب في قاعدة البيانات
     * @param id معرف الطالب
     * @param name الاسم الجديد
     * @param age العمر الجديد
     * @return عدد الصفوف المحدثة
     */
    public int updateStudent(int id, String name, int age) {
        SQLiteDatabase db = null;
        try {
            db = this.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(COLUMN_NAME, name);
            values.put(COLUMN_AGE, age);
            
            int updatedRows = db.update(TABLE_STUDENTS, values, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
            
            if (updatedRows > 0) {
                Log.d(TAG, "تم تحديث الطالب بمعرف: " + id);
            } else {
                Log.w(TAG, "لم يتم العثور على طالب بمعرف: " + id);
            }
            
            return updatedRows;
        } catch (Exception e) {
            Log.e(TAG, "خطأ في تحديث الطالب: " + e.getMessage());
            return 0;
        } finally {
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }

    /**
     * الحصول على عدد الطلاب الإجمالي
     * @return عدد الطلاب
     */
    public int getStudentCount() {
        SQLiteDatabase db = null;
        Cursor cursor = null;
        try {
            db = this.getReadableDatabase();
            cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_STUDENTS, null);
            
            if (cursor != null && cursor.moveToFirst()) {
                return cursor.getInt(0);
            }
            return 0;
        } catch (Exception e) {
            Log.e(TAG, "خطأ في حساب عدد الطلاب: " + e.getMessage());
            return 0;
        } finally {
            if (cursor != null) {
                cursor.close();
            }
            if (db != null && db.isOpen()) {
                db.close();
            }
        }
    }
}