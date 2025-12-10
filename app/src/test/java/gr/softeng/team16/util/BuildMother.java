package gr.softeng.team16.util;
import gr.softeng.team16.domain.*;
public class BuildMother {

    /**
     * Generates a sample Build object with various components for testing purposes.
     * price = 1750.0
     * wattDeman = 385
     * isCompleted = true
     * totalMemory = 32
     * totalStorage = 1
     *
     * @return A Build object populated with sample components.
     */
    public static Build generateBuild() {

        Build build = new Build("Ready Build");

        fillBuild(build);

        return build;
    }

    /**
     * Fills a Build object with sample components for testing purposes.
     *
     * @param build
     */
    public static void fillBuild(Build build) {
        build.addTower(new Tower(10000, "Corsair 1", "Corsair", 100.0, "img_url",
                new String[]{"ATX", "EATX", "Micro ATX"}, 0, 360,
                new int[]{2, 2}, 7, "450 x 200 x 460"));

        build.addMotherboard(new Motherboard(20000, "MSI 1", "MSI", 180.0, "img_url",
                "AM5", "ATX", "DDR4", 4,
                2, 2, 4));

        build.addPeripheralComponent(new CPU(30000, "Ryzen 7", "AMD", 350.0,
                "img_url", "AM5", 8, 3.8, 4.5, 120, 96,
                128, false));

        build.addPeripheralComponent(new GPU(40000, "RTX 3080", "NVIDIA", 700.0,
                "img_url", 12, 1980, 2500, 320,
                200, 2, 2, 2));

        build.addPeripheralComponent(new Memory(50000, "Corsair Vengeance", "Corsair",
                140.0, "img_url", "DDR4", 16, 2));

        build.addPeripheralComponent(new Cooler(60000, "Cooler Master", "Cooler Master",
                80.0, "img_url",  180, 35, new String[]{"AM5", "AM4"}, false));

        build.addPeripheralComponent(new Storage(70000, "Samsung 970 EVO", "Samsung",
                120.0, "img_url", 1, "SSD", "M.2"));

        build.addPeripheralComponent(new PSU(80000, "EVGA 600W", "EVGA", 80.0,
                "img_url", 600));
    }
}
