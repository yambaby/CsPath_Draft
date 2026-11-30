package com.example.cs_path_draft;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cs_path_draft.models.Roadmap;
import com.example.cs_path_draft.services.LearningMapService;

import java.util.ArrayList;

public class LearningMapActivity extends AppCompatActivity {

    private TextView tvSubtitle;
    private TextView tvCareerName;
    private TextView tvCareerDescription;
    private TextView tvNoSkillRoadmaps;

    private Button btnCareerRoadmap;
    private RecyclerView rvSkillRoadmaps;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_learning_map);

        // STEP 1: Connect XML components
        initializeViews();

        // STEP 2: Receive information from internship card
        int internshipId = getIntent().getIntExtra(
                "INTERNSHIP_ID", -1
        );

        String internshipTitle =
                getIntent().getStringExtra("INTERNSHIP_TITLE");

        ArrayList<String> missingSkills =
                getIntent().getStringArrayListExtra("MISSING_SKILLS");

        if (internshipId <= 0) {
            Toast.makeText(
                    this,
                    "Invalid internship.",
                    Toast.LENGTH_SHORT
            ).show();

            finish();
            return;
        }

        if (missingSkills == null) {
            missingSkills = new ArrayList<>();
        }

        // STEP 3: Display selected internship
        tvSubtitle.setText(
                "Learning resources for " +
                        (internshipTitle == null
                                ? "your internship"
                                : internshipTitle)
        );

        // STEP 4: Get the career roadmap
        Roadmap careerRoadmap =
                LearningMapService.recommendCareerRoadmap(
                        internshipId
                );

        displayCareerRoadmap(careerRoadmap);

        // STEP 5: Get missing-skill roadmaps
        ArrayList<Roadmap> skillRoadmaps =
                LearningMapService.recommendSkillRoadmaps(
                        missingSkills
                );

        displaySkillRoadmaps(skillRoadmaps);
    }

    private void initializeViews() {

        tvSubtitle = findViewById(R.id.tvLearningSubtitle);

        tvCareerName = findViewById(R.id.tvCareerName);

        tvCareerDescription =
                findViewById(R.id.tvCareerDescription);

        tvNoSkillRoadmaps =
                findViewById(R.id.tvNoSkillRoadmaps);

        btnCareerRoadmap =
                findViewById(R.id.btnCareerRoadmap);

        rvSkillRoadmaps =
                findViewById(R.id.rvSkillRoadmaps);
    }

    // Display the main career learning resource
    private void displayCareerRoadmap(Roadmap roadmap) {

        if (roadmap == null) {
            tvCareerName.setText("No career roadmap found");
            tvCareerDescription.setText(
                    "There is no career roadmap for this internship."
            );

            btnCareerRoadmap.setEnabled(false);
            return;
        }

        tvCareerName.setText(roadmap.getName());

        tvCareerDescription.setText(
                roadmap.getDescription()
        );

        btnCareerRoadmap.setOnClickListener(v ->
                openRoadmap(roadmap.getUrl())
        );
    }

    // Display learning resources for missing skills
    private void displaySkillRoadmaps(
            ArrayList<Roadmap> roadmaps) {

        if (roadmaps.isEmpty()) {

            rvSkillRoadmaps.setVisibility(View.GONE);

            tvNoSkillRoadmaps.setVisibility(View.VISIBLE);
            tvNoSkillRoadmaps.setText(
                    "No additional skill roadmaps available " +
                            "for this internship."
            );

            return;
        }

        tvNoSkillRoadmaps.setVisibility(View.GONE);
        rvSkillRoadmaps.setVisibility(View.VISIBLE);

        rvSkillRoadmaps.setLayoutManager(
                new LinearLayoutManager(this)
        );

        SkillRoadmapAdapter adapter =
                new SkillRoadmapAdapter(
                        roadmaps,
                        roadmap -> openRoadmap(roadmap.getUrl())
                );

        rvSkillRoadmaps.setAdapter(adapter);
    }

    // Open a roadmap link using the device browser
    private void openRoadmap(String url) {

        if (url == null || !url.startsWith("https://")) {
            Toast.makeText(
                    this,
                    "Invalid roadmap link.",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        Intent browserIntent = new Intent(
                Intent.ACTION_VIEW,
                Uri.parse(url)
        );

        try {
            startActivity(browserIntent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(
                    this,
                    "No application available to open the link.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}
