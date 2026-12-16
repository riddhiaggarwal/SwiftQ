package service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import model.PriorityRequest;
import model.Service;
import model.Token;
import exceptions.TokenNotFoundException;

public class QueueService {
    private final NotificationService notifications = new NotificationService();

    public synchronized Token generateToken(String studentId, int serviceId) {
        PriorityQueue<Token> queue = DataStore.serviceQueues.get(serviceId);

        if (queue == null
                || DataStore.findService(serviceId) == null
                || !DataStore.hasActiveCounter(serviceId)) {
            return null;
        }

        // A student can have only one active token for the same service.
        for (Token token : DataStore.tokenHistory) {
            boolean sameStudent = token.getStudentId().equalsIgnoreCase(studentId);
            boolean sameService = token.getServiceId() == serviceId;
            boolean active = token.getStatus().equals("Waiting")
                    || token.getStatus().equals("Called")
                    || token.getStatus().equals("Serving");

            if (sameStudent && sameService && active) {
                return null;
            }
        }

        Token token = new Token(++DataStore.tokenCounter, studentId, serviceId, false);
        queue.offer(token);
        DataStore.tokenIds.add(token.getTokenId());
        DataStore.tokenMap.put(token.getTokenId(), token);
        DataStore.tokenHistory.add(token);

        Service service = DataStore.findService(serviceId);
        notifications.notifyUser(studentId,
                "Your token T" + token.getTokenId() + " has been generated for "
                        + service.getServiceName() + ".");
        DataStore.save();
        return token;
    }

    public synchronized int getPosition(int tokenId) {
        Token token = DataStore.tokenMap.get(tokenId);

        if (token == null || !token.getStatus().equals("Waiting")) {
            return -1;
        }

        PriorityQueue<Token> queue = DataStore.serviceQueues.get(token.getServiceId());
        if (queue == null) {
            return -1;
        }

        // Work on a copy so checking a position does not change the real queue.
        PriorityQueue<Token> queueCopy = new PriorityQueue<>(queue);
        int position = 1;

        while (!queueCopy.isEmpty()) {
            if (queueCopy.poll().getTokenId() == tokenId) {
                return position;
            }
            position++;
        }

        return -1;
    }

    public int getWaitingTime(int tokenId) {
        Token token = DataStore.tokenMap.get(tokenId);
        if (token == null) {
            return -1;
        }

        int position = getPosition(tokenId);
        if (position <= 0) {
            return 0;
        }

        Service service = DataStore.findService(token.getServiceId());
        if (service == null) {
            return 0;
        }

        return (position - 1) * service.getAverageServiceTime();
    }

    public synchronized void cancelToken(int tokenId) throws TokenNotFoundException {
        Token token = DataStore.tokenMap.get(tokenId);

        if (token == null) {
            throw new TokenNotFoundException("Token not found.");
        }
        if (!token.getStatus().equals("Waiting")) {
            throw new IllegalStateException("Only waiting tokens can be cancelled.");
        }

        DataStore.serviceQueues.get(token.getServiceId()).remove(token);
        token.setStatus("Cancelled");

        // Close a pending priority request when its token is cancelled.
        for (PriorityRequest request : DataStore.priorityRequests) {
            if (request.getTokenId() == tokenId
                    && request.getStatus().equals("Pending")) {
                request.review("Rejected", "SYSTEM");
            }
        }

        notifications.notifyUser(token.getStudentId(),
                "Your token T" + tokenId
                        + " has been cancelled. Any pending priority request for this token is now closed.");
        DataStore.save();
    }

    public synchronized Token callNextToken(int serviceId) {
        if (hasActive(serviceId)) {
            return null;
        }

        PriorityQueue<Token> queue = DataStore.serviceQueues.get(serviceId);
        if (queue == null || queue.isEmpty()) {
            return null;
        }

        Token firstToken = queue.peek();

        // Do not call the token until its pending priority request is reviewed.
        for (PriorityRequest request : DataStore.priorityRequests) {
            if (request.getTokenId() == firstToken.getTokenId()
                    && request.getStatus().equals("Pending")) {
                return null;
            }
        }

        Token token = queue.poll();
        token.setStatus("Called");
        notifications.notifyUser(token.getStudentId(),
                "Your token T" + token.getTokenId() + " is now being called at the campus counter.");
        DataStore.save();
        return token;
    }

    private boolean hasActive(int serviceId) {
        for (Token token : DataStore.tokenHistory) {
            boolean sameService = token.getServiceId() == serviceId;
            boolean active = token.getStatus().equals("Called")
                    || token.getStatus().equals("Serving");

            if (sameService && active) {
                return true;
            }
        }
        return false;
    }

    public synchronized boolean startServing(Token token) {
        if (token == null || !token.getStatus().equals("Called")) {
            return false;
        }

        token.setStatus("Serving");
        notifications.notifyUser(token.getStudentId(),
                "Service has started for token T" + token.getTokenId() + ".");
        DataStore.save();
        return true;
    }

    public synchronized boolean completeToken(Token token) {
        if (token == null || !token.getStatus().equals("Serving")) {
            return false;
        }

        token.setStatus("Completed");
        notifications.notifyUser(token.getStudentId(),
                "Your token T" + token.getTokenId() + " has been completed. Thank you.");
        DataStore.save();
        return true;
    }

    public synchronized boolean skipToken(Token token) {
        if (token == null || !token.getStatus().equals("Called")) {
            return false;
        }

        token.setStatus("Skipped");
        notifications.notifyUser(token.getStudentId(),
                "Your token T" + token.getTokenId()
                        + " was skipped. Please contact the assigned counter if needed.");
        DataStore.save();
        return true;
    }

    public synchronized boolean rejoinSkippedToken(int tokenId, String studentId) {
        Token token = DataStore.tokenMap.get(tokenId);

        if (token == null
                || !token.getStudentId().equalsIgnoreCase(studentId)
                || !token.getStatus().equals("Skipped")
                || token.getRejoinCount() >= 1) {
            return false;
        }

        PriorityQueue<Token> queue = DataStore.serviceQueues.get(token.getServiceId());
        if (queue == null) {
            return false;
        }

        token.markRejoined();
        token.setStatus("Waiting");
        queue.offer(token);

        String queueType = token.isPriority() ? "approved priority" : "normal";
        notifications.notifyUser(studentId,
                "Your skipped token T" + tokenId + " has rejoined the end of the "
                        + queueType + " queue. Your updated position is " + getPosition(tokenId) + ".");
        DataStore.save();
        return true;
    }

    public List<Token> getStudentTokens(String studentId) {
        List<Token> result = new ArrayList<>();

        for (Token token : DataStore.tokenHistory) {
            if (token.getStudentId().equalsIgnoreCase(studentId)) {
                result.add(token);
            }
        }

        result.sort(Comparator.comparing(Token::getArrivalTime).reversed());
        return result;
    }

    public List<Token> getQueueSnapshot(int serviceId) {
        PriorityQueue<Token> queue = DataStore.serviceQueues.get(serviceId);
        if (queue == null) {
            return Collections.emptyList();
        }

        List<Token> result = new ArrayList<>(queue);
        result.sort(DataStore.TOKEN_ORDER);
        return result;
    }

    public Token findToken(int tokenId) throws TokenNotFoundException {
        Token token = DataStore.tokenMap.get(tokenId);
        if (token == null) {
            throw new TokenNotFoundException("Token " + tokenId + " was not found.");
        }
        return token;
    }
}
