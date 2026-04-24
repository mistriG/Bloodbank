package com.example.bloodbank.activities;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.BounceInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import com.example.bloodbank.MainActivity;
import com.example.bloodbank.R;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

/**
 * SplashActivity - Enhanced splash screen with beautiful animations
 * Features:
 * - Gradient background with decorative blood drops
 * - Circular icon container with pulse animation
 * - Sequential text animations with different effects
 * - Floating blood drop decorations
 * - Smooth transitions
 */
public class SplashActivity extends AppCompatActivity {
    
    private static final int SPLASH_DURATION = 3000; // 3 seconds
    
    private CardView iconContainer;
    private TextView tvAppIcon;
    private TextView tvAppName;
    private TextView tvTagline;
    private TextView tvSubtitle;
    private ProgressBar progressBar;
    private TextView decorDrop1, decorDrop2, decorDrop3, decorDrop4;
    private FirebaseAuth auth;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);
        
        // Hide action bar for full screen experience
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }
        
        initializeViews();
        startAnimations();
        navigateToNextScreen();
    }
    
    private void initializeViews() {
        iconContainer = findViewById(R.id.iconContainer);
        tvAppIcon = findViewById(R.id.tvAppIcon);
        tvAppName = findViewById(R.id.tvAppName);
        tvTagline = findViewById(R.id.tvTagline);
        tvSubtitle = findViewById(R.id.tvSubtitle);
        progressBar = findViewById(R.id.progressBar);
        decorDrop1 = findViewById(R.id.decorDrop1);
        decorDrop2 = findViewById(R.id.decorDrop2);
        decorDrop3 = findViewById(R.id.decorDrop3);
        decorDrop4 = findViewById(R.id.decorDrop4);
        auth = FirebaseAuth.getInstance();
    }
    
    private void startAnimations() {
        // Animate decorative blood drops with floating effect
        animateDecorativeDrops();
        
        // Icon container appears with scale and pulse effect
        animateIconContainer();
        
        // Sequential text animations
        animateAppName();
        animateTagline();
        animateSubtitle();
        animateProgressBar();
    }
    
    private void animateDecorativeDrops() {
        // Drop 1 - Float down
        decorDrop1.animate()
            .translationY(50f)
            .alpha(0.3f)
            .setDuration(2000)
            .setInterpolator(new DecelerateInterpolator())
            .start();
        
        // Drop 2 - Float down and rotate
        decorDrop2.animate()
            .translationY(60f)
            .alpha(0.25f)
            .rotation(-30f)
            .setDuration(2500)
            .setInterpolator(new DecelerateInterpolator())
            .start();
        
        // Drop 3 - Float up
        decorDrop3.animate()
            .translationY(-40f)
            .alpha(0.3f)
            .rotation(35f)
            .setDuration(2200)
            .setInterpolator(new DecelerateInterpolator())
            .start();
        
        // Drop 4 - Float up and rotate
        decorDrop4.animate()
            .translationY(-50f)
            .alpha(0.25f)
            .rotation(-25f)
            .setDuration(2400)
            .setInterpolator(new DecelerateInterpolator())
            .start();
    }
    
    private void animateIconContainer() {
        // Fade in and scale up with bounce
        iconContainer.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(800)
            .setInterpolator(new OvershootInterpolator())
            .withEndAction(() -> {
                // Heartbeat pulse effect
                createHeartbeatEffect();
            })
            .start();
    }
    
    private void createHeartbeatEffect() {
        // Create a subtle pulse animation (heartbeat)
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(iconContainer, "scaleX", 1f, 1.1f, 1f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(iconContainer, "scaleY", 1f, 1.1f, 1f);
        
        AnimatorSet pulseSet = new AnimatorSet();
        pulseSet.playTogether(scaleX, scaleY);
        pulseSet.setDuration(600);
        pulseSet.setInterpolator(new AccelerateDecelerateInterpolator());
        pulseSet.start();
        
        // Repeat pulse after a delay
        new Handler().postDelayed(() -> {
            if (!isFinishing()) {
                ObjectAnimator scaleX2 = ObjectAnimator.ofFloat(iconContainer, "scaleX", 1f, 1.08f, 1f);
                ObjectAnimator scaleY2 = ObjectAnimator.ofFloat(iconContainer, "scaleY", 1f, 1.08f, 1f);
                AnimatorSet pulseSet2 = new AnimatorSet();
                pulseSet2.playTogether(scaleX2, scaleY2);
                pulseSet2.setDuration(600);
                pulseSet2.setInterpolator(new AccelerateDecelerateInterpolator());
                pulseSet2.start();
            }
        }, 1000);
    }
    
    private void animateAppName() {
        // App name slides up and fades in
        tvAppName.setTranslationY(30f);
        tvAppName.animate()
            .alpha(1f)
            .translationY(0f)
            .setDuration(800)
            .setStartDelay(300)
            .setInterpolator(new DecelerateInterpolator())
            .start();
    }
    
    private void animateTagline() {
        // Tagline fades in with slight scale
        tvTagline.setScaleX(0.8f);
        tvTagline.setScaleY(0.8f);
        tvTagline.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(600)
            .setStartDelay(700)
            .setInterpolator(new DecelerateInterpolator())
            .start();
    }
    
    private void animateSubtitle() {
        // Subtitle fades in gently
        tvSubtitle.animate()
            .alpha(0.9f)
            .setDuration(600)
            .setStartDelay(1000)
            .setInterpolator(new DecelerateInterpolator())
            .start();
    }
    
    private void animateProgressBar() {
        // Progress bar fades in last
        progressBar.animate()
            .alpha(1f)
            .setDuration(400)
            .setStartDelay(1400)
            .setInterpolator(new DecelerateInterpolator())
            .start();
    }
    
    private void navigateToNextScreen() {
        new Handler().postDelayed(() -> {
            FirebaseUser currentUser = auth.getCurrentUser();
            Intent intent;
            
            if (currentUser != null) {
                // User is logged in - go to main screen
                intent = new Intent(SplashActivity.this, MainActivity.class);
            } else {
                // User not logged in - go to main screen
                intent = new Intent(SplashActivity.this, MainActivity.class);
            }
            
            startActivity(intent);
            finish();
            // Smooth fade transition
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }, SPLASH_DURATION);
    }
}
