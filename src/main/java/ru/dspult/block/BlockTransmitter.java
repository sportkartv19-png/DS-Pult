package ru.dspult.block;

import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import ru.dspult.DsPultMod;
import ru.dspult.tile.TileTransmitter;
import ru.dspult.util.DsProps;
import ru.dspult.util.GuiHandler;

import javax.annotation.Nullable;

public class BlockTransmitter extends Block {
    public BlockTransmitter() {
        super(Material.IRON);
        setRegistryName(DsPultMod.MODID, "transmitter");
        setUnlocalizedName(DsPultMod.MODID + ".transmitter");
        setHardness(3.0F);
        setResistance(10.0F);
        setSoundType(SoundType.METAL);
        setCreativeTab(DsPultMod.TAB);
        setDefaultState(blockState.getBaseState().withProperty(DsProps.ACTIVE, false));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, DsProps.ACTIVE);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(DsProps.ACTIVE, meta == 1);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(DsProps.ACTIVE) ? 1 : 0;
    }

    @Override
    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    @Nullable
    @Override
    public TileEntity createTileEntity(World world, IBlockState state) {
        return new TileTransmitter();
    }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
                                    EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (!world.isRemote) {
            player.openGui(DsPultMod.instance, GuiHandler.TRANSMITTER, world, pos.getX(), pos.getY(), pos.getZ());
        }
        return true;
    }
}
