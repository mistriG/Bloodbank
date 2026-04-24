package com.example.bloodbank.utils;

import android.content.Context;
import com.mappls.sdk.maps.Mappls;

/**
 * Helper class for Mappls SDK initialization
 * Credentials are configured in AndroidManifest.xml
 */
public class MapplsHelper {
    
    /**
     * Initialize Mappls SDK
     * API keys must be set in AndroidManifest.xml as meta-data
     */
    public static void initialize(Context context) {
        // Initialize Mappls - will read keys from manifest
        Mappls.getInstance(context.getApplicationContext());
    }
}
