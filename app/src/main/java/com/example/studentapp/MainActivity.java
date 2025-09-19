package com.example.studentapp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.studentapp.adapter.StudentAdapter;
import com.example.studentapp.database.DBHelper;
import com.example.studentapp.databinding.ActivityMainBinding;
import com.example.studentapp.model.Student;

import java.util.ArrayList;

/**
 * النشاط الرئيسي لعرض قائمة الطلاب
 * يستخدم ViewBinding و RecyclerView لعرض البيانات
 */
public class MainActivity extends AppCompatActivity implements StudentAdapter.OnStudentDeletedListener {
    
    private ActivityMainBinding binding;
    private DBHelper dbHelper;
    private StudentAdapter studentAdapter;
    private ArrayList<Student> studentList;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // تهيئة ViewBinding
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        // إعداد شريط الأدوات
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getString(R.string.app_name));
        }
        
        // تهيئة قاعدة البيانات
        dbHelper = new DBHelper(this);
        
        // إعداد RecyclerView
        setupRecyclerView();
        
        // إعداد زر الإضافة العائم
        setupFloatingActionButton();
        
        // تحميل بيانات الطلاب
        loadStudents();
    }
    
    /**
     * إعداد RecyclerView وتهيئة المحول
     */
    private void setupRecyclerView() {
        studentList = new ArrayList<>();
        studentAdapter = new StudentAdapter(this, studentList);
        studentAdapter.setOnStudentDeletedListener(this);
        
        binding.rvStudents.setLayoutManager(new LinearLayoutManager(this));
        binding.rvStudents.setAdapter(studentAdapter);
        binding.rvStudents.setHasFixedSize(true);
    }
    
    /**
     * إعداد زر الإضافة العائم
     */
    private void setupFloatingActionButton() {
        binding.fabAddStudent.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddStudentActivity.class);
            startActivity(intent);
        });
    }
    
    /**
     * تحميل قائمة الطلاب من قاعدة البيانات
     */
    private void loadStudents() {
        try {
            ArrayList<Student> students = dbHelper.getAllStudents();
            
            if (students != null && !students.isEmpty()) {
                studentList.clear();
                studentList.addAll(students);
                studentAdapter.notifyDataSetChanged();
                
                // إخفاء رسالة القائمة الفارغة
                binding.tvEmptyMessage.setVisibility(View.GONE);
                binding.rvStudents.setVisibility(View.VISIBLE);
            } else {
                // عرض رسالة القائمة الفارغة
                showEmptyState();
            }
        } catch (Exception e) {
            Toast.makeText(this, "خطأ في تحميل البيانات: " + e.getMessage(), 
                Toast.LENGTH_LONG).show();
            showEmptyState();
        }
    }
    
    /**
     * عرض حالة القائمة الفارغة
     */
    private void showEmptyState() {
        studentList.clear();
        studentAdapter.notifyDataSetChanged();
        binding.rvStudents.setVisibility(View.GONE);
        binding.tvEmptyMessage.setVisibility(View.VISIBLE);
    }
    
    @Override
    protected void onResume() {
        super.onResume();
        // إعادة تحميل البيانات عند العودة من AddStudentActivity
        loadStudents();
    }
    
    @Override
    public void onStudentDeleted() {
        // تحديث العداد أو أي عمليات إضافية بعد الحذف
        if (studentList.isEmpty()) {
            showEmptyState();
        }
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        // تنظيف الموارد
        if (binding != null) {
            binding = null;
        }
    }
}