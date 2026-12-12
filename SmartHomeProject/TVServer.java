import java.io.*;
import java.net.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Server Class for Smart TV (Port 5001)
 */
public class TVServer {
    private static TVLogic logic = new TVLogic("Living Room TV");

    public static void main(String[] args) {
        try (ServerSocket server = new ServerSocket(5001)) {//check the port number to continue
            System.out.println("TV Server running on port 5001...");
            while (true) {
                try {
                    Socket client = server.accept();
                    new Thread(() -> handleClient(client)).start();//multithreading 
                } catch (IOException e) {}
            }
        } catch (IOException e) {}
    }

    private static void handleClient(Socket client) {
        try (Socket s = client;//ensures when the client the sever close automaticlly
             ObjectInputStream in = new ObjectInputStream(s.getInputStream());
             PrintWriter out = new PrintWriter(s.getOutputStream(), true)) {
            
            DeviceRequest req = (DeviceRequest) in.readObject();//get info from device request as row of bytes
            String response = logic.handleCommand(req.getCommand(), req.getValue());
            out.println(response);
            logActivity(response);

        } catch (Exception e) { System.err.println("TV Error: " + e.getMessage()); }
    }

    private static synchronized void logActivity(String msg) {//sychronized uses as multithreading safety(to make the functions move in turn)
        try (PrintWriter logOut = new PrintWriter(new FileWriter("home_log.txt", true))) {
            logOut.println("[TV] " + msg);
        } catch (IOException e) {}
    }
}

/**
 * Business Logic for TV. Utilizes advanced Data Structures (List).
 */
class TVLogic extends SmartDevice {
    // NEW: The TV starts as closed/off by default
    private boolean isOn = false; 
    
    private int volume = 10;
    
    // Using a List data structure to manage dynamic channels
    private List<String> channels;

    public TVLogic(String name) { 
        super(name); 
        channels = new ArrayList<>();
        channels.add("News Channel");
        channels.add("Sports Channel");
        channels.add("Movie Channel");
    }

    @Override
    public String handleCommand(String command, int value) {
        // NEW LOGIC: Turn the TV ON
        if (command.equalsIgnoreCase("TURN_ON")) {
            isOn = true;
            return "SUCCESS: " + deviceName + " is now ON. You can now change volume or channels.";
        } 
        // NEW LOGIC: Turn the TV OFF
        else if (command.equalsIgnoreCase("TURN_OFF")) {
            isOn = false;
            return "SUCCESS: " + deviceName + " is now OFF (Closed).";
        }

        // NEW GUARD: If the TV is OFF, block any other commands from working!
        if (!isOn) {
            return "Error: " + deviceName + " is currently OFF. Please turn it on first.";
        }

        // --- Original Logic Below (Only runs if TV is ON) ---
        
        if (command.equalsIgnoreCase("SET_VOLUME")) {
            // Validation boundary check
            if (value < 0 || value > 100) return "Error: Volume must be 0-100.";
            this.volume = value;
            return deviceName + ": Volume set to " + volume;
            
        } else if (command.equalsIgnoreCase("SET_CHANNEL")) {
            // Prevent IndexOutOfBoundsExceptions by validating the list size
            if (value < 1 || value > channels.size()) return "Error: Channel does not exist.";
            // Arrays/Lists are 0-indexed, so we subtract 1 from the user's input
            return deviceName + ": Channel set to " + channels.get(value - 1);
        }
        
        return "Error: Unknown TV Command.";
    }
}