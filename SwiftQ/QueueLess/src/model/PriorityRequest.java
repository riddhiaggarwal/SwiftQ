package model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class PriorityRequest implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int requestId;
    private final int tokenId;
    private final String studentId;
    private final int serviceId;
    private final String proofImagePath;
    private final LocalDateTime submittedAt;
    private String status;
    private String reviewedBy;

    public PriorityRequest(int requestId, int tokenId, String studentId,
                           int serviceId, String proofImagePath) {
        this.requestId = requestId;
        this.tokenId = tokenId;
        this.studentId = studentId;
        this.serviceId = serviceId;
        this.proofImagePath = proofImagePath;
        this.submittedAt = LocalDateTime.now();
        this.status = "Pending";
        this.reviewedBy = "-";
    }

    public int getRequestId() {
        return requestId;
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

    public String getProofImagePath() {
        return proofImagePath;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public String getStatus() {
        return status;
    }

    public String getReviewedBy() {
        return reviewedBy;
    }

    public void review(String decision, String staffId) {
        status = decision;
        reviewedBy = staffId;
    }
}
