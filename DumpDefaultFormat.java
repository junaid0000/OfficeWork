import javax.sound.sampled.*;

public class DumpDefaultFormat {
    public static void main(String[] args) throws Exception {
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
        
        System.out.println("Default Format Before Open: " + line.getFormat());
        System.out.println("Attempting to open with default format...");
        try {
            line.open();
            System.out.println("Successfully opened default format: " + line.getFormat());
            line.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
