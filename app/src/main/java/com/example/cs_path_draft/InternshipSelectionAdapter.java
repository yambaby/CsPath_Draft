package com.example.cs_path_draft;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cs_path_draft.models.Internship;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class InternshipSelectionAdapter
        extends RecyclerView.Adapter<InternshipSelectionAdapter.InternshipHolder> {

    // Notify the Activity when a student selects an internship
    public interface OnInternshipSelectListener {
        void onInternshipSelected(Internship internship);
    }

    private final List<Internship> allInternships;
    private final List<Internship> visibleInternships;
    private final OnInternshipSelectListener listener;

    private int selectedInternshipId = -1;

    public InternshipSelectionAdapter(
            List<Internship> internships,
            OnInternshipSelectListener listener) {

        this.allInternships = new ArrayList<>(internships);
        this.visibleInternships = new ArrayList<>(internships);
        this.listener = listener;
    }

    @NonNull
    @Override
    public InternshipHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(
                        R.layout.item_internship_option,
                        parent,
                        false
                );

        return new InternshipHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull InternshipHolder holder,
            int position) {

        Internship internship = visibleInternships.get(position);

        holder.title.setText(internship.getTitle());
        holder.company.setText(internship.getCompany());

        holder.requirements.setText(
                internship.getDuration() + " months • Year " +
                        internship.getMinYearLevel() + "+"
        );

        // Highlight the selected internship
        boolean selected =
                internship.getId() == selectedInternshipId;

        holder.card.setStrokeColor(
                Color.parseColor(
                        selected ? "#66E0BD" : "#314461"
                )
        );

        holder.card.setStrokeWidth(selected ? 3 : 1);

        holder.selectionStatus.setText(
                selected ? "Selected ✓" : "Select"
        );

        holder.selectionStatus.setTextColor(
                Color.parseColor(
                        selected ? "#66E0BD" : "#B4C0D3"
                )
        );

        // Handle selection
        holder.card.setOnClickListener(v -> {

            selectedInternshipId = internship.getId();

            notifyDataSetChanged();

            listener.onInternshipSelected(internship);
        });
    }

    // Search internships by title or company
    public void filter(String searchText) {

        visibleInternships.clear();

        String query = searchText.trim()
                .toLowerCase(Locale.ROOT);

        for (Internship internship : allInternships) {

            String searchableText =
                    (internship.getTitle() + " " +
                            internship.getCompany())
                            .toLowerCase(Locale.ROOT);

            if (searchableText.contains(query)) {
                visibleInternships.add(internship);
            }
        }

        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return visibleInternships.size();
    }

    static class InternshipHolder
            extends RecyclerView.ViewHolder {

        MaterialCardView card;
        TextView title;
        TextView company;
        TextView requirements;
        TextView selectionStatus;

        InternshipHolder(@NonNull View itemView) {
            super(itemView);

            card = itemView.findViewById(
                    R.id.cardInternshipOption
            );

            title = itemView.findViewById(
                    R.id.tvOptionTitle
            );

            company = itemView.findViewById(
                    R.id.tvOptionCompany
            );

            requirements = itemView.findViewById(
                    R.id.tvOptionRequirements
            );

            selectionStatus = itemView.findViewById(
                    R.id.tvOptionSelected
            );
        }
    }
}

