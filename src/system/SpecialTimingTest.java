
package system;

import ui.SpecialEffects;

public class SpecialTimingTest {

    public static void main(String[] args) {

        String[] units = {
            // Divine
            "Saitama",

            // Secret
            "Jinwoo",
            "Anos",
            "Yuji",
            "Frieren",
            "Rimuru",

            // Mythic
            "Julius",
            "Goku",
            "Gojo",
            "Sukuna",
            "Naruto",
            "Escanor",
            "Broly",

            // Legendary
            "Orihime",
            "Ichigo",
            "Vegeta",
            "Itachi",
            "Luffy",
            "King",
            "Queen",
            "Makima",
            "Jotaro"
        };

        int total = 0;
        int missing = 0;
        int custom = 0;

        System.out.println("==============================================");
        System.out.println("       PIXELLEGENDS SPECIAL TIMING TEST");
        System.out.println("==============================================");

        for (String name : units) {

            int duration = SpecialEffects.ticks(name);

            int actionTick = SpecialTiming.actionTick(
                    name,
                    duration
            );

            int offset = duration > 0 && actionTick > 0
                    ? duration - actionTick
                    : -1;

            String status;

            if (duration <= 0) {

                status = "MISSING EFFECT";
                missing++;

            } else if (actionTick < 1 || actionTick >= duration) {

                status = "INVALID TIMING";
                missing++;

            } else if (offset == 16) {

                status = "OK - DEFAULT";
                
            } else {

                status = "CUSTOM TIMING";
                custom++;
            }

            System.out.printf(
                    "%-12s | Duration: %3d | Action: %3d | Offset: %3d | %s%n",
                    name,
                    duration,
                    actionTick,
                    offset,
                    status
            );

            total++;
        }

        System.out.println("==============================================");
        System.out.println("TOTAL UNITS: " + total);
        System.out.println("MISSING / INVALID: " + missing);
        System.out.println("CUSTOM TIMINGS: " + custom);
        System.out.println("==============================================");

        if (missing == 0) {
            System.out.println("RESULT: ALL UNITS HAVE VALID TIMING!");
        } else {
            System.out.println("RESULT: SOME UNITS NEED INVESTIGATION.");
        }
    }
}
