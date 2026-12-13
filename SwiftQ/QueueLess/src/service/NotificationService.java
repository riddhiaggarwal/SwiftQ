package service;

import java.util.ArrayList;
import java.util.List;
import model.Notification;

public class NotificationService {

    public void notifyUser(String userId, String message) {
        DataStore.notifications.add(
                new Notification(++DataStore.notificationCounter, userId, message));
        DataStore.save();
    }

    public List<Notification> getNotifications(String userId) {
        List<Notification> result = new ArrayList<>();

        for (Notification notification : DataStore.notifications) {
            if (notification.getUserId().equalsIgnoreCase(userId)) {
                result.add(notification);
            }
        }

        return result;
    }

    public int getUnreadCount(String userId) {
        int count = 0;

        for (Notification notification : DataStore.notifications) {
            if (notification.getUserId().equalsIgnoreCase(userId)
                    && !notification.isRead()) {
                count++;
            }
        }

        return count;
    }

    public void markAllRead(String userId) {
        for (Notification notification : DataStore.notifications) {
            if (notification.getUserId().equalsIgnoreCase(userId)) {
                notification.markRead();
            }
        }

        DataStore.save();
    }
}
