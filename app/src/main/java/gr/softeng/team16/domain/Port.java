package gr.softeng.team16.domain;

import java.util.Objects;

public class Port {
    public enum Type {
        CPU_SOCKET, // CPU - Motherboard - Cooler
        FORM_FACTOR, // Tower - Motherboard
        RAM_SLOT, // Motherboard - Memory
        PCIe_x16, // Motherboard - GPU
        M_2, // Motherboard - Storage SSD
        DRIVE_FORM_FACTOR, // Tower - Storage HDD/SSD
        SATA, // Motherboard - Storage HDD/SSD
        HDMI, // GPU
        DISPLAY_PORT // GPU
    };
    private String name;
    private Type type;

    public Port(String name, Type type) {
        this.name = name;
        this.type = type;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Port port = (Port) o;
        return Objects.equals(name, port.name) && type == port.type;
    }

    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public Type getType() {
        return type;
    }
    public void setType(Type type) {
        this.type = type;
    }
}
