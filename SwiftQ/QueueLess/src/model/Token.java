package model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Token implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int tokenId;
    private final int serviceId;
    private final String studentId;
    private boolean priority;
    private final LocalDateTime arrivalTime;
    private LocalDateTime queueEntryTime;
    private int rejoinCount;
    private String status;

    public Token(int id, String studentId, int serviceId, boolean priority) {
        this.tokenId = id;
        this.studentId = studentId;
        this.serviceId = serviceId;
        this.priority = priority;
        this.arrivalTime = LocalDateTime.now();
        this.queueEntryTime = arrivalTime;
        this.rejoinCount = 0;
        this.status = "Waiting";
    }

    public int getTokenId() {
        return tokenId;
    }

    public String getStudentId() {
        return studentId;
    }

    public int getServiceId() {
        return serviceId;
    }

    public boolean isPriority() {
        return priority;
    }

    public void setPriority(boolean priority) {
        this.priority = priority;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public LocalDateTime getQueueEntryTime() {
        if (queueEntryTime == null) {
            return arrivalTime;
        }
        return queueEntryTime;
    }

    public void markRejoined() {
        queueEntryTime = LocalDateTime.now();
        rejoinCount++;
    }

    public int getRejoinCount() {
        return rejoinCount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void displayToken() {
        String tokenType = priority ? "Priority" : "Normal";
        System.out.printf("%-8d %-12s %-9s %-12s %s%n",
                tokenId, studentId, tokenType, status, arrivalTime.toLocalTime().withNano(0));
    }
}
