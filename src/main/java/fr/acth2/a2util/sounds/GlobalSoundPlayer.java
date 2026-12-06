package fr.acth2.a2util.sounds;

import fr.acth2.a2util.logging.Logger;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineEvent;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GlobalSoundPlayer implements AutoCloseable {
    private static class Pcm {
        final AudioFormat format;
        final byte[] data;

        Pcm(AudioFormat format, byte[] data) {
            this.format = format;
            this.data = data;
        }
    }

    private final Map<Sound, Pcm> sounds = new EnumMap<>(Sound.class);
    private final Set<Clip> active = Collections.synchronizedSet(new HashSet<Clip>());
    private final ExecutorService executor = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "GlobalSoundPlayer");
        t.setDaemon(true);
        return t;
    });

    public GlobalSoundPlayer() {
        for (Sound sound : Sound.values()) {
            String path = "/notifications/" + sound.getName() + ".wav";
            try (InputStream raw = GlobalSoundPlayer.class.getResourceAsStream(path)) {
                if (raw == null) {
                    Logger.err("Sound not found: " + path);
                    continue;
                }
                try (AudioInputStream src = AudioSystem.getAudioInputStream(new BufferedInputStream(raw))) {
                    AudioFormat base = src.getFormat();
                    AudioFormat pcm = new AudioFormat(
                            AudioFormat.Encoding.PCM_SIGNED,
                            base.getSampleRate(),
                            16,
                            base.getChannels(),
                            base.getChannels() * 2,
                            base.getSampleRate(),
                            false
                    );
                    try (AudioInputStream decoded = AudioSystem.getAudioInputStream(pcm, src)) {
                        sounds.put(sound, new Pcm(pcm, readAll(decoded)));
                    }
                }
            } catch (Exception e) {
                Logger.err("Failed to load " + path);
                e.printStackTrace();
            }
        }
    }

    private static byte[] readAll(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) != -1) {
            out.write(buf, 0, n);
        }
        return out.toByteArray();
    }

    public void play(Sound sound) {
        Pcm pcm = sounds.get(sound);
        if (pcm == null) {
            return;
        }
        float volume = sound.getVolume();
        if (volume <= 0f) {
            return;
        }
        executor.execute(() -> start(pcm, volume));
    }

    private void start(Pcm pcm, float volume) {
        try {
            byte[] scaled = scale(pcm.data, volume);
            Clip clip = AudioSystem.getClip();
            clip.open(pcm.format, scaled, 0, scaled.length);
            active.add(clip);
            clip.addLineListener(e -> {
                if (e.getType() == LineEvent.Type.STOP) {
                    active.remove(clip);
                    clip.close();
                }
            });
            clip.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private byte[] scale(byte[] data, float volume) {
        byte[] out = new byte[data.length];
        for (int i = 0; i + 1 < data.length; i += 2) {
            short s = (short) ((data[i] & 0xFF) | (data[i + 1] << 8));
            int v = Math.round(s * volume);
            if (v > Short.MAX_VALUE) {
                v = Short.MAX_VALUE;
            } else if (v < Short.MIN_VALUE) {
                v = Short.MIN_VALUE;
            }
            out[i] = (byte) v;
            out[i + 1] = (byte) (v >> 8);
        }
        return out;
    }

    @Override
    public void close() {
        executor.shutdownNow();
        ArrayList<Clip> copy;

        synchronized (active) {
            copy = new ArrayList<>(active);
            active.clear();
        }

        for (Clip clip : copy) {
            clip.stop();
            clip.close();
        }

        sounds.clear();
    }
}