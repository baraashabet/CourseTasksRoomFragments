package com.example.coursetasks.ui;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.coursetasks.R;
import com.example.coursetasks.data.TaskItem;
import com.example.coursetasks.databinding.FragmentTaskFormBinding;
import com.example.coursetasks.util.DateUtils;

public class TaskFormFragment extends Fragment {

    private static final String ARG_TASK_ID = "task_id";

    private FragmentTaskFormBinding binding;
    private TaskViewModel viewModel;
    private String selectedDueDate = DateUtils.todayIso();
    private TaskItem editingTask;
    private boolean formLoaded;

    public static TaskFormFragment newInstance(long taskId) {
        TaskFormFragment fragment = new TaskFormFragment();
        Bundle bundle = new Bundle();
        bundle.putLong(ARG_TASK_ID, taskId);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentTaskFormBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(TaskViewModel.class);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                requireContext(),
                R.array.priority_labels,
                android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.prioritySpinner.setAdapter(adapter);

        binding.dueDateText.setText(selectedDueDate);

        binding.chooseDateButton.setOnClickListener(v -> showDatePicker());
        binding.saveTaskButton.setOnClickListener(v -> saveTask());
        binding.cancelTaskButton.setOnClickListener(v ->
                ((MainActivity) requireActivity()).showTaskList());

        long taskId = getArguments() == null ? 0 : getArguments().getLong(ARG_TASK_ID, 0);
        if (taskId > 0) {
            binding.textFormTitle.setText(R.string.edit_task);
            viewModel.getTaskById(taskId).observe(getViewLifecycleOwner(), task -> {
                if (task != null && !formLoaded) {
                    editingTask = task;
                    fillForm(task);
                    formLoaded = true;
                }
            });
        }
    }

    private void showDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    selectedDueDate = DateUtils.toIso(year, month, dayOfMonth);
                    binding.dueDateText.setText(selectedDueDate);
                },
                DateUtils.yearFromIso(selectedDueDate),
                DateUtils.monthFromIso(selectedDueDate),
                DateUtils.dayFromIso(selectedDueDate));
        dialog.show();
    }

    private void fillForm(TaskItem task) {
        binding.titleEditText.setText(task.title);
        binding.courseEditText.setText(task.courseName);
        binding.detailsEditText.setText(task.details);
        selectedDueDate = task.dueDate;
        binding.dueDateText.setText(selectedDueDate);
        binding.prioritySpinner.setSelection(task.priority - 1);
        binding.completedCheckbox.setChecked(task.completed);
    }

    private void saveTask() {
        String title = binding.titleEditText.getText().toString().trim();
        String course = binding.courseEditText.getText().toString().trim();
        String details = binding.detailsEditText.getText().toString().trim();

        if (title.isEmpty()) {
            binding.titleEditText.setError(getString(R.string.title_required));
            return;
        }

        if (course.isEmpty()) {
            course = "عام";
        }

        TaskItem task = new TaskItem(
                title,
                course,
                details,
                selectedDueDate,
                binding.prioritySpinner.getSelectedItemPosition() + 1,
                binding.completedCheckbox.isChecked(),
                editingTask == null ? System.currentTimeMillis() : editingTask.createdAt);

        if (editingTask == null) {
            viewModel.insert(task);
        } else {
            task.id = editingTask.id;
            viewModel.update(task);
        }

        Toast.makeText(requireContext(), R.string.saved_successfully, Toast.LENGTH_SHORT).show();
        ((MainActivity) requireActivity()).showTaskList();
    }
}
