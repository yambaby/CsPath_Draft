package com.example.cs_path_draft;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import android.net.Uri;

import com.example.cs_path_draft.cv.CvParser;
import com.example.cs_path_draft.cv.CvTextExtractor;

import java.io.IOException;
import java.util.ArrayList;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ProfileMethodActivity extends AppCompatActivity {
    private TextView tvCvStatus;
    private final ActivityResultLauncher<String[]> cvPicker = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(),
            uri -> {

                if (uri == null) {
                    return;
                }

                TextView status = findViewById(R.id.tvCvStatus);

                status.setText("Reading PDF...");


                new Thread(() -> {
                    try {
                        // STEP 1: Extract text from the PDF
                        CvTextExtractor extractor = new CvTextExtractor();

                        String extractedText =
                                extractor.extractPdfText(this, uri);

                        // STEP 2: Check whether PDF contains readable text
                        if (extractedText.trim().isEmpty()) {
                            runOnUiThread(() -> {
                                tvCvStatus.setText(
                                        "No readable text found. This PDF may require OCR."
                                );
                            });
                            return;
                        }

                        // STEP 3: Create our CV Parser
                        CvParser parser = new CvParser();

                        // STEP 4: Extract student information
                        String extractedName =
                                parser.extractName(extractedText);

                        int extractedYear =
                                parser.extractYearLevel(extractedText);

                        ArrayList<String> extractedSkills =
                                parser.extractSkills(extractedText);

                        // STEP 5: Send information to StudentProfileActivity
                        runOnUiThread(() -> {

                            Intent intent = new Intent(
                                    ProfileMethodActivity.this,
                                    StudentProfileActivity.class
                            );

                            // Keep the chosen internship mode
                            intent.putExtra(
                                    "SELECTED_MODE",
                                    getIntent().getStringExtra("SELECTED_MODE")
                            );

                            // Identify that the information came from a CV
                            intent.putExtra("PROFILE_SOURCE", "CV");

                            // Send the extracted name
                            intent.putExtra("STUDENT_NAME", extractedName);

                            // Send the extracted year level
                            intent.putExtra("YEAR_LEVEL", extractedYear);

                            // Send the extracted skills
                            intent.putStringArrayListExtra(
                                    "SKILLS",
                                    extractedSkills
                            );

                            // Open the profile confirmation form
                            startActivity(intent);
                        });

                    } catch (IOException | SecurityException e) {

                        runOnUiThread(() -> {
                            tvCvStatus.setText(
                                    "Unable to read the PDF: " + e.getMessage()
                            );
                        });
                    }
                }).start();

            }
    );


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_method);
        Button btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> finish());
        tvCvStatus = findViewById(R.id.tvCvStatus);

        String selectedMode = getIntent().getStringExtra("SELECTED_MODE");

        TextView tvMode = findViewById(R.id.tvSelectedMode);

        if ("DISCOVERY".equals(selectedMode)){
            tvMode.setText("Internship Discovery");
        }
        else if ("MATCHING".equals(selectedMode)){
            tvMode.setText("Internship Matching");
        }
        else {
            finish();
            return;
        }

        Button btnManual = findViewById(R.id.btnManualInput);
        Button btnUpload = findViewById(R.id.btnUploadCV);

        btnManual.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ProfileMethodActivity.this,
                    StudentProfileActivity.class
            );

            intent.putExtra(
                    "SELECTED_MODE",
                    getIntent().getStringExtra("SELECTED_MODE")
            );

            intent.putExtra("PROFILE_SOURCE", "MANUAL");

            startActivity(intent);
        });

        btnUpload.setOnClickListener(v -> {
            cvPicker.launch(new String[] {
                    "application/pdf",
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            });
        });
    }
}