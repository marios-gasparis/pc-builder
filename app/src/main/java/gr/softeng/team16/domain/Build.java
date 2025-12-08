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



    private void checkCompletion(){
        if(this.tower != null && this.motherboard != null && !this.peripheralComponents.get("CPU").isEmpty()){
            this.completed = true;
        }else{
            this.completed = false;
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

    /** Method to add a tower to the build
     */
    public void addTower(Tower tower){
        if(this.tower != null){
            return;
        }
        /** Check compatibility with motherboard
         */
        if(this.motherboard!=null){
           Port mbFormFactorPort = new Port(motherboard.getFormFactor(), Port.Type.FORM_FACTOR);
            boolean compatible = false;
            for(Port towerFormFactorPort : Port.provide(tower)){
                if(towerFormFactorPort.covers(mbFormFactorPort)){
                    compatible = true;
                    break;
                }
            }
            if(!compatible){
                return;
            }
        }
        /** GPU length check
         */
        for(PeripheralComponent component : peripheralComponents.get("GPU")){
            GPU currentGPU = (GPU) component;
            if(currentGPU.getLength() > tower.getMaxGpuLength()){
                return;
            }
        }
        /** Storage drive form factor check */
        for(PeripheralComponent comp:peripheralComponents.get("Storrage")){
            HashSet<Port> diskneeds = Port.require(comp);
            HashSet<Port> towerprovides = Port.provide(tower);
            for(Port need:diskneeds){
                boolean covered = false;
                for(Port provide:towerprovides){
                    if(provide.covers(need)){
                        covered = true;
                        break;
                    }
                }
                if(!covered){
                    return;
                }
            }
        }


        this.tower = tower;
        updateWattDemand();
        checkCompletion();


    }

    /** Method to remove the tower from the build
     */
    public void removeTower(){
        if(this.tower != null) {
            this.tower = null;
            updateWattDemand();
            checkCompletion();

        }
    }

    /** Method to add a motherboard to the build
     */
    public void addMotherboard(Motherboard motherboard){
        if(this.motherboard != null){
            return;
        }
        /** Check compatibility with tower
         */
        if(this.tower!=null){
            Port mbRequriementPort = new Port(motherboard.getFormFactor(), Port.Type.FORM_FACTOR);
            boolean compatible = false;
            for(Port towerProvide : Port.provide(tower)){
                if(towerProvide.covers(mbRequriementPort)){
                    compatible = true;
                    break;
                }
            }
            if(!compatible){
                return;
            }
        }

        /** CPU socket check */
        if(!peripheralComponents.get("CPU").isEmpty()){
            CPU currentCPU = (CPU) peripheralComponents.get("CPU").get(0);

            /** CPU needs */
            Port cpuNeed = null;
            HashSet<Port> cpuNeeds = Port.require(currentCPU);
            for(Port need:cpuNeeds){
                cpuNeed = need;
                break;
            }
            /** Motherboard provides CPU socket */
            Port mbProvide = new Port(motherboard.getSocket(), Port.Type.CPU_SOCKET);
            if(!mbProvide.covers(cpuNeed) && cpuNeed != null){
                return;
            }
        }


        /** Memory type check */


        if(!peripheralComponents.get("Memory").isEmpty()){
            int modulesCount = 0;
            String ramType = "";
            for(PeripheralComponent comp : peripheralComponents.get("Memory")){
                Memory ram = (Memory) comp;
                modulesCount += ram.getModules();
                ramType = ram.getType();
            }

            // Motherboard RAM needs vs provides check
            Port mbRamNeed = new Port(ramType, Port.Type.RAM_SLOT, modulesCount);
            Port mbRamProvide = new Port(motherboard.getMemoryType(), Port.Type.RAM_SLOT, motherboard.getMemorySlots());

            if(!mbRamProvide.covers(mbRamNeed)){
                return;
            }


        }

        /** Storage drives check */
        if(!peripheralComponents.get("Storage").isEmpty()){
            int m2count = 0;
            int sataCount = 0;

            //Count drives by form factor
            for(PeripheralComponent comp : peripheralComponents.get("Storage")){
                Storage drive = (Storage) comp;
                if(drive.getDriveFormFactor().equals("M.2")){
                    m2count += 1;
                } else {
                    sataCount += 1;
                }
            }
            //Μ2 slots check
            Port mbM2Need = new Port("M.2", Port.Type.DRIVE_FORM_FACTOR, m2count);
            Port mbM2Provide = new Port("M.2", Port.Type.DRIVE_FORM_FACTOR, motherboard.getM2Slots());
            if(!mbM2Provide.covers(mbM2Need)){
                return;
            }

            //SATA slots check
            Port mbSataNeed = new Port("SATA", Port.Type.DRIVE_FORM_FACTOR, sataCount);
            Port mbSataProvide = new Port("SATA", Port.Type.DRIVE_FORM_FACTOR, motherboard.getSataSlots());
            if(!mbSataProvide.covers(mbSataNeed)) {
                return;
            }
        }

        /** GPU PCIe slots check */
        if(!peripheralComponents.get("GPU").isEmpty()){
            int pciCount = 0;
            for(PeripheralComponent comp : peripheralComponents.get("GPU")){
                pciCount += 1;
            }
            //PCIe slots check
            Port mbPciNeed = new Port("PCIe_x16", Port.Type.PCIe_x16, pciCount);
            Port mbPciProvide = new Port("PCIe_x16", Port.Type.PCIe_x16, motherboard.getPciSlots());

            if(!mbPciProvide.covers(mbPciNeed)) {
                return;
            }
        }


        this.motherboard = motherboard;
        updateWattDemand();
        checkCompletion();

    }

    /** Method to remove the motherboard from the build
     */
    public void removeMotherboard(){
        if(this.motherboard != null) {
            this.motherboard = null;
            updateWattDemand();
            checkCompletion();
        }

    }

    /** Method to add a peripheral component to the build
     */
    public void addPeripheralComponent(PeripheralComponent comp){

        HashSet<Port> needs = Port.require(comp);
        HashSet<Port> provides = new HashSet<>();
        if(this.motherboard != null) {
            provides.addAll(Port.provide(this.motherboard));
        }
        if(this.tower != null) {
            provides.addAll(Port.provide(this.tower));
        }

        // Check if all needs are covered
        for(Port need:needs){
            boolean covered = false;
            for(Port provide:provides){
                if(provide.covers(need)){
                    covered = true;
                    break;
                }
            }
            if(!covered){
                return;
            }
        }

        // Add component to the appropriate category
        String key ;
        int category = comp.getId() / 10000;

        switch(category){
            case 3:
                key = "CPU";
                break;
            case 4:
                key = "GPU";
                break;
            case 5:
                key = "Memory";
                break;
            case 6:
                key = "Storage";
                break;
            case 7:
                key = "PSU";
                break;
            default:
                return;


        }

        // Add the component and update watt demand
        this.peripheralComponents.get(key).add(comp);
        updateWattDemand();
        checkCompletion();

    }

    /** Method to remove a peripheral component from the build
     */
    public void removePeripheralComponent(PeripheralComponent component){
        String key ;
        int category = component.getId() / 10000;

        // Determine the category key
        switch(category) {
            case 3:
                key = "CPU";
                break;
            case 4:
                key = "GPU";
                break;
            case 5:
                key = "Memory";
                break;
            case 7:
                key = "Storage";
                break;
            default:
                return;
        }

        // Attempt to remove the component and update watt demand if successful
        boolean removed = this.peripheralComponents.get(key).remove(component);

        if(removed){
            updateWattDemand();
            checkCompletion();
        }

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
