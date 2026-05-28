package com.mail.clabrobotcoding;

import android.content.SharedPreferences;
import android.content.Context;

public class PlayerManager {
    private Context context;
    private String playerName;
    private int playerXP;
    private int unlockedLevel;
    private SharedPreferences prefs;

    public interface PlayerUIUpdateCallback {
        void updatePlayerUI(String name, int xp);
    }

    private PlayerUIUpdateCallback callback;

    public PlayerManager(Context context) {
        this.context = context;
        this.prefs = context.getSharedPreferences("PlayerStats", Context.MODE_PRIVATE);
        loadPlayerData();
    }

    public void setCallback(PlayerUIUpdateCallback callback) {
        this.callback = callback;
    }

    public void loadPlayerData() {
        playerName = prefs.getString("name", "Guest");
        playerXP = prefs.getInt("xp", 0);
        unlockedLevel = prefs.getInt("unlockedLevel", 1);
        if (callback != null) {
            callback.updatePlayerUI(playerName, playerXP);
        }
    }

    public void savePlayerData() {
        prefs.edit()
             .putString("name", playerName)
             .putInt("xp", playerXP)
             .putInt("unlockedLevel", unlockedLevel)
             .apply();
        if (callback != null) {
            callback.updatePlayerUI(playerName, playerXP);
        }
    }

    public void addXP(int xp) {
        playerXP += xp;
        savePlayerData();
    }

    public int getUnlockedLevel() {
        return unlockedLevel;
    }

    public void unlockNextLevel(int currentLevel) {
        if (currentLevel == unlockedLevel && unlockedLevel < 3) {
            unlockedLevel++;
            savePlayerData();
        }
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getPlayerXP() {
        return playerXP;
    }

    public void setPlayerName(String name) {
        this.playerName = name;
        savePlayerData();
    }

    public void resetProgress() {
        playerName = "";
        playerXP = 0;
        unlockedLevel = 1;
        // ล้างโค้ดที่บันทึกไว้ทุกลูกด่าน
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("name", playerName);
        editor.putInt("xp", playerXP);
        editor.putInt("unlockedLevel", unlockedLevel);
        editor.remove("code_level_1");
        editor.remove("code_level_2");
        editor.remove("code_level_3");
        editor.apply();
        
        if (callback != null) {
            callback.updatePlayerUI(playerName, playerXP);
        }
    }

    public void saveLevelCode(int levelNum, String code) {
        prefs.edit().putString("code_level_" + levelNum, code).apply();
    }

    public String loadLevelCode(int levelNum) {
        return prefs.getString("code_level_" + levelNum, "");
    }
}
