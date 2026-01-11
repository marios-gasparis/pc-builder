package gr.softeng.team16.view.build;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.Arrays;

import gr.softeng.team16.data.FirebaseRepository;
import gr.softeng.team16.domain.*;

public class BuildPresenter {

    private static BuildPresenter instance;
    private final MutableLiveData<Build> buildData = new MutableLiveData<>();
    private static final Cart cart = new Cart();
    private BuildView view;

    private BuildPresenter() {
        createNewBuild();
    }

    public static BuildPresenter getInstance() {
        if (instance == null) {
            instance = new BuildPresenter();
        }
        return instance;
    }

    public void setView(BuildView view) {
        this.view = view;
    }

    public void createNewBuild() {
        Build build = new Build("New Build");
        buildData.setValue(build);
    }

    /**
     * Requirement: Add FULL BUILD to cart only if isCompleted() is true.
     */
    public boolean addToCart() {
        Build currentBuild = buildData.getValue();
        if (currentBuild != null && currentBuild.isCompleted()) {
             if (view != null) {
                 currentBuild.setName(view.getBuildName());
             }
             Build buildToAddToCart = copyBuild(currentBuild);
             cart.addToCart(new OrderLine(1, buildToAddToCart));
             return true;
        }
        return false;
    }

    /**
     * Requirement: Add individual COMPONENT to cart ONLY if it is compatible with current build.
     * Fix: We remove existing components of the same type from the temp build to allow checking compatibility
     * even if the build slots are currently full.
     */
    public boolean addComponentToCart(Component component) {
        Build currentBuild = buildData.getValue();
        if (currentBuild == null) return false;

        Build temp = copyBuild(currentBuild);
        
        // 1. Identify and clear the slot we are testing to avoid "slot full" failures
        if (component instanceof Tower) {
            temp.removeTower();
        } else if (component instanceof Motherboard) {
            temp.removeMotherboard();
        } else if (component instanceof PeripheralComponent) {
            // For peripherals, we remove the existing one of the same category (CPU, GPU, etc.)
            PeripheralComponent pc = (PeripheralComponent) component;
            temp.removePeripheralComponent(pc);
        }

        // 2. Perform the compatibility check
        boolean compatible;
        if (component instanceof Tower) compatible = temp.addTower((Tower) component);
        else if (component instanceof Motherboard) compatible = temp.addMotherboard((Motherboard) component);
        else compatible = temp.addPeripheralComponent((PeripheralComponent) component);

        if (compatible) {
            cart.addToCart(new OrderLine(1, component));
            return true;
        }
        return false;
    }

    private Build copyBuild(Build original) {
        Build copy = new Build(original.getName());
        copy.setPrice(original.getPrice());
        copy.setDiscountedPrice(original.getDiscountedPrice());
        
        if (original.getTower() != null) copy.addTower(original.getTower());
        if (original.getMotherboard() != null) copy.addMotherboard(original.getMotherboard());
        for (String key : original.getPeripheralComponents().keySet()) {
            for (PeripheralComponent pc : original.getPeripheralComponents().get(key)) {
                copy.addPeripheralComponent(pc);
            }
        }
        return copy;
    }

    public boolean saveBuild() {
        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) return false;

