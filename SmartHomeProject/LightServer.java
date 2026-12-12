import java.io.*;//for the objectoutputstrean and inputstream or bufferreader or filewriter and printwriter
import java.net.*;

/**
 * Server Class for Smart Lights (Port 5002)
 */
public class LightServer {
    // Changed the generic name to represent the whole house lighting system
    private static LightLogic logic = new LightLogic("Home Lighting System");

    public static void main(String[] args) {
        try (ServerSocket server = new ServerSocket(5002)) {//the port number of the light system and if wrong go to the catch part withou error
            System.out.println("Light Server running on port 5002...");
            while (true) {
                try {
                    Socket client = server.accept();
                    new Thread(() -> handleClient(client)).start();//multithreading(accepting all missions in parallel way if used by more then one)
                } catch (IOException e) {
                    System.err.println("Client connection failed: " + e.getMessage());
                }
            }
        } catch (IOException e) {
            System.err.println("CRITICAL: Light server failed to start.");
        }
    }

    private static void handleClient(Socket client) {
        try (Socket s = client;
             ObjectInputStream in = new ObjectInputStream(s.getInputStream());
             PrintWriter out = new PrintWriter(s.getOutputStream(), true)) {
            
            DeviceRequest req = (DeviceRequest) in.readObject();
            String response = logic.handleCommand(req.getCommand(), req.getValue());
            out.println(response);
            logActivity(response);

        } catch (Exception e) { System.err.println("Light Error: " + e.getMessage()); }
    }

    private static synchronized void logActivity(String msg) {//synchronized :fore the threads to wait in line and be done after eachother
        try (PrintWriter logOut = new PrintWriter(new FileWriter("home_log.txt", true))) {// file handling work as a saver for all actions and saves everthing in ram
            logOut.println("[LIGHTS] " + msg);//takes the message like (success:bedroom light is now on) and write it in new line in the file
        } catch (IOException e) {}//input output exception
    }
}

/**
 * Business Logic for Smart Lights.
 * Now expanded to handle multiple rooms using independent encapsulated state variables.
 */
class LightLogic extends SmartDevice {
    // Encapsulated state for each room
    private boolean bedroomOn = false;
    private boolean livingRoomOn = false;
    private boolean kitchenOn = false;
    
    // NEW: Encapsulated state for the bathroom
    private boolean bathroomOn = false;

    public LightLogic(String name) { super(name); }

    @Override
    public String handleCommand(String command, int value) {
        if (command == null) return "Error: Command is null.";

        // Handle the specific room + action combinations
        switch (command.toUpperCase()) {
            case "TURN_ON_BEDROOM":
                bedroomOn = true;
                return "SUCCESS: Bedroom light is now ON.";
            case "TURN_OFF_BEDROOM":
                bedroomOn = false;
                return "SUCCESS: Bedroom light is now OFF.";
                
            case "TURN_ON_LIVING_ROOM":
                livingRoomOn = true;
                return "SUCCESS: Living Room light is now ON.";
            case "TURN_OFF_LIVING_ROOM":
                livingRoomOn = false;
                return "SUCCESS: Living Room light is now OFF.";
                
            case "TURN_ON_KITCHEN":
                kitchenOn = true;
                return "SUCCESS: Kitchen light is now ON.";
            case "TURN_OFF_KITCHEN":
                kitchenOn = false;
                return "SUCCESS: Kitchen light is now OFF.";
                
            // NEW FUNCTION: Turn Bathroom ON
            case "TURN_ON_BATHROOM":
                bathroomOn = true;
                return "SUCCESS: Bathroom light is now ON.";
            
            // NEW FUNCTION: Turn Bathroom OFF    
            case "TURN_OFF_BATHROOM":
                bathroomOn = false;
                return "SUCCESS: Bathroom light is now OFF.";
                
            default:
                return "Error: Unknown Light Command sent to server.";
        }
    }
}