//delivery built in java package sent by client to server
import java.io.Serializable;//flaten object to bytes (built in java interface)

/**
 * Data Model Class: Acts as the communication packet between Client and Server.
 * Implements Serializable so the Java Virtual Machine (JVM) can convert this 
 * object into a byte stream and send it over the network via TCP Sockets.
 */
public class DeviceRequest implements Serializable {
    // Unique identifier for Serializable classes to ensure version compatibility
    private static final long serialVersionUID = 1L;//(1l is the version of this class)
    
    // Encapsulated fields to protect data integrity
    private String command;
    private int value;

    // Constructor to initialize the request
    public DeviceRequest(String command, int value) {
        this.command = command;
        this.value = value;
    }

    // Encapsulation: Public getters allow reading the data without allowing modification
    public String getCommand() {
        return command;
    }

    public int getValue() {
        return value;
    }
}