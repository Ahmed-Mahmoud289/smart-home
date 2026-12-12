import java.io.*;
import java.net.*;

/**
 * Server Class for the Thermostat.
 * Handles networking (Sockets), Multi-threading, and File I/O.
 */
public class ThermostatServer {
    // Instantiate the logic class (Separation of Concerns)
    private static ThermostatLogic logic = new ThermostatLogic("Living Room Thermostat");

    public static void main(String[] args) {
        // Try-with-resources: Automatically closes the ServerSocket to prevent memory leaks
        try (ServerSocket server = new ServerSocket(5003)) {// networking 
            System.out.println("Thermostat Server running on port 5003...");
            
            // Infinite loop to keep the server alive and listening
            while (true) {
                try {
                    // Accept incoming client connection
                    Socket client = server.accept();
                    
                    // MULTI-THREADING: Spawn a new thread for each client so the server 
                    // doesn't freeze and can handle multiple users concurrently
                    new Thread(() -> handleClient(client)).start();
                } catch (IOException e) {
                    System.err.println("Client connection failed: " + e.getMessage());
                }
            }
        } catch (IOException e) {//input and output exception (try and catch)
            System.err.println("CRITICAL: Thermostat server failed to start: " + e.getMessage());
        }
    }

    private static void handleClient(Socket client) {
        // Try-with-resources for streams guarantees they close when the thread finishes
        try (Socket s = client;
             ObjectInputStream in = new ObjectInputStream(s.getInputStream());
             PrintWriter out = new PrintWriter(s.getOutputStream(), true)) {
            
            // Receive and deserialize the object from the network
            DeviceRequest req = (DeviceRequest) in.readObject();
            
            // Pass data to the Logic class (Polymorphism in action)
            String response = logic.handleCommand(req.getCommand(), req.getValue());
            
            // Send the resulting string back to the client
            out.println(response);
            
            // Log the action to our text file
            logActivity(response);

        } catch (Exception e) { 
            System.err.println("Thermostat Error: " + e.getMessage()); 
        }
    }

    /**
     * File Handling with Synchronization.
     * 'synchronized' ensures that if two threads try to write to the log at the 
     * exact same millisecond, they will wait in line, preventing file corruption.
     */
    private static synchronized void logActivity(String msg) {
        try (PrintWriter logOut = new PrintWriter(new FileWriter("home_log.txt", true))) {
            logOut.println("[THERMOSTAT] " + msg);
        } catch (IOException e) {
            System.err.println("Log Error: " + e.getMessage());
        }
    }
}

/**
 * Business Logic Class for Thermostat.
 * Inherits from SmartDevice.
 */
class ThermostatLogic extends SmartDevice {
    // NEW: Encapsulated power state. Default state is closed (false)
    private boolean isOn = false;

    // Encapsulated state variable
    private int temperature = 22; 

    public ThermostatLogic(String name) { super(name); }

    @Override
    public String handleCommand(String command, int value) {
        if (command == null) return "Error: Command is null.";
        
        // NEW FUNCTION: Turn Thermostat ON
        if (command.equalsIgnoreCase("TURN_ON")) {
            isOn = true;
            return "SUCCESS: " + deviceName + " is now ON. You can now set the temperature.";
        } 
        // NEW FUNCTION: Turn Thermostat OFF (Close it)
        else if (command.equalsIgnoreCase("TURN_OFF")) {
            isOn = false;
            return "SUCCESS: " + deviceName + " is now OFF (Closed).";
        }

        // NEW DEFENSIVE GUARD: Check if the Thermostat is closed
        // If it is off, it will block any commands to change the temperature!
        if (!isOn) {
            return "Error: " + deviceName + " is currently OFF. Please turn it on first.";
        }

        // --- Original Logic Below (Only runs if Thermostat is ON) ---
        
        if (command.equalsIgnoreCase("SET_TEMP")) {
            // DEFENSIVE PROGRAMMING: Validating input to prevent logic bugs (like 999C)
            if (value < 15 || value > 30) {
                return "Error: Temperature " + value + "C is out of realistic range (15C - 30C).";
            }
            this.temperature = value;
            return deviceName + ": Temperature safely set to " + this.temperature + "C";
        }
        return deviceName + ": Unknown command.";
    }
}