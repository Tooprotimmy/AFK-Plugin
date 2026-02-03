package org_example.playerAFK;
import java.lang.Runnable;

public class tickUpdate implements Runnable {
    private final PlayerAFK plugin;

    //constructor
    public tickUpdate(PlayerAFK plugin) {
        this.plugin = plugin;
    }

    @Override
    public void run(){
        this.plugin.determineAFK();
    }
}
