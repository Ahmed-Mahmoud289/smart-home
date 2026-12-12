/**
 * Abstract Base Class: Defines the structural blueprint for all smart devices.
 * This demonstrates INHERITANCE and ABSTRACTION.
 */
public abstract class SmartDevice {
    // Protected so child classes can inherit it, but hidden from the outside
    protected String deviceName;

    public SmartDevice(String deviceName) {
        this.deviceName = deviceName;
    }

    /**
     * Abstract method enforcing POLYMORPHISM.
     * Every device (TV, Light, Thermostat) must implement this method,
     * but they will all execute it differently depending on their hardware rules.
     */
    public abstract String handleCommand(String command, int value);
    
    public String getDeviceName() {
        return deviceName;
    }
}