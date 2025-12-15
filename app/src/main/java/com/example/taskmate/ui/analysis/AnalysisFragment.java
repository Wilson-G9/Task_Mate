package com.example.taskmate.ui.analysis;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;

import com.example.taskmate.R;
import com.example.taskmate.data.TaskDatabase;
import com.example.taskmate.data.TaskStats;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.Calendar;

public class AnalysisFragment extends Fragment {

    private TextView tvTotalTasks, tvCompleted, tvOverdue;
    private ChipGroup chipGroup;
    private Chip chipToday, chipWeek, chipMonth;

    private LiveData<TaskStats> currentLive;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_analysis, container, false);

        tvTotalTasks = v.findViewById(R.id.tvTotalTasks);
        tvCompleted  = v.findViewById(R.id.tvCompleted);
        tvOverdue    = v.findViewById(R.id.tvOverdue);

        chipGroup = v.findViewById(R.id.chipGroupRange);
        chipToday = v.findViewById(R.id.chipToday);
        chipWeek  = v.findViewById(R.id.chipWeek);
        chipMonth = v.findViewById(R.id.chipMonth);

        applyRangeAndObserve(getSelectedRange());

        chipGroup.setOnCheckedChangeListener((group, checkedId) -> {
            applyRangeAndObserve(getSelectedRange());
        });

        return v;
    }

    private enum Range { TODAY, WEEK, MONTH }

    private Range getSelectedRange() {
        int id = chipGroup.getCheckedChipId();
        if (id == R.id.chipToday) return Range.TODAY;
        if (id == R.id.chipMonth) return Range.MONTH;
        return Range.WEEK; // default
    }

    private void applyRangeAndObserve(Range range) {
        TaskDatabase db = TaskDatabase.getInstance(requireContext());

        long now = System.currentTimeMillis();
        long[] se = computeStartEnd(range);
        long start = se[0];
        long end = se[1];

        if (currentLive != null) currentLive.removeObservers(getViewLifecycleOwner());

        currentLive = db.taskDao().observeStatsInRange(start, end, now);
        currentLive.observe(getViewLifecycleOwner(), stats -> {
            if (stats == null) return;

            tvTotalTasks.setText(String.valueOf(stats.total));
            tvOverdue.setText(String.valueOf(stats.overdue));

            int total = stats.total;
            int done = stats.done;
            int percent = (total == 0) ? 0 : (done * 100 / total);
            tvCompleted.setText(done + " (" + percent + "%)");
        });
    }

    private long[] computeStartEnd(Range range) {
        Calendar c = Calendar.getInstance();

        // start
        Calendar start = (Calendar) c.clone();
        // end
        Calendar end = (Calendar) c.clone();

        if (range == Range.TODAY) {
            setStartOfDay(start);
            setEndOfDay(end);
        } else if (range == Range.WEEK) {
            start.setFirstDayOfWeek(Calendar.MONDAY);
            start.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);
            setStartOfDay(start);

            end = (Calendar) start.clone();
            end.add(Calendar.DAY_OF_MONTH, 6);
            setEndOfDay(end);
        } else { // MONTH
            start.set(Calendar.DAY_OF_MONTH, 1);
            setStartOfDay(start);

            end.set(Calendar.DAY_OF_MONTH, end.getActualMaximum(Calendar.DAY_OF_MONTH));
            setEndOfDay(end);
        }

        return new long[]{start.getTimeInMillis(), end.getTimeInMillis()};
    }

    private void setStartOfDay(Calendar cal) {
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
    }

    private void setEndOfDay(Calendar cal) {
        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        cal.set(Calendar.MILLISECOND, 999);
    }
}
