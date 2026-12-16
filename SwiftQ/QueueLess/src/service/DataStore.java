package service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.PriorityQueue;
import model.Admin;
import model.Counter;
import model.Feedback;
import model.Notification;
import model.PriorityRequest;
import model.Service;
import model.Staff;
import model.Student;
import model.Token;

public class DataStore {
    public static final ArrayList<Student> students = new ArrayList<>();
    public static final ArrayList<Staff> staffMembers = new ArrayList<>();
    public static final ArrayList<Admin> admins = new ArrayList<>();
    public static final ArrayList<Service> services = new ArrayList<>();
    public static final ArrayList<Counter> counters = new ArrayList<>();
    public static final ArrayList<Token> tokenHistory = new ArrayList<>();
    public static final ArrayList<PriorityRequest> priorityRequests = new ArrayList<>();
    public static final ArrayList<Notification> notifications = new ArrayList<>();
    public static final ArrayList<Feedback> feedbacks = new ArrayList<>();

    public static final HashSet<String> studentIds = new HashSet<>();
    public static final HashSet<Integer> tokenIds = new HashSet<>();
    public static final HashMap<Integer, Token> tokenMap = new HashMap<>();
    public static final HashMap<Integer, PriorityQueue<Token>> serviceQueues = new HashMap<>();

    // Priority tokens are served first. Tokens of the same type follow queue-entry time.
    public static final Comparator<Token> TOKEN_ORDER =
            Comparator.comparing(Token::isPriority)
                    .reversed()
                    .thenComparing(Token::getQueueEntryTime);

    public static int tokenCounter = 1000;
    public static int priorityRequestCounter = 0;
    public static int notificationCounter = 0;

    static {
        seed();
        PersistenceService.load();
        rebuild();
    }

    private static void seed() {
        services.add(new Service(1, "Fee Related Queries", 10));
        services.add(new Service(2, "Document Verification", 15));
        services.add(new Service(3, "ID Card Services", 8));
        services.add(new Service(4, "Scholarship Queries", 12));
        services.add(new Service(5, "Bonafide Certificate", 10));

        staffMembers.add(new Staff("S101", "Amit Sharma", "staff123", 1));
        staffMembers.add(new Staff("S102", "Priya Singh", "staff123", 2));
        staffMembers.add(new Staff("S103", "Rahul Verma", "staff123", 3));

        counters.add(new Counter(1, "Counter 1", 1, "S101"));
        counters.add(new Counter(2, "Counter 2", 2, "S102"));
        counters.add(new Counter(3, "Counter 3", 3, "S103"));
        counters.add(new Counter(4, "Counter 4", 4, "S101"));
        counters.add(new Counter(5, "Counter 5", 5, "S102"));

        admins.add(new Admin("admin", "Administrator", "admin123"));
    }

    public static void rebuild() {
        studentIds.clear();
        for (Student student : students) {
            studentIds.add(student.getId().toLowerCase());
        }

        tokenIds.clear();
        tokenMap.clear();
        serviceQueues.clear();

        for (Service service : services) {
            serviceQueues.put(service.getServiceId(), new PriorityQueue<>(TOKEN_ORDER));
        }

        for (Token token : tokenHistory) {
            tokenIds.add(token.getTokenId());
            tokenMap.put(token.getTokenId(), token);

            if (token.getStatus().equals("Waiting")) {
                serviceQueues.computeIfAbsent(token.getServiceId(),
                        id -> new PriorityQueue<>(TOKEN_ORDER)).offer(token);
            }
        }
    }

    public static Service findService(int id) {
        for (Service service : services) {
            if (service.getServiceId() == id) {
                return service;
            }
        }
        return null;
    }

    public static Counter findCounter(int id) {
        for (Counter counter : counters) {
            if (counter.getCounterId() == id) {
                return counter;
            }
        }
        return null;
    }

    public static boolean hasActiveCounter(int serviceId) {
        for (Counter counter : counters) {
            if (counter.getServiceId() == serviceId && counter.isActive()) {
                return true;
            }
        }
        return false;
    }

    public static void save() {
        PersistenceService.save();
    }
}