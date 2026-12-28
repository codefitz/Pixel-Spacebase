package com.wafitz.pixelspacebase;

import com.wafitz.pixelspacebase.actors.hero.Hero;

// Inert hooks for every build except locally opted-in debug builds.
public final class DeveloperTools {
    public static final boolean ENABLED = false;
    public static boolean god() { return false; }
    public static void toggle() {}
    public static String toggleLabel() { return ""; }
    public static void show() {}
    public static void equip(Hero hero) {}
}