        Build currentBuild = buildData.getValue();
        if (currentBuild != null) {
            if (view != null) {
                currentBuild.setName(view.getBuildName());
            }
            
            DatabaseReference dbRef = FirebaseDatabase.getInstance().getReference("users").child(uid).child("saved_builds");
            dbRef.push().setValue(currentBuild);
            return true;
        }
        return false;
    }

    public void uploadBuild() {
        Build build = buildData.getValue();
        if (build == null) {
            view.showMessage("Unable to Upload Build");
            return;
        }
        view.askDiscountedPrice(build.getPrice());
    }

    public void onDiscountedPriceEntered(double newPrice) {
        Build build = buildData.getValue();
        if (build == null) return;
        FirebaseRepository.getInstance().addOfferedBuild(build);
        build.setDiscountedPrice(newPrice);
        build.setName(view.getBuildName());
        buildData.setValue(build);
        view.showMessage("Build Uploaded");
    }

    public void exitBuild() {}

    public boolean addComponentToBuild(Component component) {
        Build build = buildData.getValue();
        if (build == null) return false;
        boolean added;
        if (component instanceof Tower) added = build.addTower((Tower) component);
        else if (component instanceof Motherboard) added = build.addMotherboard((Motherboard) component);
        else added = build.addPeripheralComponent((PeripheralComponent) component);
        buildData.setValue(build);
        return added;
    }

    public LiveData<Build> getBuild() {
        return buildData;
    }

    public void setBuild(Build build) {
        buildData.setValue(build);
    }

    public Cart getCart() {
        return cart;
    }

    public void removeComponentFromBuild(Component component) {
        Build build = buildData.getValue();
        if (build == null) return;
        if (component instanceof Tower) {
            build.removeTower();
        } else if (component instanceof Motherboard) {
            build.removeMotherboard();
        } else {
            build.removePeripheralComponent((PeripheralComponent) component);
        }
        buildData.setValue(build);
    }

    public String[] getErrorMessages() {
        Build build = buildData.getValue();
        if (build == null || build.isCompleted()) return new String[8];
        String[] errors = new String[8];
        Arrays.fill(errors, "");
        for (Port unmatched : build.getUnmatchedPorts()) {
            if (unmatched.getType() == Port.Type.CPU_SOCKET) {
                errors[2] += "! You need a Motherboard that supports socket of type " + unmatched.getName() + "\n";
            } else if (unmatched.getType() == Port.Type.FORM_FACTOR) {
                errors[1] += "! You need a Tower with a form factor of " + unmatched.getName() + "\n";
            } else if (unmatched.getType() == Port.Type.EXPANSION) {
                int slotsNeeded = unmatched.getCount();
                errors[3] += "! You need " + slotsNeeded + " more expansion slots on your Tower\n";
            } else if (unmatched.getType() == Port.Type.RAM_SLOT) {
                int slotsNeeded = unmatched.getCount();
                String type = unmatched.getName();
                errors[4] += "! You need " + slotsNeeded + " more " + type + " slots on your Motherboard\n";
            } else if (unmatched.getType() == Port.Type.PCIe_x16) {
                int slotsNeeded = unmatched.getCount();
                errors[3] += "! You need " + slotsNeeded + " more PCIe slots on your Motherboard\n";
            } else if (unmatched.getType() == Port.Type.M_2) {
                int slotsNeeded = unmatched.getCount();
                errors[6] += "! You need " + slotsNeeded + " more M.2 slots on your Motherboard\n";
            } else if (unmatched.getType() == Port.Type.DRIVE_FORM_FACTOR) {
                int slotsNeeded = unmatched.getCount();
                String type = unmatched.getName();
                errors[6] += "! You need " + slotsNeeded + " more " + type + " drive bays on your Tower\n";
            } else if (unmatched.getType() == Port.Type.SATA) {
                int slotsNeeded = unmatched.getCount();
                errors[6] += "! You need " + slotsNeeded + " more SATA slots on your Motherboard\n";
            }
        }

        if (buildHasPsu() && !build.isPsuSufficient()) {
            int wattDeficit = build.getWattDemand() - build.getPsu().getWattage();
            errors[7] += "! You need " + wattDeficit + " more wattage on your PSU";
        }

        if (build.getCpu() != null) {
            int memorySupport = ((CPU) build.getCpu()).getMemorySupport();
            if (build.getTotalMemory() > memorySupport) {
                int memorySurplus = build.getTotalMemory() - memorySupport;
                errors[4] += "! You have " + memorySurplus + " more GB of memory than the CPU supports";
            }
            if(build.getCpu().getCoolerIn()){
                errors[5] += "! CPU comes with Cooler included";
            }
        }

        if (build.getTower() != null) {
            int maxGpuLength = ((Tower) build.getTower()).getMaxGpuLength();
            for (GPU gpu : build.getGpu()) {
                if (gpu.getLength() > maxGpuLength) {
                    errors[3] += "! GPU " + gpu.getName() + " is too long for your Tower (max length " + maxGpuLength + " mm)\n";
                }
            }
            if (build.getTower().getPowerSupply() > 0) {
                errors[7] = "Tower comes with a Power Supply included. New PSU is optional!" + errors[7];
            }
        }
        return errors;
    }

    public boolean buildIsComplete() {
        Build build = buildData.getValue();
        return build != null && build.isCompleted();
    }

    public boolean buildHasPsu() {
        Build build = buildData.getValue();
        if (build == null) return false;
        if (build.getTower() != null && ((Tower) build.getTower()).getPowerSupply() > 0) return true;
        return (build.getPsu() != null);
    }

    public void renameBuild(String string) {
        Build build = buildData.getValue();
        if (build == null) return;
        build.setName(string);
        buildData.setValue(build);
        if (view != null) view.showMessage("Build renamed to " + string);
    }
}
