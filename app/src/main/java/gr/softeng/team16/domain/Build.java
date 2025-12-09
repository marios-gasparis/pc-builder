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
    private final HashMap<String, ArrayList<PeripheralComponent>> peripheralComponents;
    private final HashSet<Port> providedPorts;
    private final HashSet<Port> requiredPorts;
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
        this.unmatchedPorts = new HashSet<>();
    }

    private void checkCompletion() {
        updatePrice();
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

        int memorySupport = 0;
        if (!peripheralComponents.get("CPU").isEmpty()) memorySupport = ((CPU) peripheralComponents.get("CPU").get(0)).getMemorySupport();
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
        unmatchedPorts = new HashSet<>(requiredPorts);
        for (Port required : requiredPorts) {
            for (Port provided : providedPorts) {
                if (provided.covers(required)) {
                    unmatchedPorts.remove(required);
                    break;
                }
                // Partial match: same port but insufficient count
                else if (provided.equals(required) && provided.getCount() < required.getCount()) {
                    int remainingCount = required.getCount() - provided.getCount();
                    Port remainingPort = new Port(required.getName(), required.getType(), remainingCount);
                    unmatchedPorts.remove(required);
                    unmatchedPorts.add(remainingPort);
                    break;
                }
            }
        }

        return (unmatchedPorts.isEmpty());
    }

    /** Helper method to update the total price of the build
     */
    private void updatePrice() {
        double totalPrice = 0;

        if (tower != null) {
            totalPrice += tower.getPrice();
        }
        if (motherboard != null) {
            totalPrice += motherboard.getPrice();
        }
        for (ArrayList<PeripheralComponent> components : peripheralComponents.values()) {
            for (PeripheralComponent component : components) {
                totalPrice += component.getPrice();
            }
        }

        this.setPrice(totalPrice);
    }


    /** Method to add a tower to the build
     * @param tower The tower to be added
     * @return true if the tower was added successfully, false otherwise
     */
    public boolean addTower(Tower tower){
        if(this.tower != null){
            return false;
        }

        this.tower = tower;
        providedPorts.addAll(Port.provide(tower));
        requiredPorts.addAll(Port.require(tower));

        updateWattDemand();
        checkCompletion();
        return true;
    }

    /** Method to remove the tower from the build
     * @return true if the tower was removed successfully, false otherwise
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
     * @param motherboard The motherboard to be added
     * @return true if the motherboard was added successfully, false otherwise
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
     * @return true if the motherboard was removed successfully, false otherwise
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
     * @param component The peripheral component to be added
     * @return true if the component was added successfully, false otherwise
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

                if (!peripheralComponents.get("CPU").isEmpty()) { // Check compatibility with CPU socket
                    CPU cpu = (CPU) peripheralComponents.get("CPU").get(0);

                    if (cpu.getCoolerIn()) return false; // CPU has included cooler

                    String cpuSocket = cpu.getSocket();
                    String[] supportedSockets = ((Cooler) component).getSocket();
                    for (String socket : supportedSockets) {
                        if (socket.equals(cpuSocket)) {
                            break; // Compatible socket found
                        }
                    }
                }
                return false; // CPU must be present to add a cooler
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

        boolean multiplesAllowed = key.equals("Memory") || key.equals("Storage") || key.equals("GPU");

        for (Port port : Port.provide(component)) {
            if (!providedPorts.add(port)) {
                // for memory and storage components we can have multiple of the same port
                if (multiplesAllowed) {
                    for (Port p: providedPorts) {
                        if (p.equals(port)) {
                            p.setCount(p.getCount() + port.getCount());
                        }
                    }
                }
            }

        }

        for (Port port : Port.require(component)) {
            if (!requiredPorts.add(port)) {
                // for memory and storage components we can have multiple of the same port
                if (multiplesAllowed) {
                    for (Port p: requiredPorts) {
                        if (p.equals(port)) {
                            p.setCount(p.getCount() + port.getCount());
                        }
                    }
                }
            }
        }

        updateWattDemand();
        checkCompletion();
        return true;
    }

    /** Method to remove a peripheral component from the build
     * @param component The peripheral component to be removed
     * @return true if the component was removed successfully, false otherwise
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

            for (Port port : Port.provide(component)) {
                for (Port p: providedPorts) {
                    if (p.equals(port)) {
                        p.setCount(p.getCount() - port.getCount());
                        if (p.getCount() <= 0) {
                            providedPorts.remove(p);
                        }
                        break;
                    }
                }
            }

            for (Port port : Port.require(component)) {
                for (Port p: requiredPorts) {
                    if (p.equals(port)) {
                        p.setCount(p.getCount() - port.getCount());
                        if (p.getCount() <= 0) {
                            requiredPorts.remove(p);
                        }
                        break;
                    }
                }
            }

            updateWattDemand();
            checkCompletion();

            return true;
        }
        return false;
    }

    public Motherboard getMotherboard() {
        return motherboard;
    }

    public Tower getTower() {
        return tower;
    }

    public CPU getCpu() {
        if (peripheralComponents.get("CPU").isEmpty()) {
            return null;
        }
        return (CPU) peripheralComponents.get("CPU").get(0);
    }

    public ArrayList<GPU> getGpu() {
        ArrayList<GPU> gpus = new ArrayList<>();
        for (PeripheralComponent component : peripheralComponents.get("GPU")) {
            gpus.add((GPU) component);
        }
        return gpus;
    }

    public ArrayList<Memory> getMemory() {
        ArrayList<Memory> memories = new ArrayList<>();
        for (PeripheralComponent component : peripheralComponents.get("Memory")) {
            memories.add((Memory) component);
        }
        return memories;
    }

    public ArrayList<Storage> getStorage() {
        ArrayList<Storage> storages = new ArrayList<>();
        for (PeripheralComponent component : peripheralComponents.get("Storage")) {
            storages.add((Storage) component);
        }
        return storages;
    }

    public PSU getPsu() {
        if (peripheralComponents.get("PSU").isEmpty()) {
            return null;
        }
        return (PSU) peripheralComponents.get("PSU").get(0);
    }

    public Cooler getCooler() {
        if (peripheralComponents.get("Cooler").isEmpty()) {
            return null;
        }
        return (Cooler) peripheralComponents.get("Cooler").get(0);
    }

    public HashMap<String, ArrayList<PeripheralComponent>> getPeripheralComponents() {
        return peripheralComponents;
    }

    public int getTotalStorage() {
        return totalStorage;
    }

    public int getTotalMemory() {
        return totalMemory;
    }

    public HashSet<Port> getUnmatchedPorts() {
        return unmatchedPorts;
    }

    public HashSet<Port> getProvidedPorts() {
        return providedPorts;
    }

    public HashSet<Port> getRequiredPorts() {
        return requiredPorts;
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
