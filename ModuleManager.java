package dev.aura;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ModuleManager {
    public static final List<Module> MODULES = new ArrayList<>();

    public static void init() {
        MODULES.clear();

        // МИР
        MODULES.add(new Module("fullbright", "Яркость", "Светлее в темноте: гамма и ночное зрение", Module.Category.WORLD, 0xFFFFD84D, true)
                .addSetting(Module.Setting.slider("fullbright_val", "Яркость", 1000, 100, 1000, "%"))
                .addSetting(Module.Setting.mode("fullbright_mode", "Режим", List.of("Гамма", "Ночное зрение"), "Гамма")));

        MODULES.add(new Module("atmosphere", "Атмосфера", "Свой оттенок неба и тумана", Module.Category.WORLD, 0xFFFF85A1, false)
                .addSetting(Module.Setting.toggle("sky_tint", "Оттенок неба", true))
                .addSetting(Module.Setting.slider("sky_power", "Сила оттенка неба", 50, 0, 100, "%"))
                .addSetting(Module.Setting.toggle("fog_tint", "Оттенок тумана", false))
                .addSetting(Module.Setting.mode("fog_type", "Вид тумана", List.of("Однотонный", "Переливающийся", "Аврора", "Чёрная дыра"), "Аврора")));

        MODULES.add(new Module("item_physics", "Физика предметов", "Выпавшие предметы лежат на земле плашмя", Module.Category.WORLD, 0xFF4CE8FF, true)
                .addSetting(Module.Setting.toggle("item_rotate", "Вращаются", false))
                .addSetting(Module.Setting.toggle("rarity_beam", "Луч редкости", true)));

        MODULES.add(new Module("color_saturation", "Насыщенность цвета", "Сила цвета картинки игры", Module.Category.WORLD, 0xFFFFB74D, true)
                .addSetting(Module.Setting.slider("sat_val", "Насыщенность", 130, 50, 200, "%"))
                .addSetting(Module.Setting.slider("contrast_val", "Контраст", 100, 50, 150, "%"))
                .addSetting(Module.Setting.mode("look_preset", "Образ", List.of("Без образа", "Тёплый", "Холодный", "Нуар", "Dreamcore", "Плёнка", "По миру и времени"), "Тёплый"))
                .addSetting(Module.Setting.slider("look_power", "Сила образа", 90, 0, 100, "%")));

        MODULES.add(new Module("world_particles", "Частицы мира", "Атмосферные частицы вокруг игрока", Module.Category.WORLD, 0xFFFFE066, false)
                .addSetting(Module.Setting.toggle("cave_dust", "Пыль в пещерах", true)));

        MODULES.add(new Module("sonar", "Сонар", "Волна подсветки сущностей и блоков вокруг", Module.Category.WORLD, 0xFF52B788, false)
                .addSetting(Module.Setting.slider("sonar_radius", "Радиус", 16, 6, 32, " м")));

        MODULES.add(new Module("block_outline", "Контур блока", "Подсветка выделенного блока", Module.Category.WORLD, 0xFFFFFFFF, true));

        // БОЙ
        MODULES.add(new Module("anim_17", "Анимации 1.7", "Классические анимации удара и блока", Module.Category.COMBAT, 0xFFFFCA3A, true));
        MODULES.add(new Module("low_fire", "Низкий огонь", "Опускает огонь на экране ниже для обзора", Module.Category.COMBAT, 0xFFFF6B35, true)
                .addSetting(Module.Setting.slider("fire_height", "Высота огня", 35, 0, 100, "%")));
        MODULES.add(new Module("low_shield", "Низкий щит", "Опускает щит ниже в руке", Module.Category.COMBAT, 0xFFE09F3E, true)
                .addSetting(Module.Setting.slider("shield_offset", "Смещение щита", 45, 0, 100, "%")));
        MODULES.add(new Module("hit_particles", "Частицы удара", "Дополнительные эффекты при ударах", Module.Category.COMBAT, 0xFFFFD166, true)
                .addSetting(Module.Setting.mode("particle_style", "Вид частиц", List.of("Звёзды", "Сердца", "Искры", "Кристаллы"), "Звёзды")));
        MODULES.add(new Module("target_marker", "Маркер цели", "Стрелка над текущей целью", Module.Category.COMBAT, 0xFFFF4D4D, true));
        MODULES.add(new Module("sword_trail", "След меча", "Светящийся шлейф при взмахе оружием", Module.Category.COMBAT, 0xFF72EFDD, true));
        MODULES.add(new Module("kill_effect", "Эффект убийства", "Визуальный эффект при победе", Module.Category.COMBAT, 0xFFE5E5E5, true));
        MODULES.add(new Module("projectile_traj", "Траектория снаряда", "Подсветка полёта стрел и снарядов", Module.Category.COMBAT, 0xFF80FFDB, true));

        // ПЕРСОНАЖ
        MODULES.add(new Module("trails", "Следы", "Светящийся след по пути, где вы прошли", Module.Category.PLAYER, 0xFFB78CFF, true)
                .addSetting(Module.Setting.mode("trail_visual", "Вид", List.of("Лента", "Сплошная", "Линия", "Бусины", "Звёзды", "Рывок", "Плазма", "Аврора", "Кристаллы"), "Аврора"))
                .addSetting(Module.Setting.mode("trail_color_mode", "Окраска", List.of("Свой цвет", "Градиент", "Радуга"), "Радуга")));
        MODULES.add(new Module("skin_totem", "Тотем со скином", "Отображает ваш скин на тотеме бессмертия", Module.Category.PLAYER, 0xFFFFD166, false));

        // КАМЕРА
        MODULES.add(new Module("no_hurt_cam", "Без тряски от урона", "Убирает покачивание камеры при получении урона", Module.Category.CAMERA, 0xFFFFD166, true));
        MODULES.add(new Module("no_liquid_overlay", "Без жидкостей на экране", "Убирает затемнение под водой и в лаве", Module.Category.CAMERA, 0xFF4CC9F0, false));
        MODULES.add(new Module("no_view_bobbing", "Без покачивания", "Отключает тряску руки при ходьбе", Module.Category.CAMERA, 0xFFF77F00, true));
        MODULES.add(new Module("custom_fov", "Угол обзора", "Быстрое изменение угла обзора камеры", Module.Category.CAMERA, 0xFFADE8F4, true)
                .addSetting(Module.Setting.slider("fov_value", "Угол обзора", 95, 30, 130, "°")));
        MODULES.add(new Module("aspect_ratio", "Соотношение сторон", "Растяжение картинки по ширине", Module.Category.CAMERA, 0xFF90E0EF, false)
                .addSetting(Module.Setting.slider("aspect_val", "Пропорция", 1.33, 0.75, 2.0, "")));
        MODULES.add(new Module("motion_blur", "Размытие движения", "Плавный эффект движения камеры", Module.Category.CAMERA, 0xFF48CAE4, false)
                .addSetting(Module.Setting.slider("blur_power", "Сила", 40, 10, 100, "%")));

        // АНАРХИЯ / BEDWARS / SKYWARS
        MODULES.add(new Module("damage_vignette", "Красный край при ранении", "Красная виньетка при низком HP", Module.Category.ANARCHY, 0xFFE63946, false));
        MODULES.add(new Module("bed_outline", "Подсветка кровати", "Контур кроватей в радиусе", Module.Category.BEDWARS, 0xFFFF595E, true));
        MODULES.add(new Module("chest_highlight", "Подсветка сундуков", "Выделяет сундуки на островах", Module.Category.SKYWARS, 0xFFFFCA3A, true));
    }

    public static Module get(String id) {
        for (Module m : MODULES) {
            if (m.id.equals(id)) return m;
        }
        return null;
    }

    public static boolean isEnabled(String id) {
        Module m = get(id);
        return m != null && m.enabled;
    }

    public static double getSlider(String id, double def) {
        for (Module m : MODULES) {
            Module.Setting s = m.getSetting(id);
            if (s != null) return s.numVal;
        }
        return Config.data.sliderValues.getOrDefault(id, def);
    }

    public static String getMode(String id, String def) {
        for (Module m : MODULES) {
            Module.Setting s = m.getSetting(id);
            if (s != null) return s.modeVal;
        }
        return Config.data.modeValues.getOrDefault(id, def);
    }

    public static List<Module> byCategory(Module.Category cat) {
        if (cat == Module.Category.ALL) return MODULES;
        return MODULES.stream().filter(m -> m.category == cat).collect(Collectors.toList());
    }

    public static void onTick(MinecraftClient client) {
        if (client.player == null) return;

        Module fb = get("fullbright");
        if (fb != null && fb.enabled) {
            String mode = getMode("fullbright_mode", "Гамма");
            if ("Ночное зрение".equals(mode)) {
                client.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 220, 0, false, false, false));
            }
        }
    }
}
