package com.example.projectmanager;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projectmanager.data.AppDatabase;
import com.example.projectmanager.model.Task;
import com.example.projectmanager.ui.TaskAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TaskListActivity extends AppCompatActivity implements TaskAdapter.OnTaskClickListener {
    private long projectId;
    private TaskAdapter adapter;
    private AppDatabase db;
    private final SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_task_list);
        projectId = getIntent().getLongExtra("projectId", -1);
        String projectName = getIntent().getStringExtra("projectName");
        setTitle(projectName);

        db = AppDatabase.getInstance(this);
        RecyclerView recycler = findViewById(R.id.recycler_tasks);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new TaskAdapter(this);
        recycler.setAdapter(adapter);
        loadTasks();

        FloatingActionButton fab = findViewById(R.id.fab_add_task);
        fab.setOnClickListener(v -> showAddTaskDialog());
    }

    private void loadTasks() {
        List<Task> tasks = db.taskDao().getTasksForProject(projectId);
        adapter.setTasks(tasks);
    }

    private void showAddTaskDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_task, null);
        EditText titleEt = view.findViewById(R.id.edit_task_title);
        EditText descEt = view.findViewById(R.id.edit_task_description);
        EditText dueEt = view.findViewById(R.id.edit_task_due);
        Spinner spinner = view.findViewById(R.id.spinner_status);
        ArrayAdapter<CharSequence> statusAdapter = ArrayAdapter.createFromResource(this, R.array.statuses, android.R.layout.simple_spinner_item);
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(statusAdapter);

        new AlertDialog.Builder(this)
                .setTitle(R.string.add_task)
                .setView(view)
                .setPositiveButton(R.string.add, (d, which) -> {
                    String title = titleEt.getText().toString().trim();
                    if (title.isEmpty()) {
                        Toast.makeText(this, R.string.enter_task_title, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String desc = descEt.getText().toString().trim();
                    String dueStr = dueEt.getText().toString().trim();
                    long dueMillis = System.currentTimeMillis();
                    try {
                        Date date = fmt.parse(dueStr);
                        if (date != null) dueMillis = date.getTime();
                    } catch (ParseException ignored) {}
                    String status = spinner.getSelectedItem().toString();
                    db.taskDao().insert(new Task(projectId, title, desc, dueMillis, status));
                    loadTasks();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
    @Override
    public void onTaskClick(Task task) {
        ArrayAdapter<CharSequence> statusAdapter =
                ArrayAdapter.createFromResource(this, R.array.statuses,
                        android.R.layout.simple_list_item_single_choice);
        int checked = statusAdapter.getPosition(task.getStatus());
        new AlertDialog.Builder(this)
                .setTitle(R.string.add_task)
                .setSingleChoiceItems(statusAdapter, checked, (dlg, which) -> {
                    String newStatus = statusAdapter.getItem(which).toString();
                    task.setStatus(newStatus);
                    db.taskDao().update(task);
                    loadTasks();
                    dlg.dismiss();
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }
    private int getStatusIndex(String status) {
        return ArrayAdapter.createFromResource(this, R.array.statuses,
                android.R.layout.simple_list_item_1).getPosition(status);
    }
}
