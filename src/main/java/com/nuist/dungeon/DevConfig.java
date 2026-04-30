package com.nuist.dungeon;

public class DevConfig {
    public static boolean devMode = false;
    public void setDevMode(boolean devMode) {
        DevConfig.devMode = devMode;
    }
    public void trueDevMode() {
        DevConfig.devMode = true;
    }

}