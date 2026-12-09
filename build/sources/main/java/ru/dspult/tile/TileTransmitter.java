package ru.dspult.tile;

import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import ru.dspult.util.DsProps;
import ru.dspult.util.FrequencyManager;

import javax.annotation.Nullable;

/** Передатчик частот. Используется и отдельным блоком, и монитором (встроенный передатчик). */
public class TileTransmitter extends TileEntity {
    private int frequency = 1;
    private boolean active = false;
    private int registeredFreq = -1;

    public int getFrequency() {
        return frequency;
    }

    public boolean isActive() {
        return active;
    }

    /** Вызывается на сервере. */
    public void setConfig(int newFrequency, boolean newActive) {
        this.frequency = FrequencyManager.clamp(newFrequency);
        this.active = newActive;
        refresh();
        markDirty();
        if (world != null && !world.isRemote) {
            IBlockState state = world.getBlockState(pos);
            if (state.getPropertyKeys().contains(DsProps.ACTIVE) && state.getValue(DsProps.ACTIVE) != active) {
                world.setBlockState(pos, state.withProperty(DsProps.ACTIVE, active), 3);
            }
            world.notifyBlockUpdate(pos, state, world.getBlockState(pos), 3);
        }
    }

    private void refresh() {
        if (world == null || world.isRemote) return;
        if (registeredFreq != -1) {
            FrequencyManager.remove(world, registeredFreq, pos);
            registeredFreq = -1;
        }
        if (active) {
            FrequencyManager.add(world, frequency, pos);
            registeredFreq = frequency;
        }
    }

    private void unregister() {
        if (world != null && !world.isRemote && registeredFreq != -1) {
            FrequencyManager.remove(world, registeredFreq, pos);
            registeredFreq = -1;
        }
    }

    @Override
    public void onLoad() {
        refresh();
    }

    @Override
    public void invalidate() {
        unregister();
        super.invalidate();
    }

    @Override
    public void onChunkUnload() {
        unregister();
    }

    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        frequency = FrequencyManager.clamp(tag.hasKey("freq") ? tag.getInteger("freq") : 1);
        active = tag.getBoolean("active");
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("freq", frequency);
        tag.setBoolean("active", active);
        return tag;
    }

    @Override
    public NBTTagCompound getUpdateTag() {
        return writeToNBT(new NBTTagCompound());
    }

    @Nullable
    @Override
    public SPacketUpdateTileEntity getUpdatePacket() {
        return new SPacketUpdateTileEntity(pos, 0, getUpdateTag());
    }

    @Override
    public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity pkt) {
        readFromNBT(pkt.getNbtCompound());
    }
}
