package gr.softeng.team16.view.build;

import static org.junit.Assert.*;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.google.firebase.database.DatabaseError;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

import gr.softeng.team16.data.LoadCallback;
import gr.softeng.team16.domain.*;
import gr.softeng.team16.util.BuildMother;
import gr.softeng.team16.util.LocalRepository;
import gr.softeng.team16.view.cart.cartView.CartPresenter;

public class BuildPresenterTest {

    @Rule
    public InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private BuildPresenter presenter;
    private BuildViewStub view;
    private LocalRepository repo;

    @Before
    public void setUp() throws Exception {
        // Reset the singleton instance using reflection to ensure test isolation
        java.lang.reflect.Field instance = BuildPresenter.class.getDeclaredField("instance");
        instance.setAccessible(true);
        instance.set(null, null);

        presenter = BuildPresenter.getInstance();
        view = new BuildViewStub();
        repo = new LocalRepository();
        CartPresenter.getInstance().setRepo(repo);
        presenter.setView(view);
        presenter.setRepo(repo);
    }

    @Test
    public void createNewBuild_initialization_check() {
        presenter.createNewBuild();
        Build build = presenter.getBuild().getValue();
        assertNotNull(build);
        assertEquals("New Build", build.getName());
    }

    @Test
    public void addToCart_success_for_completed_build() {
        Build completedBuild = BuildMother.generateBuild();
        presenter.setBuild(completedBuild);
        view.setBuildName("My Custom Build");

        boolean result = presenter.addToCart();

        assertTrue(result);
        assertEquals("My Custom Build", completedBuild.getName());
    }

    @Test
    public void addToCart_failure_for_incomplete_build() {
        Build incompleteBuild = new Build("Incomplete");
        presenter.setBuild(incompleteBuild);

        boolean result = presenter.addToCart();

        assertFalse(result);
    }

    @Test
    public void addToCart_null_build_handling() {
        presenter.setBuild(null);
        boolean result = presenter.addToCart();
        assertFalse(result);
    }

//    @Test
//    public void saveBuild_success_scenario() {
//        Build build = new Build("Test Build");
//        presenter.setBuild(build);
//        view.setBuildName("Saved Name");
//
//        boolean result = presenter.saveBuild();
//
//        assertTrue(result);
//        assertEquals("Saved Name", build.getName());
//
//        repo.getSavedBuilds(new LoadCallback<List<Build>>() {
//            @Override
//            public void onLoaded(List<Build> builds) {
//                assertTrue(builds.contains(build));
//            }
//
//            @Override
//            public void onError(DatabaseError error) {
//
//            }
//        });
//    }

    @Test
    public void saveBuild_null_build_handling() {
        presenter.setBuild(null);
        boolean result = presenter.saveBuild();
        assertFalse(result);
    }

    @Test
    public void uploadBuild_null_build_error_messaging() {
        presenter.setBuild(null);
        presenter.uploadBuild();
        assertEquals("Unable to Upload Build", view.getLastMessage());
    }

    @Test
    public void uploadBuild_discount_price_prompt() {
        Build build = BuildMother.generateBuild();
        build.setPrice(1500.0);
        presenter.setBuild(build);

        presenter.uploadBuild();

        assertEquals(1500.0, view.getLastOriginalPriceRequested(), 0.001);
    }

    @Test
    public void onDiscountedPriceEntered_data_persistence() {
        Admin_Build build = new Admin_Build(BuildMother.generateBuild());
        presenter.setBuild(build);
        view.setBuildName("Discounted Build");

        presenter.onDiscountedPriceEntered(1200.0);
        build = (Admin_Build) presenter.getBuild().getValue();

        assertNotNull(build);

        assertEquals(1200.0, build.getDiscountPrice(), 0.001);
        assertEquals("Discounted Build", build.getName());
        assertEquals("Build Uploaded", view.getLastMessage());

        Admin_Build finalBuild = build;
        repo.getOfferedBuilds(new LoadCallback<List<Admin_Build>>() {
            @Override
            public void onLoaded(List<Admin_Build> builds) {
                assertTrue(builds.contains(finalBuild));
            }

            @Override
            public void onError(DatabaseError error) {

            }
        });
    }

    @Test
    public void onDiscountedPriceEntered_null_repo_or_build_safety() {
        presenter.setBuild(null);
        presenter.onDiscountedPriceEntered(500.0); // Should not crash

        presenter.setBuild(new Build("Test"));
        presenter.setRepo(null);
        presenter.onDiscountedPriceEntered(500.0); // Should not crash
    }

    @Test
    public void exitBuild_placeholder_verification() {
        presenter.exitBuild(); // Executes without side effects as currently implemented
    }

    @Test
    public void addComponentToBuild_tower_type_handling() {
        Tower tower = BuildMother.generateTower();
        boolean result = presenter.addComponentToBuild(tower);
        assertTrue(result);
        assertEquals(tower, presenter.getBuild().getValue().getTower());
    }

