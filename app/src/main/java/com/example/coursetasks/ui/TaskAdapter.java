package com.example.coursetasks.ui;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.coursetasks.R;
import com.example.coursetasks.data.TaskItem;
import com.example.coursetasks.databinding.ItemTaskBinding;
import com.example.coursetasks.util.DateUtils;

public class TaskAdapter extends ListAdapter<TaskItem, TaskAdapter.TaskViewHolder> {

    private final TaskActionListener listener;

    public TaskAdapter(TaskActionListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return TaskViewHolder.create(parent);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        TaskItem task = getItem(position);
        holder.bind(task, listener);
    }

    public interface TaskActionListener {
        void onEdit(TaskItem task);

        void onDelete(TaskItem task);

        void onCompletionChanged(TaskItem task, boolean completed);
    }

    static class TaskViewHolder extends RecyclerView.ViewHolder {

        private final ItemTaskBinding binding;

        public TaskViewHolder(ItemTaskBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(TaskItem task, TaskActionListener listener) {
            binding.taskTitle.setText(task.title);
            binding.taskCourse.setText(task.courseName);
            binding.taskDetails.setText(task.details);
            binding.taskDueDate.setText(DateUtils.displayDueDate(task.dueDate));
            binding.taskPriority.setText(getPriorityText(task.priority));
            binding.taskPriority.setBackgroundResource(getPriorityBackground(task));
            setCompletedStyle(task.completed);

            int flags = binding.taskTitle.getPaintFlags();
            if (task.completed) {
                binding.taskTitle.setPaintFlags(flags | Paint.STRIKE_THRU_TEXT_FLAG);
            } else {
                binding.taskTitle.setPaintFlags(flags & ~Paint.STRIKE_THRU_TEXT_FLAG);
            }

            binding.taskCompletedCheckbox.setOnCheckedChangeListener(null);
            binding.taskCompletedCheckbox.setChecked(task.completed);
            binding.taskCompletedCheckbox.setOnCheckedChangeListener((buttonView, isChecked) ->
                    listener.onCompletionChanged(task, isChecked));

            binding.getRoot().setOnClickListener(v -> listener.onEdit(task));
            binding.editTaskButton.setOnClickListener(v -> listener.onEdit(task));
            binding.deleteTaskButton.setOnClickListener(v -> listener.onDelete(task));
        }

        private void setCompletedStyle(boolean completed) {
            if (completed) {
                binding.getRoot().setCardBackgroundColor(
                        ContextCompat.getColor(binding.getRoot().getContext(), R.color.completed));
                binding.getRoot().setStrokeColor(
                        ContextCompat.getColor(binding.getRoot().getContext(), R.color.primary));
                binding.taskTitle.setAlpha(0.65f);
                binding.taskCourse.setAlpha(0.65f);
                binding.taskDetails.setAlpha(0.65f);
                binding.taskDueDate.setAlpha(0.65f);
            } else {
                binding.getRoot().setCardBackgroundColor(
                        ContextCompat.getColor(binding.getRoot().getContext(), R.color.surface));
                binding.getRoot().setStrokeColor(
                        ContextCompat.getColor(binding.getRoot().getContext(), R.color.border));
                binding.taskTitle.setAlpha(1f);
                binding.taskCourse.setAlpha(1f);
                binding.taskDetails.setAlpha(1f);
                binding.taskDueDate.setAlpha(1f);
            }
        }

        private String getPriorityText(int priority) {
            if (priority == 3) {
                return "عالية";
            } else if (priority == 2) {
                return "متوسطة";
            } else {
                return "منخفضة";
            }
        }

        private int getPriorityBackground(TaskItem task) {
            if (task.completed) {
                return R.drawable.bg_chip_completed;
            } else if (task.priority == 3) {
                return R.drawable.bg_chip_high;
            } else if (task.priority == 2) {
                return R.drawable.bg_chip_medium;
            } else {
                return R.drawable.bg_chip_low;
            }
        }

        static TaskViewHolder create(ViewGroup parent) {
            LayoutInflater layoutInflater = LayoutInflater.from(parent.getContext());
            ItemTaskBinding binding = ItemTaskBinding.inflate(layoutInflater, parent, false);
            return new TaskViewHolder(binding);
        }
    }

    private static final DiffUtil.ItemCallback<TaskItem> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<TaskItem>() {
                @Override
                public boolean areItemsTheSame(@NonNull TaskItem oldItem, @NonNull TaskItem newItem) {
                    return oldItem.id == newItem.id;
                }

                @Override
                public boolean areContentsTheSame(@NonNull TaskItem oldItem, @NonNull TaskItem newItem) {
                    return oldItem.title.equals(newItem.title)
                            && oldItem.courseName.equals(newItem.courseName)
                            && oldItem.details.equals(newItem.details)
                            && oldItem.dueDate.equals(newItem.dueDate)
                            && oldItem.priority == newItem.priority
                            && oldItem.completed == newItem.completed;
                }
            };
}
