package com.example.cs_path_draft;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnDiscovery = findViewById(R.id.btnDiscovery);
        Button btnMatching = findViewById(R.id.btnMatching);

        btnDiscovery.setOnClickListener(v -> {
            openProfileMethod("DISCOVERY");
        });

        btnMatching.setOnClickListener(v -> {
            openProfileMethod("MATCHING");
        });

    }

    private void openProfileMethod(String selectedMode) {
        Intent intent = new Intent(
                this,
                ProfileMethodActivity.class
        );

        intent.putExtra("SELECTED_MODE", selectedMode);
        startActivity(intent);
    }

}