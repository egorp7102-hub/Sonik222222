package dev.aura;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import java.util.List;

public class AuraScreen extends Screen {
    private enum TopTab {
        COSMETICS("Косметика"),
        VISUALS("Визуалы"),
        HUD("Экран"),
        UTILS("Утилиты"),
        SETTINGS("Настройки");

        final String title;
        TopTab(String title) { this.title = title; }
    }

    private TopTab currentTopTab = TopTab.VISUALS;
    private Module.Category currentCategory = Module.Category.ALL;
    private Module selectedModuleSettings = null;
    private Cosmetics.Slot currentCosmeticSlot = Cosmetics.Slot.HEAD;
    private String activeSubFilter = "Все";

    private float previewYaw = 25.0f;
    private boolean draggingPreview = false;
    private double lastMouseX = 0;

    public AuraScreen() {
        super(Text.translatable("screen.aura.title"));
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, this.width, this.height, 0xB80E1117);

        int boxW = Math.min(780, this.width - 24);
        int boxH = Math.min(450, this.height - 24);
        int x = (this.width - boxW) / 2;
        int y = (this.height - boxH) / 2;

        drawRoundedBox(ctx, x, y, boxW, boxH, 0xF0181C24, 0xFF2B3240);
        renderTopBar(ctx, x, y, boxW, mouseX, mouseY);

        int contentY = y + 44;
        int contentH = boxH - 52;

        if (currentTopTab == TopTab.COSMETICS) {
            renderCosmeticsTab(ctx, x + 12, contentY, boxW - 24, contentH, mouseX, mouseY);
        } else if (currentTopTab == TopTab.VISUALS || currentTopTab == TopTab.UTILS) {
            renderModulesTab(ctx, x + 12, contentY, boxW - 24, contentH, mouseX, mouseY);
        } else if (currentTopTab == TopTab.HUD) {
            ctx.drawCenteredTextWithShadow(this.textRenderer, "Экран и камера: Угол обзора, Соотношение сторон, Низкий огонь и щит настраиваются в модулях", x + boxW / 2, contentY + 40, 0xFFE2E8F0);
        } else {
            ctx.drawCenteredTextWithShadow(this.textRenderer, "Aura Client v1.4.0 (Fabric 1.21.11) — Конфиг: config/aura-client.json", x + boxW / 2, contentY + 40, 0xFFE2E8F0);
        }

        if (selectedModuleSettings != null) {
            renderModuleSettingsModal(ctx, x, y, boxW, boxH, mouseX, mouseY);
        }

