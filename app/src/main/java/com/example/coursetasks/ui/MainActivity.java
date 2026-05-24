package com.example.coursetasks.ui;

import android.os.Bundle;
import android.widget.FrameLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.coursetasks.R;
import com.example.coursetasks.databinding.ActivityMainBinding;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        applySystemBarSpacing();

        binding.addTaskButton.setOnClickListener(view -> showTaskForm(0));

        if (savedInstanceState == null) {
            showTaskList();
        }
    }

    public void showTaskList() {
        binding.addTaskButton.show();
        replaceFragment(new TaskListFragment());
    }

    public void showTaskForm(long taskId) {
        binding.addTaskButton.hide();
        replaceFragment(TaskFormFragment.newInstance(taskId));
    }

    @Override
    public void onBackPressed() {
        Fragment fragment = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
        if (fragment instanceof TaskFormFragment) {
            showTaskList();
        } else {
            super.onBackPressed();
        }
    }

    private void replaceFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }

    private void applySystemBarSpacing() {
        FrameLayout.LayoutParams fabParams =
                (FrameLayout.LayoutParams) binding.addTaskButton.getLayoutParams();
        int fabBaseBottomMargin = fabParams.bottomMargin;

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootLayout, (view, windowInsets) -> {
            Insets systemBars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());

            FrameLayout.LayoutParams updatedFabParams =
                    (FrameLayout.LayoutParams) binding.addTaskButton.getLayoutParams();
            updatedFabParams.bottomMargin = fabBaseBottomMargin + systemBars.bottom;
            binding.addTaskButton.setLayoutParams(updatedFabParams);

            return windowInsets;
        });
        ViewCompat.requestApplyInsets(binding.rootLayout);
    }
}
