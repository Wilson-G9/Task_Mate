package com.example.taskmate.ui.home;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskmate.R;
import com.example.taskmate.data.Task;
import com.example.taskmate.data.TaskDatabase;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

public class TaskTodayAdapter extends RecyclerView.Adapter<TaskTodayAdapter.VH> {

    public interface OnDataChanged {
        void reload();
    }

    private final TaskDatabase db;
    private final OnDataChanged callback;
    private final List<Task> tasks = new ArrayList<>();
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    public TaskTodayAdapter(TaskDatabase db, OnDataChanged callback) {
        this.db = db;
        this.callback = callback;
    }

    public void setTasks(List<Task> newTasks) {
        tasks.clear();
        if (newTasks != null) tasks.addAll(newTasks);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_task_today, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Task t = tasks.get(position);

        h.tvTitle.setText(t.title);

        if (t.dueDateMillis != null) {
            h.tvDue.setText(sdf.format(t.dueDateMillis));
            h.tvDue.setVisibility(View.VISIBLE);
        } else {
            h.tvDue.setVisibility(View.GONE);
        }

        // quan trọng: tránh trigger lại listener do recycle
        h.cbDone.setOnCheckedChangeListener(null);
        h.cbDone.setChecked(t.isCompleted);

        h.cbDone.setOnCheckedChangeListener((buttonView, isChecked) -> {
            Executors.newSingleThreadExecutor().execute(() -> {
                Long time = isChecked ? System.currentTimeMillis() : null;

                db.taskDao().setCompletedWithTime(t.id, isChecked, time);

                // cập nhật object cho đúng trạng thái
                t.isCompleted = isChecked;
                t.completedAtMillis = time;

                buttonView.post(callback::reload);
            });
        });

    }

    @Override
    public int getItemCount() {
        return tasks.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        CheckBox cbDone;
        TextView tvTitle, tvDue;

        VH(@NonNull View itemView) {
            super(itemView);
            cbDone = itemView.findViewById(R.id.cbDone);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDue = itemView.findViewById(R.id.tvDue);
        }
    }
}
