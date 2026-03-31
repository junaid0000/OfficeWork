# Windows Background Voice Recorder Agent

This project facilitates remote-triggered audio capture across Windows machines. It enables a Python-based server to receive webhook commands (e.g., from Microsoft Access/VBA) and broadcast WebSocket signals to a listening Java-based Agent, which securely handles the physical microphone capture. 

## Project Components

### 1. Java Recording Agent (`Agent.java`)
The core desktop agent that actually connects to your microphone and records the `.wav` tracking files. 
* **Self-Healing Audio System:** Because Windows strictly enforces hardware formats and background restrictions, this script iterates through *all* active system microphones and rapidly tests 6 standard recording formats (16kHz, 44.1kHz, 48kHz, mono, stereo). The first format your PC hardware permits is automatically used.
* **WebSocket Listener:** Connects to the Relay Server (`ws://192.168.11.250:8000`) and waits asynchronously for `START` or `STOP` triggers.

> [!WARNING]
> Because of severe Windows 10/11 Privacy Settings, opening `cmd.exe` directly via double-clicking a `.bat` file triggered by an automated process (like VBA) often results in a "LineUnavailableException" microphone block. Do **NOT** use `Start_Agent.bat`. 
>
> **How to run the Java Agent successfully:** Use a direct Windows Desktop Shortcut targeted at:
> `cmd.exe /k "cd /d "C:\Users\junaidmunir.janjua\Desktop\recorder new" && java -cp ".;Java-WebSocket-1.5.3.jar" Agent"`

### 2. Python FastAPI Relay Server (`server.py`)
A lightweight WebSocket management server.
* Handles HTTP `POST` requests from VBA/Postman (`/trigger/USERNAME/START`).
* Relays those requests instantly to any active WebSocket connection matching that user.
* **How to run:** 
  `python server.py` (or `uvicorn server:app --host 0.0.0.0 --port 8000`).

### 3. Microsoft Access VBA Trigger
A snippet embedded in MS Access to visually manage and start recordings for specific names. It shoots off HTTP triggers to the Python Server when users interact with the UI.

```vba
' Example START Trigger logic (ensure the Python Server is running):
strBaseName = "Manual_" & Nz(Me!Cliente, "Sconosciuto") & "_" & Nz(Me!Indice, "0")
strFileName = strBaseName & "_Part_" & partCount & "_" & strTimeStamp
Call SendCommandToLaptop("START", strFileName)
```

## Setup & Deployment Strategy In The Future
If deploying this to a new PC:
1. Copy this entire folder to the target machine (`Agent.java`, `Java-WebSocket-1.5.3.jar`).
2. **Recompile the Agent** to ensure compatibility: `javac -cp ".;Java-WebSocket-1.5.3.jar" Agent.java`
3. Create the `C:\Recordings\` directory (required).
4. Create the aforementioned desktop shortcut to launch the Agent securely with full Desktop Microphone privacy permissions.
5. In Windows Settings, verify: `Microphone Privacy Settings -> Allow desktop apps to access your microphone` is explicitly set to **ON**.
