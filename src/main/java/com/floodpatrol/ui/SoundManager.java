package com.floodpatrol.ui;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SoundManager {
    private boolean soundEnabled;
    private final ExecutorService audioExecutor;

    public SoundManager() {
        this.soundEnabled = true;
        this.audioExecutor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "FloodPatrol-Audio");
            t.setDaemon(true);
            return t;
        });
    }

    public boolean isSoundEnabled() {
        return soundEnabled;
    }

    public void setSoundEnabled(boolean soundEnabled) {
        this.soundEnabled = soundEnabled;
    }

    public void playButtonClick() {
        playTone(620, 45, 0.18);
    }

    public void playMoveStep() {
        playTone(280, 55, 0.14);
    }

    public void playEquipmentDeploy() {
        playSequence(new int[]{440, 587, 740}, 65, 0.22);
    }

    public void playRescueSuccess() {
        playSequence(new int[]{523, 659, 784, 1046}, 80, 0.25);
    }

    public void playError() {
        playSequence(new int[]{210, 165}, 90, 0.22);
    }

    public void playMissionVictory() {
        playSequence(new int[]{523, 659, 784, 659, 1046}, 110, 0.28);
    }

    public void playMissionFailure() {
        playSequence(new int[]{392, 349, 311, 261}, 140, 0.25);
    }

    private void playTone(int frequencyHz, int durationMs, double volume) {
        playSequence(new int[]{frequencyHz}, durationMs, volume);
    }

    private void playSequence(int[] frequencies, int noteDurationMs, double volume) {
        if (!soundEnabled) {
            return;
        }
        audioExecutor.submit(() -> {
            float sampleRate = 22050f;
            AudioFormat format = new AudioFormat(sampleRate, 8, 1, true, false);
            try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                line.open(format);
                line.start();
                for (int freq : frequencies) {
                    int samples = (int) ((noteDurationMs / 1000.0) * sampleRate);
                    byte[] buffer = new byte[samples];
                    for (int i = 0; i < samples; i++) {
                        double angle = (2.0 * Math.PI * i * freq) / sampleRate;
                        double envelope = Math.min(1.0, (samples - i) / (sampleRate * 0.015));
                        double wave = Math.sin(angle) >= 0 ? 0.6 : -0.6;
                        buffer[i] = (byte) (wave * 127 * volume * envelope);
                    }
                    line.write(buffer, 0, buffer.length);
                }
                line.drain();
            } catch (Exception ignored) {
            }
        });
    }
}
