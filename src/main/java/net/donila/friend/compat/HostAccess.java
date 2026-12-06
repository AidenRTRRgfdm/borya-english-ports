package net.donila.friend.compat;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.server.level.ServerPlayer;

public final class HostAccess {
    private HostAccess() {}

    public static boolean canManage(CommandSourceStack source) {
        return Commands.LEVEL_GAMEMASTERS.check(source.permissions())
            || source.getEntity() instanceof ServerPlayer player
                && source.getServer().isSingleplayerOwner(player.nameAndId());
    }
}
