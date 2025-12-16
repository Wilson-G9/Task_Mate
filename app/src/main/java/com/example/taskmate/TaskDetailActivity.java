package com.example.taskmate;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.example.taskmate.data.Task;
import com.example.taskmate.data.TaskDatabase;
import com.google.android.material.appbar.MaterialToolbar;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class TaskDetailActivity extends AppCompatActivity {

    private EditText edtTaskTitle, edtNote;
    private TextView tvDueDate, tvReminder;

    private final Calendar dueCal = Calendar.getInstance();
    private final Calendar remCal = Calendar.getInstance();

    private final SimpleDateFormat sdfDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private final SimpleDateFormat sdfDateTime = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    // Attachment
    private ActivityResultLauncher<String[]> openDocLauncher;
    private ActivityResultLauncher<Uri> takePictureLauncher;
    private Uri pendingCameraUri;

    private static final String HINT_TITLE = "What do you want to do?";

    private int existingTaskId = -1;
    private Task existingTask;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_detail);

        bindViews();
        setupToolbar();
        setupPickers();
        setupTitleHint();
        setupAttachment();
        setupActions();

        // Check for existing task
        if (getIntent().hasExtra("TASK_ID")) {
            existingTaskId = getIntent().getIntExtra("TASK_ID", -1);
            loadTask(existingTaskId);
        }
    }

    private void loadTask(int taskId) {
        TaskDatabase db = TaskDatabase.getInstance(getApplicationContext());
        existingTask = db.taskDao().getTaskById(taskId);

        if (existingTask != null) {
            edtTaskTitle.setText(existingTask.title);
            if (existingTask.notes != null) edtNote.setText(existingTask.notes);

            if (existingTask.dueDateMillis != null) {
                dueCal.setTimeInMillis(existingTask.dueDateMillis);
                tvDueDate.setText(sdfDate.format(dueCal.getTime()));
            }

            if (existingTask.reminderMillis != null) {
                remCal.setTimeInMillis(existingTask.reminderMillis);
                tvReminder.setText(sdfDateTime.format(remCal.getTime()));
            }

            if (getSupportActionBar() != null) getSupportActionBar().setTitle("Edit Task");
        }
    }

    private void bindViews() {
        edtTaskTitle = findViewById(R.id.edtTaskTitle);
        edtNote = findViewById(R.id.edtNote);
        tvDueDate = findViewById(R.id.tvDueDate);
        tvReminder = findViewById(R.id.tvReminder);
    }

    private void setupToolbar() {
        MaterialToolbar toolbar = findViewById(R.id.toolbarTask);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setTitle("Add Task");
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }

    private void setupPickers() {
        // Due date mặc định = hôm nay
        tvDueDate.setText(sdfDate.format(dueCal.getTime()));

        findViewById(R.id.rowDueDate).setOnClickListener(v -> pickDate(tvDueDate, dueCal));
        findViewById(R.id.rowReminder).setOnClickListener(v -> pickDateTime(tvReminder, remCal));
    }

    private void setupTitleHint() {
        edtTaskTitle.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) {
                edtTaskTitle.setHint("");
            } else if (edtTaskTitle.getText().toString().trim().isEmpty()) {
                edtTaskTitle.setHint(HINT_TITLE);
            }
        });
    }

    private void setupActions() {
        findViewById(R.id.btnSaveTask).setOnClickListener(v -> saveTask());
        findViewById(R.id.btnDeleteTask).setOnClickListener(v -> deleteTask());
    }

    private void deleteTask() {
        if (existingTask != null) {
            new AlertDialog.Builder(this)
                    .setTitle("Delete Task")
                    .setMessage("Are you sure you want to delete this task?")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        TaskDatabase.getInstance(getApplicationContext()).taskDao().deleteTask(existingTask.id);
                        Toast.makeText(this, "Task deleted", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        } else {
            finish();
        }
    }

    // =================== ATTACHMENT (AlertDialog.setItems) ===================

    private void setupAttachment() {
        initAttachmentLaunchers();

        LinearLayout rowAddAttachment = findViewById(R.id.rowAddAttachment);
        rowAddAttachment.setOnClickListener(v -> showAttachDialog());
    }

    private void initAttachmentLaunchers() {
        // Chọn tệp
        openDocLauncher = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {
                    if (uri == null) return;

                    // giữ quyền đọc lâu dài (nếu hệ thống cho phép)
                    try {
                        getContentResolver().takePersistableUriPermission(
                                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                        );
                    } catch (SecurityException ignored) {}

                    Toast.makeText(this, "Đã chọn: " + getFileName(uri), Toast.LENGTH_SHORT).show();
                    // TODO: lưu uri.toString() vào DB nếu bạn muốn
                }
        );

        // Chụp ảnh
        takePictureLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                success -> {
                    if (Boolean.TRUE.equals(success) && pendingCameraUri != null) {
                        Toast.makeText(this, "Đã chụp ảnh!", Toast.LENGTH_SHORT).show();
                        // TODO: lưu pendingCameraUri.toString() vào DB nếu bạn muốn
                    }
                }
        );
    }

    private void showAttachDialog() {
        String[] items = {"Chọn tệp từ máy", "Chụp ảnh bằng camera"};

        new AlertDialog.Builder(this)
                .setTitle("Thêm tệp")
                .setItems(items, (dialog, which) -> {
                    if (which == 0) {
                        openDocLauncher.launch(new String[]{"*/*"});
                    } else {
                        pendingCameraUri = createImageUri();
                        takePictureLauncher.launch(pendingCameraUri);
                    }
                })
                .show();
    }

    private Uri createImageUri() {
        File dir = new File(getCacheDir(), "images");
        if (!dir.exists()) dir.mkdirs();

        File file = new File(dir, "IMG_" + System.currentTimeMillis() + ".jpg");
        return FileProvider.getUriForFile(
                this,
                getPackageName() + ".fileprovider",
                file
        );
    }

    private String getFileName(Uri uri) {
        String name = "file";
        Cursor c = getContentResolver().query(uri, null, null, null, null);
        if (c != null) {
            int idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
            if (c.moveToFirst() && idx >= 0) name = c.getString(idx);
            c.close();
        }
        return name;
    }

    // =================== SAVE TASK ===================

    private void saveTask() {
        String title = edtTaskTitle.getText().toString().trim();
        if (title.isEmpty()) {
            edtTaskTitle.setError("Title is required");
            return;
        }

        Task task;
        if (existingTask != null) {
            task = existingTask;
        } else {
            task = new Task();
            task.status = 0; // Default to Todo
            task.isCompleted = false;
        }

        task.title = title;

        String notes = edtNote.getText().toString().trim();
        task.notes = notes.isEmpty() ? null : notes;

        task.dueDateMillis = dueCal.getTimeInMillis();
        task.reminderMillis = "None".contentEquals(tvReminder.getText()) ? null : remCal.getTimeInMillis();

        if (existingTask != null) {
            TaskDatabase.getInstance(getApplicationContext()).taskDao().update(task);
        } else {
            TaskDatabase.getInstance(getApplicationContext()).taskDao().insert(task);
        }

        Toast.makeText(this, "Task saved", Toast.LENGTH_SHORT).show();
        finish();
    }

    // =================== PICKERS ===================

    private void pickDate(TextView target, Calendar cal) {
        new DatePickerDialog(
                this,
                (view, y, m, d) -> {
                    cal.set(y, m, d);
                    target.setText(sdfDate.format(cal.getTime()));
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void pickDateTime(TextView target, Calendar cal) {
        new DatePickerDialog(
                this,
                (view, y, m, d) -> {
                    cal.set(Calendar.YEAR, y);
                    cal.set(Calendar.MONTH, m);
                    cal.set(Calendar.DAY_OF_MONTH, d);

                    new TimePickerDialog(
                            this,
                            (timeView, hh, mm) -> {
                                cal.set(Calendar.HOUR_OF_DAY, hh);
                                cal.set(Calendar.MINUTE, mm);
                                target.setText(sdfDateTime.format(cal.getTime()));
                            },
                            cal.get(Calendar.HOUR_OF_DAY),
                            cal.get(Calendar.MINUTE),
                            true
                    ).show();
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        ).show();
    }
}
