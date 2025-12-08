package gr.softeng.team16.domain;
import java.util.*;

public class Build extends Product {

    private static int nextId = 90000;
    private int wattDemand;
    private int totalMemory;
    private int totalStorage;
    private boolean completed;
    private Tower tower;
    private Motherboard motherboard;
    private HashMap<String, ArrayList<PeripheralComponent>> peripheralComponents;
    private HashSet<Port> providedPorts;
    private HashSet<Port> requiredPorts;
    private HashSet<Port> unmatchedPorts;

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

        this.providedPorts = new HashSet<>();
        this.requiredPorts = new HashSet<>();
    }

    private void checkCompletion() {
        this.completed = true;
        // components presence check
        if (this.tower == null || this.motherboard == null) {
            this.completed = false;
        }
        for (ArrayList<PeripheralComponent> component : peripheralComponents.values()) {
            if (component.isEmpty()) {
                this.completed = false;
            }
        }
        //Ports matching check
        if (!portsMatching()) {
            this.completed = false;
        }
        // PSU sufficient check
        if (!isPsuSufficient()) {
            this.completed = false;
        }

        int memorySupport = ((CPU) peripheralComponents.get("CPU").get(0)).getMemorySupport();
        if (totalMemory > memorySupport) {
            this.completed = false;
        }

        for (PeripheralComponent gpu : peripheralComponents.get("GPU")) {
            int gpuLength = ((GPU) gpu).getLength();
            if (tower != null && gpuLength > tower.getMaxGpuLength()) {
                this.completed = false;
                break;
            }
        }
    }

    /**
     * Helper method to update the watt demand of the build
     */
    private void updateWattDemand(){
        int totalWatt = 0;

        if(this.motherboard != null){
            totalWatt += 40; // Average wattage for motherboard
        }

        for(String key: peripheralComponents.keySet()){
            for(PeripheralComponent component : peripheralComponents.get(key)) {
                switch (key) {
                    case "CPU":
                        totalWatt += ((CPU) component).getTdp();
                        break;
                    case "GPU":
                        totalWatt += ((GPU) component).getTdp();
                        break;
                    case "Storage":
                        totalWatt += 10; // Average wattage for storage drives
                        break;
                    case "Memory":
                        totalWatt += 5 * ((Memory) component).getModules(); // Average wattage per RAM module
                        break;
                    case "Cooler":
                        totalWatt += 5; // Average wattage for coolers
                        break;
                }
            }
        }
        this.wattDemand = totalWatt;
    }

    /**
     * Helper method to check if PSU wattage is sufficient for the build
     * @return true if PSU wattage is sufficient, false otherwise
     */
    private boolean isPsuSufficient(){
        int psuWattage = 0;

        if(tower!=null && tower.getPowerSupply()>0){
            psuWattage += tower.getPowerSupply();
        }
        else {
            for (PeripheralComponent component : peripheralComponents.get("PSU")) {
                psuWattage += ((PSU) component).getWattage();
            }
        }
        return psuWattage >= this.wattDemand;
    }

    /** Helper method to check if all required ports are matched by provided ports
     * @return true if all required ports are matched, false otherwise
     */
    private boolean portsMatching() {
        unmatchedPorts.clear();
        for (Port required : requiredPorts) {
            for (Port provided : providedPorts) {
                if (provided.covers(required)) {
                    break;
                }
            }
            unmatchedPorts.add(required);
        }

        return (unmatchedPorts.isEmpty());
    }


    /** Method to add a tower to the build
     */
    public boolean addTower(Tower tower){
        if(this.tower != null){
            return false;
        }

        this.tower = tower;
        providedPorts.addAll(Port.provide(tower));
        requiredPorts.addAll(Port.require(tower));

        /*// GPU length check
        for(PeripheralComponent component : peripheralComponents.get("GPU")){
            GPU currentGPU = (GPU) component;
            if(currentGPU.getLength() > tower.getMaxGpuLength()){
                return;
            }
        }*/

        updateWattDemand();
        checkCompletion();
        return true;
    }

    /** Method to remove the tower from the build
     */
    public boolean removeTower(){
        if(this.tower != null) {
            providedPorts.removeAll(Port.provide(tower));
            requiredPorts.removeAll(Port.require(tower));

            this.tower = null;
            updateWattDemand();
            checkCompletion();
            return true;
        }
        return false;
    }

    /** Method to add a motherboard to the build
     */
    public boolean addMotherboard(Motherboard motherboard){
        if(this.motherboard != null) {
            return false;
        }

        this.motherboard = motherboard;

        requiredPorts.addAll(Port.require(motherboard));
        providedPorts.addAll(Port.provide(motherboard));

        updateWattDemand();
        checkCompletion();
        return true;
    }

    /** Method to remove the motherboard from the build
     */
    public boolean removeMotherboard(){
        if(this.motherboard != null) {
            providedPorts.removeAll(Port.provide(motherboard));
            requiredPorts.removeAll(Port.require(motherboard));

            this.motherboard = null;
            updateWattDemand();
            checkCompletion();
            return true;
        }
        return false;
    }

    /** Method to add a peripheral component to the build
     */
    public boolean addPeripheralComponent(PeripheralComponent component){

        // Add component to the appropriate category
        String key ;
        int category = component.getId() / 10000;

        switch(category){
            case 3:
                key = "CPU";
                if (!peripheralComponents.get(key).isEmpty()) {
                    return false; // Only one CPU allowed
                }
                break;
            case 4:
                key = "GPU";
                break;
            case 5:
                key = "Memory";
                // Update total memory
                totalMemory += ((Memory) component).getCapacity() * ((Memory) component).getModules();
                break;
            case 6:
                key = "Cooler";
                if (!peripheralComponents.get(key).isEmpty()) {
                    return false; // Only one Cooler allowed
                }
                if (peripheralComponents.get("CPU").isEmpty()) {
                    return false; // CPU must be present to add a cooler
                }
                else { // Check compatibility with CPU socket
                    String cpuSocket = ((CPU) peripheralComponents.get("CPU").get(0)).getSocket();
                    String[] supportedSockets = ((Cooler) component).getSocket();
                    for (String socket : supportedSockets) {
                        if (socket.equals(cpuSocket)) {
                            break; // Compatible socket found
                        }
                    }
                    return false; // No compatible socket found
                }
            case 7:
                key = "Storage";
                // Update total storage
                totalStorage += ((Storage) component).getCapacity();
                break;
            case 8:
                key = "PSU";
                if (!peripheralComponents.get(key).isEmpty()) {
                    return false; // Only one PSU allowed
                }
                break;
            default:
                return false;
        }

        // Add the component and update watt demand
        this.peripheralComponents.get(key).add(component);

        providedPorts.addAll(Port.provide(component));
        requiredPorts.addAll(Port.require(component));

        updateWattDemand();
        checkCompletion();
        return true;
    }

    /** Method to remove a peripheral component from the build
     */
    public boolean removePeripheralComponent(PeripheralComponent component){
        String key ;
        int category = component.getId() / 10000;

        // Determine the category key
        switch(category) {
            case 3:
                key = "CPU";
                // Also remove cooler if present
                peripheralComponents.get("Cooler").clear();
                break;
            case 4:
                key = "GPU";
                break;
            case 5:
                key = "Memory";
                // Update total memory
                totalMemory -= ((Memory) component).getCapacity() * ((Memory) component).getModules();
                break;
            case 6:
                key = "Cooler";
                break;
            case 7:
                key = "Storage";
                // Update total storage
                totalStorage -= ((Storage) component).getCapacity();
                break;
            case 8:
                key = "PSU";
                break;
            default:
                return false;
        }

        // Attempt to remove the component and update watt demand if successful
        boolean removed = this.peripheralComponents.get(key).remove(component);

        if(removed){
            providedPorts.removeAll(Port.provide(component));
            requiredPorts.removeAll(Port.require(component));
            updateWattDemand();
            checkCompletion();

            return true;
        }
        return false;
    }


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
