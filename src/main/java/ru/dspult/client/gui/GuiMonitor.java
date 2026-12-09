package ru.dspult.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import ru.dspult.tile.TileTransmitter;

/**
 * Монитор дежурного по станции. Слева - поле схемы станции (пока пустое, схема будет на следующем этапе),
 * справа - встроенный передатчик частот.
 */
public class GuiMonitor extends GuiPult {
    private static final int SCHEMA_W = 272;
    private static final int SCHEMA_H = 184;
    private PultButton toggle;

    public GuiMonitor(TileTransmitter te) {
        super(te.getPos(), te.getFrequency(), te.isActive(), 420, 236, CYAN);
    }

    @Override
    protected void buildButtons() {
        int rx = panelX + 14 + SCHEMA_W + 14;
        addFreqButtons(rx, panelY + 118, 20, 27, 24, 3, 0);
        toggle = new PultButton(ID_TOGGLE, rx, panelY + 150, 111, 26, "", ORANGE);
        buttonList.add(toggle);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawPanel(panelX, panelY, panelW, panelH, I18n.format("gui.dspult.monitor.title"));
        drawLamp(panelX + panelW - 12, panelY + 11, active, ORANGE);

        drawSchema(panelX + 14, panelY + 34);
        drawTransmitterColumn(panelX + 14 + SCHEMA_W + 14, panelY + 34);

        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawSchema(int x, int y) {
        // рамка и фон
        drawRect(x - 1, y - 1, x + SCHEMA_W + 1, y + SCHEMA_H + 1, withAlpha(CYAN, 0x90));
        drawGradientRect(x, y, x + SCHEMA_W, y + SCHEMA_H, 0xFF0A1220, 0xFF060A12);

        // сетка
        int gridColor = withAlpha(CYAN, 0x14);
        for (int gx = 0; gx <= SCHEMA_W; gx += 16) drawRect(x + gx, y, x + gx + 1, y + SCHEMA_H, gridColor);
        for (int gy = 0; gy <= SCHEMA_H; gy += 16) drawRect(x, y + gy, x + SCHEMA_W, y + gy + 1, gridColor);

        // бегущая линия
        long t = Minecraft.getSystemTime();
        int sy = (int) ((t / 25) % SCHEMA_H);
        drawGradientRect(x, y + sy, x + SCHEMA_W, y + Math.min(SCHEMA_H, sy + 14),
                withAlpha(CYAN, 0x00), withAlpha(CYAN, 0x16));

        // уголки
        int c = withAlpha(CYAN, 0xFF);
        corner(x + 3, y + 3, 1, 1, c);
        corner(x + SCHEMA_W - 3, y + 3, -1, 1, c);
        corner(x + 3, y + SCHEMA_H - 3, 1, -1, c);
        corner(x + SCHEMA_W - 3, y + SCHEMA_H - 3, -1, -1, c);

        // подписи
        fontRenderer.drawStringWithShadow(I18n.format("gui.dspult.scheme"), x + 10, y + 9, CYAN);
        drawCenteredString(fontRenderer, I18n.format("gui.dspult.scheme.empty"),
                x + SCHEMA_W / 2, y + SCHEMA_H / 2 - 8, TEXT_DIM);
        drawCenteredString(fontRenderer, I18n.format("gui.dspult.scheme.hint"),
                x + SCHEMA_W / 2, y + SCHEMA_H / 2 + 6, 0xFF4F5B6E);
    }

    private void corner(int x, int y, int dx, int dy, int color) {
        drawRect(Math.min(x, x + dx * 10), y, Math.max(x, x + dx * 10) + 1, y + 1, color);
        drawRect(x, Math.min(y, y + dy * 10), x + 1, Math.max(y, y + dy * 10) + 1, color);
    }

    private void drawTransmitterColumn(int x, int y) {
        int w = 111;
        drawRect(x - 1, y - 1, x + w + 1, y + 76, 0xFF303A48);
        drawGradientRect(x, y, x + w, y + 75, 0xFF121821, 0xFF0B0F15);
        fontRenderer.drawStringWithShadow(I18n.format("gui.dspult.transmitter.short"), x + 8, y + 7, ORANGE);
        drawCenteredString(fontRenderer, I18n.format("gui.dspult.frequency"), x + w / 2, y + 22, TEXT_DIM);
        drawInset(x + 26, y + 36, x + w - 26, y + 68);
        drawBigNumber(x + w / 2, y + 45, frequency, active ? ORANGE : TEXT);

        toggle.lit = active;
        toggle.displayString = I18n.format(active ? "gui.dspult.transmit.on" : "gui.dspult.transmit.off");
    }
}
