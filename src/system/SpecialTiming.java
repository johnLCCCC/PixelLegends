
package system;

import java.util.Collections;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Central timing configuration for special skills.
 *
 * Animation duration comes from SpecialEffects.
 * This class determines when the actual skill action happens.
 *
 * Default behavior:
 * Action happens 16 ticks before the animation ends.
 *
 * Individual characters can override this using either:
 * 1. An offset from the end.
 * 2. A fixed animation frame.
 */
public final class SpecialTiming {

    // Default gap between skill activation and animation completion
    private static final int DEFAULT_ACTION_OFFSET = 16;

    private static final Map<String, TimingProfile> PROFILES =
            createProfiles();

    private SpecialTiming() {
        // Utility class
    }


    // =====================================================
    // CHARACTER CONFIGURATIONS
    // =====================================================

    private static Map<String, TimingProfile> createProfiles() {

        Map<String, TimingProfile> profiles = new HashMap<>();

        // -------------------------------------------------
        // DIVINE
        // -------------------------------------------------

        setOffset(profiles, "Saitama", 16);


        // -------------------------------------------------
        // SECRET
        // -------------------------------------------------

        setOffset(profiles, "Jinwoo", 16);
        setOffset(profiles, "Anos", 16);
        setOffset(profiles, "Yuji", 16);
        setOffset(profiles, "Frieren", 16);
        setOffset(profiles, "Rimuru", 16);


        // -------------------------------------------------
        // MYTHIC
        // -------------------------------------------------

        setOffset(profiles, "Julius", 16);
        setOffset(profiles, "Goku", 16);
        setOffset(profiles, "Gojo", 16);
        setOffset(profiles, "Sukuna", 16);
        setOffset(profiles, "Naruto", 16);
        setOffset(profiles, "Escanor", 16);
        setOffset(profiles, "Broly", 16);


        // -------------------------------------------------
        // LEGENDARY
        // -------------------------------------------------

        setOffset(profiles, "Orihime", 16);
        setOffset(profiles, "Ichigo", 16);
        setOffset(profiles, "Vegeta", 16);
        setOffset(profiles, "Itachi", 16);
        setOffset(profiles, "Luffy", 16);
        setOffset(profiles, "King", 16);
        setOffset(profiles, "Queen", 16);
        setOffset(profiles, "Makima", 16);
        setOffset(profiles, "Jotaro", 16);

        /*
         * All existing characters initially preserve the
         * original 16-tick rule.
         *
         * Future individual overrides can be added here.
         *
         * Examples:
         *
         * setOffset(profiles, "Rimuru", 20);
         * Means: action happens 20 ticks before the end.
         *
         * setFrame(profiles, "Julius", 45);
         * Means: action happens specifically at animation age 45.
         */

        return Collections.unmodifiableMap(profiles);
    }


    // =====================================================
    // CONFIGURATION HELPERS
    // =====================================================

    /**
     * Configure an action relative to the end of the animation.
     */
    private static void setOffset(
            Map<String, TimingProfile> profiles,
            String hero,
            int ticksBeforeEnd) {

        if (ticksBeforeEnd < 0) {
            throw new IllegalArgumentException(
                    "Action offset cannot be negative: " + hero
            );
        }

        profiles.put(
                normalize(hero),
                TimingProfile.offset(ticksBeforeEnd)
        );
    }


    /**
     * Configure an action at an exact animation age.
     */
    private static void setFrame(Map<String, TimingProfile> profiles, String hero, int actionFrame) {

        if (actionFrame < 1) {
            throw new IllegalArgumentException(
                    "Action frame must be at least 1: " + hero
            );
        }

        profiles.put(
                normalize(hero),
                TimingProfile.fixedFrame(actionFrame)
        );
    }


    // =====================================================
    // SHARED ACTION TIMING
    // =====================================================

    /**
     * Calculate the action frame for a character.
     *
     * @param heroName character name
     * @param duration total animation duration
     * @return animation age when the skill should activate,
     *         or -1 if there is no special animation
     */
    public static int actionTick(
            String heroName,
            int duration) {

        if (duration <= 0) {
            return -1;
        }

        TimingProfile profile =
                PROFILES.get(normalize(heroName));

        int tick;

        if (profile == null) {

            // Unconfigured characters use the shared default
            tick = duration - DEFAULT_ACTION_OFFSET;

        } else {

            tick = profile.resolve(duration);
        }

        // Keep the action inside the animation's usable frames.
        // The final frame is reserved for animation cleanup.
        int latestFrame = Math.max(1, duration - 1);

        return Math.max(
                1,
                Math.min(latestFrame, tick)
        );
    }


    // =====================================================
    // CHARACTER NAME NORMALIZATION
    // =====================================================

    private static String normalize(String name) {

        if (name == null) {
            return "";
        }

        return name.trim().toLowerCase(Locale.ROOT);
    }


    // =====================================================
    // TIMING PROFILE
    // =====================================================

    private static final class TimingProfile {

        private final int offsetFromEnd;
        private final int fixedFrame;

        private TimingProfile(
                int offsetFromEnd,
                int fixedFrame) {

            this.offsetFromEnd = offsetFromEnd;
            this.fixedFrame = fixedFrame;
        }


        private static TimingProfile offset(int amount) {

            return new TimingProfile(
                    amount,
                    -1
            );
        }


        private static TimingProfile fixedFrame(int frame) {

            return new TimingProfile(
                    -1,
                    frame
            );
        }


        private int resolve(int duration) {

            if (fixedFrame >= 1) {
                return fixedFrame;
            }

            return duration - offsetFromEnd;
        }
    }
}
