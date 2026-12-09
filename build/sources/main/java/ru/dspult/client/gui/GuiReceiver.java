package ru.dspult.client.gui;

import net.minecraft.client.resources.I18n;
import net.minecraft.block.state.IBlockState;
import ru.dspult.tile.TileReceiver;
import ru.dspult.util.DsProps;

public class GuiReceiver extends GuiPult {

    public GuiReceiver(TileReceiver te) {
        super(te.getPos(), te.getFrequency(), false, 240, 146, CYAN);
    }

    @Override
    protected void buildButtons() {
        int cx = panelX + panelW / 2;
        addFreqButtons(cx - 100, panelY + 62, 24, 34, 26, 4, 64);
    }

    private boolean signalPresent() {
        if (mc.world == null) return false;
        IBlockState state = mc.world.getBlockState(pos);
        return state.getPropertyKeys().contains(DsProps.ACTIVE) && state.getValue(DsProps.ACTIVE);
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawPanel(panelX, panelY, panelW, panelH, I18n.format("gui.dspult.receiver.title"));

        boolean on = signalPresent();
        int cx = panelX + panelW / 2;
        drawCenteredString(fontRenderer, I18n.format("gui.dspult.frequency"), cx, panelY + 34, TEXT_DIM);
        drawInset(cx - 32, panelY + 58, cx + 32, panelY + 90);
        drawBigNumber(cx, panelY + 67, frequency, on ? CYAN : TEXT);

        drawLamp(panelX + 208, panelY + 11, on, CYAN);
        drawLamp(panelX + 52, panelY + 116, on, CYAN);
        fontRenderer.drawStringWithShadow(
                I18n.format(on ? "gui.dspult.signal.present" : "gui.dspult.signal.absent"),
                panelX + 68, panelY + 112, on ? CYAN : TEXT_DIM);

        super.drawScreen(mouseX, mouseY, partialTicks);
    }
}
