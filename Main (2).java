import java.io.*;
import java.time.LocalDate;
import java.util.*;

/**
 * JENEZARETT TECHNOLOGY
 * Enterprise Software Management System
 * Educational prototype - version 1.0
 *
 * Data is stored locally in jenezarett_data.ser.
 * Use fictional data while testing. This prototype is not intended
 * for confidential, financial, or production business records.
 */
public class Main {
    private static final Scanner IN = new Scanner(System.in);
    private static final String DATA_FILE = "jenezarett_data.ser";
    private static final Store STORE = loadStore();

    public static void main(String[] args) {
        System.out.println("Loading JENEZARETT TECHNOLOGY...");
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("Select an option: ", 0, 9);
            switch (choice) {
                case 1 -> clientMenu();
                case 2 -> developerMenu();
                case 3 -> projectMenu();
                case 4 -> taskMenu();
                case 5 -> dashboard();
                case 6 -> reportsMenu();
                case 7 -> searchMenu();
                case 8 -> showSystemInfo();
                case 9 -> saveStore();
                case 0 -> {
                    saveStore();
                    System.out.println("Thank you for using JENEZARETT TECHNOLOGY.");
                    running = false;
                }
                default -> System.out.println("Invalid option.");
            }
        }
        IN.close();
    }

    private static void printMainMenu() {
        line();
        System.out.println("       JENEZARETT TECHNOLOGY");
        System.out.println("  ENTERPRISE SOFTWARE MANAGEMENT");
        line();
        System.out.println("1. Client Management");
        System.out.println("2. Developer Management");
        System.out.println("3. Software Project Management");
        System.out.println("4. Task Management");
        System.out.println("5. Dashboard");
        System.out.println("6. Reports");
        System.out.println("7. Search Center");
        System.out.println("8. System Information");
        System.out.println("9. Save Data");
        System.out.println("0. Save and Exit");
        line();
    }

    // ---------------- CLIENT MANAGEMENT ----------------

    private static void clientMenu() {
        boolean back = false;
        while (!back) {
            heading("CLIENT MANAGEMENT");
            System.out.println("1. Register client");
            System.out.println("2. List clients");
            System.out.println("3. View client details");
            System.out.println("4. Delete client");
            System.out.println("0. Back");
            int choice = readInt("Option: ", 0, 4);
            switch (choice) {
                case 1 -> addClient();
                case 2 -> listClients();
                case 3 -> viewClient();
                case 4 -> deleteClient();
                case 0 -> back = true;
            }
        }
    }

    private static void addClient() {
        heading("REGISTER CLIENT");
        String name = readRequired("Company name: ");
        String contact = readRequired("Contact person: ");
        String email = readRequired("Email: ");
        String phone = readRequired("Phone: ");
        String industry = readRequired("Industry: ");
        int id = STORE.nextClientId++;
        STORE.clients.add(new Client(id, name, contact, email, phone, industry));
        savedMessage("Client registered with ID " + id);
    }

    private static void listClients() {
        heading("CLIENT DIRECTORY");
        if (STORE.clients.isEmpty()) {
            System.out.println("No clients registered.");
            return;
        }
        for (Client c : STORE.clients) {
            System.out.printf("ID: %d | %s | Contact: %s | %s%n",
                    c.id, c.company, c.contact, c.email);
        }
    }

    private static void viewClient() {
        int id = readInt("Client ID: ", 1, Integer.MAX_VALUE);
        Client c = findClient(id);
        if (c == null) {
            System.out.println("Client not found.");
            return;
        }
        System.out.println(c.details());
    }

    private static void deleteClient() {
        int id = readInt("Client ID to delete: ", 1, Integer.MAX_VALUE);
        Client c = findClient(id);
        if (c == null) {
            System.out.println("Client not found.");
            return;
        }
        boolean hasProjects = STORE.projects.stream().anyMatch(p -> p.clientId == id);
        if (hasProjects) {
            System.out.println("Cannot delete: this client has linked projects.");
            return;
        }
        if (confirm("Delete " + c.company + "?")) {
            STORE.clients.remove(c);
            savedMessage("Client deleted.");
        }
    }

    // ---------------- DEVELOPER MANAGEMENT ----------------

    private static void developerMenu() {
        boolean back = false;
        while (!back) {
            heading("DEVELOPER MANAGEMENT");
            System.out.println("1. Register developer");
            System.out.println("2. List developers");
            System.out.println("3. View developer");
            System.out.println("4. Delete developer");
            System.out.println("0. Back");
            int choice = readInt("Option: ", 0, 4);
            switch (choice) {
                case 1 -> addDeveloper();
                case 2 -> listDevelopers();
                case 3 -> viewDeveloper();
                case 4 -> deleteDeveloper();
                case 0 -> back = true;
            }
        }
    }

    private static void addDeveloper() {
        heading("REGISTER DEVELOPER");
        String name = readRequired("Full name: ");
        String email = readRequired("Email: ");
        String specialty = readRequired("Specialty (Java, SQL, Web, etc.): ");
        int id = STORE.nextDeveloperId++;
        STORE.developers.add(new Developer(id, name, email, specialty));
        savedMessage("Developer registered with ID " + id);
    }

    private static void listDevelopers() {
        heading("DEVELOPER DIRECTORY");
        if (STORE.developers.isEmpty()) {
            System.out.println("No developers registered.");
            return;
        }
        for (Developer d : STORE.developers) {
            System.out.printf("ID: %d | %s | %s | %s%n",
                    d.id, d.name, d.email, d.specialty);
        }
    }

    private static void viewDeveloper() {
        int id = readInt("Developer ID: ", 1, Integer.MAX_VALUE);
        Developer d = findDeveloper(id);
        if (d == null) System.out.println("Developer not found.");
        else System.out.println(d.details());
    }

    private static void deleteDeveloper() {
        int id = readInt("Developer ID to delete: ", 1, Integer.MAX_VALUE);
        Developer d = findDeveloper(id);
        if (d == null) {
            System.out.println("Developer not found.");
            return;
        }
        boolean assigned = STORE.tasks.stream().anyMatch(t -> t.developerId == id);
        if (assigned) {
            System.out.println("Cannot delete: developer has assigned tasks.");
            return;
        }
        if (confirm("Delete " + d.name + "?")) {
            STORE.developers.remove(d);
            savedMessage("Developer deleted.");
        }
    }

    // ---------------- PROJECT MANAGEMENT ----------------

    private static void projectMenu() {
        boolean back = false;
        while (!back) {
            heading("SOFTWARE PROJECT MANAGEMENT");
            System.out.println("1. Create project");
            System.out.println("2. List projects");
            System.out.println("3. View project details");
            System.out.println("4. Update project status");
            System.out.println("5. Delete project");
            System.out.println("0. Back");
            int choice = readInt("Option: ", 0, 5);
            switch (choice) {
                case 1 -> addProject();
                case 2 -> listProjects();
                case 3 -> viewProject();
                case 4 -> updateProjectStatus();
                case 5 -> deleteProject();
                case 0 -> back = true;
            }
        }
    }

    private static void addProject() {
        heading("CREATE SOFTWARE PROJECT");
        if (STORE.clients.isEmpty()) {
            System.out.println("Register a client before creating a project.");
            return;
        }
        listClients();
        int clientId = readInt("Client ID: ", 1, Integer.MAX_VALUE);
        if (findClient(clientId) == null) {
            System.out.println("Client ID does not exist.");
            return;
        }
        String name = readRequired("Project name: ");
        String description = readRequired("Project description: ");
        String type = readRequired("Project type (Web, Desktop, Mobile, etc.): ");
        int id = STORE.nextProjectId++;
        STORE.projects.add(new SoftwareProject(id, clientId, name,
                description, type, "PLANNING", LocalDate.now().toString()));
        savedMessage("Project created with ID " + id);
    }

    private static void listProjects() {
        heading("SOFTWARE PROJECTS");
        if (STORE.projects.isEmpty()) {
            System.out.println("No projects created.");
            return;
        }
        for (SoftwareProject p : STORE.projects) {
            Client c = findClient(p.clientId);
            String company = c == null ? "Unknown client" : c.company;
            System.out.printf("ID: %d | %s | Client: %s | Status: %s%n",
                    p.id, p.name, company, p.status);
        }
    }

    private static void viewProject() {
        int id = readInt("Project ID: ", 1, Integer.MAX_VALUE);
        SoftwareProject p = findProject(id);
        if (p == null) {
            System.out.println("Project not found.");
            return;
        }
        Client c = findClient(p.clientId);
        System.out.println(p.details(c));
        System.out.println("Tasks:");
        boolean found = false;
        for (Task t : STORE.tasks) {
            if (t.projectId == id) {
                System.out.println("  #" + t.id + " " + t.title + " [" + t.status + "]");
                found = true;
            }
        }
        if (!found) System.out.println("  No tasks assigned.");
    }

    private static void updateProjectStatus() {
        listProjects();
        int id = readInt("Project ID: ", 1, Integer.MAX_VALUE);
        SoftwareProject p = findProject(id);
        if (p == null) {
            System.out.println("Project not found.");
            return;
        }
        System.out.println("1. PLANNING  2. ACTIVE  3. ON_HOLD  4. COMPLETED");
        int status = readInt("New status: ", 1, 4);
        p.status = switch (status) {
            case 1 -> "PLANNING";
            case 2 -> "ACTIVE";
            case 3 -> "ON_HOLD";
            default -> "COMPLETED";
        };
        savedMessage("Project status updated.");
    }

    private static void deleteProject() {
        int id = readInt("Project ID to delete: ", 1, Integer.MAX_VALUE);
        SoftwareProject p = findProject(id);
        if (p == null) {
            System.out.println("Project not found.");
            return;
        }
        if (confirm("Delete project " + p.name + " and its tasks?")) {
            STORE.projects.remove(p);
            STORE.tasks.removeIf(t -> t.projectId == id);
            savedMessage("Project and linked tasks deleted.");
        }
    }

    // ---------------- TASK MANAGEMENT ----------------

    private static void taskMenu() {
        boolean back = false;
        while (!back) {
            heading("TASK MANAGEMENT");
            System.out.println("1. Create task");
            System.out.println("2. List tasks");
            System.out.println("3. Update task status");
            System.out.println("4. Assign developer");
            System.out.println("0. Back");
            int choice = readInt("Option: ", 0, 4);
            switch (choice) {
                case 1 -> addTask();
                case 2 -> listTasks();
                case 3 -> updateTaskStatus();
                case 4 -> assignDeveloper();
                case 0 -> back = true;
            }
        }
    }

    private static void addTask() {
        if (STORE.projects.isEmpty()) {
            System.out.println("Create a project first.");
            return;
        }
        listProjects();
        int projectId = readInt("Project ID: ", 1, Integer.MAX_VALUE);
        if (findProject(projectId) == null) {
            System.out.println("Project not found.");
            return;
        }
        String title = readRequired("Task title: ");
        String description = readRequired("Task description: ");
        int id = STORE.nextTaskId++;
        STORE.tasks.add(new Task(id, projectId, title, description));
        savedMessage("Task created with ID " + id);
    }

    private static void listTasks() {
        heading("TASK DIRECTORY");
        if (STORE.tasks.isEmpty()) {
            System.out.println("No tasks created.");
            return;
        }
        for (Task t : STORE.tasks) {
            Developer d = findDeveloper(t.developerId);
            String owner = d == null ? "Unassigned" : d.name;
            System.out.printf("#%d | Project %d | %s | %s | %s%n",
                    t.id, t.projectId, t.title, t.status, owner);
        }
    }

    private static void updateTaskStatus() {
        listTasks();
        int id = readInt("Task ID: ", 1, Integer.MAX_VALUE);
        Task t = findTask(id);
        if (t == null) {
            System.out.println("Task not found.");
            return;
        }
        System.out.println("1. TODO  2. IN_PROGRESS  3. REVIEW  4. DONE");
        int value = readInt("New status: ", 1, 4);
        t.status = switch (value) {
            case 1 -> "TODO";
            case 2 -> "IN_PROGRESS";
            case 3 -> "REVIEW";
            default -> "DONE";
        };
        savedMessage("Task status updated.");
    }

    private static void assignDeveloper() {
        listTasks();
        int taskId = readInt("Task ID: ", 1, Integer.MAX_VALUE);
        Task t = findTask(taskId);
        if (t == null) {
            System.out.println("Task not found.");
            return;
        }
        listDevelopers();
        int developerId = readInt("Developer ID (0 to unassign): ", 0, Integer.MAX_VALUE);
        if (developerId != 0 && findDeveloper(developerId) == null) {
            System.out.println("Developer not found.");
            return;
        }
        t.developerId = developerId;
        savedMessage("Task assignment updated.");
    }

    // ---------------- DASHBOARD, REPORTS AND SEARCH ----------------

    private static void dashboard() {
        heading("MANAGEMENT DASHBOARD");
        long active = STORE.projects.stream().filter(p -> p.status.equals("ACTIVE")).count();
        long completed = STORE.projects.stream().filter(p -> p.status.equals("COMPLETED")).count();
        long doneTasks = STORE.tasks.stream().filter(t -> t.status.equals("DONE")).count();
        System.out.println("Registered clients: " + STORE.clients.size());
        System.out.println("Developers: " + STORE.developers.size());
        System.out.println("Total projects: " + STORE.projects.size());
        System.out.println("Active projects: " + active);
        System.out.println("Completed projects: " + completed);
        System.out.println("Total tasks: " + STORE.tasks.size());
        System.out.println("Completed tasks: " + doneTasks);
    }

    private static void reportsMenu() {
        heading("REPORTS");
        dashboard();
        System.out.println("\nPROJECT STATUS REPORT");
        for (SoftwareProject p : STORE.projects) {
            System.out.printf("%-25s %-12s%n", p.name, p.status);
        }
        System.out.println("\nTASK STATUS REPORT");
        Map<String, Long> counts = new TreeMap<>();
        for (Task t : STORE.tasks) counts.merge(t.status, 1L, Long::sum);
        if (counts.isEmpty()) System.out.println("No task data.");
        else counts.forEach((status, count) -> System.out.println(status + ": " + count));
    }

    private static void searchMenu() {
        heading("SEARCH CENTER");
        System.out.println("1. Search clients");
        System.out.println("2. Search projects");
        System.out.println("3. Search developers");
        int choice = readInt("Option: ", 1, 3);
        String term = readRequired("Enter search text: ").toLowerCase(Locale.ROOT);
        boolean found = false;
        if (choice == 1) {
            for (Client c : STORE.clients) if (c.company.toLowerCase().contains(term)) {
                System.out.println(c.details()); found = true;
            }
        } else if (choice == 2) {
            for (SoftwareProject p : STORE.projects) if (p.name.toLowerCase().contains(term)) {
                System.out.println(p.name + " | " + p.status + " | ID " + p.id); found = true;
            }
        } else {
            for (Developer d : STORE.developers) if (d.name.toLowerCase().contains(term)) {
                System.out.println(d.details()); found = true;
            }
        }
        if (!found) System.out.println("No matching records.");
    }

    private static void showSystemInfo() {
        heading("SYSTEM INFORMATION");
        System.out.println("Product: JENEZARETT TECHNOLOGY");
        System.out.println("Application: Enterprise Software Management");
        System.out.println("Version: 1.0");
        System.out.println("Language: Java");
        System.out.println("Storage: Local serialized data file");
        System.out.println("Created for learning and portfolio development.");
    }

    // ---------------- LOOKUP AND INPUT HELPERS ----------------

    private static Client findClient(int id) {
        return STORE.clients.stream().filter(c -> c.id == id).findFirst().orElse(null);
    }

    private static Developer findDeveloper(int id) {
        return STORE.developers.stream().filter(d -> d.id == id).findFirst().orElse(null);
    }

    private static SoftwareProject findProject(int id) {
        return STORE.projects.stream().filter(p -> p.id == id).findFirst().orElse(null);
    }

    private static Task findTask(int id) {
        return STORE.tasks.stream().filter(t -> t.id == id).findFirst().orElse(null);
    }

    private static int readInt(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String value = IN.nextLine().trim();
            try {
                int number = Integer.parseInt(value);
                if (number >= min && number <= max) return number;
            } catch (NumberFormatException ignored) { }
            System.out.println("Please enter a number from " + min + " to " + max + ".");
        }
    }

    private static String readRequired(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = IN.nextLine().trim();
            if (!value.isEmpty()) return value;
            System.out.println("This field cannot be empty.");
        }
    }

    private static boolean confirm(String prompt) {
        System.out.print(prompt + " (Y/N): ");
        return IN.nextLine().trim().equalsIgnoreCase("Y");
    }

    private static void heading(String title) {
        line();
        System.out.println(title);
        line();
    }

    private static void line() {
        System.out.println("--------------------------------------------------");
    }

    private static void savedMessage(String message) {
        saveStore();
        System.out.println(message);
    }

    // ---------------- LOCAL DATA STORAGE ----------------

    private static void saveStore() {
        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream(DATA_FILE))) {
            out.writeObject(STORE);
            System.out.println("Data saved locally.");
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }

    private static Store loadStore() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return new Store();
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            Object object = in.readObject();
            if (object instanceof Store) return (Store) object;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Could not load saved data. Starting with an empty database.");
        }
        return new Store();
    }

    // ---------------- DATA MODEL CLASSES ----------------

    static class Store implements Serializable {
        private static final long serialVersionUID = 1L;
        ArrayList<Client> clients = new ArrayList<>();
        ArrayList<Developer> developers = new ArrayList<>();
        ArrayList<SoftwareProject> projects = new ArrayList<>();
        ArrayList<Task> tasks = new ArrayList<>();
        int nextClientId = 1;
        int nextDeveloperId = 1;
        int nextProjectId = 1;
        int nextTaskId = 1;
    }

    static class Client implements Serializable {
        private static final long serialVersionUID = 1L;
        int id;
        String company, contact, email, phone, industry;

        Client(int id, String company, String contact, String email,
               String phone, String industry) {
            this.id = id;
            this.company = company;
            this.contact = contact;
            this.email = email;
            this.phone = phone;
            this.industry = industry;
        }

        String details() {
            return "CLIENT #" + id + "\nCompany: " + company + "\nContact: " + contact
                    + "\nEmail: " + email + "\nPhone: " + phone + "\nIndustry: " + industry;
        }
    }

    static class Developer implements Serializable {
        private static final long serialVersionUID = 1L;
        int id;
        String name, email, specialty;

        Developer(int id, String name, String email, String specialty) {
            this.id = id;
            this.name = name;
            this.email = email;
            this.specialty = specialty;
        }

        String details() {
            return "DEVELOPER #" + id + "\nName: " + name + "\nEmail: " + email
                    + "\nSpecialty: " + specialty;
        }
    }

    static class SoftwareProject implements Serializable {
        private static final long serialVersionUID = 1L;
        int id, clientId;
        String name, description, type, status, createdDate;

        SoftwareProject(int id, int clientId, String name, String description,
                        String type, String status, String createdDate) {
            this.id = id;
            this.clientId = clientId;
            this.name = name;
            this.description = description;
            this.type = type;
            this.status = status;
            this.createdDate = createdDate;
        }

        String details(Client client) {
            String company = client == null ? "Unknown" : client.company;
            return "PROJECT #" + id + "\nName: " + name + "\nClient: " + company
                    + "\nType: " + type + "\nStatus: " + status
                    + "\nCreated: " + createdDate + "\nDescription: " + description;
        }
    }

    static class Task implements Serializable {
        private static final long serialVersionUID = 1L;
        int id, projectId, developerId;
        String title, description, status;

        Task(int id, int projectId, String title, String description) {
            this.id = id;
            this.projectId = projectId;
            this.title = title;
            this.description = description;
            this.status = "TODO";
            this.developerId = 0;
        }
    }
}
