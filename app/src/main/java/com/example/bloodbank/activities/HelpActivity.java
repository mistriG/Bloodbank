package com.example.bloodbank.activities;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.bloodbank.R;
import com.google.android.material.appbar.MaterialToolbar;

/**
 * HelpActivity - Help information and FAQs
 * Provides blood donation guidelines, eligibility criteria, safety tips, and emergency contacts
 */
public class HelpActivity extends AppCompatActivity {
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help);
        
        // Setup toolbar
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}
