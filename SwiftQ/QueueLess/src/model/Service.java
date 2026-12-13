package model;

import java.io.Serializable;

public class Service implements Serializable {
    private static final long serialVersionUID = 1L;

    private int serviceId;
    private int averageServiceTime;
    private String serviceName;

    public Service(int id, String name, int minutes) {
        this.serviceId = id;
        this.serviceName = name;
        this.averageServiceTime = minutes;
    }

    public int getServiceId() {
        return serviceId;
    }

    public String getServiceName() {
        return serviceName;
    }

    public int getAverageServiceTime() {
        return averageServiceTime;
    }

    public void setServiceName(String name) {
        this.serviceName = name;
    }

    public void setAverageServiceTime(int minutes) {
        this.averageServiceTime = minutes;
    }

    public void displayService() {
        System.out.printf("%-5d %-30s %d min%n", serviceId, serviceName, averageServiceTime);
    }
}
