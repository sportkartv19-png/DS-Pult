package ru.dspult.client.gui;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.math.BlockPos;
import ru.dspult.DsPultMod;
import ru.dspult.net.PacketConfig;
import ru.dspult.util.FrequencyManager;

import java.io.IOException;

/** Общая основа интерфейсов мода: тёмная панель пульта, выбор частоты, лампы. */
public abstract class GuiPult extends GuiScreen {
    public static final int ORANGE = 0xFFFF9A2E;
    public static final int CYAN = 0xFF35D6FF;
    public static final int TEXT = 0xFFE6EDF7;
    public static final int TEXT_DIM = 0xFF7F8CA0;

    protected static final int ID_M10 = 0;
    protected static final int ID_M1 = 1;
    protected static final int ID_P1 = 2;
    protected static final int ID_P10 = 3;
    protected static final int ID_TOGGLE = 10;

    protected final BlockPos pos;
    protected int frequency;
    protected boolean active;
    protected final int panelW;
    protected final int panelH;
    protected int panelX;
    protected int panelY;
    protected final int accent;

    protected GuiPult(BlockPos pos, int frequency, boolean active, int w, int h, int accent) {
        this.pos = pos;
        this.frequency = frequency;
        this.active = active;
        this.panelW = w;
        this.panelH = h;
        this.accent = accent;
    }

    public static int withAlpha(int color, int alpha) {
        return (alpha << 24) | (color & 0xFFFFFF);
    }

    public static int mix(int a, int b, float t) {
        int ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
        int br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
        int r = (int) (ar + (br - ar) * t);
        int g = (int) (ag + (bg - ag) * t);
        int bl = (int) (ab + (bb - ab) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void initGui() {
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;
        buttonList.clear();
        buildButtons();
    }

    protected abstract void buildButtons();

    /** Ряд кнопок -10, -1 [середина] +1, +10. midW = 0 - без промежутка под число. */
    protected void addFreqButtons(int x, int y, int h, int w10, int w1, int gap, int midW) {
        int x2 = x + w10 + gap;
        int midBlock = midW > 0 ? midW + 2 * gap : gap;
        int x3 = x2 + w1 + midBlock;
        int x4 = x3 + w1 + gap;
        buttonList.add(new PultButton(ID_M10, x, y, w10, h, "-10", accent));
        buttonList.add(new PultButton(ID_M1, x2, y, w1, h, "-1", accent));
        buttonList.add(new PultButton(ID_P1, x3, y, w1, h, "+1", accent));
        buttonList.add(new PultButton(ID_P10, x4, y, w10, h, "+10", accent));
    }

    @Override
    protected void actionPerformed(GuiButton button) throws IOException {
        switch (button.id) {
            case ID_M10: changeFrequency(-10); break;
            case ID_M1: changeFrequency(-1); break;
            case ID_P1: changeFrequency(1); break;
            case ID_P10: changeFrequency(10); break;
            case ID_TOGGLE:
                active = !active;
                sendConfig();
                break;
            default: break;
        }
    }

    protected void changeFrequency(int delta) {
        frequency = FrequencyManager.clamp(frequency + delta);
        sendConfig();
    }

    protected void sendConfig() {
        DsPultMod.network.sendToServer(new PacketConfig(pos, frequency, active));
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) throws IOException {
        super.keyTyped(typedChar, keyCode);
        if (keyCode == mc.gameSettings.keyBindInventory.getKeyCode()) {
            mc.player.closeScreen();
        }
    }

    // ---------- рисование ----------

    protected void drawPanel(int x, int y, int w, int h, String title) {
        drawRect(x - 3, y - 3, x + w + 3, y + h + 3, 0x55000000);
        drawRect(x - 1, y - 1, x + w + 1, y + h + 1, withAlpha(accent, 0xB0));
        drawGradientRect(x, y, x + w, y + h, 0xF2171D27, 0xF20C1016);
        // шапка
        drawGradientRect(x, y, x + w, y + 22, withAlpha(accent, 0x40), withAlpha(accent, 0x10));
        drawRect(x, y + 22, x + w, y + 23, withAlpha(accent, 0xC0));
        drawRect(x + 8, y + 8, x + 12, y + 14, accent);
        fontRenderer.drawStringWithShadow(title, x + 18, y + 7, TEXT);
    }

    protected void drawLamp(int cx, int cy, boolean on, int color) {
        if (on) {
            drawRect(cx - 9, cy - 9, cx + 9, cy + 9, withAlpha(color, 0x18));
            drawRect(cx - 7, cy - 7, cx + 7, cy + 7, withAlpha(color, 0x30));
            drawRect(cx - 5, cy - 5, cx + 5, cy + 5, withAlpha(color, 0x60));
            drawRect(cx - 4, cy - 4, cx + 4, cy + 4, color);
            drawRect(cx - 2, cy - 2, cx + 1, cy + 1, 0xFFFFFFFF);
        } else {
            drawRect(cx - 5, cy - 5, cx + 5, cy + 5, 0xFF3A4452);
            drawRect(cx - 4, cy - 4, cx + 4, cy + 4, 0xFF171C24);
        }
    }

    protected void drawBigNumber(int cx, int cy, int value, int color) {
        String s = String.format("%03d", value);
        float scale = 2.6f;
        GlStateManager.pushMatrix();
        GlStateManager.translate(cx, cy, 0);
        GlStateManager.scale(scale, scale, 1f);
        drawCenteredString(fontRenderer, s, 0, 0, color);
        GlStateManager.popMatrix();
    }

    protected void drawInset(int x1, int y1, int x2, int y2) {
        drawRect(x1 - 1, y1 - 1, x2 + 1, y2 + 1, 0xFF303A48);
        drawGradientRect(x1, y1, x2, y2, 0xFF090C11, 0xFF0E1319);
    }

    protected static void rect(int x1, int y1, int x2, int y2, int color) {
        Gui.drawRect(x1, y1, x2, y2, color);
    }
}
