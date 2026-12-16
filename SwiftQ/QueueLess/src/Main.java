import java.awt.GraphicsEnvironment;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.Console;
import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Scanner;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import model.Admin;
import model.Counter;
import model.Feedback;
import model.Notification;
import model.PriorityRequest;
import model.Service;
import model.Staff;
import model.Student;
import model.Token;
import service.AuthenticationService;
import service.ConcurrencyDemo;
import service.DataStore;
import service.NotificationService;
import service.FeedbackService;
import service.PriorityRequestService;
import service.ProofUploadService;
import service.QueueService;
import exceptions.DuplicateStudentException;
import exceptions.InvalidLoginException;
import exceptions.TokenNotFoundException;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final AuthenticationService auth = new AuthenticationService();
    private static final QueueService queues = new QueueService();
    private static final PriorityRequestService priorityRequests = new PriorityRequestService();
    private static final ProofUploadService proofUploads = new ProofUploadService();
    private static final NotificationService notifications = new NotificationService();
    private static final FeedbackService feedbackService = new FeedbackService();

    public static void main(String[] args) {
        System.out.println("==============================================");
        System.out.println("       SwiftQ - SMART CAMPUS SYSTEM");
        System.out.println("==============================================");
        System.out.println("Default admin: admin / admin123");
        System.out.println("Demo staff: S101, S102, S103 / staff123");
        System.out.println("Data is automatically saved in queueless-data.ser");

        while (true) {
            System.out.println("\nMAIN MENU\n1. Student Registration\n2. Student Login"
                    + "\n3. Staff Login\n4. Admin Login\n5. Exit");

            switch (number("Enter choice: ")) {
                case 1 -> registerStudent();
                case 2 -> studentLogin();
                case 3 -> staffLogin();
                case 4 -> adminLogin();
                case 5 -> {
                    DataStore.save();
                    System.out.println("Data saved. Goodbye!");
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static int number(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Enter a valid number.");
            }
        }
    }

    private static String ask(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private static String askPassword(String prompt) {
        if (!GraphicsEnvironment.isHeadless()) {
            System.out.println(prompt + "(enter in popup window)");
            JPasswordField field = new JPasswordField(20);
            JOptionPane pane = new JOptionPane(field, JOptionPane.PLAIN_MESSAGE, JOptionPane.OK_CANCEL_OPTION);
            JDialog dialog = pane.createDialog(prompt.replace(":", "").trim());
            dialog.setAlwaysOnTop(true);
            field.addActionListener(e -> {
                pane.setValue(JOptionPane.OK_OPTION);
                dialog.dispose();
            });
            dialog.addWindowFocusListener(new WindowAdapter() {
                @Override
                public void windowGainedFocus(WindowEvent e) {
                    field.requestFocusInWindow();
                }
            });
            dialog.setVisible(true);
            dialog.dispose();
            Object value = pane.getValue();
            if (value instanceof Integer choice && choice == JOptionPane.OK_OPTION) {
                return new String(field.getPassword()).trim();
            }
            return "";
        }

        Console console = System.console();
        if (console != null) {
            char[] password = console.readPassword("%s", prompt);
            return password == null ? "" : new String(password).trim();
        }
        return ask(prompt);
    }

    private static void registerStudent() {
        System.out.println("\n--- STUDENT REGISTRATION ---");

        String id = ask("Student ID: ");
        String name = ask("Name: ");
        String password = askPassword("Create password: ");
        String department = ask("Department: ");

        if (id.isBlank() || name.isBlank() || password.isBlank() || department.isBlank()) {
            System.out.println("All fields are required.");
            return;
        }

        try {
            Student student = new Student(id, name, password, department);
            auth.registerStudent(student);
            System.out.println("Registration successful. You can now log in.");
        } catch (DuplicateStudentException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    private static void studentLogin() {
        try {
            String id = ask("Student ID: ");
            String password = askPassword("Password: ");
            studentMenu(auth.studentLogin(id, password));
        } catch (InvalidLoginException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    private static void staffLogin() {
        try {
            String id = ask("Staff ID: ");
            String password = askPassword("Password: ");
            staffMenu(auth.staffLogin(id, password));
        } catch (InvalidLoginException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    private static void adminLogin() {
        try {
            String id = ask("Admin username: ");
            String password = askPassword("Password: ");
            adminMenu(auth.adminLogin(id, password));
        } catch (InvalidLoginException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    private static void studentMenu(Student student) {
        while (true) {
            System.out.println("\n--- STUDENT PORTAL: " + student.getName() + " ---");
            System.out.println("1. View services\n2. Generate normal token"
                    + "\n3. Check token position / waiting time\n4. Cancel waiting token"
                    + "\n5. View token history\n6. Rejoin a skipped token\n7. View counters"
                    + "\n8. Request priority for a token\n9. Live queue status board"
                    + "\n10. Notifications (" + notifications.getUnreadCount(student.getId())
                    + " unread)\n11. Feedback and ratings\n12. Logout");

            switch (number("Enter choice: ")) {
                case 1 -> showServices();
                case 2 -> generateStudentToken(student);
                case 3 -> checkStudentToken(student);
                case 4 -> cancelStudentToken(student);
                case 5 -> showTokenHistory(student);
                case 6 -> rejoinSkippedToken(student);
                case 7 -> showCounters();
                case 8 -> requestPriority(student);
                case 9 -> liveQueueBoard();
                case 10 -> showNotifications(student.getId());
                case 11 -> feedbackMenu(student);
                case 12 -> {
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void feedbackMenu(Student student) {
        while (true) {
            System.out.println("\n--- FEEDBACK AND RATINGS ---");
            System.out.println("1. Submit feedback for a completed token\n2. View my feedback\n3. Back");
            switch (number("Enter choice: ")) {
                case 1 -> submitStudentFeedback(student);
                case 2 -> showStudentFeedback(student);
                case 3 -> { return; }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void submitStudentFeedback(Student student) {
        System.out.println("\nYour completed tokens:");
        boolean found = false;
        for (Token token : queues.getStudentTokens(student.getId())) {
            if (token.getStatus().equals("Completed") && !feedbackService.hasFeedback(token.getTokenId())) {
                showToken(token);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No completed tokens are waiting for feedback. You can rate each completed token only once.");
            return;
        }

        int tokenId = number("Enter token ID to review: ");
        Token selected = DataStore.tokenMap.get(tokenId);
        if (selected == null || !selected.getStudentId().equalsIgnoreCase(student.getId())
                || !selected.getStatus().equals("Completed") || feedbackService.hasFeedback(tokenId)) {
            System.out.println("Invalid token. Feedback is allowed only once for your completed tokens.");
            return;
        }

        int rating = number("Rate the service (1 to 5): ");
        if (rating < 1 || rating > 5) {
            System.out.println("Rating must be between 1 and 5.");
            return;
        }
        String comment = ask("Comment (press Enter to skip): ");
        if (feedbackService.submitFeedback(student.getId(), tokenId, rating, comment)) {
            System.out.println("Thank you! Your feedback has been submitted.");
        } else {
            System.out.println("Feedback could not be submitted.");
        }
    }

    private static void showStudentFeedback(Student student) {
        List<Feedback> records = feedbackService.getStudentFeedback(student.getId());
        if (records.isEmpty()) {
            System.out.println("You have not submitted any feedback yet.");
            return;
        }
        for (Feedback feedback : records) {
            Service service = DataStore.findService(feedback.getServiceId());
            String serviceName = service == null ? "Unknown service" : service.getServiceName();
            System.out.println("Token T" + feedback.getTokenId() + " | " + serviceName
                    + " | Rating: " + feedback.getRating() + "/5 | " + feedback.getComment()
                    + " | " + feedback.getSubmittedAt().toLocalDate());
        }
    }

    private static void showAllFeedback() {
        List<Feedback> records = feedbackService.getAllFeedback();
        if (records.isEmpty()) {
            System.out.println("No feedback has been submitted yet.");
            return;
        }
        System.out.println("\n--- ALL STUDENT FEEDBACK ---");
        for (Feedback feedback : records) {
            Service service = DataStore.findService(feedback.getServiceId());
            String serviceName = service == null ? "Unknown service" : service.getServiceName();
            System.out.println("Token T" + feedback.getTokenId() + " | Student: " + feedback.getStudentId()
                    + " | " + serviceName + " | Rating: " + feedback.getRating() + "/5"
                    + " | Comment: " + feedback.getComment());
        }
        System.out.printf("Average rating: %.2f/5%n", feedbackService.getAverageRating());
    }

    private static void generateStudentToken(Student student) {
        showServices();
        int serviceId = number("Select service ID: ");

        if (DataStore.findService(serviceId) == null) {
            System.out.println("Invalid service.");
            return;
        }

        if (!DataStore.hasActiveCounter(serviceId)) {
            System.out.println("Service is currently unavailable because no counter is active.");
            return;
        }

        Token token = queues.generateToken(student.getId(), serviceId);
        if (token == null) {
            System.out.println("Could not generate token. You may already have an active token for this service.");
            return;
        }

        System.out.println("Token generated successfully:");
        showToken(token);
        System.out.println("Queue position: " + queues.getPosition(token.getTokenId()));
        System.out.println("Estimated wait: " + queues.getWaitingTime(token.getTokenId()) + " minutes");
    }

    private static void checkStudentToken(Student student) {
        try {
            int tokenId = number("Token ID: ");
            Token token = queues.findToken(tokenId);

            if (!token.getStudentId().equalsIgnoreCase(student.getId())) {
                System.out.println("That token does not belong to your account.");
                return;
            }

            showToken(token);
            if (token.getStatus().equals("Waiting")) {
                System.out.println("Position: " + queues.getPosition(token.getTokenId())
                        + " | Estimated wait: " + queues.getWaitingTime(token.getTokenId()) + " minutes");
            }
        } catch (TokenNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void cancelStudentToken(Student student) {
        try {
            int tokenId = number("Token ID to cancel: ");
            Token token = queues.findToken(tokenId);

            if (!token.getStudentId().equalsIgnoreCase(student.getId())) {
                System.out.println("You can cancel only your own token.");
                return;
            }

            queues.cancelToken(tokenId);
            System.out.println("Token cancelled.");
        } catch (TokenNotFoundException | IllegalStateException e) {
            System.out.println("ERROR: " + e.getMessage());
        }
    }

    private static void showTokenHistory(Student student) {
        List<Token> history = queues.getStudentTokens(student.getId());

        if (history.isEmpty()) {
            System.out.println("No token history.");
            return;
        }

        for (Token token : history) {
            showToken(token);
        }
    }

    private static void rejoinSkippedToken(Student student) {
        List<Token> skippedTokens = new ArrayList<>();
        System.out.println("\nYour skipped tokens eligible to rejoin:");

        for (Token token : queues.getStudentTokens(student.getId())) {
            if (token.getStatus().equals("Skipped") && token.getRejoinCount() == 0) {
                skippedTokens.add(token);
                showToken(token);
            }
        }

        if (skippedTokens.isEmpty()) {
            System.out.println("You have no skipped tokens eligible to rejoin. Each token can rejoin once.");
            return;
        }

        int tokenId = number("Enter token ID to rejoin: ");
        boolean eligible = false;

        for (Token token : skippedTokens) {
            if (token.getTokenId() == tokenId) {
                eligible = true;
                break;
            }
        }

        if (!eligible) {
            System.out.println("That token is not eligible to rejoin.");
            return;
        }

        if (queues.rejoinSkippedToken(tokenId, student.getId())) {
            Token token = DataStore.tokenMap.get(tokenId);
            String queueType = token.isPriority() ? "approved priority" : "normal";

            System.out.println("Token rejoined successfully at the end of its " + queueType + " queue.");
            System.out.println("New queue position: " + queues.getPosition(tokenId));
        } else {
            System.out.println("Could not rejoin this token. It may already have been rejoined.");
        }
    }

    private static void requestPriority(Student student) {
        List<Token> eligibleTokens = new ArrayList<>();
        System.out.println("\nYour waiting tokens:");

        for (Token token : DataStore.tokenHistory) {
            boolean belongsToStudent = token.getStudentId().equalsIgnoreCase(student.getId());
            boolean waiting = token.getStatus().equals("Waiting");

            if (belongsToStudent && waiting && !token.isPriority()
                    && !hasPendingRequest(token.getTokenId())) {
                eligibleTokens.add(token);
                showToken(token);
            }
        }

        if (eligibleTokens.isEmpty()) {
            System.out.println("You have no eligible waiting token for a new priority request.");
            return;
        }

        int tokenId = number("Enter the token ID for the request: ");
        Token selectedToken = null;

        for (Token token : eligibleTokens) {
            if (token.getTokenId() == tokenId) {
                selectedToken = token;
                break;
            }
        }

        if (selectedToken == null) {
            System.out.println("That token is not eligible.");
            return;
        }

        System.out.println("Select an image file when the file picker opens. JPG/JPEG/PNG, maximum 5 MB.");
        String proofPath = proofUploads.chooseAndSaveProof();

        if (proofPath == null) {
            return;
        }

        PriorityRequest request = priorityRequests.submitRequest(
                selectedToken, student.getId(), proofPath);

        if (request == null) {
            System.out.println("Could not submit request. Check that the token is still waiting and has no pending request.");
        } else {
            System.out.println("Priority request #" + request.getRequestId()
                    + " submitted. Staff must review it before your queue priority changes.");
        }
    }

    private static boolean hasPendingRequest(int tokenId) {
        for (PriorityRequest request : DataStore.priorityRequests) {
            if (request.getTokenId() == tokenId && request.getStatus().equals("Pending")) {
                return true;
            }
        }
        return false;
    }

    private static void staffMenu(Staff staff) {
        while (true) {
            Counter counter = DataStore.findCounter(staff.getCounterId());

            System.out.println("\n--- STAFF PORTAL: " + staff.getName() + " ---");
            System.out.println("Assigned Counter: " + staff.getCounterId());
            System.out.println("1. View assigned queue\n2. Call next token"
                    + "\n3. Start serving called token\n4. Complete serving token"
                    + "\n5. Skip called token (student absent)\n6. Review priority requests"
                    + "\n7. Live queue status board\n8. Logout");

            int choice = number("Enter choice: ");
            if (choice == 8) {
                return;
            }

            if (choice == 6) {
                if (counter == null) {
                    System.out.println("Assigned counter unavailable.");
                } else {
                    reviewPriorityRequests(staff, counter.getServiceId());
                }
                continue;
            }

            if (choice == 7) {
                liveQueueBoard();
                continue;
            }

            if (counter == null || !counter.isActive()) {
                System.out.println("Assigned counter unavailable.");
                continue;
            }

            switch (choice) {
                case 1 -> showQueue(counter.getServiceId());
                case 2 -> callNextToken(counter.getServiceId());
                case 3 -> startLatestToken(counter.getServiceId());
                case 4 -> completeLatestToken(counter.getServiceId());
                case 5 -> skipLatestToken(counter.getServiceId());
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void callNextToken(int serviceId) {
        Token token = queues.callNextToken(serviceId);

        if (token == null) {
            System.out.println("No token can be called right now. Check for pending priority requests or an active token.");
        } else {
            System.out.println("Now calling:");
            showToken(token);
        }
    }

    private static void startLatestToken(int serviceId) {
        Token token = findLatest(serviceId, "Called");

        if (token != null && queues.startServing(token)) {
            System.out.println("Token " + token.getTokenId() + " is now being served.");
        } else {
            System.out.println("No called token found.");
        }
    }

    private static void completeLatestToken(int serviceId) {
        Token token = findLatest(serviceId, "Serving");

        if (token != null && queues.completeToken(token)) {
            System.out.println("Token " + token.getTokenId() + " completed.");
        } else {
            System.out.println("No token is being served.");
        }
    }

    private static void skipLatestToken(int serviceId) {
        Token token = findLatest(serviceId, "Called");

        if (token != null && queues.skipToken(token)) {
            System.out.println("Token skipped.");
        } else {
            System.out.println("No called token to skip.");
        }
    }

    private static void reviewPriorityRequests(Staff staff, int serviceId) {
        List<PriorityRequest> pendingRequests = priorityRequests.getPendingForService(serviceId);

        if (pendingRequests.isEmpty()) {
            System.out.println("No pending priority requests for your assigned service.");
            return;
        }

        System.out.println("\nPENDING PRIORITY REQUESTS");
        for (PriorityRequest request : pendingRequests) {
            System.out.println("Request #" + request.getRequestId()
                    + " | Token T" + request.getTokenId()
                    + " | Student: " + request.getStudentId()
                    + " | Submitted: " + request.getSubmittedAt());
        }

        int requestId = number("Enter request ID to review (0 to go back): ");
        if (requestId == 0) {
            return;
        }

        PriorityRequest selectedRequest = null;
        for (PriorityRequest request : pendingRequests) {
            if (request.getRequestId() == requestId) {
                selectedRequest = request;
                break;
            }
        }

        if (selectedRequest == null) {
            System.out.println("Invalid request ID.");
            return;
        }

        proofUploads.openProof(selectedRequest.getProofImagePath());
        ask("Inspect the proof image, then press Enter here to continue...");

        String decision = ask("After reviewing the proof, approve this request? (y/n): ");
        boolean approve = decision.equalsIgnoreCase("y");

        if (priorityRequests.review(requestId, approve, staff.getId())) {
            if (approve) {
                System.out.println("Request approved. Token moved to the priority position.");
            } else {
                System.out.println("Request rejected. Token remains in the normal queue.");
            }
        } else {
            System.out.println("Request could not be reviewed. The token may no longer be waiting.");
        }
    }

    private static void liveQueueBoard() {
        while (true) {
            System.out.println("\n================ LIVE CAMPUS QUEUE BOARD ================");

            for (Service service : DataStore.services) {
                List<Token> waitingTokens = queues.getQueueSnapshot(service.getServiceId());
                Token activeToken = findActiveToken(service.getServiceId());

                System.out.println("\n" + service.getServiceName() + " | Waiting: " + waitingTokens.size());
                String activeText = activeToken == null
                        ? "None"
                        : "T" + activeToken.getTokenId() + " (" + activeToken.getStatus() + ")";
                System.out.println("Currently serving/called: " + activeText);

                if (waitingTokens.isEmpty()) {
                    System.out.println("Next: None");
                } else {
                    Token nextToken = waitingTokens.get(0);
                    String tokenType = nextToken.isPriority() ? "Priority" : "Normal";

                    System.out.println("Next: T" + nextToken.getTokenId() + " (" + tokenType + ")");
                    System.out.println("Estimated wait for next: "
                            + service.getAverageServiceTime() + " minute(s)");
                }
            }

            System.out.println("\nPress Enter to refresh the board, or type q to return.");
            if (ask("> ").equalsIgnoreCase("q")) {
                return;
            }
        }
    }

    private static Token findActiveToken(int serviceId) {
        Token activeToken = null;

        for (Token token : DataStore.tokenHistory) {
            boolean sameService = token.getServiceId() == serviceId;
            boolean active = token.getStatus().equals("Called")
                    || token.getStatus().equals("Serving");

            if (sameService && active) {
                activeToken = token;
            }
        }

        return activeToken;
    }

    private static void showNotifications(String userId) {
        List<Notification> userNotifications = notifications.getNotifications(userId);

        if (userNotifications.isEmpty()) {
            System.out.println("No notifications yet.");
            return;
        }

        System.out.println("\n--- YOUR NOTIFICATIONS ---");
        for (Notification notification : userNotifications) {
            String label = notification.isRead() ? "[READ] " : "[NEW] ";
            System.out.println(label + notification.getCreatedAt() + " | " + notification.getMessage());
        }

        notifications.markAllRead(userId);
    }

    private static Token findLatest(int serviceId, String status) {
        for (int i = DataStore.tokenHistory.size() - 1; i >= 0; i--) {
            Token token = DataStore.tokenHistory.get(i);
            if (token.getServiceId() == serviceId && token.getStatus().equals(status)) {
                return token;
            }
        }
        return null;
    }

    private static void adminMenu(Admin admin) {
        while (true) {
            System.out.println("\n--- ADMIN PORTAL ---");
            System.out.println("1. View services\n2. Add service\n3. Update service"
                    + "\n4. View counters\n5. Activate/deactivate counter"
                    + "\n6. View students\n7. View all tokens\n8. Queue statistics"
                    + "\n9. Add staff account\n10. View staff accounts"
                    + "\n11. Run simple multithreading demo\n12. Change admin password"
                    + "\n13. View student feedback\n14. Logout");

            switch (number("Enter choice: ")) {
                case 1 -> showServices();
                case 2 -> addService();
                case 3 -> updateService();
                case 4 -> showCounters();
                case 5 -> toggleCounter();
                case 6 -> showStudents();
                case 7 -> showAllTokens();
                case 8 -> showStatistics();
                case 9 -> addStaff();
                case 10 -> showStaffAccounts();
                case 11 -> ConcurrencyDemo.run();
                case 12 -> changeAdminPassword(admin);
                case 13 -> showAllFeedback();
                case 14 -> {
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void showStudents() {
        if (DataStore.students.isEmpty()) {
            System.out.println("No students registered.");
            return;
        }

        for (Student student : DataStore.students) {
            student.displayDetails();
        }
    }

    private static void showAllTokens() {
        if (DataStore.tokenHistory.isEmpty()) {
            System.out.println("No tokens yet.");
            return;
        }

        for (Token token : DataStore.tokenHistory) {
            showToken(token);
        }
    }

    private static void showStaffAccounts() {
        if (DataStore.staffMembers.isEmpty()) {
            System.out.println("No staff accounts.");
            return;
        }

        for (Staff staff : DataStore.staffMembers) {
            staff.displayDetails();
        }
    }

    private static void changeAdminPassword(Admin admin) {
        String password = askPassword("New admin password (minimum 4 characters): ");

        if (password.length() < 4) {
            System.out.println("Password too short.");
            return;
        }

        admin.setPassword(password);
        DataStore.save();
        System.out.println("Admin password changed.");
    }

    private static void addStaff() {
        String name = ask("Staff name: ");
        String password = askPassword("Temporary password: ");
        showServices();
        int serviceId = number("Service ID for new counter: ");

        if (name.isBlank() || password.length() < 4 || DataStore.findService(serviceId) == null) {
            System.out.println("Enter valid details and an existing service ID.");
            return;
        }

        int highestStaffNumber = 100;
        for (Staff staff : DataStore.staffMembers) {
            try {
                int staffNumber = Integer.parseInt(staff.getId().substring(1));
                highestStaffNumber = Math.max(highestStaffNumber, staffNumber);
            } catch (NumberFormatException e) {
                // Ignore IDs that do not follow the S-number format.
            }
        }

        int counterId = 0;
        for (Counter counter : DataStore.counters) {
            counterId = Math.max(counterId, counter.getCounterId());
        }
        counterId++;

        String staffId = "S" + (highestStaffNumber + 1);
        DataStore.staffMembers.add(new Staff(staffId, name, password, counterId));
        DataStore.counters.add(new Counter(counterId, "Counter " + counterId, serviceId, staffId));
        DataStore.save();

        System.out.println("\nSTAFF ACCOUNT CREATED\nName: " + name
                + "\nStaff ID: " + staffId
                + "\nTemporary password: " + password
                + "\nAssigned counter: " + counterId);
    }

    private static void addService() {
        int id = number("New service ID: ");
        String name = ask("Service name: ");
        int minutes = number("Average service time (minutes): ");

        if (id <= 0 || DataStore.findService(id) != null || name.isBlank() || minutes <= 0) {
            System.out.println("Invalid or duplicate service details.");
            return;
        }

        DataStore.services.add(new Service(id, name, minutes));
        DataStore.serviceQueues.put(id, new PriorityQueue<>(DataStore.TOKEN_ORDER));
        DataStore.save();
        System.out.println("Service added.");
    }

    private static void updateService() {
        int id = number("Service ID: ");
        Service service = DataStore.findService(id);

        if (service == null) {
            System.out.println("Service not found.");
            return;
        }

        String name = ask("New service name: ");
        int minutes = number("New average time: ");

        if (name.isBlank() || minutes <= 0) {
            System.out.println("Invalid values.");
            return;
        }

        service.setServiceName(name);
        service.setAverageServiceTime(minutes);
        DataStore.save();
        System.out.println("Service updated.");
    }

    private static void toggleCounter() {
        showCounters();
        int counterId = number("Counter ID: ");
        Counter counter = DataStore.findCounter(counterId);

        if (counter == null) {
            System.out.println("Counter not found.");
            return;
        }

        counter.setActive(!counter.isActive());
        DataStore.save();
        System.out.println("Counter is now " + (counter.isActive() ? "active" : "inactive"));
    }

    private static void showStatistics() {
        System.out.printf("%-28s %-8s %-10s %-10s %-8s%n",
                "Service", "Waiting", "Completed", "Cancelled", "Skipped");

        for (Service service : DataStore.services) {
            int waiting = 0;
            int completed = 0;
            int cancelled = 0;
            int skipped = 0;

            for (Token token : DataStore.tokenHistory) {
                if (token.getServiceId() != service.getServiceId()) {
                    continue;
                }

                switch (token.getStatus()) {
                    case "Waiting" -> waiting++;
                    case "Completed" -> completed++;
                    case "Cancelled" -> cancelled++;
                    case "Skipped" -> skipped++;
                    default -> {
                    }
                }
            }

            System.out.printf("%-28s %-8d %-10d %-10d %-8d%n",
                    service.getServiceName(), waiting, completed, cancelled, skipped);
        }
    }

    private static void showServices() {
        System.out.println("\nSERVICE ID  SERVICE                         AVG. TIME");
        for (Service service : DataStore.services) {
            service.displayService();
        }
    }

    private static void showCounters() {
        System.out.println("\nCOUNTER DETAILS");
        for (Counter counter : DataStore.counters) {
            counter.displayCounter();
        }
    }

    private static void showQueue(int serviceId) {
        List<Token> queue = queues.getQueueSnapshot(serviceId);
        System.out.println("\nTOKEN ID STUDENT      TYPE      STATUS       ARRIVAL");

        int position = 1;
        for (Token token : queue) {
            System.out.print("Position " + position + ": ");
            token.displayToken();
            position++;
        }

        if (queue.isEmpty()) {
            System.out.println("Queue is empty.");
        }
    }

    private static void showToken(Token token) {
        Service service = DataStore.findService(token.getServiceId());
        String serviceName = service == null
                ? String.valueOf(token.getServiceId())
                : service.getServiceName();
        String tokenType = token.isPriority() ? "Priority" : "Normal";

        System.out.println("Token ID: T" + token.getTokenId()
                + " | Student: " + token.getStudentId()
                + " | Service: " + serviceName
                + " | Type: " + tokenType
                + " | Status: " + token.getStatus()
                + " | Time: " + token.getArrivalTime());
    }
}