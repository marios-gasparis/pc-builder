package gr.softeng.team16.domain;

public class Cooler extends PeripheralComponent {

    private int rpm; // RPM
    private double noiseLevel; // dB
    private String[] socket; // Supported CPU sockets
    private Boolean waterCooled; // Water Cooled or Air Cooled

    public Cooler(int id, String name, String manufacturer, double price, String img,
                  int rpm, double noiseLevel, String[] socket, Boolean waterCooled) {
        super(id, name, manufacturer, price, img);
        this.rpm = rpm;
        this.noiseLevel = noiseLevel;
        this.socket = socket;
        this.waterCooled = waterCooled;

        providedPorts = Port.provide(this);
        requiredPorts = Port.require(this);
    }

    public int getRpm() {
        return rpm;
    }
    public double getNoiseLevel() {
        return noiseLevel;
    }
    public String[] getSocket() {
        return socket;
    }
    public Boolean getWaterCooled() {
        return waterCooled;
    }

    public void setRpm(int rpm) {
        this.rpm = rpm;
    }
    public void setNoiseLevel(double noiseLevel) {
        this.noiseLevel = noiseLevel;
    }
    public void setSocket(String[] socket) {
        this.socket = socket;
    }
    public void setWaterCooled(Boolean waterCooled) {
        this.waterCooled = waterCooled;
    }

}
