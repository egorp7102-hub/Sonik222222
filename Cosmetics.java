package dev.aura;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class Cosmetics {
    public enum Slot {
        CAPE("Плащи"),
        HEAD("Голова"),
        BODY("Тело"),
        BACK("Спина"),
        PETS("Питомцы"),
        EMOTES("Эмоции");

        public final String title;
        Slot(String title) { this.title = title; }
    }

    public enum Rarity {
        COMMON("Обычная", 0xFF9AA5B1),
        UNCOMMON("Необычная", 0xFF38B000),
        RARE("Редкая", 0xFF3A86FF),
        EPIC("Эпическая", 0xFF9D4EDD);

        public final String label;
        public final int color;
        Rarity(String label, int color) {
            this.label = label;
            this.color = color;
        }
    }

    public static class CosmeticItem {
        public final String id;
        public final String name;
        public final Slot slot;
        public final String subCategory;
        public final Rarity rarity;
        public final int price;
        public final int primaryColor;
        public final int secondaryColor;

        public CosmeticItem(String id, String name, Slot slot, String subCategory, Rarity rarity, int price, int primaryColor, int secondaryColor) {
            this.id = id;
            this.name = name;
            this.slot = slot;
            this.subCategory = subCategory;
            this.rarity = rarity;
            this.price = price;
            this.primaryColor = primaryColor;
            this.secondaryColor = secondaryColor;
        }
    }

    public static final List<CosmeticItem> ITEMS = new ArrayList<>();

    public static void init() {
        ITEMS.clear();

        ITEMS.add(new CosmeticItem("xmas_tree", "Ёлка на голове", Slot.HEAD, "Шляпы 159", Rarity.RARE, 700, 0xFF2D6A4F, 0xFFFFD166));
        ITEMS.add(new CosmeticItem("axolotl_hat", "Аксолотль на голове", Slot.HEAD, "Шляпы 159", Rarity.UNCOMMON, 360, 0xFFFFAFCC, 0xFFFFC8DD));
        ITEMS.add(new CosmeticItem("angel_halo_gold", "Ангельский нимб", Slot.HEAD, "Шляпы 159", Rarity.UNCOMMON, 360, 0xFFFFD60A, 0xFFFFF3B0));
        ITEMS.add(new CosmeticItem("angel_halo_silver", "Ангельский нимб", Slot.HEAD, "Шляпы 159", Rarity.UNCOMMON, 360, 0xFF72EFDD, 0xFFFFFFFF));
        ITEMS.add(new CosmeticItem("army_helmet", "Армейский шлем", Slot.HEAD, "Шляпы 159", Rarity.COMMON, 160, 0xFF8D99AE, 0xFF606C38));
        ITEMS.add(new CosmeticItem("bamboo_hat", "Бамбуковая шляпа", Slot.HEAD, "Шляпы 159", Rarity.COMMON, 160, 0xFFE9C46A, 0xFFF4A261));
        ITEMS.add(new CosmeticItem("cat_ears", "Кошачьи ушки", Slot.HEAD, "Уши и рога 32", Rarity.RARE, 420, 0xFF2B2D42, 0xFFFF8FA3));
        ITEMS.add(new CosmeticItem("demon_horns", "Рожки демона", Slot.HEAD, "Уши и рога 32", Rarity.EPIC, 650, 0xFFD90429, 0xFF8D0801));

        ITEMS.add(new CosmeticItem("angel_wings", "Белые крылья", Slot.BACK, "Крылья", Rarity.EPIC, 800, 0xFFFFFFFF, 0xFFCAF0F8));
        ITEMS.add(new CosmeticItem("black_katana", "Чёрная катана", Slot.BACK, "Оружие", Rarity.EPIC, 900, 0xFF1B1B1E, 0xFFFF4D6D));
        ITEMS.add(new CosmeticItem("shadow_wings", "Теневые крылья", Slot.BACK, "Крылья", Rarity.EPIC, 750, 0xFF240046, 0xFF9D4EDD));

        ITEMS.add(new CosmeticItem("aura_cape", "Плащ Aura", Slot.CAPE, "Все", Rarity.EPIC, 600, 0xFF7B2CBF, 0xFF4CC9F0));
        ITEMS.add(new CosmeticItem("star_cape", "Звёздный плащ", Slot.CAPE, "Все", Rarity.RARE, 450, 0xFF03045E, 0xFFFFD166));

        ITEMS.add(new CosmeticItem("neon_scarf", "Неоновый шарф", Slot.BODY, "Аксессуары", Rarity.RARE, 380, 0xFF00BBF9, 0xFFF15BB5));
        ITEMS.add(new CosmeticItem("mini_ghost", "Мини-призрак", Slot.PETS, "Питомцы", Rarity.RARE, 500, 0xFFF8F9FA, 0xFFADE8F4));
        ITEMS.add(new CosmeticItem("emote_wave", "Приветствие", Slot.EMOTES, "Эмоции", Rarity.COMMON, 200, 0xFF4CC9F0, 0xFFFFFFFF));
    }

    public static List<CosmeticItem> bySlot(Slot slot) {
        return ITEMS.stream().filter(i -> i.slot == slot).collect(Collectors.toList());
    }

    public static CosmeticItem getEquipped(Slot slot) {
        String id = Config.data.equippedCosmetics.get(slot.name());
        if (id == null) return null;
        for (CosmeticItem item : ITEMS) {
            if (item.id.equals(id)) return item;
        }
        return null;
    }

    public static void equip(CosmeticItem item) {
        Config.data.equippedCosmetics.put(item.slot.name(), item.id);
        Config.save();
    }

    public static void unequip(Slot slot) {
        Config.data.equippedCosmetics.remove(slot.name());
        Config.save();
    }
}