        super.render(ctx, mouseX, mouseY, delta);
    }

    private void renderTopBar(DrawContext ctx, int x, int y, int boxW, int mouseX, int mouseY) {
        ctx.fill(x, y, x + boxW, y + 36, 0xFF12151C);
        ctx.drawTextWithShadow(this.textRenderer, "AURA", x + 14, y + 14, 0xFF8EA8FF);

        int tabX = x + 70;
        for (TopTab tab : TopTab.values()) {
            int w = this.textRenderer.getWidth(tab.title) + 20;
            boolean active = (tab == currentTopTab);
            boolean hover = isHovered(mouseX, mouseY, tabX, y + 6, w, 24);
            int bg = active ? 0xFF6B8CFF : (hover ? 0xFF283040 : 0xFF1E2430);
            drawRoundedBox(ctx, tabX, y + 6, w, 24, bg, active ? 0xFF9DB4FF : 0xFF2F3747);
            ctx.drawCenteredTextWithShadow(this.textRenderer, tab.title, tabX + w / 2, y + 14, 0xFFFFFFFF);
            tabX += w + 6;
        }
    }

    private void renderModulesTab(DrawContext ctx, int x, int y, int w, int h, int mouseX, int mouseY) {
        int catX = x;
        for (Module.Category cat : Module.Category.values()) {
            int count = ModuleManager.byCategory(cat).size();
            String label = cat.title + " " + count;
            int cw = this.textRenderer.getWidth(label) + 14;
            if (catX + cw > x + w) break;

            boolean active = (cat == currentCategory);
            int bg = active ? 0xFF7B9CFF : 0xFF212632;
            drawRoundedBox(ctx, catX, y, cw, 22, bg, active ? 0xFFA5BDFF : 0xFF31394A);
            ctx.drawCenteredTextWithShadow(this.textRenderer, label, catX + cw / 2, y + 7, active ? 0xFF0F131A : 0xFFE2E8F0);
            catX += cw + 6;
        }

        List<Module> list = ModuleManager.byCategory(currentCategory);
        int cols = 3;
        int gap = 8;
        int cardW = (w - gap * (cols - 1)) / cols;
        int cardH = 38;
        int startY = y + 30;

        for (int i = 0; i < list.size(); i++) {
            int col = i % cols;
            int row = i / cols;
            int cx = x + col * (cardW + gap);
            int cy = startY + row * (cardH + gap);
            if (cy + cardH > y + h) break;

            Module m = list.get(i);
            int bg = m.enabled ? 0xFF1F3829 : 0xFF202530;
            int border = m.enabled ? 0xFF4F7CAC : 0xFF323A4A;
            drawRoundedBox(ctx, cx, cy, cardW, cardH, bg, border);

            ctx.fill(cx + 8, cy + 9, cx + 28, cy + 29, m.iconColor);
            ctx.drawTextWithShadow(this.textRenderer, m.name, cx + 35, cy + 15, 0xFFFFFFFF);

            int togX = cx + cardW - 36;
            int togY = cy + 12;
            drawToggle(ctx, togX, togY, m.enabled);

            if (!m.settings.isEmpty()) {
                int gearX = togX - 22;
                drawRoundedBox(ctx, gearX, togY - 1, 18, 16, 0x44FFFFFF, 0x66FFFFFF);
                ctx.drawCenteredTextWithShadow(this.textRenderer, "⚙", gearX + 9, togY + 3, 0xFFFFFFFF);
            }
        }
    }

    private void renderCosmeticsTab(DrawContext ctx, int x, int y, int w, int h, int mouseX, int mouseY) {
        int leftW = 195;
        int rightX = x + leftW + 12;
        int rightW = w - leftW - 12;

        drawRoundedBox(ctx, x, y, leftW, h, 0xFF5A4314, 0xFFE5B93C);
        ctx.drawCenteredTextWithShadow(this.textRenderer, "Предпросмотр", x + leftW / 2, y + 10, 0xFFFFF3B0);

        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player != null) {
            InventoryScreen.drawEntity(
                    ctx,
                    x + 14,
                    y + 22,
                    x + leftW - 14,
                    y + h - 14,
                    60,
                    0.0625F,
                    x + leftW / 2.0f + (float) Math.sin(Math.toRadians(previewYaw)) * 45f,
                    y + h / 2.0f,
                    mc.player
            );
        }

        int slotCount = Cosmetics.Slot.values().length;
        int slotGap = 6;
        int slotW = (rightW - slotGap * (slotCount - 1)) / slotCount;
        for (int i = 0; i < slotCount; i++) {
            Cosmetics.Slot slot = Cosmetics.Slot.values()[i];
            int sx = rightX + i * (slotW + slotGap);
            boolean active = (slot == currentCosmeticSlot);
            int bg = active ? 0xFFFFC300 : 0xFF232936;
            drawRoundedBox(ctx, sx, y, slotW, 30, bg, active ? 0xFFFFEA00 : 0xFF343D4F);
            ctx.drawCenteredTextWithShadow(this.textRenderer, slot.title, sx + slotW / 2, y + 11, active ? 0xFF141414 : 0xFFFFFFFF);
        }

        int filterY = y + 36;
        String[] filters = {"Шляпы 159", "Причёски 122", "Лицо 52", "Уши и рога 32"};
        int fx = rightX;
        for (String f : filters) {
            int fw = this.textRenderer.getWidth(f) + 12;
            boolean act = f.equals(activeSubFilter);
            drawRoundedBox(ctx, fx, filterY, fw, 18, act ? 0xFF3A4458 : 0xFF1E2430, 0xFF343D4F);
            ctx.drawCenteredTextWithShadow(this.textRenderer, f, fx + fw / 2, filterY + 5, 0xFFE2E8F0);
            fx += fw + 4;
        }

        int unequipW = 58;
        int unequipX = rightX + rightW - unequipW;
        drawRoundedBox(ctx, unequipX, filterY, unequipW, 18, 0xFF3B2328, 0xFFE63946);
        ctx.drawCenteredTextWithShadow(this.textRenderer, "Снять", unequipX + unequipW / 2, filterY + 5, 0xFFFFCCD5);

        List<Cosmetics.CosmeticItem> items = Cosmetics.bySlot(currentCosmeticSlot);
        Cosmetics.CosmeticItem equipped = Cosmetics.getEquipped(currentCosmeticSlot);

        int cols = 4;
        int gap = 8;
        int cardW = (rightW - gap * (cols - 1)) / cols;
        int cardH = 92;
        int gridY = filterY + 24;

        for (int i = 0; i < items.size(); i++) {
            int col = i % cols;
            int row = i / cols;
            int ix = rightX + col * (cardW + gap);
            int iy = gridY + row * (cardH + gap);
            if (iy + cardH > y + h) break;

            Cosmetics.CosmeticItem item = items.get(i);
            boolean isEq = (equipped != null && equipped.id.equals(item.id));
            int bg = isEq ? 0xFF253A2E : 0xFF222834;
            int border = isEq ? 0xFF52B788 : item.rarity.color;

            drawRoundedBox(ctx, ix, iy, cardW, cardH, bg, border);

            int iconSize = 28;
            int iconX = ix + (cardW - iconSize) / 2;
            ctx.fill(iconX, iy + 8, iconX + iconSize, iy + 8 + iconSize, item.primaryColor | 0xFF000000);
            ctx.fill(iconX + 6, iy + 14, iconX + iconSize - 6, iy + 8 + iconSize - 6, item.secondaryColor | 0xFF000000);

            ctx.drawCenteredTextWithShadow(this.textRenderer, item.rarity.label, ix + cardW / 2, iy + 42, item.rarity.color);
            String shortName = item.name.length() > 14 ? item.name.substring(0, 13) + "…" : item.name;
            ctx.drawCenteredTextWithShadow(this.textRenderer, shortName, ix + cardW / 2, iy + 55, 0xFFFFFFFF);

            String bottomLabel = isEq ? "Надето" : ("◆ " + item.price);
            int bottomColor = isEq ? 0xFF80ED99 : 0xFFFF758F;
            ctx.drawCenteredTextWithShadow(this.textRenderer, bottomLabel, ix + cardW / 2, iy + 70, bottomColor);
        }
    }

    private void renderModuleSettingsModal(DrawContext ctx, int winX, int winY, int winW, int winH, int mouseX, int mouseY) {
        ctx.fill(winX, winY, winX + winW, winY + winH, 0x99000000);

        int mw = 350;
        int mh = 330;
        int mx = winX + (winW - mw) / 2;
        int my = winY + (winH - mh) / 2;

        drawRoundedBox(ctx, mx, my, mw, mh, 0xFA1E232D, 0xFF6B8CFF);

        ctx.fill(mx + 14, my + 14, mx + 46, my + 46, selectedModuleSettings.iconColor);
        ctx.drawTextWithShadow(this.textRenderer, selectedModuleSettings.name, mx + 54, my + 16, 0xFFFFFFFF);
        ctx.drawTextWithShadow(this.textRenderer, selectedModuleSettings.description, mx + 54, my + 30, 0xFF94A3B8);
        ctx.drawTextWithShadow(this.textRenderer, "✕", mx + mw - 20, my + 14, 0xFFFFFFFF);

        String stateText = selectedModuleSettings.enabled ? "Выключить" : "Включить";
        drawRoundedBox(ctx, mx + 14, my + 54, (mw - 34) / 2, 20, selectedModuleSettings.enabled ? 0xFF2D3748 : 0xFF7B9CFF, 0xFF4A5568);
        ctx.drawCenteredTextWithShadow(this.textRenderer, stateText, mx + 14 + (mw - 34) / 4, my + 60, 0xFFFFFFFF);

        drawRoundedBox(ctx, mx + 14 + (mw - 34) / 2 + 6, my + 54, (mw - 34) / 2, 20, 0xFF252B38, 0xFF4A5568);
        ctx.drawCenteredTextWithShadow(this.textRenderer, "Нет", mx + 14 + (mw - 34) / 2 + 6 + (mw - 34) / 4, my + 60, 0xFFFFFFFF);

        int sy = my + 84;
        for (Module.Setting s : selectedModuleSettings.settings) {
            if (s.type == Module.Setting.Type.TOGGLE) {
                ctx.drawTextWithShadow(this.textRenderer, s.name, mx + 16, sy + 4, 0xFFE2E8F0);
                drawToggle(ctx, mx + mw - 46, sy + 2, s.boolVal);
                sy += 26;
            } else if (s.type == Module.Setting.Type.SLIDER) {
                String valStr = String.format("%.0f%s", s.numVal, s.suffix);
                ctx.drawTextWithShadow(this.textRenderer, s.name, mx + 16, sy, 0xFFE2E8F0);
                ctx.drawTextWithShadow(this.textRenderer, valStr, mx + mw - 16 - this.textRenderer.getWidth(valStr), sy, 0xFFFFFFFF);

                int barX = mx + 16;
                int barY = sy + 12;
                int barW = mw - 32;
                ctx.fill(barX, barY, barX + barW, barY + 4, 0xFF3A4252);
                double pct = (s.numVal - s.min) / (s.max - s.min);
                int fillW = (int) (barW * MathHelper.clamp(pct, 0, 1));
                ctx.fill(barX, barY, barX + fillW, barY + 4, 0xFF8EA8FF);
                ctx.fill(barX + fillW - 4, barY - 3, barX + fillW + 4, barY + 7, 0xFFFFFFFF);
                sy += 28;
            } else if (s.type == Module.Setting.Type.MODE) {
                ctx.drawTextWithShadow(this.textRenderer, s.name, mx + 16, sy, 0xFFE2E8F0);
                sy += 13;
                int bx = mx + 16;
                for (String mode : s.modes) {
                    int bw = this.textRenderer.getWidth(mode) + 10;
                    if (bx + bw > mx + mw - 16) {
                        bx = mx + 16;
                        sy += 19;
                    }
                    boolean act = mode.equals(s.modeVal);
                    drawRoundedBox(ctx, bx, sy, bw, 16, act ? 0xFFFFFFFF : 0xFF2B3240, 0xFF4A5568);
                    ctx.drawCenteredTextWithShadow(this.textRenderer, mode, bx + bw / 2, sy + 4, act ? 0xFF111827 : 0xFFE2E8F0);
                    bx += bw + 4;
                }
                sy += 24;
            }
        }

        drawRoundedBox(ctx, mx + 14, my + mh - 32, mw - 28, 20, 0xFF283040, 0xFF4A5568);
        ctx.drawCenteredTextWithShadow(this.textRenderer, "Сбросить", mx + mw / 2, my + mh - 26, 0xFFE2E8F0);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int boxW = Math.min(780, this.width - 24);
        int boxH = Math.min(450, this.height - 24);
        int x = (this.width - boxW) / 2;
        int y = (this.height - boxH) / 2;

        if (selectedModuleSettings != null) {
            int mw = 350;
            int mh = 330;
            int mx = x + (boxW - mw) / 2;
            int my = y + (boxH - mh) / 2;

            if (isHovered(mouseX, mouseY, mx + mw - 26, my + 8, 22, 22) || !isHovered(mouseX, mouseY, mx, my, mw, mh)) {
                selectedModuleSettings = null;
                return true;
            }

            if (isHovered(mouseX, mouseY, mx + 14, my + 54, (mw - 34) / 2, 20)) {
                selectedModuleSettings.toggle();
                return true;
            }

            if (isHovered(mouseX, mouseY, mx + 14, my + mh - 32, mw - 28, 20)) {
                selectedModuleSettings.resetAll();
                return true;
            }

            int sy = my + 84;
            for (Module.Setting s : selectedModuleSettings.settings) {
                if (s.type == Module.Setting.Type.TOGGLE) {
                    if (isHovered(mouseX, mouseY, mx + 16, sy, mw - 32, 20)) {
                        s.boolVal = !s.boolVal;
                        Config.data.enabledModules.put(s.id, s.boolVal);
                        Config.save();
                        return true;
                    }
                    sy += 26;
                } else if (s.type == Module.Setting.Type.SLIDER) {
                    if (isHovered(mouseX, mouseY, mx + 16, sy + 6, mw - 32, 16)) {
                        double pct = MathHelper.clamp((mouseX - (mx + 16)) / (mw - 32), 0, 1);
                        s.numVal = s.min + pct * (s.max - s.min);
                        Config.data.sliderValues.put(s.id, s.numVal);
                        Config.save();
                        return true;
                    }
                    sy += 28;
                } else if (s.type == Module.Setting.Type.MODE) {
                    sy += 13;
                    int bx = mx + 16;
                    for (String mode : s.modes) {
                        int bw = this.textRenderer.getWidth(mode) + 10;
                        if (bx + bw > mx + mw - 16) {
                            bx = mx + 16;
                            sy += 19;
                        }
                        if (isHovered(mouseX, mouseY, bx, sy, bw, 16)) {
                            s.modeVal = mode;
                            Config.data.modeValues.put(s.id, mode);
                            Config.save();
                            return true;
                        }
                        bx += bw + 4;
                    }
                    sy += 24;
                }
            }
            return true;
        }

        int tabX = x + 70;
        for (TopTab tab : TopTab.values()) {
            int w = this.textRenderer.getWidth(tab.title) + 20;
            if (isHovered(mouseX, mouseY, tabX, y + 6, w, 24)) {
                currentTopTab = tab;
                return true;
            }
            tabX += w + 6;
        }

        int contentY = y + 44;
        int contentH = boxH - 52;

        if (currentTopTab == TopTab.VISUALS || currentTopTab == TopTab.UTILS) {
            int catX = x + 12;
            for (Module.Category cat : Module.Category.values()) {
                int count = ModuleManager.byCategory(cat).size();
                String label = cat.title + " " + count;
                int cw = this.textRenderer.getWidth(label) + 14;
                if (isHovered(mouseX, mouseY, catX, contentY, cw, 22)) {
                    currentCategory = cat;
                    return true;
                }
                catX += cw + 6;
            }

            List<Module> list = ModuleManager.byCategory(currentCategory);
            int cols = 3;
            int gap = 8;
            int cardW = (boxW - 24 - gap * (cols - 1)) / cols;
            int cardH = 38;
            int startY = contentY + 30;

            for (int i = 0; i < list.size(); i++) {
                int col = i % cols;
                int row = i / cols;
                int cx = (x + 12) + col * (cardW + gap);
                int cy = startY + row * (cardH + gap);
                if (cy + cardH > contentY + contentH) break;

                Module m = list.get(i);
                int togX = cx + cardW - 36;
                int gearX = togX - 22;

                if (!m.settings.isEmpty() && isHovered(mouseX, mouseY, gearX, cy + 8, 20, 22)) {
                    selectedModuleSettings = m;
                    return true;
                }
                if (isHovered(mouseX, mouseY, cx, cy, cardW, cardH)) {
                    m.toggle();
                    return true;
                }
            }
        } else if (currentTopTab == TopTab.COSMETICS) {
            int cx = x + 12;
            int cw = boxW - 24;
            int leftW = 195;
            int rightX = cx + leftW + 12;
            int rightW = cw - leftW - 12;

            if (isHovered(mouseX, mouseY, cx, contentY, leftW, contentH)) {
                draggingPreview = true;
                lastMouseX = mouseX;
                return true;
            }

            int slotCount = Cosmetics.Slot.values().length;
            int slotGap = 6;
            int slotW = (rightW - slotGap * (slotCount - 1)) / slotCount;
            for (int i = 0; i < slotCount; i++) {
                Cosmetics.Slot slot = Cosmetics.Slot.values()[i];
                int sx = rightX + i * (slotW + slotGap);
                if (isHovered(mouseX, mouseY, sx, contentY, slotW, 30)) {
                    currentCosmeticSlot = slot;
                    return true;
                }
            }

            int filterY = contentY + 36;
            int unequipW = 58;
            int unequipX = rightX + rightW - unequipW;
            if (isHovered(mouseX, mouseY, unequipX, filterY, unequipW, 18)) {
                Cosmetics.unequip(currentCosmeticSlot);
                return true;
            }

            List<Cosmetics.CosmeticItem> items = Cosmetics.bySlot(currentCosmeticSlot);
            int cols = 4;
            int gap = 8;
            int cardW = (rightW - gap * (cols - 1)) / cols;
            int cardH = 92;
            int gridY = filterY + 24;

            for (int i = 0; i < items.size(); i++) {
                int col = i % cols;
                int row = i / cols;
                int ix = rightX + col * (cardW + gap);
                int iy = gridY + row * (cardH + gap);
                if (iy + cardH > contentY + contentH) break;

                if (isHovered(mouseX, mouseY, ix, iy, cardW, cardH)) {
                    Cosmetics.equip(items.get(i));
                    return true;
                }
            }
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (draggingPreview) {
            previewYaw += (float) (mouseX - lastMouseX) * 1.5f;
            lastMouseX = mouseX;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggingPreview = false;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    private void drawToggle(DrawContext ctx, int x, int y, boolean state) {
        drawRoundedBox(ctx, x, y, 28, 14, state ? 0xFF9DB4FF : 0xFF374151, 0x55FFFFFF);
        int knobX = state ? x + 15 : x + 2;
        ctx.fill(knobX, y + 2, knobX + 11, y + 12, 0xFFFFFFFF);
    }

    private void drawRoundedBox(DrawContext ctx, int x, int y, int w, int h, int fill, int border) {
        ctx.fill(x, y, x + w, y + h, fill);
        ctx.fill(x, y, x + w, y + 1, border);
        ctx.fill(x, y + h - 1, x + w, y + h, border);
        ctx.fill(x, y, x + 1, y + h, border);
        ctx.fill(x + w - 1, y, x + w, y + h, border);
    }

    private boolean isHovered(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
