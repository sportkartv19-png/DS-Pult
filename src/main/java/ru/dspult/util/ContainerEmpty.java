package ru.dspult.util;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;

/** Пустой контейнер: нужен Forge, чтобы открыть GUI с сервера. */
public class ContainerEmpty extends Container {
    @Override
    public boolean canInteractWith(EntityPlayer player) {
        return true;
    }
}
