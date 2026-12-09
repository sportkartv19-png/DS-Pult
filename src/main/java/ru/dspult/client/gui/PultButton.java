package ru.dspult.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;

/** Плоская кнопка в стиле пульта с подсветкой акцентным цветом. */
public class PultButton extends GuiButton {
    private final int accent;
    public boolean lit;

    public PultButton(int id, int x, int y, int w, int h, String text, int accent) {
        super(id, x, y, w, h, text);
        this.accent = accent;
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
        if (!visible) return;
        hovered = mouseX >= x && mouseY >= y && mouseX < x + width && mouseY < y + height;

        int top, bottom, border, text;
        if (lit) {
            top = GuiPult.withAlpha(accent, 0xFF);
            bottom = GuiPult.mix(accent, 0xFF000000, 0.35f);
            border = GuiPult.mix(accent, 0xFFFFFFFF, 0.4f);
            text = 0xFF10141A;
        } else if (hovered) {
            top = 0xFF2F3A49;
            bottom = 0xFF222B37;
            border = accent;
            text = 0xFFFFFFFF;
        } else {
            top = 0xFF242C38;
            bottom = 0xFF1A2029;
            border = 0xFF3A4452;
            text = 0xFFC9D3E0;
        }
        if (lit) {
            Gui.drawRect(x - 2, y - 2, x + width + 2, y + height + 2, GuiPult.withAlpha(accent, 0x40));
        }
        Gui.drawRect(x, y, x + width, y + height, border);
        drawGradientRect(x + 1, y + 1, x + width - 1, y + height - 1, top, bottom);
        drawCenteredString(mc.fontRenderer, displayString, x + width / 2, y + (height - 8) / 2, text);
    }
}
