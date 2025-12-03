package gr.softeng.team16.domain;

public class PSU extends PeripheralComponent {

    private int wattage; // Watt

    public PSU(int id, String name, String manufacturer, double price, String img, int wattage) {
        super(id, name, manufacturer, price, img);
        this.wattage = wattage;
    }

    public int getWattage() {
        return wattage;
    }

    public void setWattage(int wattage) {
        this.wattage = wattage;
    }

}
