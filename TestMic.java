import javax.sound.sampled.*;

public class TestMic {
    public static void main(String[] args) {
        System.out.println("Java Version: " + System.getProperty("java.version"));
        try {
            AudioFormat format = new AudioFormat(16000.0f, 16, 1, true, false);
            DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);

            Mixer.Info[] mixerInfos = AudioSystem.getMixerInfo();
            boolean success = false;
            
            for (Mixer.Info mi : mixerInfos) {
                Mixer mixer = AudioSystem.getMixer(mi);
                if (mixer.isLineSupported(new DataLine.Info(TargetDataLine.class, null))) {
                    try {
                        TargetDataLine testLine = (TargetDataLine) mixer.getLine(info);
                        testLine.open(format);
                        System.out.println("SUCCESSFULLY OPENED " + mi.getName());
                        testLine.close();
                        success = true;
                        break;
                    } catch (Exception e) {
                        System.out.println("FAILED " + mi.getName() + " -> " + e.getMessage());
                    }
                }
            }
            if (!success) {
                try {
                    TargetDataLine dl = (TargetDataLine) AudioSystem.getLine(info);
                    dl.open(format);
                    System.out.println("SUCCESSFULLY OPENED DEFAULT");
                    dl.close();
                } catch (Exception e) {
                    System.out.println("FAILED DEFAULT -> " + e.getMessage());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
