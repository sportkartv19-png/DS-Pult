package ru.dspult.util;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;
import ru.dspult.client.gui.GuiMonitor;
import ru.dspult.client.gui.GuiReceiver;
import ru.dspult.client.gui.GuiTransmitter;
import ru.dspult.tile.TileReceiver;
import ru.dspult.tile.TileTransmitter;

public class GuiHandler implements IGuiHandler {
    public static final int TRANSMITTER = 0;
    public static final int RECEIVER = 1;
    public static final int MONITOR = 2;

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return new ContainerEmpty();
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(new BlockPos(x, y, z));
        switch (id) {
            case TRANSMITTER:
                if (te instanceof TileTransmitter) return new GuiTransmitter((TileTransmitter) te);
                break;
            case MONITOR:
                if (te instanceof TileTransmitter) return new GuiMonitor((TileTransmitter) te);
                break;
            case RECEIVER:
                if (te instanceof TileReceiver) return new GuiReceiver((TileReceiver) te);
                break;
            default:
                break;
        }
        return null;
    }
}
