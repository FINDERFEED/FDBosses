package com.finderfeed.fdbosses.content.entities.netzach;

import com.finderfeed.fdbosses.init.BossDataAttachments;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

public class PlayerUnstableTime {

    public static final int MAX_UNSTABLE_TIME = 30000000;

    public static int get(Player player){
        return player.getData(BossDataAttachments.PLAYER_UNSTABLE_TIME);
    }

    public static int add(Player player, int amount){
        int oldTime = get(player);
        int newTime = Mth.clamp(oldTime + amount, 0, MAX_UNSTABLE_TIME);

        if (newTime != oldTime){
            player.setData(BossDataAttachments.PLAYER_UNSTABLE_TIME, newTime);
        }

        return newTime;
    }
}
