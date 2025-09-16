package com.example.projectmanager; 

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projectmanager.data.AppDatabase;
import com.example.projectmanager.model.Project;
import com.example.projectmanager.ui.ProjectAdapter;
import com.google.android.material.floatingactionbutton.FloatingActionButton;



public class MainActivity extends AppCompatActivity implements ProjectAdapter.OnProjectClickListener {
    private ProjectAdapter adapter;
    private AppDatabase db;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        db = AppDatabase.getInstance(this);

        RecyclerView recycler = findViewById(R.id.recycler_projects);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProjectAdapter(this);
        recycler.setAdapter(adapter);
        loadProjects();

        FloatingActionButton fab = findViewById(R.id.fab_add_project);
        fab.setOnClickListener(v -> showAddProjectDialog());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void loadProjects() {
        adapter.setProjects(db.projectDao().getAll());
    }

    private void showAddProjectDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_project, null);
        EditText edit = view.findViewById(R.id.edit_project_name);
        new AlertDialog.Builder(this)
                .setTitle(R.string.add_project)
                .setView(view)
                .setPositiveButton(R.string.add, (d, which) -> {
                    String name = edit.getText().toString().trim();
                    if (!name.isEmpty()) {
                        db.projectDao().insert(new Project(name));
                        loadProjects();
                    } else {
                        Toast.makeText(this, R.string.enter_project_name, Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    @Override
    public void onProjectClick(Project project) {
        Intent intent = new Intent(this, TaskListActivity.class);
        intent.putExtra("projectId", project.getId());
        intent.putExtra("projectName", project.getName());
        startActivity(intent);
    }
}
