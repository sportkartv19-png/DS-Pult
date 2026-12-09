package ru.dspult.tile;

import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ITickable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import ru.dspult.util.DsProps;
import ru.dspult.util.FrequencyManager;

import javax.annotation.Nullable;

/** Приёмник частот: пока на его частоте идёт передача, держит редстоун-сигнал силой 15. */
public class TileReceiver extends TileEntity implements ITickable {
    private int frequency = 1;

    public int getFrequency() {
        return frequency;
    }

    /** Вызывается на сервере. */
    public void setFrequency(int f) {
        this.frequency = FrequencyManager.clamp(f);
        markDirty();
        if (world != null && !world.isRemote) {
            IBlockState state = world.getBlockState(pos);
            world.notifyBlockUpdate(pos, state, state, 3);
        }
    }

    @Override
    public void update() {
        if (world == null || world.isRemote) return;
        boolean on = FrequencyManager.isActive(world, frequency);
        IBlockState state = world.getBlockState(pos);
        if (!state.getPropertyKeys().contains(DsProps.ACTIVE)) return;
        if (state.getValue(DsProps.ACTIVE) != on) {
            world.setBlockState(pos, state.withProperty(DsProps.ACTIVE, on), 3);
            Block block = state.getBlock();
            world.notifyNeighborsOfStateChange(pos, block, false);
            for (EnumFacing side : EnumFacing.values()) {
                world.notifyNeighborsOfStateChange(pos.offset(side), block, false);
            }
        }
    }

    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        frequency = FrequencyManager.clamp(tag.hasKey("freq") ? tag.getInteger("freq") : 1);
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setInteger("freq", frequency);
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
