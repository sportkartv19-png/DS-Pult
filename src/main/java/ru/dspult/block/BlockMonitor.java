[09.12.2026 23:37] 𝕻𝖊𝖗𝖒𝖀𝖗𝖇𝖆𝖓🚇: package ru.dspult.block;

import net.minecraft.block.Block;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyDirection;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.Mirror;
import net.minecraft.util.Rotation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import ru.dspult.DsPultMod;
import ru.dspult.tile.TileTransmitter;
import ru.dspult.util.DsProps;
import ru.dspult.util.GuiHandler;

import javax.annotation.Nullable;

public class BlockMonitor extends Block {

    public static final PropertyDirection FACING = BlockHorizontal.FACING;

    private static final AxisAlignedBB BOX = new AxisAlignedBB(
            0.0625D, 0.0D, 0.0625D,
            0.9375D, 0.9375D, 0.9375D
    );

    public BlockMonitor() {
        super(Material.IRON);

        setRegistryName(DsPultMod.MODID, "monitor");
        setTranslationKey(DsPultMod.MODID + ".monitor");

        setHardness(2.0F);
        setResistance(8.0F);
        setSoundType(SoundType.METAL);
        setCreativeTab(DsPultMod.TAB);

        setDefaultState(blockState.getBaseState()
                .withProperty(FACING, EnumFacing.NORTH)
                .withProperty(DsProps.ACTIVE, false));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, DsProps.ACTIVE);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState()
                .withProperty(FACING, EnumFacing.byHorizontalIndex(meta & 3))
                .withProperty(DsProps.ACTIVE, (meta & 4) != 0);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(FACING).getHorizontalIndex()
                | (state.getValue(DsProps.ACTIVE) ? 4 : 0);
    }

    @Override
    public IBlockState getStateForPlacement(
            World world, BlockPos pos, EnumFacing facing,
            float hitX, float hitY, float hitZ,
            int meta, EntityLivingBase placer, EnumHand hand) {

        return getDefaultState()
                .withProperty(FACING, placer.getHorizontalFacing().getOpposite())
                .withProperty(DsProps.ACTIVE, false);
    }

    @Override
    public IBlockState withRotation(IBlockState state, Rotation rot) {
        return state.withProperty(FACING, rot.rotate(state.getValue(FACING)));
    }

    @Override
    public IBlockState withMirror(IBlockState state, Mirror mirror) {
        return state.withRotation(mirror.toRotation(state.getValue(FACING)));
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Override
    public AxisAlignedBB getBoundingBox(
            IBlockState state, IBlockAccess source, BlockPos pos) {
        return BOX;
    }

    @Override
    public BlockFaceShape getBlockFaceShape(
            IBlockAccess world, IBlockState state,
            BlockPos pos, EnumFacing face) {
        return BlockFaceShape.UNDEFINED;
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
    public boolean onBlockActivated(
            World world, BlockPos pos, IBlockState state,
            EntityPlayer player, EnumHand hand,
            EnumFacing facing, float hitX, float hitY, float hitZ) {
[09.12.2026 23:37] 𝕻𝖊𝖗𝖒𝖀𝖗𝖇𝖆𝖓🚇: if (!world.isRemote) {
            player.openGui(
                    DsPultMod.instance,
                    GuiHandler.MONITOR,
                    world,
                    pos.getX(), pos.getY(), pos.getZ()
            );
        }

        return true;
    }
}
