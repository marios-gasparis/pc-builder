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

    /**
     * Helper method to update the watt demand of the build
     */
    private void updateWattDemand(){
        int totalWatt = 0;

        if(this.motherboard != null){
            totalWatt += 40; // Average wattage for motherboard
        }

        for(String key: peripheralComponents.keySet()){
            for(PeripheralComponent component : peripheralComponents.get(key)){
                if(component instanceof CPU){
                    totalWatt += ((CPU) component).getTdp();
                } else if(component instanceof GPU) {
                    totalWatt += ((GPU) component).getTdp();
                } else if(component instanceof Storage){
                    totalWatt += 10; // Average wattage for storage drives
                } else if(component instanceof Memory){
                    totalWatt += 5 * ((Memory) component).getModules(); // Average wattage per RAM module
                } else if(component instanceof Cooler) {
                    totalWatt += 5; // Average wattage for coolers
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

        for(PeripheralComponent component : peripheralComponents.get("PSU")){
            psuWattage += ((PSU) component).getWattage();
        }
        return psuWattage >= this.wattDemand;
    }

    /**
     * Helper method to count total RAM modules in the build
     * @return total number of RAM modules
     */
    private int getTotalRamModules(){
        int count = 0;
        for(PeripheralComponent component : peripheralComponents.get("Memory")){
            count += ((Memory) component).getModules();
        }
        return count;
    }

    /**
     * Helper method to count total M.2 drives in the build
     * @return total number of M.2 drives
     */
    private int getTotalM2Slots(){
        int count = 0;
        for(PeripheralComponent component : peripheralComponents.get("Storage")){
            if(component instanceof Storage){
                Storage storage = (Storage) component;
                if(storage.getDriveFormFactor().equals("M.2")){
                    count++;
                }
            }
        }
        return count;
    }

    /**
     * Helper method to count total PCIe slots used by GPUs in the build
     * @return total number of PCIe slots used
     */
    private int getTotalPcieSlots() {
        int count = 0;
        for (PeripheralComponent component : peripheralComponents.get("GPU")) {
            if (component instanceof GPU) {
                GPU gpu = (GPU) component;
                count += gpu.getExpansionSlots();
            }
        }
        return count;

    }

    /**
     * Helper method to count total SATA slots used by Storage drives in the build
     * @return total number of SATA slots used
     */
    private int getTotalSataSlots(){
        int count = 0;
        for(PeripheralComponent component : peripheralComponents.get("Storage")){
            if(component instanceof Storage){
                Storage storage = (Storage) component;
                if(storage.getDriveFormFactor().equals("2.5\"") || storage.getDriveFormFactor().equals("3.5\"")){
                    count++;
                }
            }
        }
        return count;
    }

    /** Method to add a tower to the build
     */
    public void addTower(Tower tower){
        if(this.tower != null){
            System.out.println("Build already has a tower.");
            return;
        }
        /** Check compatibility with motherboard
         */
        if(this.motherboard!=null){
            String mbFormFactor = this.motherboard.getFormFactor();
            boolean compatible = false;
            for(String FormFactor:tower.getFormFactor()){
                if(mbFormFactor.equals(FormFactor)){
                    compatible = true;
                    break;
                }
            }
            if(!compatible){
                System.out.println("Tower is not compatible with the motherboard.");
                return;
            }
        }
        /** GPU length check
         */
        for(PeripheralComponent component : peripheralComponents.get("GPU")){
            GPU currentGPU = (GPU) component;
            if(currentGPU.getLength() > tower.getMaxGpuLength()){
                System.out.println("GPU doesnt fit in the tower.");
                return;
            }
        }

        //tower-storage compatibility check


        this.tower = tower;
        if(tower.getPowerSupply() == 0){
            System.out.println("Warning: Tower has no built-in power supply.");
        }else{
            System.out.println("Tower has a built-in power supply of " + tower.getPowerSupply() + "W.");
        }
        updateWattDemand();

        if(!isPsuSufficient()){
            System.out.println("Warning: PSU wattage may be insufficient for the build.");
        }

    }

    /** Method to remove the tower from the build
     */
    public void removeTower(){
        if(this.tower != null){
            int towerPsu = this.tower.getPowerSupply(); //store tower PSU wattage before removal
            this.tower = null;


            updateWattDemand();

            if(towerPsu > 0 && !isPsuSufficient()){
                System.out.println("Warning:Tower removal may cause insufficient PSU wattage for the build.");
            }
        } else {
            System.out.println("Build has no tower to remove.");
        }

    }

    /** Method to add a motherboard to the build
     */
    public void addMotherboard(Motherboard motherboard){
        if(this.motherboard != null){
            System.out.println("Build already has a motherboard.");
            return;
        }
        /** Check compatibility with tower
         */
        if(this.tower!=null){
            String mbFormFactor = motherboard.getFormFactor();
            boolean compatible = false;
            for(String FormFactor:tower.getFormFactor()){
                if(mbFormFactor.equals(FormFactor)){
                    compatible = true;
                    break;
                }
            }
            if(!compatible){
                System.out.println("Motherboard is not compatible with the tower.");
                return;
            }
        }
        /** RAM modules check */
        if(getTotalRamModules()>motherboard.getMemorySlots()){
            System.out.println("Number of RAM modules exceeds motherboard slots.");
            return;
        }
        /** M.2 slots check */
        if(getTotalM2Slots()>motherboard.getM2Slots()){
            System.out.println("Number of M.2 drives exceeds motherboard slots.");
            return;
        }
        /** PCIe slots check */
        if(getTotalPcieSlots()>motherboard.getPciSlots()){
            System.out.println("Number of PCIe slots used exceeds motherboard slots.");
            return;
        }

        /** SATA slots check */
        if(getTotalSataSlots()>motherboard.getSataSlots()){
            System.out.println("Number of SATA slots used exceeds motherboard slots.");
            return;
        }

        /** Memory type check */
        for(PeripheralComponent comp: peripheralComponents.get("Memory")){
            Memory memory = (Memory) comp;
            if(!memory.getType().equals(motherboard.getMemoryType())){
                System.out.println("Memory type is not compatible with motherboard.");
                return;
            }
        }

        /** CPU socket check */
        CPU cpu = (CPU) peripheralComponents.get("CPU").get(0);  //regain the only CPU from hasηmap and does type casting cpu
        if(!cpu.getSocket().equals(motherboard.getSocket())){
            System.out.println("CPU socket is not compatible with motherboard.");
            return;
        }


        this.motherboard = motherboard;
        updateWattDemand();
        if(!isPsuSufficient()){
            System.out.println("Warning: PSU wattage may be insufficient for the build.");
        }
    }

    /** Method to remove the motherboard from the build
     */
    public void removeMotherboard(){
        if(this.motherboard != null){
            this.motherboard = null;
            updateWattDemand();
            if(!isPsuSufficient()){
                System.out.println("Warning: PSU wattage may be insufficient for the build.");
            }
        } else {
            System.out.println("Build has no motherboard to remove.");
        }

    }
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
