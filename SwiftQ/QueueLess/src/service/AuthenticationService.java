package service;

import model.Admin;
import model.Staff;
import model.Student;
import exceptions.DuplicateStudentException;
import exceptions.InvalidLoginException;

public class AuthenticationService {

    public void registerStudent(Student student) throws DuplicateStudentException {
        String studentId = student.getId().toLowerCase();

        if (DataStore.studentIds.contains(studentId)) {
            throw new DuplicateStudentException("Student ID already registered.");
        }

        DataStore.studentIds.add(studentId);
        DataStore.students.add(student);
        DataStore.save();
    }

    public Student studentLogin(String id, String password) throws InvalidLoginException {
        for (Student student : DataStore.students) {
            if (student.getId().equalsIgnoreCase(id)
                    && student.getPassword().equals(password)) {
                return student;
            }
        }

        throw new InvalidLoginException("Invalid student ID or password.");
    }

    public Staff staffLogin(String id, String password) throws InvalidLoginException {
        for (Staff staff : DataStore.staffMembers) {
            if (staff.getId().equalsIgnoreCase(id)
                    && staff.getPassword().equals(password)) {
                return staff;
            }
        }

        throw new InvalidLoginException("Invalid staff ID or password.");
    }

    public Admin adminLogin(String id, String password) throws InvalidLoginException {
        for (Admin admin : DataStore.admins) {
            if (admin.getId().equals(id) && admin.getPassword().equals(password)) {
                return admin;
            }
        }

        throw new InvalidLoginException("Invalid admin ID or password.");
    }
}
