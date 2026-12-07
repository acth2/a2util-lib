import fr.acth2.a2util.A2Utils;
import fr.acth2.a2util.logging.Logger;
import fr.acth2.a2util.sounds.Sound;

public class SoundsTest {
    public static void main(String[] args) throws InterruptedException {
        A2Utils.setup("sound-test", args);

        Sound sound = Sound.GENERIC1_ERROR;
        sound.setVolume(0.5F);
        while(true) {
            sound = Sound.METAL_INFORMATION;
            Logger.log("sending sound " + sound.getName());
            A2Utils.getGlobalSoundPlayer().play(sound);
            Thread.sleep(1000);

            sound = Sound.METAL_WARNING;
            Logger.log("sending sound " + sound.getName());
            A2Utils.getGlobalSoundPlayer().play(sound);
            Thread.sleep(1000);

            sound = Sound.GENERIC0_ERROR;
            Logger.log("sending sound " + sound.getName());
            A2Utils.getGlobalSoundPlayer().play(sound);
            Thread.sleep(1000);

            sound = Sound.GENERIC1_ERROR;
            Logger.log("sending sound " + sound.getName());
            A2Utils.getGlobalSoundPlayer().play(sound);
            Thread.sleep(1000);
        }
    }
}
