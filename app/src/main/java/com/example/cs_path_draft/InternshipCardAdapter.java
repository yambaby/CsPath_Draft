package com.example.cs_path_draft;

import android.graphics.Color;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cs_path_draft.models.Internship;
import com.example.cs_path_draft.models.MatchResult;

import java.util.List;
import java.util.Locale;

public class InternshipCardAdapter
        extends RecyclerView.Adapter<InternshipCardAdapter.CardHolder> {

    // Store the actual results from our matching engine
    private final List<MatchResult> matches;

    // Track which cards are expanded
    private final boolean[] expandedCards;

    // Constructor
    public InternshipCardAdapter(List<MatchResult> matches) {
        this.matches = matches;
        this.expandedCards = new boolean[matches.size()];
    }

    @NonNull
    @Override
    public CardHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        // Connect our card XML layout
        View view = LayoutInflater.from(parent.getContext())
                .inflate(
                        R.layout.item_internship_card,
                        parent,
                        false
                );

        return new CardHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull CardHolder holder,
            int position) {

        // STEP 1: Get the matching result
        MatchResult result = matches.get(position);

        // Get the internship inside the result
        Internship internship = result.getInternship();

        // STEP 2: Display internship information
        holder.title.setText(internship.getTitle());
        holder.company.setText(internship.getCompany());
        holder.description.setText(internship.getDescription());

        // STEP 3: Display actual compatibility score
        String score = String.format(
                Locale.US,
                "%.1f%%",
                result.getCompatibilityScore()
        );

        String eligibility;

        if (result.isEligible()) {
            eligibility = "Eligible";
        } else {
            eligibility = "Not Yet Eligible";
        }

        holder.compatibility.setText(
                "Compatibility: " + score +
                        "\nStatus: " + eligibility
        );

        // Green for eligible, orange for ineligible
        if (result.isEligible()) {
            holder.compatibility.setTextColor(
                    Color.parseColor("#66E0BD")
            );
        } else {
            holder.compatibility.setTextColor(
                    Color.parseColor("#FDBA74")
            );
        }

        // STEP 4: Display required skills
        holder.requiredSkills.setText(
                formatList(internship.getRequiredSkills())
        );

        // STEP 5: Display matched skills
        String matchedSkills = formatList(
                result.getMatchedSkills()
        );

        // STEP 6: Display missing skills
        String missingSkills = formatList(
                result.getMissingSkills()
        );

        // STEP 7: Prepare expanded details
        String details =
                "Matched Skills:\n" +
                        matchedSkills +

                        "\n\nMissing Skills:\n" +
                        missingSkills +

                        "\n\nInternship Duration: " +
                        internship.getDuration() + " months" +

                        "\nMinimum Year Level: " +
                        internship.getMinYearLevel();

        // Include eligibility issues if not eligible
        if (!result.isEligible()) {

            String issues = formatList(
                    result.getEligibilityIssues()
            );

            details +=
                    "\n\nEligibility Issues:\n" + issues;
        }

        holder.skillMatch.setText(details);

        // STEP 8: Restore the card's expansion state
        setExpanded(holder, expandedCards[position]);

        // STEP 9: Handle Learn More button
        holder.learnMore.setOnClickListener(v -> {

            int currentPosition =
                    holder.getBindingAdapterPosition();

            if (currentPosition == RecyclerView.NO_POSITION) {
                return;
            }

            expandedCards[currentPosition] =
                    !expandedCards[currentPosition];

            setExpanded(
                    holder,
                    expandedCards[currentPosition]
            );
        });
    }

    // Convert a list into a readable string
    private String formatList(List<String> values) {

        if (values == null || values.isEmpty()) {
            return "None";
        }

        return TextUtils.join(", ", values).toString();
    }

    // Expand or collapse the internship card
    private void setExpanded(
            CardHolder holder,
            boolean expanded) {

        holder.details.setVisibility(
                expanded ? View.VISIBLE : View.GONE
        );

        holder.learnMore.setText(
                expanded ? "Show Less ▲" : "Learn More ▼"
        );
    }

    @Override
    public int getItemCount() {
        return matches.size();
    }

    // ViewHolder connects Java with XML components
    static class CardHolder extends RecyclerView.ViewHolder {

        TextView title;
        TextView company;
        TextView compatibility;
        TextView description;
        TextView requiredSkills;
        TextView skillMatch;

        Button learnMore;

        ConstraintLayout details;

        CardHolder(@NonNull View itemView) {
            super(itemView);

            title = itemView.findViewById(
                    R.id.tvInternshipTitle
            );

            company = itemView.findViewById(
                    R.id.tvCompany
            );

            compatibility = itemView.findViewById(
                    R.id.tvCompatibility
            );

            description = itemView.findViewById(
                    R.id.tvDescription
            );

            requiredSkills = itemView.findViewById(
                    R.id.tvRequiredSkills
            );

            skillMatch = itemView.findViewById(
                    R.id.tvSkillMatch
            );

            learnMore = itemView.findViewById(
                    R.id.btnLearnMore
            );

            details = itemView.findViewById(
                    R.id.layoutDetails
            );
        }
    }
}


