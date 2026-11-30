package com.example.cs_path_draft.services;

import com.example.cs_path_draft.models.MatchResult;
import com.example.cs_path_draft.models.Roadmap;
import com.example.cs_path_draft.repositories.RoadmapRepository;

import java.util.ArrayList;
import java.util.HashSet;

public class LearningMapService {

    // Original method - accepts a MatchResult
    public static Roadmap recommendCareerRoadmap(
            MatchResult result) {

        return recommendCareerRoadmap(
                result.getInternship().getId()
        );
    }

    // New overloaded method - accepts an internship ID
    public static Roadmap recommendCareerRoadmap(
            int internshipId) {

        return RoadmapRepository.getCareerRoadmap(internshipId);
    }

    // Original method - accepts a MatchResult
    public static ArrayList<Roadmap> recommendSkillRoadmaps(
            MatchResult result) {

        return recommendSkillRoadmaps(
                result.getMissingSkills()
        );
    }

    // New overloaded method - accepts missing skills
    public static ArrayList<Roadmap> recommendSkillRoadmaps(
            ArrayList<String> missingSkills) {

        ArrayList<Roadmap> recommendations = new ArrayList<>();
        HashSet<String> addedUrls = new HashSet<>();

        if (missingSkills == null) {
            return recommendations;
        }

        for (String skill : missingSkills) {

            Roadmap roadmap =
                    RoadmapRepository.getSkillRoadMap(skill);

            if (roadmap != null
                    && addedUrls.add(roadmap.getUrl())) {

                recommendations.add(roadmap);
            }
        }

        return recommendations;
    }
}
