package com.example.studentapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.studentapp.database.DBHelper;
import com.example.studentapp.databinding.ActivityAddStudentBinding;

/**
 * نشاط إضافة طالب جديد
 * يستخدم ViewBinding للوصول إلى عناصر الواجهة
 */
public class AddStudentActivity extends AppCompatActivity {
    
    private ActivityAddStudentBinding binding;
    private DBHelper dbHelper;
    private boolean hasUnsavedChanges = false;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // تهيئة ViewBinding
        binding = ActivityAddStudentBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        // إعداد شريط الأدوات
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(getString(R.string.add_student));
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        
        // تهيئة قاعدة البيانات
        dbHelper = new DBHelper(this);
        
        // إعداد مستمعي الأحداث
        setupEventListeners();
    }
    
    /**
     * إعداد مستمعي الأحداث للعناصر
     */
    private void setupEventListeners() {
        // مستمع زر الحفظ
        binding.btnSaveStudent.setOnClickListener(v -> saveStudent());
        
        // مستمعي تغيير النص لتتبع التغييرات غير المحفوظة
        binding.etStudentName.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                hasUnsavedChanges = true;
            }
            
            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
        
        binding.etStudentAge.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                hasUnsavedChanges = true;
            }
            
            @Override
            public void afterTextChanged(android.text.Editable s) {}
        });
    }
    
    /**
     * حفظ بيانات الطالب الجديد
     */
    private void saveStudent() {
        // الحصول على البيانات من حقول الإدخال
        String name = binding.etStudentName.getText().toString().trim();
        String ageStr = binding.etStudentAge.getText().toString().trim();
        
        // التحقق من صحة البيانات
        if (!validateInput(name, ageStr)) {
            return;
        }
        
        try {
            int age = Integer.parseInt(ageStr);
            
            // التحقق من صحة العمر
            if (age <= 0 || age > 150) {
                binding.etStudentAge.setError("يرجى إدخال عمر صحيح (1-150)");
                binding.etStudentAge.requestFocus();
                return;
            }
            
            // حفظ الطالب في قاعدة البيانات
            long result = dbHelper.insertStudent(name, age);
            
            if (result != -1) {
                // نجح الحفظ
                hasUnsavedChanges = false;
                Toast.makeText(this, getString(R.string.student_saved), Toast.LENGTH_SHORT).show();
                
                // العودة إلى النشاط الرئيسي
                Intent intent = new Intent(this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
            } else {
                // فشل الحفظ
                Toast.makeText(this, "فشل في حفظ بيانات الطالب", Toast.LENGTH_LONG).show();
            }
            
        } catch (NumberFormatException e) {
            binding.etStudentAge.setError("يرجى إدخال رقم صحيح للعمر");
            binding.etStudentAge.requestFocus();
        } catch (Exception e) {
            Toast.makeText(this, "خطأ في حفظ البيانات: " + e.getMessage(), 
                Toast.LENGTH_LONG).show();
        }
    }
    
    /**
     * التحقق من صحة البيانات المدخلة
     * @param name اسم الطالب
     * @param ageStr عمر الطالب كنص
     * @return true إذا كانت البيانات صحيحة
     */
    private boolean validateInput(String name, String ageStr) {
        boolean isValid = true;
        
        // التحقق من الاسم
        if (TextUtils.isEmpty(name)) {
            binding.etStudentName.setError(getString(R.string.fill_all_fields));
            binding.etStudentName.requestFocus();
            isValid = false;
        } else if (name.length() < 2) {
            binding.etStudentName.setError("يجب أن يكون الاسم أكثر من حرف واحد");
            binding.etStudentName.requestFocus();
            isValid = false;
        } else {
            binding.etStudentName.setError(null);
        }
        
        // التحقق من العمر
        if (TextUtils.isEmpty(ageStr)) {
            binding.etStudentAge.setError(getString(R.string.fill_all_fields));
            if (isValid) {
                binding.etStudentAge.requestFocus();
            }
            isValid = false;
        } else {
            binding.etStudentAge.setError(null);
        }
        
        return isValid;
    }
    
    @Override
    public void onBackPressed() {
        if (hasUnsavedChanges && hasInputData()) {
            showUnsavedChangesDialog();
        } else {
            super.onBackPressed();
        }
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        if (hasUnsavedChanges && hasInputData()) {
            showUnsavedChangesDialog();
            return true;
        } else {
            return super.onSupportNavigateUp();
        }
    }
    
    /**
     * التحقق من وجود بيانات مدخلة
     * @return true إذا كان هناك بيانات
     */
    private boolean hasInputData() {
        String name = binding.etStudentName.getText().toString().trim();
        String age = binding.etStudentAge.getText().toString().trim();
        return !TextUtils.isEmpty(name) || !TextUtils.isEmpty(age);
    }
    
    /**
     * عرض حوار التأكيد للتغييرات غير المحفوظة
     */
    private void showUnsavedChangesDialog() {
        new AlertDialog.Builder(this)
            .setTitle("تغييرات غير محفوظة")
            .setMessage(getString(R.string.unsaved_changes))
            .setPositiveButton("إغلاق بدون حفظ", (dialog, which) -> {
                hasUnsavedChanges = false;
                finish();
            })
            .setNegativeButton("البقاء هنا", (dialog, which) -> {
                dialog.dismiss();
            })
            .setNeutralButton("حفظ والإغلاق", (dialog, which) -> {
                saveStudent();
            })
            .setIcon(android.R.drawable.ic_dialog_alert)
            .show();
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