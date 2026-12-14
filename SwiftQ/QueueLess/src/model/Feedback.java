
package model;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Feedback implements Serializable {

    private static final long serialVersionUID = 1L;

    private String studentId;
    private int tokenId;
    private int serviceId;
    private int rating;
    private String comment;
    private LocalDateTime submittedAt;

    public Feedback(String studentId, int tokenId,
                    int serviceId, int rating, String comment) {

        this.studentId = studentId;
        this.tokenId = tokenId;
        this.serviceId = serviceId;
        this.rating = rating;
        this.comment = comment;
        this.submittedAt = LocalDateTime.now();
    }

    public String getStudentId() {
        return studentId;
    }

    public int getTokenId() {
        return tokenId;
    }

    public int getServiceId() {
        return serviceId;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public void displayFeedback() {
        System.out.println("----------------------------");
        System.out.println("Student ID: " + studentId);
        System.out.println("Token ID: " + tokenId);
        System.out.println("Rating: " + rating + "/5");
        System.out.println("Comment: " + comment);
        System.out.println("Submitted At: " + submittedAt);
    }
}
