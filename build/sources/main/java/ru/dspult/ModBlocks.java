package ru.dspult;

import net.minecraft.block.Block;
import ru.dspult.block.BlockMonitor;
import ru.dspult.block.BlockReceiver;
import ru.dspult.block.BlockTransmitter;

public final class ModBlocks {
    public static final Block TRANSMITTER = new BlockTransmitter();
    public static final Block RECEIVER = new BlockReceiver();
    public static final Block MONITOR = new BlockMonitor();

    public static final Block[] ALL = {TRANSMITTER, RECEIVER, MONITOR};

    private ModBlocks() {
    }
}
