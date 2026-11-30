package com.example.cs_path_draft;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.example.cs_path_draft.models.Student;
import com.example.cs_path_draft.models.MatchResult;
import com.example.cs_path_draft.models.InternshipMatchResult;
import com.example.cs_path_draft.models.Roadmap;
import com.example.cs_path_draft.modes.DiscoveryMode;
import com.example.cs_path_draft.services.LearningMapService;

import java.util.ArrayList;
import java.util.List;

public class DiscoveryResultsActivity extends AppCompatActivity {

    // Internship matching UI
    private ViewPager2 pager;
    private TextView pageCount;
    private TextView emptyState;
    private Button btnEligible;
    private Button btnIneligible;

    // Roadmap UI
    private ConstraintLayout layoutRoadmapSection;
    private TextView tvRoadmapSubtitle;
    private TextView tvCareerName;
    private TextView tvCareerDescription;
    private TextView tvNoSkillRoadmaps;
    private Button btnCareerRoadmap;
    private RecyclerView rvSkillRoadmaps;

    // Matching results
    private List<MatchResult> eligibleMatches;
    private List<MatchResult> ineligibleMatches;
    private List<MatchResult> currentMatches;

    private InternshipCardAdapter eligibleAdapter;
    private InternshipCardAdapter ineligibleAdapter;

