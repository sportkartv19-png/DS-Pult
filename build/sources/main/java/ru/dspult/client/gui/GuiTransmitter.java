package ru.dspult.client.gui;

import net.minecraft.client.resources.I18n;
import ru.dspult.tile.TileTransmitter;

public class GuiTransmitter extends GuiPult {
    private PultButton toggle;

    public GuiTransmitter(TileTransmitter te) {
        super(te.getPos(), te.getFrequency(), te.isActive(), 240, 156, ORANGE);
    }

    @Override
    protected void buildButtons() {
        int cx = panelX + panelW / 2;
        addFreqButtons(cx - 100, panelY + 62, 24, 34, 26, 4, 64);
        toggle = new PultButton(ID_TOGGLE, panelX + 20, panelY + 108, 200, 26, "", ORANGE);
        buttonList.add(toggle);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawPanel(panelX, panelY, panelW, panelH, I18n.format("gui.dspult.transmitter.title"));

        int cx = panelX + panelW / 2;
        drawCenteredString(fontRenderer, I18n.format("gui.dspult.frequency"), cx, panelY + 34, TEXT_DIM);
        drawInset(cx - 32, panelY + 58, cx + 32, panelY + 90);
        drawBigNumber(cx, panelY + 67, frequency, active ? ORANGE : TEXT);

        toggle.lit = active;
        toggle.displayString = I18n.format(active ? "gui.dspult.transmit.on" : "gui.dspult.transmit.off");
        drawLamp(panelX + 208, panelY + 11, active, ORANGE);

        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}
