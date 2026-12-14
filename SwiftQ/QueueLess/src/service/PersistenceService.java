package service;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import model.Admin;
import model.Counter;
import model.Feedback;
import model.Notification;
import model.PriorityRequest;
import model.Service;
import model.Staff;
import model.Student;
import model.Token;

public class PersistenceService {
    private static final String FILE = "queueless-data.ser";

    // Snapshot stores the application data that must survive after the program closes.
    private static class Snapshot implements Serializable {
        private static final long serialVersionUID = 1L;

        ArrayList<Student> students;
        ArrayList<Staff> staff;
        ArrayList<Admin> admins;
        ArrayList<Service> services;
        ArrayList<Counter> counters;
        ArrayList<Token> tokens;
        ArrayList<PriorityRequest> priorityRequests;
        ArrayList<Notification> notifications;
        ArrayList<Feedback> feedbacks;
        int tokenCounter;
        int priorityRequestCounter;
        int notificationCounter;
    }

    public static synchronized void save() {
        Snapshot data = new Snapshot();
        data.students = new ArrayList<>(DataStore.students);
        data.staff = new ArrayList<>(DataStore.staffMembers);
        data.admins = new ArrayList<>(DataStore.admins);
        data.services = new ArrayList<>(DataStore.services);
        data.counters = new ArrayList<>(DataStore.counters);
        data.tokens = new ArrayList<>(DataStore.tokenHistory);
        data.priorityRequests = new ArrayList<>(DataStore.priorityRequests);
        data.notifications = new ArrayList<>(DataStore.notifications);
        data.feedbacks = new ArrayList<>(DataStore.feedbacks);
        data.tokenCounter = DataStore.tokenCounter;
        data.priorityRequestCounter = DataStore.priorityRequestCounter;
        data.notificationCounter = DataStore.notificationCounter;

        try (ObjectOutputStream output = new ObjectOutputStream(new FileOutputStream(FILE))) {
            output.writeObject(data);
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }

    public static synchronized void load() {
        File file = new File(FILE);
        if (!file.exists()) {
            return;
        }

        try (ObjectInputStream input = new ObjectInputStream(new FileInputStream(file))) {
            Snapshot data = (Snapshot) input.readObject();

            DataStore.students.clear();
            DataStore.students.addAll(data.students);

            DataStore.staffMembers.clear();
            DataStore.staffMembers.addAll(data.staff);

            DataStore.admins.clear();
            DataStore.admins.addAll(data.admins);

            DataStore.services.clear();
            DataStore.services.addAll(data.services);

            DataStore.counters.clear();
            DataStore.counters.addAll(data.counters);

            DataStore.tokenHistory.clear();
            DataStore.tokenHistory.addAll(data.tokens);

            if (data.priorityRequests != null) {
                DataStore.priorityRequests.addAll(data.priorityRequests);
            }

            if (data.notifications != null) {
                DataStore.notifications.addAll(data.notifications);
            }

            // Null check keeps older saved .ser files compatible.
            if (data.feedbacks != null) {
                DataStore.feedbacks.addAll(data.feedbacks);
            }

            DataStore.tokenCounter = data.tokenCounter;
            DataStore.priorityRequestCounter = data.priorityRequestCounter;
            DataStore.notificationCounter = data.notificationCounter;
        } catch (Exception e) {
            System.out.println("Saved data could not be read; using fresh demo data.");
        }
    }
}