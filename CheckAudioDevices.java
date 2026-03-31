import javax.sound.sampled.*;

public class CheckAudioDevices {
    public static void main(String[] args) {
        Mixer.Info[] mixerInfos = AudioSystem.getMixerInfo();
        System.out.println("--- Available Audio Mixers ---");
        for (Mixer.Info info : mixerInfos) {
            Mixer mixer = AudioSystem.getMixer(info);
            // This checks if the mixer supports recording (TargetDataLine)
            if (mixer.getTargetLineInfo().length > 0) {
                System.out.println("FOUND INPUT DEVICE: " + info.getName());
            }
        }
    }
}