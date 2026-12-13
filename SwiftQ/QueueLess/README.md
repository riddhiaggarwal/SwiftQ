# SwiftQ – Smart Campus Queue Management System

SwiftQ is a console-based Core Java application for managing queues at college service counters. It retains the original campus services and Student, Staff and Admin modules. The project includes staff-reviewed priority requests with image proof, a campus queue status board, and in-app console notifications.

## Requirements
- JDK 17 or later
- VS Code with the Java Extension Pack (recommended)
- No MySQL, JDBC, external libraries, or internet connection required

## Run in VS Code
1. Extract the ZIP file.
2. Open the `QueueLess` folder in VS Code.
3. Open **Terminal → New Terminal**.
4. Compile and run:

### Windows PowerShell
```powershell
javac -d out (Get-ChildItem -Recurse src -Filter *.java | ForEach-Object { $_.FullName })
java -cp out Main
```

### Windows Command Prompt
```cmd
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
java -cp out Main
```

### macOS / Linux
```bash
mkdir -p out
find src -name "*.java" > sources.txt
javac -d out @sources.txt
java -cp out Main
```

## Login and registration

### Main menu
1. Student Registration
2. Student Login
3. Staff Login
4. Admin Login
5. Exit

### Default Admin
- Username: `admin`
- Password: `admin123`

### Demo Staff
| Staff ID | Password | Assigned counter |
|---|---|---:|
| S101 | staff123 | 1 |
| S102 | staff123 | 2 |
| S103 | staff123 | 3 |

Students register through the main menu before logging in. Admin can create more staff accounts from **Admin Portal → Add staff account**.

## Campus services
The original campus service list is retained:
- Fee Related Queries
- Document Verification
- ID Card Services
- Scholarship Queries
- Bonafide Certificate

## Code organization

The source code is kept in a few simple folders:

- `Main.java` displays the menus and takes input from the user.
- `model/` contains the classes that represent users, services, counters, tokens, requests, and notifications.
- `service/` contains the operations for login, queue handling, priority requests, notifications, proof uploads, and saving data.
- `exceptions/` contains the custom exceptions used by the application.

A useful reading order is `User.java` → `Student.java` / `Staff.java` / `Admin.java` → `Token.java` → `DataStore.java` → `QueueService.java` → `Main.java`. The optional multithreading concepts are kept separately in `ConcurrencyDemo.java`.

## Main features

### Student
- Register and log in
- View campus services and counters
- Generate a normal token
- Request priority for an existing waiting token by uploading an image as proof
- Check token position and estimated waiting time
- Cancel a waiting token
- View token history
- Open the live campus queue status board and refresh it
- View in-app notifications

### Staff
- Log in with an account created by the admin or a demo account
- View assigned counter queue
- Call next token, start serving, complete service, or skip an absent student
- Review priority requests for the staff member's assigned service
- Open the attached proof image before approving or rejecting a request
- View and refresh the campus queue status board

### Priority request workflow
1. A student first generates a normal token.
2. From the Student Portal, the student selects **Request priority for a token**.
3. A Swing file picker opens so the student can select a JPG, JPEG or PNG image (maximum 5 MB).
4. The application validates the image and copies it into `uploads/priority-proofs/`.
5. The request remains **Pending** until staff reviews it.
6. Staff opens the proof and approves or rejects the request.
7. Only an approved request changes the token to priority and moves it ahead of normal waiting tokens. Tokens within the same priority group remain FIFO.
8. The student receives a notification about the decision.

If the file picker is cancelled, the request is not submitted. The rest of the application remains console-based; image selection and viewing use a small desktop dialog / the computer's default image viewer.

### Queue status board
The board shows each campus service, number of waiting tokens, currently called/serving token, and next token. Press Enter to refresh the board or type `q` to return. This is a local console refresh, not a networked multi-device live feed.

### In-app notifications
Notifications are stored with the project data and shown in the Student Portal. They are generated for token creation, cancellation, being called, service start/completion, skipped tokens, and priority request submission/decision. Notifications appear when the student opens the Notifications menu; they are not phone push notifications and the program must be running to use the application.

### Admin
- View, add, and update services
- View and activate/deactivate counters
- View students, staff, and all tokens
- Add staff accounts and see generated staff IDs
- View queue statistics
- Change the admin password
- Run a small multithreading demonstration

## Data storage
The application automatically saves data to `queueless-data.ser` in the working project folder using Java object serialization (`ObjectOutputStream` / `ObjectInputStream`). Student, staff, service, counter, token, priority-request, and notification records are saved. Uploaded proof images are stored separately under `uploads/priority-proofs/`; keep this folder with the project so staff can open existing proof files.

This is an educational local application. It does not use a database, network server, cross-device synchronization, mobile push notifications, or production-grade identity/document verification. Passwords are stored in the local serialized file as plain text and this is not suitable for production use. Avoid uploading unnecessary sensitive personal information.

## Multithreading – intentionally kept simple
Choose **Admin Portal → Run simple multithreading demo**. The demo is separate from real queue records, so it does not change students' actual tokens.

| Syllabus topic | Where it is demonstrated |
|---|---|
| Creating threads / Runnable | Producer-consumer demonstration |
| Thread lifecycle and control | `start()`, `getState()`, `sleep()`, and `join()` |
| Daemon thread | Background monitor thread |
| Synchronization | Synchronized queue methods and producer-consumer methods |
| `wait()` / `notify()` | Shared producer-consumer buffer |
| ExecutorService / Callable / Future | Small thread-pool task and result |
| ScheduledExecutorService | Delayed demonstration report |

## Other Java concepts covered
- OOP: abstraction, encapsulation, inheritance, and method overriding
- Collections: ArrayList, HashSet, HashMap, PriorityQueue, Comparator
- Exception handling: custom exceptions and input validation
- File handling: file streams, object streams, serialization, and deserialization
- Swing file chooser for selecting image proof
- Queue ordering: approved priority tokens first; FIFO within the same priority group

## Suggested evaluation demonstration
1. Register a student and log in.
2. Generate a normal token for a campus service.
3. Submit a priority request and select a proof image.
4. Log in as the staff member assigned to that service, open the proof, and approve/reject the request.
5. Log back in as the student and show the notification and updated queue position.
6. Open the queue status board and refresh it.
7. Demonstrate staff token calling/serving/completion and the resulting student notifications.
8. Run the multithreading demonstration and restart the program to show saved records.
