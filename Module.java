package dev.aura;

import java.util.ArrayList;
import java.util.List;

public class Module {
    public enum Category {
        ALL("Все"),
        COMBAT("Бой"),
        WORLD("Мир"),
        PLAYER("Персонаж"),
        CAMERA("Камера"),
        ANARCHY("Анархия"),
        BEDWARS("BedWars"),
        SKYWARS("SkyWars");

        public final String title;
        Category(String title) { this.title = title; }
    }

    public static class Setting {
        public enum Type { TOGGLE, SLIDER, MODE }
        public final String id;
        public final String name;
        public final Type type;
        public final boolean defBool;
        public final double defNum;
        public final String defMode;

        public boolean boolVal;
        public double numVal, min, max;
        public String suffix;
        public List<String> modes;
        public String modeVal;

        public static Setting toggle(String id, String name, boolean def) {
            Setting s = new Setting(id, name, Type.TOGGLE, def, 0, null);
            s.boolVal = Config.data.enabledModules.getOrDefault(id, def);
            return s;
        }

        public static Setting slider(String id, String name, double def, double min, double max, String suffix) {
            Setting s = new Setting(id, name, Type.SLIDER, false, def, null);
            s.numVal = Config.data.sliderValues.getOrDefault(id, def);
            s.min = min;
            s.max = max;
            s.suffix = suffix;
            return s;
        }

        public static Setting mode(String id, String name, List<String> modes, String def) {
            Setting s = new Setting(id, name, Type.MODE, false, 0, def);
            s.modes = modes;
            s.modeVal = Config.data.modeValues.getOrDefault(id, def);
            return s;
        }

        private Setting(String id, String name, Type type, boolean defBool, double defNum, String defMode) {
            this.id = id;
            this.name = name;
            this.type = type;
            this.defBool = defBool;
            this.defNum = defNum;
            this.defMode = defMode;
        }

        public void reset() {
            if (type == Type.TOGGLE) {
                boolVal = defBool;
                Config.data.enabledModules.put(id, boolVal);
            } else if (type == Type.SLIDER) {
                numVal = defNum;
                Config.data.sliderValues.put(id, numVal);
            } else if (type == Type.MODE) {
                modeVal = defMode;
                Config.data.modeValues.put(id, modeVal);
            }
            Config.save();
        }
    }

    public final String id;
    public final String name;
    public final String description;
    public final Category category;
    public final int iconColor;
    public final boolean defaultEnabled;
    public boolean enabled;
    public final List<Setting> settings = new ArrayList<>();

    public Module(String id, String name, String description, Category category, int iconColor, boolean defaultEnabled) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.iconColor = iconColor;
        this.defaultEnabled = defaultEnabled;
        this.enabled = Config.data.enabledModules.getOrDefault(id, defaultEnabled);
    }

    public Module addSetting(Setting setting) {
        settings.add(setting);
        return this;
    }

    public void toggle() {
        setEnabled(!enabled);
    }

    public void setEnabled(boolean state) {
        this.enabled = state;
        Config.data.enabledModules.put(id, state);
        Config.save();
    }

    public void resetAll() {
        setEnabled(defaultEnabled);
        for (Setting s : settings) {
            s.reset();
        }
    }

    public Setting getSetting(String settingId) {
        for (Setting s : settings) {
            if (s.id.equals(settingId)) return s;
        }
        return null;
    }
}
