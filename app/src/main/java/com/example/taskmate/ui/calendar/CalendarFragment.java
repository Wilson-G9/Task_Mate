package com.example.taskmate.ui.calendar;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CalendarView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.taskmate.R;
import com.example.taskmate.data.Task;
import com.example.taskmate.data.TaskDatabase;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class CalendarFragment extends Fragment {

    private CalendarView calendarView;
    private TextView tvTasksForDay;

    public CalendarFragment() {}

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_calendar, container, false);

        calendarView = view.findViewById(R.id.calendarView);
        tvTasksForDay = view.findViewById(R.id.tvTasksForDay);

        calendarView.setOnDateChangeListener((view1, year, month, dayOfMonth) -> {
            Calendar cal = Calendar.getInstance();
            cal.set(year, month, dayOfMonth, 0, 0, 0);
            cal.set(Calendar.MILLISECOND, 0);
            long start = cal.getTimeInMillis();

            cal.add(Calendar.DAY_OF_MONTH, 1);
            long end = cal.getTimeInMillis() - 1;

            loadTasksForDay(start, end, year, month, dayOfMonth);
        });

        // load hôm nay lần đầu
        Calendar today = Calendar.getInstance();
        Calendar start = (Calendar) today.clone();
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);
        long s = start.getTimeInMillis();

        Calendar end = (Calendar) start.clone();
        end.add(Calendar.DAY_OF_MONTH, 1);
        long e = end.getTimeInMillis() - 1;

        loadTasksForDay(s, e, today.get(Calendar.YEAR),
                today.get(Calendar.MONTH),
                today.get(Calendar.DAY_OF_MONTH));

        return view;
    }

    private void loadTasksForDay(long start, long end,
                                 int year, int month, int day) {

        TaskDatabase db = TaskDatabase.getInstance(requireContext());
        List<Task> tasks = db.taskDao().getTasksForDay(start, end);

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        Calendar c = Calendar.getInstance();
        c.set(year, month, day);
        String dateStr = sdf.format(c.getTime());

        if (tasks.isEmpty()) {
            tvTasksForDay.setText("No tasks on " + dateStr);
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("Tasks on ").append(dateStr).append(":\n");
            for (Task t : tasks) {
                sb.append("• ").append(t.title);
                if (t.isCompleted) sb.append(" (done)");
                sb.append("\n");
            }
            tvTasksForDay.setText(sb.toString());
        }
    }
}
