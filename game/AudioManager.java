package game;

import java.io.BufferedInputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

// Observer pattern: plays background music and sound effects in
// response to game events. Missing sound files are simply skipped.
public class AudioManager implements GameEventListener {

    // Expected files: audio/<name>.wav
    private static final String[] SOUNDS = {
        "music", "eat", "dirt", "hit", "shield",
        "launch", "bounce", "brick", "powerup", "gameover"
    };

    private final Map<String, Clip> clips = new HashMap<>();
    private boolean audioFailed = false;

    public AudioManager() {
        for (String name : SOUNDS) {
            Clip clip = load(name);
            if (clip != null) {
                clips.put(name, clip);
            }
        }
    }

    private Clip load(String name) {

        if (audioFailed) {
            return null;
        }

        InputStream in = Resources.open("audio/" + name + ".wav");

        if (in == null) {
            System.err.println("[Audio] audio/" + name + ".wav not found - skipping");
            return null;
        }

        try (AudioInputStream stream = AudioSystem.getAudioInputStream(new BufferedInputStream(in))) {
            Clip clip = AudioSystem.getClip();
            clip.open(stream);
            return clip;
        } catch (Exception e) {
            System.err.println("[Audio] could not use audio/" + name + ".wav (" + e.getMessage() + ")");

            // No audio device at all: don't keep trying for every file
            if (e instanceof IllegalArgumentException) {
                audioFailed = true;
            }

            return null;
        }
    }

    public void play(String name) {

        Clip clip = clips.get(name);

        if (clip == null) {
            return;
        }

        clip.stop();
        clip.setFramePosition(0);
        clip.start();
    }

    public void startMusic() {

        Clip music = clips.get("music");

        if (music != null) {
            music.stop();
            music.setFramePosition(0);
            music.loop(Clip.LOOP_CONTINUOUSLY);
        }
    }

    public void pauseMusic() {

        Clip music = clips.get("music");

        if (music != null) {
            music.stop();
        }
    }

    public void resumeMusic() {

        Clip music = clips.get("music");

        if (music != null) {
            music.loop(Clip.LOOP_CONTINUOUSLY);   // continues from where it stopped
        }
    }

    @Override
    public void onGameEvent(GameEvent event) {
        switch (event) {
            case GAME_STARTED:      startMusic();                 break;
            case GAME_PAUSED:       pauseMusic();                 break;
            case GAME_RESUMED:      resumeMusic();                break;
            case GAME_OVER:         pauseMusic();
                                    play("gameover");             break;
            case NUTRIENT_EATEN:    play("eat");                  break;
            case DIRT_BROKEN:       play("dirt");                 break;
            case WALL_HIT:
            case SELF_HIT:
            case BRICK_RAMMED:      play("hit");                  break;
            case HIT_ABSORBED:      play("shield");               break;
            case BALL_LAUNCHED:     play("launch");               break;
            case BALL_BOUNCED:      play("bounce");               break;
            case BRICK_DAMAGED:
            case BRICK_DESTROYED:   play("brick");                break;
            case POWERUP_COLLECTED: play("powerup");              break;
            default:                                              break;
        }
    }
}
