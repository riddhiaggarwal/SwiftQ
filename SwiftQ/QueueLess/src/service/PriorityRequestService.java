package service;

import java.util.ArrayList;
import java.util.List;
import model.PriorityRequest;
import model.Token;

public class PriorityRequestService {
    private final NotificationService notifications = new NotificationService();

    public synchronized PriorityRequest submitRequest(Token token, String studentId, String proofPath) {
        if (token == null || !token.getStatus().equals("Waiting")
                || proofPath == null || proofPath.isBlank()) {
            return null;
        }

        for (PriorityRequest request : DataStore.priorityRequests) {
            if (request.getTokenId() == token.getTokenId()
                    && request.getStatus().equals("Pending")) {
                return null;
            }
        }

        if (token.isPriority()) {
            return null;
        }

        PriorityRequest request = new PriorityRequest(
                ++DataStore.priorityRequestCounter,
                token.getTokenId(),
                studentId,
                token.getServiceId(),
                proofPath);

        DataStore.priorityRequests.add(request);
        notifications.notifyUser(studentId,
                "Your priority request for token T" + token.getTokenId()
                        + " has been submitted and is awaiting staff review.");
        DataStore.save();
        return request;
    }

    public List<PriorityRequest> getPendingForService(int serviceId) {
        List<PriorityRequest> result = new ArrayList<>();

        for (PriorityRequest request : DataStore.priorityRequests) {
            if (request.getServiceId() == serviceId
                    && request.getStatus().equals("Pending")) {
                result.add(request);
            }
        }

        return result;
    }

    public synchronized boolean review(int requestId, boolean approve, String staffId) {
        for (PriorityRequest request : DataStore.priorityRequests) {
            if (request.getRequestId() == requestId
                    && request.getStatus().equals("Pending")) {

                Token token = DataStore.tokenMap.get(request.getTokenId());

                if (token == null || !token.getStatus().equals("Waiting")) {
                    request.review("Rejected", staffId);
                    notifications.notifyUser(request.getStudentId(),
                            "Your priority request for token T" + request.getTokenId()
                                    + " could not be approved because the token is no longer waiting.");
                    DataStore.save();
                    return false;
                }

                if (approve) {
                    approveRequest(request, token, staffId);
                } else {
                    rejectRequest(request, staffId);
                }

                DataStore.save();
                return true;
            }
        }

        return false;
    }

    private void approveRequest(PriorityRequest request, Token token, String staffId) {
        token.setPriority(true);

        // Reinsert the token so the priority queue updates its order.
        DataStore.serviceQueues.get(token.getServiceId()).remove(token);
        DataStore.serviceQueues.get(token.getServiceId()).offer(token);

        request.review("Approved", staffId);
        notifications.notifyUser(request.getStudentId(),
                "Your priority request for token T" + request.getTokenId()
                        + " was approved. Your queue position has been updated.");
    }

    private void rejectRequest(PriorityRequest request, String staffId) {
        request.review("Rejected", staffId);
        notifications.notifyUser(request.getStudentId(),
                "Your priority request for token T" + request.getTokenId()
                        + " was rejected. Your token remains in the normal queue.");
    }
}
