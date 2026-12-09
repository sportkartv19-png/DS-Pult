package ru.dspult.net;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import ru.dspult.tile.TileReceiver;
import ru.dspult.tile.TileTransmitter;

/** Клиент -> сервер: новая частота и состояние передачи. */
public class PacketConfig implements IMessage {
    private BlockPos pos;
    private int frequency;
    private boolean active;

    public PacketConfig() {
    }

    public PacketConfig(BlockPos pos, int frequency, boolean active) {
        this.pos = pos;
        this.frequency = frequency;
        this.active = active;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        pos = BlockPos.fromLong(buf.readLong());
        frequency = buf.readInt();
        active = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeLong(pos.toLong());
        buf.writeInt(frequency);
        buf.writeBoolean(active);
    }

    public static class Handler implements IMessageHandler<PacketConfig, IMessage> {
        @Override
        public IMessage onMessage(final PacketConfig msg, MessageContext ctx) {
            final EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                World world = player.world;
                if (!world.isBlockLoaded(msg.pos)) return;
                if (player.getDistanceSq(msg.pos) > 64.0D) return;
                TileEntity te = world.getTileEntity(msg.pos);
                if (te instanceof TileTransmitter) {
                    ((TileTransmitter) te).setConfig(msg.frequency, msg.active);
                } else if (te instanceof TileReceiver) {
                    ((TileReceiver) te).setFrequency(msg.frequency);
                }
            });
            return null;
        }
    }
}
