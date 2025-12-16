package com.example.taskmate.ui.kanban;

import android.content.ClipData;
import android.content.ClipDescription;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.DragEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskmate.R;
import com.example.taskmate.TaskDetailActivity;
import com.example.taskmate.data.Task;
import com.example.taskmate.data.TaskDatabase;
import com.example.taskmate.ui.home.HomeFragment;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class KanbanFragment extends Fragment {

    private RecyclerView rvTodo, rvInProgress, rvDone;
    private KanbanTaskAdapter todoAdapter, inProgressAdapter, doneAdapter;
    private TaskDatabase db;
    private View btnSwitchToList;
    private TextView tvTodoCount, tvProgressCount, tvDoneCount;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_kanban, container, false);

        rvTodo = view.findViewById(R.id.rvTodo);
        rvInProgress = view.findViewById(R.id.rvInProgress);
        rvDone = view.findViewById(R.id.rvDone);
        btnSwitchToList = view.findViewById(R.id.btnSwitchToList);

        tvTodoCount = view.findViewById(R.id.tvTodoCount);
        tvProgressCount = view.findViewById(R.id.tvProgressCount);
        tvDoneCount = view.findViewById(R.id.tvDoneCount);

        db = TaskDatabase.getInstance(requireContext());

        setupRecyclerView(rvTodo, 0);
        setupRecyclerView(rvInProgress, 1);
        setupRecyclerView(rvDone, 2);

        btnSwitchToList.setOnClickListener(v -> {
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.containerMain, new HomeFragment())
                    .commit();
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadTasks();
    }

    private void setupRecyclerView(RecyclerView rv, int status) {
        KanbanTaskAdapter adapter = new KanbanTaskAdapter(task -> {
            Intent intent = new Intent(requireContext(), TaskDetailActivity.class);
            intent.putExtra("TASK_ID", task.id);
            startActivity(intent);
        });

        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        rv.setAdapter(adapter);

        // Assign adapter to member variable
        if (status == 0) todoAdapter = adapter;
        else if (status == 1) inProgressAdapter = adapter;
        else doneAdapter = adapter;

        // Drag and Drop Logic
        rv.setOnDragListener(new DragListener(status));

        // Long click to start drag
        // Note: This is a simplified way. For better UX, use ItemTouchHelper or a long click listener on ViewHolder
    }

    private void loadTasks() {
        List<Task> allTasks = db.taskDao().getAllTasks();

        List<Task> todo = new ArrayList<>();
        List<Task> inProgress = new ArrayList<>();
        List<Task> done = new ArrayList<>();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            todo = allTasks.stream().filter(t -> t.status == 0).collect(Collectors.toList());
            inProgress = allTasks.stream().filter(t -> t.status == 1).collect(Collectors.toList());
            done = allTasks.stream().filter(t -> t.status == 2).collect(Collectors.toList());
        } else {
            for (Task t : allTasks) {
                if (t.status == 0) todo.add(t);
                else if (t.status == 1) inProgress.add(t);
                else if (t.status == 2) done.add(t);
            }
        }

        todoAdapter.setTasks(todo);
        inProgressAdapter.setTasks(inProgress);
        doneAdapter.setTasks(done);

        updateCounts(todo.size(), inProgress.size(), done.size());
    }

    private void updateCounts(int todo, int progress, int done) {
        if (tvTodoCount != null) tvTodoCount.setText(String.valueOf(todo));
        if (tvProgressCount != null) tvProgressCount.setText(String.valueOf(progress));
        if (tvDoneCount != null) tvDoneCount.setText(String.valueOf(done));
    }

    // Inner class for Drag Listener
    class DragListener implements View.OnDragListener {
        private final int targetStatus;

        public DragListener(int status) {
            this.targetStatus = status;
        }

        @Override
        public boolean onDrag(View v, DragEvent event) {
            switch (event.getAction()) {
                case DragEvent.ACTION_DRAG_STARTED:
                    return event.getClipDescription().hasMimeType(ClipDescription.MIMETYPE_TEXT_PLAIN);
                case DragEvent.ACTION_DRAG_ENTERED:
                    v.setBackgroundColor(0xFFE0E0E0); // Highlight
                    return true;
                case DragEvent.ACTION_DRAG_EXITED:
                    v.setBackgroundColor(0x00000000); // Clear highlight
                    return true;
                case DragEvent.ACTION_DROP:
                    v.setBackgroundColor(0x00000000);
                    ClipData.Item item = event.getClipData().getItemAt(0);
                    int taskId = Integer.parseInt(item.getText().toString());

                    // Update database
                    db.taskDao().updateStatus(taskId, targetStatus);
                    if (targetStatus == 2) {
                        db.taskDao().setCompletedWithTime(taskId, true, System.currentTimeMillis());
                    } else {
                        db.taskDao().setCompleted(taskId, false);
                    }

                    // Refresh UI
                    loadTasks();
                    return true;
                case DragEvent.ACTION_DRAG_ENDED:
                    return true;
            }
            return false;
        }
    }
}
