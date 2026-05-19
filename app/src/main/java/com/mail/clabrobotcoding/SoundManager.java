package com.mail.clabrobotcoding;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.SoundPool;

public class SoundManager {
    private SoundPool soundPool;
    private int moveSoundId, attackSoundId, winSoundId;
    private boolean isLoaded = false;

    public SoundManager(Context context) {
        // ตั้งค่าคุณสมบัติของเสียง
        AudioAttributes audioAttributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        // สร้าง SoundPool
        soundPool = new SoundPool.Builder()
                .setMaxStreams(5)
                .setAudioAttributes(audioAttributes)
                .build();

        // โหลดไฟล์เสียงจากโฟลเดอร์ raw (เปลี่ยนชื่อไฟล์ให้ตรงกับที่คุณตั้ง)
        moveSoundId = soundPool.load(context, R.raw.move, 1);
        attackSoundId = soundPool.load(context, R.raw.hit, 1);
        winSoundId = soundPool.load(context, R.raw.win, 1);

        soundPool.setOnLoadCompleteListener((pool, sampleId, status) -> isLoaded = true);
    }
    public void playMove() {
        if (isLoaded) soundPool.play(moveSoundId, 1, 1, 0, 0, 1);
    }

    public void playAttack() {
        if (isLoaded) soundPool.play(attackSoundId, 1, 1, 0, 0, 1);
    }

    public void playWin() {
        if (isLoaded) soundPool.play(winSoundId, 1, 1, 0, 0, 1);
    }
}
