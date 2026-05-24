package com.example.coursetasks.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.coursetasks.R;
import com.example.coursetasks.data.TaskItem;
import com.example.coursetasks.databinding.FragmentTaskListBinding;

public class TaskListFragment extends Fragment {

    private FragmentTaskListBinding binding;
    private TaskViewModel viewModel;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentTaskListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(TaskViewModel.class);

        TaskAdapter adapter = new TaskAdapter(new TaskAdapter.TaskActionListener() {
            @Override
            public void onEdit(TaskItem task) {
                ((MainActivity) requireActivity()).showTaskForm(task.id);
            }

            @Override
            public void onDelete(TaskItem task) {
                viewModel.delete(task);
                Toast.makeText(requireContext(), R.string.deleted, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onCompletionChanged(TaskItem task, boolean completed) {
                viewModel.setCompleted(task.id, completed);
            }
        });

        binding.tasksRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.tasksRecyclerView.setAdapter(adapter);

        viewModel.getVisibleTasks().observe(getViewLifecycleOwner(), tasks -> {
            adapter.submitList(tasks);

            int count = tasks == null ? 0 : tasks.size();
            binding.taskCounterText.setText(count + " مهمة");

            if (count == 0) {
                binding.emptyState.setVisibility(View.VISIBLE);
                binding.tasksRecyclerView.setVisibility(View.GONE);
            } else {
                binding.emptyState.setVisibility(View.GONE);
                binding.tasksRecyclerView.setVisibility(View.VISIBLE);
            }
        });

        binding.buttonAll.setOnClickListener(v -> viewModel.setFilter("all"));
        binding.buttonActive.setOnClickListener(v -> viewModel.setFilter("active"));
        binding.buttonCompleted.setOnClickListener(v -> viewModel.setFilter("completed"));

        binding.searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setSearch(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }
}
