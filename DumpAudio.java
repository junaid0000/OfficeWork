import javax.sound.sampled.*;

public class DumpAudio {
    public static void main(String[] args) {
        try {
            AudioFormat[] tryFormats = new AudioFormat[] {
                new AudioFormat(AudioSystem.NOT_SPECIFIED, 16, 1, true, false), // Autodetect sample rate, Mono, 16-bit
                new AudioFormat(AudioSystem.NOT_SPECIFIED, 16, 2, true, false)  // Autodetect sample rate, Stereo, 16-bit
            };

            DataLine.Info genericInfo = new DataLine.Info(TargetDataLine.class, null);
            TargetDataLine line = null;
            
            Mixer.Info[] mixerInfos = AudioSystem.getMixerInfo();
            for (Mixer.Info mi : mixerInfos) {
                Mixer mixer = AudioSystem.getMixer(mi);
                if (mixer.isLineSupported(genericInfo) && mi.getName().contains("USB")) {
                    line = (TargetDataLine) mixer.getLine(genericInfo);
                    System.out.println("Got USB line from: " + mi.getName());
                    break;
                }
            }
            if (line == null) {
                line = (TargetDataLine) AudioSystem.getLine(genericInfo);
                System.out.println("Got default generic line");
            }

            AudioFormat workingFormat = null;
            for (AudioFormat f : tryFormats) {
                try {
                    System.out.println("Attempting to open with: " + f);
                    line.open(f);
                    workingFormat = f;
                    System.out.println("SUCCESS!");
                    line.close();
                    break;
                } catch (Exception e) {
                    System.out.println("Failed: " + e.getMessage());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