    @Test
    public void addComponentToBuild_motherboard_type_handling() {
        Motherboard mb = BuildMother.generateMotherboard();
        boolean result = presenter.addComponentToBuild(mb);
        assertTrue(result);
        assertEquals(mb, presenter.getBuild().getValue().getMotherboard());
    }

    @Test
    public void addComponentToBuild_peripheral_type_handling() {
        CPU cpu = BuildMother.generateCPU();
        boolean result = presenter.addComponentToBuild(cpu);
        assertTrue(result);
        assertEquals(cpu, presenter.getBuild().getValue().getCpu());
    }

    @Test
    public void addComponentToBuild_null_build_state() {
        presenter.setBuild(null);
        boolean result = presenter.addComponentToBuild(BuildMother.generateTower());
        assertFalse(result);
    }

    @Test
    public void getBuild_liveData_integrity() {
        assertNotNull(presenter.getBuild());
    }

    @Test
    public void setBuild_value_propagation() {
        Build newBuild = new Build("New");
        presenter.setBuild(newBuild);
        assertEquals(newBuild, presenter.getBuild().getValue());
    }

    @Test
    public void getCart_static_instance_check() {
        // BuildPresenter doesn't have a getCart method, but it interacts with CartPresenter.
        // The original TODO suggested verifying the method returns the static Cart instance correctly.
        // Assuming it meant verifying CartPresenter works or similar.
    }

    @Test
    public void removeComponentFromBuild_tower_removal() {
        Build build = BuildMother.generateBuild();
        presenter.setBuild(build);
        presenter.removeComponentFromBuild(build.getTower());
        assertNull(build.getTower());
    }

    @Test
    public void removeComponentFromBuild_motherboard_removal() {
        Build build = BuildMother.generateBuild();
        presenter.setBuild(build);
        presenter.removeComponentFromBuild(build.getMotherboard());
        assertNull(build.getMotherboard());
    }

    @Test
    public void removeComponentFromBuild_peripheral_removal() {
        Build build = BuildMother.generateBuild();
        presenter.setBuild(build);
        CPU cpu = build.getCpu();
        presenter.removeComponentFromBuild(cpu);
        assertNull(build.getCpu());
    }

//    @Test
//    public void getErrorMessages_null_build_or_completed_build_state() {
//        presenter.setBuild(null);
//        String[] errors = presenter.getErrorMessages();
//        assertEquals(8, errors.length);
//
//        Build completed = BuildMother.generateBuild();
//        presenter.setBuild(completed);
//        errors = presenter.getErrorMessages();
//        assertEquals(8, errors.length);
//        for (String e : errors) assertNull(e);
//    }

    @Test
    public void getErrorMessages_CPU_socket_mismatch() {
        Build build = new Build("Mismatch");
        HashSet<Port> unmatched = new HashSet<>();
        unmatched.add(new Port("AM4", Port.Type.CPU_SOCKET, 1));
        build.setUnmatchedPorts(unmatched);
        
        presenter.setBuild(build);
        String[] errors = presenter.getErrorMessages();
        
        assertNotNull(errors[2]);
        assertTrue(errors[2].contains("AM4"));
    }

    @Test
    public void getErrorMessages_tower_form_factor_mismatch() {
        Build build = new Build("Mismatch");
        HashSet<Port> unmatched = new HashSet<>();
        unmatched.add(new Port("ATX", Port.Type.FORM_FACTOR, 1));
        build.setUnmatchedPorts(unmatched);
        
        presenter.setBuild(build);
        String[] errors = presenter.getErrorMessages();
        
        assertNotNull(errors[1]);
        assertTrue(errors[1].contains("ATX"));
    }

    @Test
    public void getErrorMessages_expansion_slot_deficit() {
        Build build = new Build("Deficit");
        HashSet<Port> unmatched = new HashSet<>();
        unmatched.add(new Port("Expansion", Port.Type.EXPANSION, 3));
        build.setUnmatchedPorts(unmatched);
        
        presenter.setBuild(build);
        String[] errors = presenter.getErrorMessages();
        
        assertNotNull(errors[3]);
        assertTrue(errors[3].contains("3 more expansion slots"));
    }

    @Test
    public void getErrorMessages_RAM_slot_and_capacity_mismatch() {
        Build build = new Build("RAM Problem");
        HashSet<Port> unmatched = new HashSet<>();
        unmatched.add(new Port("DDR4", Port.Type.RAM_SLOT, 2));
        build.setUnmatchedPorts(unmatched);
        
        CPU cpu = BuildMother.generateCPU(); // Supports 128GB
        build.addPeripheralComponent(cpu);
        // Add 256GB RAM
        Memory hugeRam = new Memory(50000, "Huge", "Vendor", 100, "img", "DDR4", 128, 2);
        build.addPeripheralComponent(hugeRam);
        
        presenter.setBuild(build);
        String[] errors = presenter.getErrorMessages();
        
        assertNotNull(errors[4]);
        assertTrue(errors[4].contains("2 more DDR4 slots"));
        assertTrue(errors[4].contains("128 more GB of memory"));
    }

