package com.example.cs_path_draft;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.cs_path_draft.models.Roadmap;

import java.util.List;

public class SkillRoadmapAdapter
        extends RecyclerView.Adapter<SkillRoadmapAdapter.RoadmapHolder> {

    // Interface for opening a selected roadmap
    public interface OnRoadmapClickListener {
        void onOpen(Roadmap roadmap);
    }

    private final List<Roadmap> roadmaps;
    private final OnRoadmapClickListener listener;

    public SkillRoadmapAdapter(
            List<Roadmap> roadmaps,
            OnRoadmapClickListener listener) {

        this.roadmaps = roadmaps;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RoadmapHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(
                        R.layout.item_skill_roadmap,
                        parent,
                        false
                );

        return new RoadmapHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull RoadmapHolder holder,
            int position) {

        Roadmap roadmap = roadmaps.get(position);

        holder.name.setText(roadmap.getName());

        holder.description.setText(
                roadmap.getDescription()
        );

        holder.openButton.setOnClickListener(v -> {
            listener.onOpen(roadmap);
        });
    }

    @Override
    public int getItemCount() {
        return roadmaps.size();
    }

    static class RoadmapHolder extends RecyclerView.ViewHolder {

        TextView name;
        TextView description;
        Button openButton;

        RoadmapHolder(@NonNull View itemView) {
            super(itemView);

            name = itemView.findViewById(
                    R.id.tvSkillRoadmapName
            );

            description = itemView.findViewById(
                    R.id.tvSkillRoadmapDescription
            );

            openButton = itemView.findViewById(
                    R.id.btnOpenSkillRoadmap
            );
        }
    }
}
