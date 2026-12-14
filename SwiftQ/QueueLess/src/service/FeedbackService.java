
package service;

import java.util.ArrayList;
import java.util.List;
import model.Feedback;
import model.Token;

public class FeedbackService {

    // Check whether feedback already exists for a token
    public boolean hasFeedback(int tokenId) {
        for (Feedback f : DataStore.feedbacks) {
            if (f.getTokenId() == tokenId) {
                return true;
            }
        }
        return false;
    }

    // Submit feedback
    public boolean submitFeedback(String studentId, int tokenId,
                                  int rating, String comment) {

        Token token = DataStore.tokenMap.get(tokenId);

        if (token == null ||
            !token.getStudentId().equalsIgnoreCase(studentId)) {
            System.out.println("Invalid token.");
            return false;
        }

        if (!token.getStatus().equals("Completed")) {
            System.out.println("Feedback is allowed only after completion.");
            return false;
        }

        if (hasFeedback(tokenId)) {
            System.out.println("Feedback already submitted.");
            return false;
        }

        if (rating < 1 || rating > 5) {
            System.out.println("Rating must be between 1 and 5.");
            return false;
        }

        Feedback feedback = new Feedback(
                studentId,
                tokenId,
                token.getServiceId(),
                rating,
                comment
        );

        DataStore.feedbacks.add(feedback);
        DataStore.save();

        return true;
    }

    // Get feedback submitted by a particular student
    public List<Feedback> getStudentFeedback(String studentId) {

        List<Feedback> result = new ArrayList<>();

        for (Feedback f : DataStore.feedbacks) {
            if (f.getStudentId().equalsIgnoreCase(studentId)) {
                result.add(f);
            }
        }

        return result;
    }

    // Get all feedback
    public List<Feedback> getAllFeedback() {
        return new ArrayList<>(DataStore.feedbacks);
    }

    // Calculate average rating
    public double getAverageRating() {

        if (DataStore.feedbacks.isEmpty()) {
            return 0.0;
        }

        int total = 0;

        for (Feedback f : DataStore.feedbacks) {
            total += f.getRating();
        }

        return (double) total / DataStore.feedbacks.size();
    }
}
