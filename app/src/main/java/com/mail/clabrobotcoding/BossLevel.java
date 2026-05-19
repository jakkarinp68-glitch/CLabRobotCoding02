package com.mail.clabrobotcoding;

public class BossLevel extends LevelModel {
    private int bossHP = 100;
    private int maxHP = 100;

    public BossLevel(int width, int height, int bossX, int bossY, int maxEnergy) {
        // ให้จุดชัย (Goal) เป็นตำแหน่งเดียวกับบอส
        super(width, height, bossX, bossY, maxEnergy);
    }

    public void takeDamage(int damage) {
        bossHP -= damage;
        if (bossHP < 0) bossHP = 0;
    }

    public int getBossHP() { return bossHP; }
    public int getMaxHP() { return maxHP; }
    public boolean isBossDefeated() { return bossHP <= 0; }

    public void resetHP() {
        this.bossHP = maxHP;
    }
}
