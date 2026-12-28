package com.sunnyslopes.noslimefinder;

import java.util.List;
import java.util.Map;

/**
 * Version choices. Merged entries keep one cubiomes representative and show
 * the version range in the label (e.g. "1.21.4~26.1").
 */
public final class GameVersions {

    public record Option(String label, String mc) {
        @Override public String toString() { return label; }
    }

    /** Fixed group list; no "show all versions" option. */
    public static final List<Option> GROUPS = List.of(
        new Option("1.18", "1.18"),
        new Option("1.19", "1.19.2"),
        new Option("1.20~1.21.3", "1.21.3"),
        new Option("1.21.4~26.1", "26.1"),
        new Option("26.2", "26.2"),
        new Option("26.3", "26.3"),
        // "latest" is resolved to MC_NEWEST by the JNI bridge fallback.
        new Option("26.4+", "latest")
    );

    public static final String DEFAULT_LABEL = "26.4+";

    /**
     * Representatives written by older versions of the GUI. They are folded
     * into the tier that now contains that game version so saved configs keep
     * working after the dropdown was regrouped.
     */
    private static final Map<String, String> LEGACY_MC_ALIASES = Map.of(
        "1.19.4", "1.21.3", // old "1.20" -> 1.20~1.21.3
        "1.21.4", "26.1",   // old "1.21.4" -> 1.21.4~26.1
        "26.4", "latest"    // old "26.4" -> 26.4+
    );

    private static String versionPart(String label) {
        if (label == null) return "";
        int p = label.indexOf('（');
        if (p < 0) p = label.indexOf('(');
        return (p >= 0 ? label.substring(0, p) : label).trim();
    }

    public static Option find(String label) {
        if (label == null) return null;
        for (Option o : GROUPS) {
            if (o.label().equals(label)) return o;
        }
        // Also accept the plain version/range without the biome annotation.
        String version = versionPart(label);
        for (Option o : GROUPS) {
            if (versionPart(o.label()).equals(version)) return o;
        }
        return null;
    }

    /** Maps a saved MC representative (including legacy ones) to a tier's MC. */
    public static String canonicalMc(String savedMc) {
        if (savedMc == null) return null;
        String mc = savedMc.trim();
        for (Option o : GROUPS) {
            if (o.mc().equals(mc)) return mc;
        }
        return LEGACY_MC_ALIASES.get(mc);
    }

    public static String mcForLabel(String label) {
        Option o = find(label);
        return o == null ? "latest" : o.mc();
    }

    private GameVersions() {}
}
