package com.example.taskmate.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.taskmate.R;
import com.example.taskmate.data.Task;
import com.example.taskmate.data.TaskDatabase;
import com.example.taskmate.ui.kanban.KanbanFragment;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class HomeFragment extends Fragment {

    private TextView tvTodaySummary, tvTodayCount, tvUpcomingCount, tvCompletedCount, tvEmptyList;
    private RecyclerView rvTodayTasks;
    private TaskTodayAdapter adapter;
    private TaskDatabase db;
    private View btnSwitchToBoard;

    public HomeFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_home, container, false);

        tvTodaySummary = view.findViewById(R.id.tvTodaySummary);
        tvTodayCount = view.findViewById(R.id.tvTodayCount);
        tvUpcomingCount = view.findViewById(R.id.tvUpcomingCount);
        tvCompletedCount = view.findViewById(R.id.tvCompletedCount);
        tvEmptyList = view.findViewById(R.id.tvEmptyList);
        rvTodayTasks = view.findViewById(R.id.rvTodayTasks);
        btnSwitchToBoard = view.findViewById(R.id.btnSwitchToBoard);

        db = TaskDatabase.getInstance(requireContext());

        adapter = new TaskTodayAdapter(db, this::loadStatsAndList);
        rvTodayTasks.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvTodayTasks.setAdapter(adapter);

        btnSwitchToBoard.setOnClickListener(v -> {
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.containerMain, new KanbanFragment())
                    .addToBackStack(null)
                    .commit();
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadStatsAndList();
    }

    private void loadStatsAndList() {
        List<Task> tasks = db.taskDao().getAllTasks();

        int todayCount = 0;
        int upcomingCount = 0;
        int doneTodayCount = 0;

        // phạm vi "hôm nay"
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long todayStart = cal.getTimeInMillis();

        cal.add(Calendar.DAY_OF_MONTH, 1);
        long todayEnd = cal.getTimeInMillis() - 1;

        List<Task> todayTasks = new ArrayList<>();

        for (Task t : tasks) {

            // ✅ Done hôm nay dựa theo thời điểm hoàn thành
            if (t.isCompleted && t.completedAtMillis != null) {
                long c = t.completedAtMillis;
                if (c >= todayStart && c <= todayEnd) {
                    doneTodayCount++;
                }
            }

            if (t.dueDateMillis == null) continue;
            long d = t.dueDateMillis;

            // ✅ Today tasks: chỉ lấy task CHƯA done và due trong hôm nay
            if (d >= todayStart && d <= todayEnd) {
                if (!t.isCompleted) {
                    todayCount++;
                    todayTasks.add(t);
                }
            }
            // ✅ Upcoming: chỉ đếm task CHƯA done và due sau hôm nay
            else if (d > todayEnd) {
                if (!t.isCompleted) {
                    upcomingCount++;
                }
            }
        }

        tvTodaySummary.setText("Today • " + todayCount + " tasks");
        tvTodayCount.setText(String.valueOf(todayCount));
        tvUpcomingCount.setText(String.valueOf(upcomingCount));
        tvCompletedCount.setText(String.valueOf(doneTodayCount));

        if (todayTasks.isEmpty()) {
            tvEmptyList.setText("You have no tasks for today.");
            tvEmptyList.setVisibility(View.VISIBLE);
        } else {
            tvEmptyList.setVisibility(View.GONE);
        }

        adapter.setTasks(todayTasks);
    }
}
