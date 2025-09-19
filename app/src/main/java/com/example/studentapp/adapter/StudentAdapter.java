package com.example.studentapp.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentapp.R;
import com.example.studentapp.database.DBHelper;
import com.example.studentapp.databinding.ItemStudentBinding;
import com.example.studentapp.model.Student;

import java.util.ArrayList;

/**
 * محول RecyclerView لعرض قائمة الطلاب
 * يستخدم ViewBinding للوصول إلى عناصر الواجهة
 */
public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {
    
    private ArrayList<Student> studentList;
    private Context context;
    private OnStudentDeletedListener onStudentDeletedListener;
    
    /**
     * واجهة للتعامل مع حذف الطلاب
     */
    public interface OnStudentDeletedListener {
        void onStudentDeleted();
    }
    
    /**
     * Constructor لإنشاء المحول
     * @param context السياق الحالي
     * @param studentList قائمة الطلاب
     */
    public StudentAdapter(Context context, ArrayList<Student> studentList) {
        this.context = context;
        this.studentList = studentList;
    }
    
    /**
     * تعيين مستمع حذف الطلاب
     * @param listener المستمع
     */
    public void setOnStudentDeletedListener(OnStudentDeletedListener listener) {
        this.onStudentDeletedListener = listener;
    }
    
    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemStudentBinding binding = ItemStudentBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false);
        return new StudentViewHolder(binding);
    }
    
    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student student = studentList.get(position);
        holder.bind(student);
    }
    
    @Override
    public int getItemCount() {
        return studentList != null ? studentList.size() : 0;
    }
    
    /**
     * تحديث قائمة الطلاب
     * @param newStudentList القائمة الجديدة
     */
    public void updateStudentList(ArrayList<Student> newStudentList) {
        this.studentList = newStudentList;
        notifyDataSetChanged();
    }
    
    /**
     * كلاس ViewHolder لعرض بيانات طالب واحد
     */
    public class StudentViewHolder extends RecyclerView.ViewHolder {
        
        private ItemStudentBinding binding;
        
        public StudentViewHolder(@NonNull ItemStudentBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
        
        /**
         * ربط بيانات الطالب بعناصر الواجهة
         * @param student بيانات الطالب
         */
        public void bind(Student student) {
            // عرض اسم الطالب
            binding.tvStudentName.setText(student.getName());
            
            // عرض عمر الطالب
            binding.tvStudentAge.setText(String.valueOf(student.getAge()));
            
            // إعداد النقر على العنصر بأكمله
            binding.getRoot().setOnClickListener(v -> {
                // يمكن إضافة وظائف إضافية هنا مثل عرض تفاصيل الطالب
                Toast.makeText(context, 
                    "الطالب: " + student.getName() + "\nالعمر: " + student.getAge() + " سنة", 
                    Toast.LENGTH_SHORT).show();
            });
            
            // إعداد زر الحذف
            binding.btnDeleteStudent.setOnClickListener(v -> {
                showDeleteConfirmationDialog(student);
            });
        }
        
        /**
         * عرض حوار تأكيد الحذف
         * @param student الطالب المراد حذفه
         */
        private void showDeleteConfirmationDialog(Student student) {
            new AlertDialog.Builder(context)
                .setTitle(context.getString(R.string.confirm_delete))
                .setMessage("هل أنت متأكد من حذف الطالب \"" + student.getName() + "\"؟")
                .setPositiveButton("حذف", (dialog, which) -> {
                    deleteStudent(student);
                })
                .setNegativeButton("إلغاء", (dialog, which) -> {
                    dialog.dismiss();
                })
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show();
        }
        
        /**
         * حذف الطالب من قاعدة البيانات وتحديث القائمة
         * @param student الطالب المراد حذفه
         */
        private void deleteStudent(Student student) {
            DBHelper dbHelper = new DBHelper(context);
            
            try {
                int deletedRows = dbHelper.deleteStudent(student.getId());
                
                if (deletedRows > 0) {
                    // إزالة الطالب من القائمة
                    int position = getAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        studentList.remove(position);
                        notifyItemRemoved(position);
                        notifyItemRangeChanged(position, studentList.size());
                    }
                    
                    // عرض رسالة نجاح
                    Toast.makeText(context, 
                        context.getString(R.string.student_deleted), 
                        Toast.LENGTH_SHORT).show();
                    
                    // إشعار المستمع بالحذف
                    if (onStudentDeletedListener != null) {
                        onStudentDeletedListener.onStudentDeleted();
                    }
                } else {
                    Toast.makeText(context, 
                        "فشل في حذف الطالب", 
                        Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(context, 
                    "خطأ في حذف الطالب: " + e.getMessage(), 
                    Toast.LENGTH_LONG).show();
            }
        }
    }
}