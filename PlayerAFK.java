package org_example.playerAFK;

//ADVENTURE imports
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.Component;

//BUKKIT imports
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.Listener;
import org.bukkit.scheduler.BukkitScheduler;

//JAVA imports
import java.util.HashMap;
import java.util.UUID;


public final class PlayerAFK extends JavaPlugin implements Listener {

    //hashMap with object afkData which holds (lastMoved timestamp, AFK boolean, and playerName (for display purposes))
    private HashMap<UUID, afkData> afkTracker = new HashMap<>();

    @Override
    public void onEnable() {
        // Plugin startup logic
        this.getServer().getPluginManager().registerEvents(this, this);
        //Create scheduler that executes determineAFK() every 20 ticks (1 second)
        BukkitScheduler scheduler = this.getServer().getScheduler();
        scheduler.runTaskTimer(this, new tickUpdate(this), 20L, 20L);
    }


    @Override
    public void onDisable() {
        // Plugin shutdown logic
        afkTracker.clear();
        afkTracker = null;
    }

    @EventHandler
    void playerJoin (PlayerJoinEvent player){
        //adds player to afkTracker hashmap upon joining
        //BUG: TPS drops 5 ticks upon server creation?
        afkTracker.put(player.getPlayer().getUniqueId(), new afkData(player.getPlayer().getName()));
        //if there is a player who was AFK before new player joins the server, we let the new player know who is AFK!
        for (UUID playerID : afkTracker.keySet()){
            if (afkTracker.get(playerID).getIsAfk()){
                player.getPlayer().sendMessage(Component.text(afkTracker.get(playerID).getPlayerName() + " is away...")
                        .color(NamedTextColor.GRAY)
                        .decoration(TextDecoration.ITALIC, true));
            }
        }
    }

    @EventHandler
    void playerQuit(PlayerQuitEvent player){
        //removes player from afkTracker upon leaving
        //POSSIBLE BUG: repeat spam leaving
        afkTracker.remove(player.getPlayer().getUniqueId());
    }

    void determineAFK(){
        //variables for player timeAFK and the serverTime refreshed upon each loop
        long timeAfk;
        long serverTime;
        for (UUID playerID : afkTracker.keySet()){
            serverTime = System.currentTimeMillis() / 1000L;
            timeAfk = serverTime - afkTracker.get(playerID).getTimeStamp();
            //if player is AFK for 2 minutes inclusive, say that they are away!
            if (timeAfk >= 120 && !afkTracker.get(playerID).getIsAfk()){
                afkTracker.get(playerID).setIsAfk(true);
                this.getServer().broadcast(Component.text(afkTracker.get(playerID).getPlayerName() + " is away...")
                                            .color(NamedTextColor.GRAY)
                                            .decoration(TextDecoration.ITALIC, true));
            }

        }
    }

    @EventHandler
    void playerMove(PlayerMoveEvent player){
        //if the player moves, then we update the afkData m_isAFK to be false and update its timestamp
        if (afkTracker.get(player.getPlayer().getUniqueId()).getIsAfk()) {
            this.getServer().broadcast(Component.text(player.getPlayer().getName() + " is back!")
                    .color(NamedTextColor.GRAY)
                    .decoration(TextDecoration.ITALIC, true));
            afkTracker.get(player.getPlayer().getUniqueId()).setIsAfk(false);
        }

        //POST LOOP set new timestamp for last time moved!
        afkTracker.get(player.getPlayer().getUniqueId()).setTimeStamp(System.currentTimeMillis() / 1000L);
    }
}