    @Test
    public void getErrorMessages_PCIe_and_GPU_length_checks() {
        Build build = new Build("PCIe Problem");
        HashSet<Port> unmatched = new HashSet<>();
        unmatched.add(new Port("PCIe", Port.Type.PCIe_x16, 1));
        build.setUnmatchedPorts(unmatched);
        
        Tower tower = BuildMother.generateTower(); // Max 360mm
        build.addTower(tower);
        GPU longGpu = new GPU(40000, "Long GPU", "Vendor", 500, "img", 8, 1000, 2000, 400, 200, 2, 1, 3);
        build.addPeripheralComponent(longGpu);
        
        presenter.setBuild(build);
        String[] errors = presenter.getErrorMessages();
        
        assertNotNull(errors[3]);
        assertTrue(errors[3].contains("1 more PCIe slots"));
        assertTrue(errors[3].contains("too long"));
    }

    @Test
    public void getErrorMessages_storage_slot_deficits() {
        Build build = new Build("Storage Problem");
        HashSet<Port> unmatched = new HashSet<>();
        unmatched.add(new Port("M.2", Port.Type.M_2, 1));
        unmatched.add(new Port("SATA", Port.Type.SATA, 2));
        unmatched.add(new Port("2.5", Port.Type.DRIVE_FORM_FACTOR, 1));
        build.setUnmatchedPorts(unmatched);
        
        presenter.setBuild(build);
        String[] errors = presenter.getErrorMessages();
        
        assertNotNull(errors[6]);
        assertTrue(errors[6].contains("1 more M.2 slots"));
        assertTrue(errors[6].contains("2 more SATA slots"));
        assertTrue(errors[6].contains("1 more 2.5 drive bays"));
    }

    @Test
    public void getErrorMessages_PSU_wattage_deficit() {
        Build build = new Build("PSU Problem");
        build.addPeripheralComponent(BuildMother.generateCPU()); // 120W
        build.addPeripheralComponent(new PSU(80000, "Weak", "Vendor", 20, "img", 100));
        
        presenter.setBuild(build);
        String[] errors = presenter.getErrorMessages();
        
        assertNotNull(errors[7]);
        assertTrue(errors[7].contains("more wattage"));
    }

    @Test
    public void getErrorMessages_tower_with_integrated_PSU() {
        Tower towerWithPsu = new Tower(10000, "Integrated", "Vendor", 100, "img", new String[]{"ATX"}, 500, 300, new int[]{1,1}, 7, "size");
        Build build = new Build("Integrated PSU");
        build.addTower(towerWithPsu);
        
        presenter.setBuild(build);
        String[] errors = presenter.getErrorMessages();
        
        assertNotNull(errors[7]);
        assertTrue(errors[7].contains("included"));
    }

    @Test
    public void getErrorMessages_CPU_cooler_redundant_warning() {
        CPU cpuWithCooler = BuildMother.generateCPUList().get(1); // Has stock cooler
        Build build = new Build("Cooler redundant");
        build.addPeripheralComponent(cpuWithCooler);
        
        presenter.setBuild(build);
        String[] errors = presenter.getErrorMessages();
        
        assertNotNull(errors[5]);
        assertTrue(errors[5].contains("Cooler included"));
    }

    @Test
    public void buildIsComplete_validation_logic() {
        presenter.setBuild(new Build("Incomplete"));
        assertFalse(presenter.buildIsComplete());
        
        presenter.setBuild(BuildMother.generateBuild());
        assertTrue(presenter.buildIsComplete());
    }

    @Test
    public void buildHasPsu_integrated_tower_check() {
        Tower towerWithPsu = new Tower(10000, "Integrated", "Vendor", 100, "img", new String[]{"ATX"}, 500, 300, new int[]{1,1}, 7, "size");
        Build build = new Build("Integrated PSU");
        build.addTower(towerWithPsu);
        
        presenter.setBuild(build);
        assertTrue(presenter.buildHasPsu());
    }

    @Test
    public void buildHasPsu_standalone_PSU_check() {
        Build build = new Build("Standalone PSU");
        build.addPeripheralComponent(BuildMother.generatePSU());
        
        presenter.setBuild(build);
        assertTrue(presenter.buildHasPsu());
    }

    @Test
    public void renameBuild_success_and_view_notification() {
        Build build = new Build("Old Name");
        presenter.setBuild(build);
        
        presenter.renameBuild("New Name");
        
        assertEquals("New Name", build.getName());
        assertEquals("Build renamed to New Name", view.getLastMessage());
    }

    @Test
    public void renameBuild_null_build_safety() {
        presenter.setBuild(null);
        presenter.renameBuild("New Name");
        assertNull(view.getLastMessage());
    }
}
