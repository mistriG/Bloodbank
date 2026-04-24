package com.example.bloodbank.utils;

import com.example.bloodbank.R;

/**
 * Helper class for managing donor achievement badges based on donation count
 */
public class BadgeHelper {
    
    // Badge levels based on donation count
    public static final int BRONZE_THRESHOLD = 1;     // 1-5 donations
    public static final int SILVER_THRESHOLD = 6;     // 6-15 donations
    public static final int GOLD_THRESHOLD = 16;      // 16-30 donations
    public static final int PLATINUM_THRESHOLD = 31;  // 31-50 donations
    public static final int DIAMOND_THRESHOLD = 51;   // 51+ donations (Life Saver)

    /**
     * Badge information holder
     */
    public static class Badge {
        public int iconResId;
        public String title;
        public String description;
        public int color;

        public Badge(int iconResId, String title, String description, int color) {
            this.iconResId = iconResId;
            this.title = title;
            this.description = description;
            this.color = color;
        }
    }

    /**
     * Get badge based on donation count
     */
    public static Badge getBadge(int donationCount) {
        if (donationCount >= DIAMOND_THRESHOLD) {
            return new Badge(
                    R.drawable.badge_diamond,
                    "Diamond Donor",
                    "Life Saver - 51+ Donations",
                    0xFF00CED1  // Cyan
            );
        } else if (donationCount >= PLATINUM_THRESHOLD) {
            return new Badge(
                    R.drawable.badge_platinum,
                    "Platinum Donor",
                    "Hero - 31-50 Donations",
                    0xFFE5E4E2  // Platinum
            );
        } else if (donationCount >= GOLD_THRESHOLD) {
            return new Badge(
                    R.drawable.badge_gold,
                    "Gold Donor",
                    "Champion - 16-30 Donations",
                    0xFFFFD700  // Gold
            );
        } else if (donationCount >= SILVER_THRESHOLD) {
            return new Badge(
                    R.drawable.badge_silver,
                    "Silver Donor",
                    "Contributor - 6-15 Donations",
                    0xFFC0C0C0  // Silver
            );
        } else if (donationCount >= BRONZE_THRESHOLD) {
            return new Badge(
                    R.drawable.badge_bronze,
                    "Bronze Donor",
                    "Beginner - 1-5 Donations",
                    0xFFCD7F32  // Bronze
            );
        } else {
            return new Badge(
                    R.drawable.badge_bronze,
                    "New Donor",
                    "Start your journey",
                    0xFF9E9E9E  // Gray
            );
        }
    }

    /**
     * Get progress to next badge level
     */
    public static String getProgressMessage(int donationCount) {
        if (donationCount >= DIAMOND_THRESHOLD) {
            return "Maximum level achieved! You're a Life Saver!";
        } else if (donationCount >= PLATINUM_THRESHOLD) {
            int remaining = DIAMOND_THRESHOLD - donationCount;
            return remaining + " more donations to Diamond level";
        } else if (donationCount >= GOLD_THRESHOLD) {
            int remaining = PLATINUM_THRESHOLD - donationCount;
            return remaining + " more donations to Platinum level";
        } else if (donationCount >= SILVER_THRESHOLD) {
            int remaining = GOLD_THRESHOLD - donationCount;
            return remaining + " more donations to Gold level";
        } else if (donationCount >= BRONZE_THRESHOLD) {
            int remaining = SILVER_THRESHOLD - donationCount;
            return remaining + " more donations to Silver level";
        } else {
            return "Make your first donation to earn Bronze badge";
        }
    }

    /**
     * Get motivational message based on donation count
     */
    public static String getMotivationalMessage(int donationCount) {
        if (donationCount >= DIAMOND_THRESHOLD) {
            return "🌟 You've saved countless lives! True Hero!";
        } else if (donationCount >= PLATINUM_THRESHOLD) {
            return "💎 Amazing dedication to saving lives!";
        } else if (donationCount >= GOLD_THRESHOLD) {
            return "🏆 Outstanding contribution to humanity!";
        } else if (donationCount >= SILVER_THRESHOLD) {
            return "⭐ Great work! Keep making a difference!";
        } else if (donationCount >= BRONZE_THRESHOLD) {
            return "👏 Good start! Continue your noble journey!";
        } else {
            return "💪 Begin your life-saving journey today!";
        }
    }

    /**
     * Calculate donation points (can be used for gamification)
     */
    public static int calculatePoints(int donationCount, int totalUnits) {
        return (donationCount * 100) + (totalUnits * 50);
    }
}
