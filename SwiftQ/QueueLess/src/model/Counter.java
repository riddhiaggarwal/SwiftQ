package model;

import java.io.Serializable;

public class Counter implements Serializable {
    private static final long serialVersionUID = 1L;

    private int counterId;
    private int serviceId;
    private String counterName;
    private String staffId;
    private boolean active = true;

    public Counter(int id, String name, int serviceId, String staffId) {
        this.counterId = id;
        this.counterName = name;
        this.serviceId = serviceId;
        this.staffId = staffId;
    }

    public int getCounterId() {
        return counterId;
    }

    public int getServiceId() {
        return serviceId;
    }

    public String getStaffId() {
        return staffId;
    }

    public String getCounterName() {
        return counterName;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public void setStaffId(String staffId) {
        this.staffId = staffId;
    }

    public void displayCounter() {
        System.out.printf("%-5d %-15s Service: %-3d Staff: %-6s Active: %s%n",
                counterId, counterName, serviceId, staffId, active);
    }
}
