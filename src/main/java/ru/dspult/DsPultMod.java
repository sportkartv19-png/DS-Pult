package ru.dspult;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStoppedEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import ru.dspult.net.PacketConfig;
import ru.dspult.tile.TileReceiver;
import ru.dspult.tile.TileTransmitter;
import ru.dspult.util.FrequencyManager;
import ru.dspult.util.GuiHandler;

@Mod(modid = DsPultMod.MODID, name = "DS Pult", version = "0.1.0", acceptedMinecraftVersions = "[1.12.2]")
public class DsPultMod {
    public static final String MODID = "dspult";

    @Mod.Instance(MODID)
    public static DsPultMod instance;

    public static SimpleNetworkWrapper network;

    public static final CreativeTabs TAB = new CreativeTabs("dspult") {
        @Override
        @SideOnly(Side.CLIENT)
        public ItemStack getTabIconItem() {
            return new ItemStack(ModBlocks.MONITOR);
        }
    };

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        GameRegistry.registerTileEntity(TileTransmitter.class, new ResourceLocation(MODID, "transmitter"));
        GameRegistry.registerTileEntity(TileReceiver.class, new ResourceLocation(MODID, "receiver"));

        network = NetworkRegistry.INSTANCE.newSimpleChannel(MODID);
        network.registerMessage(PacketConfig.Handler.class, PacketConfig.class, 0, Side.SERVER);

        NetworkRegistry.INSTANCE.registerGuiHandler(this, new GuiHandler());
    }

    @Mod.EventHandler
    public void serverStopped(FMLServerStoppedEvent event) {
        FrequencyManager.clear();
    }
}
