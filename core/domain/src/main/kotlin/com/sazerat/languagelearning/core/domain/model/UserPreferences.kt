package com.sazerat.languagelearning.core.domain.model

/** Minutes of practice a day the learner aims for (spec §4). */
public enum class DailyGoal(public val minutes: Int) {
    FIVE(minutes = 5),
    TEN(minutes = 10),
    TWENTY(minutes = 20),
    THIRTY(minutes = 30),
    ;

    public companion object {
        public val Default: DailyGoal = TEN
    }
}

/**
 * Choices kept on the device. The UI language (and native language) is not here: it is the
 * system's per-app language, so Android and the string resources follow it.
 */
public data class UserPreferences(
    /** `null` until chosen during onboarding. */
    val learningLanguage: LanguageCode? = null,
    val dailyGoal: DailyGoal = DailyGoal.Default,
    /** Shows IPA, pronunciation notes and exercises (spec §7). On by default: the setting is easy to miss. */
    val pronunciationHelp: Boolean = true,
    val onboardingDone: Boolean = false,
    /** Hour of the daily reminder notification, 0 to 23 (M2). */
    val reminderHour: Int = DEFAULT_REMINDER_HOUR,
) {
    /** The language being learnt; Romanian, the main content (spec §1), until one is chosen. */
    public val learningLanguageOrDefault: LanguageCode get() = learningLanguage ?: DEFAULT_LEARNING_LANGUAGE

    public companion object {
        public val DEFAULT_LEARNING_LANGUAGE: LanguageCode = LanguageCode("ro-RO")

        /** 7 pm: after work or school. */
        public const val DEFAULT_REMINDER_HOUR: Int = 19
    }
}
