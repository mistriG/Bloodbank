package com.example.bloodbank;

import android.app.Application;
import com.mappls.sdk.maps.Mappls;

/**
 * Custom Application class for app-wide initialization
 */
public class BloodBankApplication extends Application {
    
    @Override
    public void onCreate() {
        super.onCreate();
        
        // Initialize Mappls SDK early
        // API keys are read from AndroidManifest meta-data
        Mappls.getInstance(getApplicationContext());
    }
}
