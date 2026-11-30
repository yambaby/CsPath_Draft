package com.example.cs_path_draft;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.example.cs_path_draft.models.Student;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.cs_path_draft.models.Internship;
import com.example.cs_path_draft.repositories.InternshipRepository;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;

public class StudentProfileActivity extends AppCompatActivity {

    private EditText etStudentName;
    private EditText etDuration;
    private RadioGroup rgYearLevel;

    private ChipGroup chipGroupSkills;
    private ChipGroup chipGroupInterests;

    private TextView tvSkillsCount;
    private TextView tvInterestsCount;

    // AVAILABLE OPTIONS FROM OUR REPOSITORY
    private final ArrayList<String> availableSkills =
            new ArrayList<>();

    private final ArrayList<String> availableInterests =
            new ArrayList<>();

    // STUDENT'S SELECTED OPTIONS
    private final LinkedHashSet<String> selectedSkills =
            new LinkedHashSet<>();

    private final LinkedHashSet<String> selectedInterests =
            new LinkedHashSet<>();

    private String selectedMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_student_profile);

        Button backButton = findViewById(R.id.btnBack);

        backButton.setOnClickListener(v -> finish());

        // STEP 1: Connect XML components
        initializeViews();

        // STEP 2: Retrieve the selected mode
        selectedMode = getIntent().getStringExtra("SELECTED_MODE");

        if (!"DISCOVERY".equals(selectedMode)
                && !"MATCHING".equals(selectedMode)) {

            Toast.makeText(
                    this,
                    "Invalid internship mode.",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        // STEP 3: Load skills and interests
        loadAvailableOptions();

        // STEP 4: Fill in extracted CV information
        loadStudentInformation();

        // STEP 5: Configure the selection buttons
        initializeButtons();
    }

    // Connect Java variables to XML components
    private void initializeViews() {

        etStudentName = findViewById(R.id.etStudentName);
        etDuration = findViewById(R.id.etDuration);

        rgYearLevel = findViewById(R.id.rgYearLevel);

        chipGroupSkills =
                findViewById(R.id.chipGroupSkills);

        chipGroupInterests =
                findViewById(R.id.chipGroupInterests);

        tvSkillsCount = findViewById(R.id.tvSkillsCount);
        tvInterestsCount = findViewById(R.id.tvInterestsCount);
    }

    // Retrieve all available skills and interests
    private void loadAvailableOptions() {

        LinkedHashSet<String> skillSet = new LinkedHashSet<>();
        LinkedHashSet<String> interestSet = new LinkedHashSet<>();

        for (Internship internship :
                InternshipRepository.getAllInternships()) {

            skillSet.addAll(internship.getRequiredSkills());

            interestSet.addAll(internship.getRelatedInterests());
        }

        availableSkills.addAll(skillSet);
        availableInterests.addAll(interestSet);

        // Arrange options alphabetically
        Collections.sort(
                availableSkills,
                String.CASE_INSENSITIVE_ORDER
        );

        Collections.sort(
                availableInterests,
                String.CASE_INSENSITIVE_ORDER
        );
    }

    // Automatically fill in CV-extracted information
    private void loadStudentInformation() {

        String profileSource =
                getIntent().getStringExtra("PROFILE_SOURCE");

        // Manual users start with an empty form
        if (!"CV".equals(profileSource)) {
            updateSelectedChips(
                    selectedSkills,
                    chipGroupSkills,
                    tvSkillsCount,
                    "skills"
            );

            updateSelectedChips(
                    selectedInterests,
                    chipGroupInterests,
                    tvInterestsCount,
                    "interests"
            );

            return;
        }

        // Get the information sent from ProfileMethodActivity
        String extractedName =
                getIntent().getStringExtra("STUDENT_NAME");

        int extractedYear =
                getIntent().getIntExtra("YEAR_LEVEL", 0);

        ArrayList<String> extractedSkills =
                getIntent().getStringArrayListExtra("SKILLS");

        // Prefill name
        if (extractedName != null) {
            etStudentName.setText(extractedName);
        }

        // Select corresponding year-level radio button
        switch (extractedYear) {
            case 1:
                rgYearLevel.check(R.id.rbYear1);
                break;

            case 2:
                rgYearLevel.check(R.id.rbYear2);
                break;

            case 3:
                rgYearLevel.check(R.id.rbYear3);
                break;

            case 4:
                rgYearLevel.check(R.id.rbYear4);
                break;
        }

        // Preselect skills recognized by our repository
        if (extractedSkills != null) {

            for (String extractedSkill : extractedSkills) {

                for (String availableSkill : availableSkills) {

                    if (availableSkill.equalsIgnoreCase(
                            extractedSkill)) {

                        selectedSkills.add(availableSkill);
                        break;
                    }
                }
            }
        }

        // Skills are prefilled, interests remain empty
        updateSelectedChips(
                selectedSkills,
                chipGroupSkills,
                tvSkillsCount,
                "skills"
        );

        updateSelectedChips(
                selectedInterests,
                chipGroupInterests,
                tvInterestsCount,
                "interests"
        );

        TextView description =
                findViewById(R.id.tvProfileDescription);

        description.setText(
                "Review your CV information and complete your profile."
        );
    }

    // Configure the two selectors and Submit button
    private void initializeButtons() {

        Button btnSelectSkills =
                findViewById(R.id.btnSelectSkills);

        Button btnSelectInterests =
                findViewById(R.id.btnSelectInterests);

        Button btnSubmit =
                findViewById(R.id.btnSubmitProfile);

        btnSelectSkills.setOnClickListener(v -> {

            showSelectionDialog(
                    "Select Your Skills",
                    availableSkills,
                    selectedSkills,
                    chipGroupSkills,
                    tvSkillsCount,
                    "skills"
            );
        });

        btnSelectInterests.setOnClickListener(v -> {

            showSelectionDialog(
                    "Select Your Interests",
                    availableInterests,
                    selectedInterests,
                    chipGroupInterests,
                    tvInterestsCount,
                    "interests"
            );
        });

        btnSubmit.setOnClickListener(v -> submitProfile());
    }

    // Show a dialog with multiple selectable options
    private void showSelectionDialog(
            String title,
            List<String> availableOptions,
            LinkedHashSet<String> currentSelections,
            ChipGroup chipGroup,
            TextView countView,
            String itemType) {

        String[] items =
                availableOptions.toArray(new String[0]);

        boolean[] checkedItems =
                new boolean[items.length];

        // Work with a temporary copy until Apply is tapped
        LinkedHashSet<String> temporarySelections =
                new LinkedHashSet<>(currentSelections);

        for (int i = 0; i < items.length; i++) {
            checkedItems[i] =
                    temporarySelections.contains(items[i]);
        }

        new AlertDialog.Builder(this)
                .setTitle(title)

                .setMultiChoiceItems(
                        items,
                        checkedItems,
                        (dialog, which, isChecked) -> {

                            String selectedItem = items[which];

                            if (isChecked) {
                                temporarySelections.add(selectedItem);
                            } else {
                                temporarySelections.remove(selectedItem);
                            }
                        }
                )

                .setPositiveButton("Apply", (dialog, which) -> {

                    currentSelections.clear();
                    currentSelections.addAll(temporarySelections);

                    updateSelectedChips(
                            currentSelections,
                            chipGroup,
                            countView,
                            itemType
                    );
                })

                .setNegativeButton("Cancel", null)
                .show();
    }

    // Display selected items as removable chips
    private void updateSelectedChips(
            LinkedHashSet<String> selections,
            ChipGroup chipGroup,
            TextView countView,
            String itemType) {

        chipGroup.removeAllViews();

        if (selections.isEmpty()) {

            countView.setText("No " + itemType + " selected");
            chipGroup.setVisibility(View.GONE);
            return;
        }

        countView.setText(
                selections.size() + " " + itemType + " selected"
        );

        chipGroup.setVisibility(View.VISIBLE);

        // Create a chip for each selected item
        for (String item : new ArrayList<>(selections)) {

            Chip chip = new Chip(this);

            chip.setText(item);
            chip.setCheckable(false);

            chip.setTextColor(Color.WHITE);

            chip.setChipBackgroundColor(
                    ColorStateList.valueOf(
                            Color.parseColor("#314461")
                    )
            );

            // Display the X icon to remove an item
            chip.setCloseIconVisible(true);

            chip.setCloseIconTint(
                    ColorStateList.valueOf(Color.WHITE)
            );

            chip.setOnCloseIconClickListener(v -> {

                selections.remove(item);

                updateSelectedChips(
                        selections,
                        chipGroup,
                        countView,
                        itemType
                );
            });

            chipGroup.addView(chip);
        }
    }

    // Validate and collect the student profile
    private void submitProfile() {

        String fullName =
                etStudentName.getText().toString().trim();

        String durationText =
                etDuration.getText().toString().trim();

        // Validate full name
        if (fullName.isEmpty()) {

            etStudentName.setError("Please enter your name.");
            etStudentName.requestFocus();
            return;
        }

        // Validate year level
        int yearLevel = getSelectedYearLevel();

        if (yearLevel == 0) {

            Toast.makeText(
                    this,
                    "Please select your year level.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Validate selected skills
        if (selectedSkills.isEmpty()) {

            Toast.makeText(
                    this,
                    "Please select at least one skill.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Validate selected interests
        if (selectedInterests.isEmpty()) {

            Toast.makeText(
                    this,
                    "Please select at least one interest.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Validate internship duration
        int duration;

        try {
            duration = Integer.parseInt(durationText);
        } catch (NumberFormatException e) {

            etDuration.setError("Enter a valid number of months.");
            etDuration.requestFocus();
            return;
        }

        if (duration <= 0) {

            etDuration.setError(
                    "Duration must be greater than zero."
            );

            etDuration.requestFocus();
            return;
        }

        // Convert selected sets into ArrayLists

        // STEP 1: Convert selected sets into ArrayLists
        ArrayList<String> studentSkills =
                new ArrayList<>(selectedSkills);

        ArrayList<String> studentInterests =
                new ArrayList<>(selectedInterests);

        // STEP 2: Navigate based on the selected mode
        if ("DISCOVERY".equals(selectedMode)) {

            Intent intent = new Intent(
                    StudentProfileActivity.this,
                    DiscoveryResultsActivity.class
            );

            // STEP 3: Pass the validated student information
            intent.putExtra("STUDENT_NAME", fullName);

            intent.putExtra("YEAR_LEVEL", yearLevel);

            intent.putExtra("DURATION", duration);

            intent.putStringArrayListExtra(
                    "SKILLS",
                    studentSkills
            );

            intent.putStringArrayListExtra(
                    "INTERESTS",
                    studentInterests
            );

            // STEP 4: Open the actual matching results
            startActivity(intent);

        } else if ("MATCHING".equals(selectedMode)) {

            Intent intent = new Intent(
                    StudentProfileActivity.this,
                    InternshipSelectionActivity.class
            );

            // Send the validated student profile
            intent.putExtra("STUDENT_NAME", fullName);
            intent.putExtra("YEAR_LEVEL", yearLevel);
            intent.putExtra("DURATION", duration);

            intent.putStringArrayListExtra(
                    "SKILLS",
                    studentSkills
            );

            intent.putStringArrayListExtra(
                    "INTERESTS",
                    studentInterests
            );

            startActivity(intent);
        }
    }

    // Get the numerical value of the checked radio button
    private int getSelectedYearLevel() {

        int checkedId = rgYearLevel.getCheckedRadioButtonId();

        if (checkedId == R.id.rbYear1) return 1;
        if (checkedId == R.id.rbYear2) return 2;
        if (checkedId == R.id.rbYear3) return 3;
        if (checkedId == R.id.rbYear4) return 4;

        return 0;
    }
}
