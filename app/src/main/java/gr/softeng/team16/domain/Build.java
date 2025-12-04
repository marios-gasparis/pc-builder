package gr.softeng.team16.domain;
import java.util.*;

public class Build extends Product {

    private static int nextId = 90000;
    private int wattDemand;
    private boolean completed;
    private Tower tower;
    private Motherboard motherboard;
    private HashMap<String, ArrayList<PeripheralComponent>> peripheralComponents;

    public Build(String name) {
        super(nextId++, name, 0);

        this.wattDemand = 0;
        this.completed = false;

        this.peripheralComponents = new HashMap<>(
            Map.of(
                "CPU", new ArrayList<>(),
                "GPU", new ArrayList<>(),
                "Memory", new ArrayList<>(),
                "Storage", new ArrayList<>(),
                "PSU", new ArrayList<>(),
                "Cooler", new ArrayList<>()
            )
        );
    }

    public void addTower(Tower tower){}
    public void removeTower(){}
    public void addMotherboard(Motherboard motherboard){}
    public void removeMotherboard(){}
    public void addPeripheralComponent(PeripheralComponent component){}
    public void removePeripheralComponent(PeripheralComponent component){}


    public int getWattDemand() {
        return wattDemand;
    }
    public void setWattDemand(int wattDemand) {
        this.wattDemand = wattDemand;
    }
    public boolean isCompleted() {
        return completed;
    }
}
