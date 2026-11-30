package com.example.cs_path_draft;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cs_path_draft.models.Internship;
import com.example.cs_path_draft.models.MatchResult;
import com.example.cs_path_draft.models.Roadmap;
import com.example.cs_path_draft.models.Student;
import com.example.cs_path_draft.modes.InternshipMatchingMode;
import com.example.cs_path_draft.repositories.InternshipRepository;
import com.example.cs_path_draft.services.LearningMapService;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class InternshipMatchingResultsActivity
        extends AppCompatActivity {

    private RecyclerView rvSkillRoadmaps;
    private TextView tvNoSkillRoadmaps;
    private Button btnCareerRoadmap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(
                R.layout.activity_internship_matching_results
        );

        // STEP 1: Receive student information

        Button backButton = findViewById(R.id.btnBack);

        backButton.setOnClickListener(v -> finish());
        Intent input = getIntent();

        String name = input.getStringExtra("STUDENT_NAME");

        int yearLevel = input.getIntExtra("YEAR_LEVEL", 0);

        int duration = input.getIntExtra("DURATION", 0);

        int internshipId =
                input.getIntExtra("INTERNSHIP_ID", -1);

        ArrayList<String> skills =
                input.getStringArrayListExtra("SKILLS");

        ArrayList<String> interests =
                input.getStringArrayListExtra("INTERESTS");

        // STEP 2: Validate received data
        if (name == null || name.trim().isEmpty()
                || yearLevel < 1 || yearLevel > 4
                || duration <= 0
                || internshipId <= 0
                || skills == null || skills.isEmpty()
                || interests == null || interests.isEmpty()) {

            Toast.makeText(
                    this,
                    "Missing student or internship information.",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        // STEP 3: Recreate the Student object
        Student student = new Student(
                name,
                skills,
                interests,
                yearLevel,
                duration
        );

        // STEP 4: Retrieve the selected internship
        Internship internship;

        try {
            internship =
                    InternshipRepository.getInternshipByID(
                            internshipId
                    );

        } catch (IllegalArgumentException e) {

            Toast.makeText(
                    this,
                    "Selected internship not found.",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        // STEP 5: Execute our existing matching engine
        InternshipMatchingMode mode =
                new InternshipMatchingMode(internship);

        MatchResult result = mode.execute(student);

        // STEP 6: Display compatibility details
        displayMatchResult(result);

        // STEP 7: Display the Learning Roadmap
        displayLearningRoadmap(result);
    }

    // Displays all the MatchResult information
    private void displayMatchResult(MatchResult result) {

        Internship internship = result.getInternship();

        // Internship title
        ((TextView) findViewById(R.id.tvInternshipTitle))
                .setText(internship.getTitle());

        // Company name
        ((TextView) findViewById(R.id.tvInternshipCompany))
                .setText(internship.getCompany());

        // Description
        ((TextView) findViewById(R.id.tvInternshipDescription))
                .setText(internship.getDescription());

        // Compatibility percentage
        ((TextView) findViewById(R.id.tvCompatibilityScore))
                .setText(
                        String.format(
                                Locale.US,
                                "Compatibility: %.1f%%",
                                result.getCompatibilityScore()
                        )
                );

        // Eligibility status
        TextView status =
                findViewById(R.id.tvEligibilityStatus);

        if (result.isEligible()) {

            status.setText("Eligible");

            status.setTextColor(
                    Color.parseColor("#66E0BD")
            );

        } else {

            status.setText("Not Yet Eligible");

            status.setTextColor(
                    Color.parseColor("#FDBA74")
            );
        }

        // Internship requirements
        ((TextView) findViewById(R.id.tvInternshipRequirements))
                .setText(
                        "Duration: " +
                                internship.getDuration() + " months" +

                                "\nMinimum Year Level: " +
                                internship.getMinYearLevel()
                );

        // Required skills
        ((TextView) findViewById(R.id.tvRequiredSkills))
                .setText(
                        "Required Skills:\n" +
                                listToLines(internship.getRequiredSkills())
                );

        // Related interests
        ((TextView) findViewById(R.id.tvRelatedInterests))
                .setText(
                        "Related Interests:\n" +
                                listToLines(internship.getRelatedInterests())
                );

        // Matched skills
        ((TextView) findViewById(R.id.tvMatchedSkills))
                .setText(
                        listToLines(result.getMatchedSkills())
                );

        // Missing skills
        if (result.getMissingSkills().isEmpty()) {

            ((TextView) findViewById(R.id.tvMissingSkills))
                    .setText(
                            "None - you have all required skills."
                    );

        } else {

            ((TextView) findViewById(R.id.tvMissingSkills))
                    .setText(
                            listToLines(result.getMissingSkills())
                    );
        }

        // Eligibility issues
        if (result.getEligibilityIssues().isEmpty()) {

            ((TextView) findViewById(R.id.tvEligibilityIssues))
                    .setText(
                            "None - you meet the eligibility requirements."
                    );

        } else {

            ((TextView) findViewById(R.id.tvEligibilityIssues))
                    .setText(
                            listToLines(result.getEligibilityIssues())
                    );
        }
    }

    // Displays career and missing-skill roadmaps
    private void displayLearningRoadmap(MatchResult result) {

        TextView tvCareerName =
                findViewById(R.id.tvCareerName);

        TextView tvCareerDescription =
                findViewById(R.id.tvCareerDescription);

        btnCareerRoadmap =
                findViewById(R.id.btnCareerRoadmap);

        tvNoSkillRoadmaps =
                findViewById(R.id.tvNoSkillRoadmaps);

        rvSkillRoadmaps =
                findViewById(R.id.rvSkillRoadmaps);

        // Allow one vertical scroll for the whole screen
        rvSkillRoadmaps.setLayoutManager(
                new LinearLayoutManager(this)
        );

        rvSkillRoadmaps.setNestedScrollingEnabled(false);

        // STEP 1: Get career roadmap
        Roadmap career =
                LearningMapService.recommendCareerRoadmap(
                        result
                );

        if (career == null) {

            tvCareerName.setText(
                    "No career roadmap available"
            );

            tvCareerDescription.setText(
                    "No career resource is mapped to this internship."
            );

            btnCareerRoadmap.setEnabled(false);

        } else {

            tvCareerName.setText(career.getName());

            tvCareerDescription.setText(
                    career.getDescription()
            );

            btnCareerRoadmap.setEnabled(true);

            btnCareerRoadmap.setOnClickListener(v ->
                    openRoadmap(career.getUrl())
            );
        }

        // STEP 2: Get roadmaps for missing skills
        ArrayList<Roadmap> skillRoadmaps =
                LearningMapService.recommendSkillRoadmaps(
                        result
                );

        // STEP 3: Display the skill roadmaps
        if (skillRoadmaps.isEmpty()) {

            rvSkillRoadmaps.setVisibility(View.GONE);

            tvNoSkillRoadmaps.setVisibility(View.VISIBLE);

            if (result.getMissingSkills().isEmpty()) {

                tvNoSkillRoadmaps.setText(
                        "You have no missing required skills!"
                );

            } else {

                tvNoSkillRoadmaps.setText(
                        "No curated roadmaps are available " +
                                "for these missing skills."
                );
            }

        } else {

            tvNoSkillRoadmaps.setVisibility(View.GONE);

            rvSkillRoadmaps.setVisibility(View.VISIBLE);

            SkillRoadmapAdapter adapter =
                    new SkillRoadmapAdapter(
                            skillRoadmaps,
                            roadmap -> openRoadmap(roadmap.getUrl())
                    );

            rvSkillRoadmaps.setAdapter(adapter);
        }
    }

    // Convert a list into bullet points
    private String listToLines(List<String> items) {

        if (items == null || items.isEmpty()) {
            return "None";
        }

        StringBuilder text = new StringBuilder();

        for (String item : items) {

            if (text.length() > 0) {
                text.append('\n');
            }

            text.append("• ").append(item);
        }

        return text.toString();
    }

    // Open learning resources in the browser
    private void openRoadmap(String url) {

        if (TextUtils.isEmpty(url)
                || !url.startsWith("https://")) {

            Toast.makeText(
                    this,
                    "Invalid roadmap link.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        Intent intent = new Intent(
                Intent.ACTION_VIEW,
                Uri.parse(url)
        );

        try {

            startActivity(intent);

        } catch (ActivityNotFoundException e) {

            Toast.makeText(
                    this,
                    "No browser found to open the roadmap.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
