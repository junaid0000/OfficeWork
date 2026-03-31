import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletionStage;
import javax.sound.sampled.*;
import java.io.File;
import java.net.InetAddress;

public class Agent {
    private static TargetDataLine line;
    private static boolean isRecording = false;

    // --- ADDED THIS VARIABLE HERE ---
    private static String currentFileName = "recording";

    public static void main(String[] args) throws Exception {
        System.out.println("Java Version: " + System.getProperty("java.version"));
        
        String computerName = InetAddress.getLocalHost().getHostName();
        String encodedPC = URLEncoder.encode("SRVROSSOMANDI", StandardCharsets.UTF_8.toString());
        String url = "ws://192.168.11.250:8000/ws/" + encodedPC;

        System.out.println("Registering Laptop ID: " + computerName);
        System.out.println("Connecting to: " + url);

        HttpClient.newHttpClient().newWebSocketBuilder()
                .buildAsync(URI.create(url), new WebSocket.Listener() {
                    @Override
                    public void onOpen(WebSocket webSocket) {
                        System.out.println("CONNECTED to Relay Server as: " + computerName);
                        WebSocket.Listener.super.onOpen(webSocket);
                    }

                    @Override
                    public CompletionStage<?> onText(WebSocket webSocket, CharSequence data, boolean last) {
                        String message = data.toString();

                        // --- UPDATED THIS BLOCK ---
                        if (message.startsWith("START")) {
                            // Check if the message has a filename (e.g., "START|Lorenzo_ok_23556")
                            if (message.contains("|")) {
                                currentFileName = message.split("\\|")[1];
                            } else {
                                currentFileName = "rec_" + System.currentTimeMillis();
                            }

                            if (!isRecording) {
                                System.out.println("VBA Trigger: START -> Filename: " + currentFileName);
                                startLocalRecording();
                            }
                        } else if (message.equals("STOP")) {
                            System.out.println("VBA Trigger: STOP");
                            stopLocalRecording();
                        }
                        return WebSocket.Listener.super.onText(webSocket, data, last);
                    }

                    @Override
                    public void onError(WebSocket webSocket, Throwable error) {
                        System.out.println("Error: " + error.getMessage());
                    }
                }).join();

        Thread.currentThread().join();
    }

    /*
     * private static void startLocalRecording() {
     * try {
     * AudioFormat format = new AudioFormat(44100.0f, 16, 1, true, false);
     * // AudioFormat format = new AudioFormat(44100, 16, 2, true, true);
     * DataLine.Info info = new DataLine.Info(TargetDataLine.class, format);
     * line = (TargetDataLine) AudioSystem.getLine(info);
     * line.open(format);
     * line.start();
     * isRecording = true;
     * 
     * new Thread(() -> {
     * try {
     * File folder = new File("C:\\Recordings");
     * if (!folder.exists()) folder.mkdir();
     * 
     * // --- UPDATE THIS LINE TO USE currentFileName ---
     * File file = new File(folder, currentFileName + ".wav");
     * 
     * System.out.println("Recording to file: " + file.getAbsolutePath());
     * AudioSystem.write(new AudioInputStream(line), AudioFileFormat.Type.WAVE,
     * file);
     * 
     * } catch (Exception e) {
     * if (isRecording) e.printStackTrace();
     * }
     * }).start();
     * 
     * } catch (Exception e) { e.printStackTrace(); }
     * }
     */
    private static void startLocalRecording() {
        try {
            // Test formats from mono to stereo
            AudioFormat[] tryFormats = new AudioFormat[] {
                new AudioFormat(16000.0f, 16, 1, true, false), // 16kHz Mono 
                new AudioFormat(44100.0f, 16, 1, true, false), // 44.1kHz Mono
                new AudioFormat(48000.0f, 16, 1, true, false), // 48kHz Mono
                new AudioFormat(8000.0f, 16, 1, true, false),  // 8kHz Mono
                new AudioFormat(44100.0f, 16, 2, true, false), // 44.1kHz Stereo
                new AudioFormat(48000.0f, 16, 2, true, false)  // 48kHz Stereo
            };

            DataLine.Info genericInfo = new DataLine.Info(TargetDataLine.class, null);
            Mixer.Info[] mixerInfos = AudioSystem.getMixerInfo();
            
            AudioFormat workingFormat = null;
            line = null;

            // STRATEGY: Loop through EVERY audio device. For each device, try EVERY format. 
            // The first device+format combination that successfully opens without throwing an exception is used!
            for (Mixer.Info mi : mixerInfos) {
                Mixer mixer = AudioSystem.getMixer(mi);
                if (mixer.isLineSupported(genericInfo)) {
                    try {
                        TargetDataLine testLine = (TargetDataLine) mixer.getLine(genericInfo);
                        
                        for (AudioFormat f : tryFormats) {
                            try {
                                testLine.open(f);
                                line = testLine;
                                workingFormat = f;
                                System.out.println("Using Mixer: " + mi.getName());
                                break; // Success!
                            } catch (Exception e) {
                                System.out.println("[DEBUG] Failed " + f + " on " + mi.getName() + ": " + e);
                            }
                        }
                        
                        if (line != null) break;
                    } catch (Exception e) {
                        System.out.println("[DEBUG] Device line inaccessible for " + mi.getName() + ": " + e);
                    }
                }
            }

            // Fallback to the absolute default line if everything else failed
            if (line == null) {
                try {
                    TargetDataLine defaultLine = (TargetDataLine) AudioSystem.getLine(genericInfo);
                    for (AudioFormat f : tryFormats) {
                        try {
                            defaultLine.open(f);
                            line = defaultLine;
                            workingFormat = f;
                            System.out.println("Using default system line fallback.");
                            break;
                        } catch (Exception e) { 
                            System.out.println("[DEBUG] Failed " + f + " on fallback: " + e);
                        }
                    }
                } catch (Exception e) { 
                    System.out.println("[DEBUG] Fallback completely failed: " + e);
                }
            }

            if (line == null || workingFormat == null) {
                System.out.println("ERROR: Could not find any supported recording audio format for your hardware!");
                return;
            }

            line.start();
            isRecording = true;
            System.out.println("Successfully opened microphone using format: " + workingFormat);

            // Start recording thread
            new Thread(() -> {
                try {
                    File folder = new File("C:\\Recordings");
                    if (!folder.exists())
                        folder.mkdir();

                    File file = new File(folder, currentFileName + ".wav");
                    System.out.println("Recording to: " + file.getAbsolutePath());

                    // Write the stream to the file
                    AudioSystem.write(new AudioInputStream(line), AudioFileFormat.Type.WAVE, file);
                } catch (Exception e) {
                    if (isRecording)
                        e.printStackTrace();
                }
            }).start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void stopLocalRecording() {
        if (line != null) {
            line.stop();
            line.close();
            isRecording = false;
            System.out.println("Recording Stopped.");
        }
    }
}
