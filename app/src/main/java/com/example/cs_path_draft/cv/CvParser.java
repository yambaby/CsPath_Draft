package com.example.cs_path_draft.cv;

import com.example.cs_path_draft.models.Internship;
import com.example.cs_path_draft.repositories.InternshipRepository;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class CvParser {

    public ArrayList<String> extractSkills(String cvText) {

        ArrayList<String> extractedSkills = new ArrayList<>();

        if (cvText == null || cvText.trim().isEmpty()) {
            return extractedSkills;
        }

        // Collect all unique skills required by internships
        LinkedHashSet<String> knownSkills = new LinkedHashSet<>();

        for (Internship internship :
                InternshipRepository.getAllInternships()) {

            knownSkills.addAll(internship.getRequiredSkills());
        }

        // Search the extracted CV text for each skill
        for (String skill : knownSkills) {

            String regex = "(?<![\\p{L}\\p{N}+#])"
                    + Pattern.quote(skill)
                    + "(?![\\p{L}\\p{N}+#])";

            Pattern pattern = Pattern.compile(
                    regex,
                    Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE
            );

            Matcher matcher = pattern.matcher(cvText);

            if (matcher.find()) {
                extractedSkills.add(skill);
            }
        }

        return extractedSkills;
    }

    public String extractName(String cvText) {

        // Check if the resume text is empty
        if (cvText == null || cvText.trim().isEmpty()) {
            return "";
        }

        // Split the resume into separate lines
        String[] lines = cvText.split("\\R");

        // Pattern for names with 2 to 4 parts
        String nameRegex =
                "[\\p{L}][\\p{L}'’.-]*" +
                        "(?:\\s+[\\p{L}][\\p{L}'’.-]*){1,3}";

        Pattern namePattern = Pattern.compile(nameRegex);

        // STEP 1: Look for an explicit Name: label
        Pattern labeledName = Pattern.compile(
                "^(?:Full\\s+Name|Name)\\s*:\\s*(.+)$",
                Pattern.CASE_INSENSITIVE
        );

        for (String line : lines) {

            Matcher matcher = labeledName.matcher(line.trim());

            if (matcher.matches()) {
                String name = matcher.group(1).trim();

                if (namePattern.matcher(name).matches()) {
                    return name;
                }
            }
        }

        int limit = Math.min(10, lines.length);

        for (int i = 0; i < limit; i++) {

            String line = lines[i].trim()
                    .replaceAll("\\s+", " ");

            String lower = line.toLowerCase(java.util.Locale.ROOT);

            // Skip common resume headings and descriptions
            if (lower.contains("resume") ||
                    lower.contains("curriculum vitae") ||
                    lower.contains("cspath") ||
                    lower.contains("student profile") ||
                    lower.contains("computer science") ||
                    lower.contains("bachelor") ||
                    lower.contains("education") ||
                    lower.contains("skills") ||
                    lower.contains("interests") ||
                    lower.contains("experience") ||
                    lower.contains("summary") ||
                    lower.contains("contact") ||
                    lower.contains("about me") ||
                    lower.contains("year level") ||
                    lower.contains("data analysis") ||
                    lower.contains("@")) {
                continue;
            }

            // Check whether the line resembles a full name
            if (namePattern.matcher(line).matches()) {
                return line;
            }
        }

        return "";
    }
    public int extractYearLevel(String cvText) {

        if (cvText == null || cvText.trim().isEmpty()) {
            return 0;
        }

        // First, check explicitly labeled year levels
        String labeledRegex =
                "(?i)\\b(?:Year\\s*Level|College\\s*Year|Year)" +
                        "\\s*[:\\-]\\s*" +
                        "(1st|2nd|3rd|4th|First|Second|Third|Fourth|[1-4])\\b";

        Matcher labeledMatcher =
                Pattern.compile(labeledRegex).matcher(cvText);

        if (labeledMatcher.find()) {
            return convertYearToNumber(labeledMatcher.group(1));
        }

        // Otherwise, find phrases like "2nd Year"
        String yearRegex =
                "(?i)\\b(1st|2nd|3rd|4th|" +
                        "First|Second|Third|Fourth|[1-4])" +
                        "\\s*[-–]?\\s*Year\\b";

        Matcher yearMatcher =
                Pattern.compile(yearRegex).matcher(cvText);

        if (yearMatcher.find()) {
            return convertYearToNumber(yearMatcher.group(1));
        }

        // 0 means no year level was detected
        return 0;
    }

    private int convertYearToNumber(String year) {

        switch (year.toLowerCase(java.util.Locale.ROOT)) {

            case "1":
            case "1st":
            case "first":
                return 1;

            case "2":
            case "2nd":
            case "second":
                return 2;

            case "3":
            case "3rd":
            case "third":
                return 3;

            case "4":
            case "4th":
            case "fourth":
                return 4;

            default:
                return 0;
        }
    }

}
