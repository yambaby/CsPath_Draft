package com.example.cs_path_draft;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cs_path_draft.models.Internship;
import com.example.cs_path_draft.models.MatchResult;
import com.example.cs_path_draft.models.Student;
import com.example.cs_path_draft.modes.InternshipMatchingMode;
import com.example.cs_path_draft.repositories.InternshipRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class InternshipSelectionActivity extends AppCompatActivity {

    private Student student;
    private Internship selectedInternship;

    private InternshipSelectionAdapter adapter;

    private EditText etSearch;
    private TextView tvCount;
    private TextView tvEmpty;
    private Button btnCheckCompatibility;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_internship_selection);

        initializeViews();

        Button backButton = findViewById(R.id.btnBack);

        backButton.setOnClickListener(v -> finish());

        // STEP 1: Receive the validated student profile
        String name = getIntent().getStringExtra("STUDENT_NAME");

        int yearLevel =
                getIntent().getIntExtra("YEAR_LEVEL", 0);

        int duration =
                getIntent().getIntExtra("DURATION", 0);

        ArrayList<String> skills =
                getIntent().getStringArrayListExtra("SKILLS");

        ArrayList<String> interests =
                getIntent().getStringArrayListExtra("INTERESTS");

        // STEP 2: Check the received information
        if (name == null || name.trim().isEmpty()
                || yearLevel < 1 || yearLevel > 4
                || duration <= 0
                || skills == null || skills.isEmpty()
                || interests == null || interests.isEmpty()) {

            Toast.makeText(
                    this,
                    "Invalid student profile.",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        // STEP 3: Create the Student object
        student = new Student(
                name,
                skills,
                interests,
                yearLevel,
                duration
        );

        // STEP 4: Load the 15 internships from our repository
        ArrayList<Internship> internships =
                InternshipRepository.getAllInternships();

        // STEP 5: Create the adapter
        adapter = new InternshipSelectionAdapter(
                internships,
                internship -> {

                    selectedInternship = internship;

                    btnCheckCompatibility.setEnabled(true);
                    btnCheckCompatibility.setAlpha(1f);
                }
        );

        RecyclerView rvInternships =
                findViewById(R.id.rvInternshipSelection);

        rvInternships.setLayoutManager(
                new LinearLayoutManager(this)
        );

        rvInternships.setAdapter(adapter);

        btnCheckCompatibility.setAlpha(0.5f);

        updateSearchCount();

        // STEP 6: Configure the search field
        etSearch.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s,
                    int start,
                    int count,
                    int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s,
                    int start,
                    int before,
                    int count) {

                adapter.filter(s.toString());

                updateSearchCount();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        // STEP 7: Evaluate the selected internship
        btnCheckCompatibility.setOnClickListener(v -> {

            if (selectedInternship != null) {
                checkCompatibility();
            }
        });
    }

    private void initializeViews() {

        etSearch = findViewById(
                R.id.etSearchInternship
        );

        tvCount = findViewById(
                R.id.tvInternshipCount
        );

        tvEmpty = findViewById(
                R.id.tvNoInternships
        );

        btnCheckCompatibility = findViewById(
                R.id.btnCheckCompatibility
        );
    }

    private void updateSearchCount() {

        int count = adapter.getItemCount();

        tvCount.setText(
                count + " internship(s) found"
        );

        tvEmpty.setVisibility(
                count == 0 ? View.VISIBLE : View.GONE
        );
    }

    // Execute our existing Internship Matching algorithm

    private void checkCompatibility() {

        // Make sure an internship was selected
        if (selectedInternship == null || student == null) {

            Toast.makeText(
                    this,
                    "Please select an internship first.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Open the dedicated Matching Results screen
        Intent intent = new Intent(
                InternshipSelectionActivity.this,
                InternshipMatchingResultsActivity.class
        );

        // STEP 1: Pass the selected internship ID
        intent.putExtra(
                "INTERNSHIP_ID",
                selectedInternship.getId()
        );

        // STEP 2: Pass the student information
        intent.putExtra(
                "STUDENT_NAME",
                student.getName()
        );

        intent.putExtra(
                "YEAR_LEVEL",
                student.getYearLevel()
        );

        intent.putExtra(
                "DURATION",
                student.getAvailableMonths()
        );

        intent.putStringArrayListExtra(
                "SKILLS",
                student.getSkills()
        );

        intent.putStringArrayListExtra(
                "INTERESTS",
                student.getInterests()
        );

        // STEP 3: Open the Results screen
        startActivity(intent);
    }

    private String formatList(List<String> values) {

        if (values == null || values.isEmpty()) {
            return "None";
        }

        return TextUtils.join(", ", values).toString();
    }
}
