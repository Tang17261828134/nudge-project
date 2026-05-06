package com.nudge.backend.common.constant;

public final class AppConstants {

    private AppConstants() {}

    // Token types
    public static final String TOKEN_TYPE_USER = "USER";
    public static final String TOKEN_TYPE_ADMIN = "ADMIN";

    // User status
    public static final int STATUS_DISABLED = 0;
    public static final int STATUS_ACTIVE = 1;

    // Mastery levels
    public static final int MASTERY_NEW = 0;
    public static final int MASTERY_LEARNING = 1;
    public static final int MASTERY_REVIEWING = 2;
    public static final int MASTERY_MASTERED = 3;

    // Session types
    public static final String SESSION_NEW = "NEW";
    public static final String SESSION_REVIEW = "REVIEW";

    // Session status
    public static final String SESSION_IN_PROGRESS = "IN_PROGRESS";
    public static final String SESSION_COMPLETED = "COMPLETED";
    public static final String SESSION_ABANDONED = "ABANDONED";

    // Question types
    public static final String QUIZ_MEANING_SELECT = "MEANING_SELECT";
    public static final String QUIZ_SPELLING = "SPELLING";
    public static final String QUIZ_LISTENING = "LISTENING";
    public static final String QUIZ_SENTENCE_FILL = "SENTENCE_FILL";

    // Feedback status
    public static final int FEEDBACK_PENDING = 0;
    public static final int FEEDBACK_PROCESSING = 1;
    public static final int FEEDBACK_RESOLVED = 2;

    // Badge condition types
    public static final String BADGE_STREAK_DAYS = "STREAK_DAYS";
    public static final String BADGE_WORDS_MASTERED = "WORDS_MASTERED";
    public static final String BADGE_TOTAL_DAYS = "TOTAL_DAYS";

    // Default values
    public static final int DEFAULT_DAILY_WORDS = 20;
    public static final int DEFAULT_PAGE_SIZE = 20;
}