    private boolean showingEligible = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_discovery_results);

        Button backButton = findViewById(R.id.btnBack);

        backButton.setOnClickListener(v -> finish());

        initializeViews();

        // STEP 1: Receive student information
        String name = getIntent().getStringExtra("STUDENT_NAME");

        int yearLevel =
                getIntent().getIntExtra("YEAR_LEVEL", 0);

        int duration =
                getIntent().getIntExtra("DURATION", 0);

        ArrayList<String> skills =
                getIntent().getStringArrayListExtra("SKILLS");

        ArrayList<String> interests =
                getIntent().getStringArrayListExtra("INTERESTS");

        // STEP 2: Validate received profile
        if (name == null || name.trim().isEmpty()
                || yearLevel < 1 || yearLevel > 4
                || duration <= 0
                || skills == null || skills.isEmpty()
                || interests == null || interests.isEmpty()) {

            showError("Invalid student profile.");
            return;
        }

        // STEP 3: Create Student object
        Student student = new Student(
                name,
                skills,
                interests,
                yearLevel,
                duration
        );

        // STEP 4: Run internship discovery
        DiscoveryMode discoveryMode = new DiscoveryMode();

        InternshipMatchResult discoveryResult =
                discoveryMode.execute(student);

        // STEP 5: Store matching results
        eligibleMatches =
                discoveryResult.getEligibleInternships();

        ineligibleMatches =
                discoveryResult.getIneligibleInternships();

        // STEP 6: Create internship card adapters
        eligibleAdapter =
                new InternshipCardAdapter(eligibleMatches);

        ineligibleAdapter =
                new InternshipCardAdapter(ineligibleMatches);

        // STEP 7: Prepare the skill roadmap list
        rvSkillRoadmaps.setLayoutManager(
                new LinearLayoutManager(this)
        );

        rvSkillRoadmaps.setNestedScrollingEnabled(false);

        // STEP 8: Set up category buttons
        btnEligible.setOnClickListener(v -> showCategory(true));

        btnIneligible.setOnClickListener(v -> showCategory(false));

        // STEP 9: Detect when the student swipes cards
        pager.registerOnPageChangeCallback(
                new ViewPager2.OnPageChangeCallback() {

                    @Override
                    public void onPageSelected(int position) {
                        super.onPageSelected(position);

                        updatePageCounter(position);

                        // Update the roadmap below the cards
                        updateRoadmap(position);
                    }
                }
        );

        // STEP 10: Show eligible recommendations first
        showCategory(true);
    }

    private void initializeViews() {

        pager = findViewById(R.id.pagerInternships);

        pageCount = findViewById(R.id.tvPageCount);

        emptyState = findViewById(R.id.tvEmptyState);

        btnEligible = findViewById(R.id.btnEligible);

        btnIneligible = findViewById(R.id.btnIneligible);

        // Roadmap components
        layoutRoadmapSection =
                findViewById(R.id.layoutRoadmapSection);

        tvRoadmapSubtitle =
                findViewById(R.id.tvRoadmapSubtitle);

        tvCareerName =
                findViewById(R.id.tvCareerName);

        tvCareerDescription =
                findViewById(R.id.tvCareerDescription);

        tvNoSkillRoadmaps =
                findViewById(R.id.tvNoSkillRoadmaps);

        btnCareerRoadmap =
                findViewById(R.id.btnCareerRoadmap);

        rvSkillRoadmaps =
                findViewById(R.id.rvSkillRoadmaps);
    }

    // Switch between recommended and other opportunities
    private void showCategory(boolean eligible) {

        showingEligible = eligible;

        currentMatches = eligible
                ? eligibleMatches
                : ineligibleMatches;

        InternshipCardAdapter selectedAdapter = eligible
                ? eligibleAdapter
                : ineligibleAdapter;

        updateCategoryButtons();

        if (currentMatches.isEmpty()) {

            pager.setAdapter(null);
            pager.setVisibility(View.INVISIBLE);

            emptyState.setVisibility(View.VISIBLE);

            emptyState.setText(
                    eligible
                            ? "No eligible internships found."
                            : "No other opportunities found."
            );

            pageCount.setText("0 matches");

            layoutRoadmapSection.setVisibility(View.GONE);

            return;
        }

        // Display the internship cards
        emptyState.setVisibility(View.GONE);
        pager.setVisibility(View.VISIBLE);

        pager.setAdapter(selectedAdapter);
        pager.setCurrentItem(0, false);

        // Show the first internship and its roadmap
        updatePageCounter(0);
        updateRoadmap(0);
    }

    private void updatePageCounter(int position) {

        if (currentMatches == null
                || currentMatches.isEmpty()) {
            pageCount.setText("0 matches");
            return;
        }

        if (position >= 0 && position < currentMatches.size()) {

            pageCount.setText(
                    "Match " + (position + 1) +
                            " of " + currentMatches.size()
            );
        }
    }

    // MAIN FEATURE: Update roadmap for current internship
    private void updateRoadmap(int position) {

        if (currentMatches == null
                || position < 0
                || position >= currentMatches.size()) {

            layoutRoadmapSection.setVisibility(View.GONE);
            return;
        }

        MatchResult matchResult =
                currentMatches.get(position);

        layoutRoadmapSection.setVisibility(View.VISIBLE);

        // Show which internship the roadmap belongs to
        tvRoadmapSubtitle.setText(
                "Learning resources for " +
                        matchResult.getInternship().getTitle()
        );

        // STEP 1: Get the career roadmap from our backend
        Roadmap careerRoadmap =
                LearningMapService.recommendCareerRoadmap(
                        matchResult
                );

        if (careerRoadmap != null) {

            tvCareerName.setText(careerRoadmap.getName());

            tvCareerDescription.setText(
                    careerRoadmap.getDescription()
            );

            btnCareerRoadmap.setEnabled(true);

            btnCareerRoadmap.setOnClickListener(v ->
                    openRoadmap(careerRoadmap.getUrl())
            );

        } else {

            tvCareerName.setText("No Career Roadmap");

            tvCareerDescription.setText(
                    "No career roadmap is available."
            );

            btnCareerRoadmap.setEnabled(false);
            btnCareerRoadmap.setOnClickListener(null);
        }

        // STEP 2: Get missing-skill roadmaps
        ArrayList<Roadmap> skillRoadmaps =
                LearningMapService.recommendSkillRoadmaps(
                        matchResult
                );

        // STEP 3: Display them below the career roadmap
        if (skillRoadmaps.isEmpty()) {

            rvSkillRoadmaps.setAdapter(null);
            rvSkillRoadmaps.setVisibility(View.GONE);

            tvNoSkillRoadmaps.setVisibility(View.VISIBLE);

            if (matchResult.getMissingSkills().isEmpty()) {
                tvNoSkillRoadmaps.setText(
                        "You already have all the required skills " +
                                "for this internship!"
                );
            } else {
                tvNoSkillRoadmaps.setText(
                        "No learning resources are available " +
                                "for the missing skills."
                );
            }

        } else {

            tvNoSkillRoadmaps.setVisibility(View.GONE);
            rvSkillRoadmaps.setVisibility(View.VISIBLE);

            SkillRoadmapAdapter roadmapAdapter =
                    new SkillRoadmapAdapter(
                            skillRoadmaps,
                            roadmap -> openRoadmap(roadmap.getUrl())
                    );

            rvSkillRoadmaps.setAdapter(roadmapAdapter);
        }
    }

    // Open roadmap resource in the browser
    private void openRoadmap(String url) {

        if (url == null || !url.startsWith("https://")) {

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
                    "No browser is available to open the link.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void updateCategoryButtons() {

        int activeColor = Color.parseColor("#66E0BD");
        int inactiveColor = Color.parseColor("#314461");
        int darkText = Color.parseColor("#0D1526");

        btnEligible.setBackgroundTintList(
                ColorStateList.valueOf(
                        showingEligible ? activeColor : inactiveColor
                )
        );

        btnIneligible.setBackgroundTintList(
                ColorStateList.valueOf(
                        showingEligible ? inactiveColor : activeColor
                )
        );

        btnEligible.setTextColor(
                showingEligible ? darkText : Color.WHITE
        );

        btnIneligible.setTextColor(
                showingEligible ? Color.WHITE : darkText
        );
    }

    private void showError(String message) {

        pager.setVisibility(View.INVISIBLE);

        emptyState.setVisibility(View.VISIBLE);
        emptyState.setText(message);

        pageCount.setText("");

        layoutRoadmapSection.setVisibility(View.GONE);

        btnEligible.setEnabled(false);
        btnIneligible.setEnabled(false);
    }
}


