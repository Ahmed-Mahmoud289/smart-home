 import java.io.*;
import java.net.*;
import java.util.Scanner;

public class SmartHomeClient {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("=== Welcome to the Smart Home Controller ===");

        while (running) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1. TV Controls");
            System.out.println("2. Thermostat Controls");
            System.out.println("3. Light Controls");
            System.out.println("4. Exit");
            System.out.print("Choose a device to control: ");
            
            int choice = scanner.nextInt();

            switch (choice) {
                case 1:
                    tvMenu(scanner);
                    break;
                case 2:
                    thermostatMenu(scanner);
                    break;
                case 3:
                    lightMenu(scanner);
                    break;
                case 4:
                    running = false;
                    System.out.println("Exiting Smart Home Controller. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
        scanner.close();
    }

    // --- TV MENU LOGIC ---
    private static void tvMenu(Scanner scanner) {
        System.out.println("\n--- TV Controls ---");
        System.out.println("1. Turn ON TV");
        System.out.println("2. Turn OFF TV");
        System.out.print("Enter choice: ");
        
        int powerChoice = scanner.nextInt();
        
        if (powerChoice == 2) {
            // Turn off and return to main menu
            sendCommand(5001, "TURN_OFF", 0);
            return; 
            
        } else if (powerChoice == 1) {
            // Turn ON the TV first
            sendCommand(5001, "TURN_ON", 0);
            
            // Now ask for the Channel
            System.out.println("\n--- Choose a Channel ---");
            System.out.println("1. News Channel");
            System.out.println("2. Sports Channel");
            System.out.println("3. Movie Channel");
            System.out.print("Enter channel number (1-3): ");
            int channelChoice = scanner.nextInt();
            
            // NEW CHECK: If the channel doesn't exist, get out!
            if (channelChoice < 1 || channelChoice > 3) {
                System.out.println("--> ERROR: Channel does not exist! Returning to main menu...");
                return; // This instantly stops the TV setup and kicks them back to the Main Menu
            }
            
            // If the channel is valid, send the command
            sendCommand(5001, "SET_CHANNEL", channelChoice);
            
            // After channel, ask for the Volume
            System.out.println("\n--- Set Volume ---");
            System.out.print("Enter volume level (0-100): ");
            int volumeChoice = scanner.nextInt();
            sendCommand(5001, "SET_VOLUME", volumeChoice);
            
            System.out.println("TV setup complete!");
            
        } else {
            System.out.println("Invalid choice. Returning to main menu.");
        }
    }

    // --- THERMOSTAT MENU LOGIC ---
    private static void thermostatMenu(Scanner scanner) {
        System.out.println("\n--- Thermostat Controls ---");
        System.out.println("1. Turn ON (Open) Thermostat");
        System.out.println("2. Turn OFF (Close) Thermostat");
        System.out.print("Enter choice: ");
        
        int powerChoice = scanner.nextInt();
        
        if (powerChoice == 2) {
            // Turn off and return to main menu
            sendCommand(5003, "TURN_OFF", 0);
            return;
            
        } else if (powerChoice == 1) {
            // Turn ON the thermostat first
            sendCommand(5003, "TURN_ON", 0);
            
            // Now ask for the Temperature
            System.out.print("\nEnter desired temperature (15-30): ");
            int temp = scanner.nextInt();
            sendCommand(5003, "SET_TEMP", temp);
            
            System.out.println("Thermostat setup complete!");
            
        } else {
            System.out.println("Invalid choice. Returning to main menu.");
        }
    }

    // --- LIGHTS MENU LOGIC ---
    private static void lightMenu(Scanner scanner) {
        System.out.println("\n--- Light Controls ---");
        System.out.println("1. Turn ON Bedroom Light");
        System.out.println("2. Turn OFF Bedroom Light");
        System.out.println("3. Turn ON Living Room Light");
        System.out.println("4. Turn OFF Living Room Light");
        System.out.println("5. Turn ON Kitchen Light");
        System.out.println("6. Turn OFF Kitchen Light");
        System.out.println("7. Turn ON Bathroom Light");
        System.out.println("8. Turn OFF Bathroom Light");
        System.out.print("Enter choice: ");
        
        int choice = scanner.nextInt();
        switch(choice) {
            case 1: sendCommand(5002, "TURN_ON_BEDROOM", 0); break;
            case 2: sendCommand(5002, "TURN_OFF_BEDROOM", 0); break;
            case 3: sendCommand(5002, "TURN_ON_LIVING_ROOM", 0); break;
            case 4: sendCommand(5002, "TURN_OFF_LIVING_ROOM", 0); break;
            case 5: sendCommand(5002, "TURN_ON_KITCHEN", 0); break;
            case 6: sendCommand(5002, "TURN_OFF_KITCHEN", 0); break;
            case 7: sendCommand(5002, "TURN_ON_BATHROOM", 0); break;
            case 8: sendCommand(5002, "TURN_OFF_BATHROOM", 0); break;
            default: System.out.println("Invalid choice.");
        }
    }

    // --- THE NETWORK MESSENGER ---
    private static void sendCommand(int port, String command, int value) {
        try (Socket socket = new Socket("localhost", port);
             ObjectOutputStream out = new ObjectOutputStream(socket.getOutputStream());
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

            // Send the request object to the server
            DeviceRequest request = new DeviceRequest(command, value);
            out.writeObject(request);
            out.flush();

            // Wait for and print the server's response
            String response = in.readLine();
            System.out.println("--> SERVER RESPONSE: " + response);

        } catch (IOException e) {
            System.err.println("--> ERROR: Could not connect to device on port " + port + ". Is the server running?");
        }
    }
} 
    

