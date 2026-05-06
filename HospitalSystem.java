import java.util.*;

public class HospitalSystem {
    private static Map<String, Patient> database = new HashMap<>();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        // 1. Login Interface
        if (!login()) {
            System.out.println("Login failed. Goodbye!");
            return;
        }

        // 2. Main Menu
        while (true) {
            System.out.println("\n--- Hospital Management System ---");
            System.out.println("1. Add Patient");
            System.out.println("2. Update Patient Name");
            System.out.println("3. Delete Patient");
            System.out.println("4. Show Patient History");
            System.out.println("5. Exit");
            System.out.print("Select an option: ");
            
            int choice = scanner.nextInt();
            scanner.nextLine(); // clear buffer

            switch (choice) {
                case 1 -> addPatient();
                case 2 -> updatePatient();
                case 3 -> deletePatient();
                case 4 -> showPatient();
                case 5 -> {
                    System.out.println("Exiting system...");
                    System.exit(0);
                }
                default -> System.out.println("Invalid choice! Please try again.");
            }
        }
    }

    private static boolean login() {
        System.out.println("=== User Login ===");
        System.out.print("Username: ");
        String user = scanner.nextLine();
        System.out.print("Password: ");
        String pass = scanner.nextLine();
        return user.equals("admin") && pass.equals("1234");
    }

    private static void addPatient() {
        System.out.print("Enter Patient ID: ");
        String id = scanner.nextLine();
        System.out.print("Enter Patient Name: ");
        String name = scanner.nextLine();
        database.put(id, new Patient(id, name));
        System.out.println("Patient added successfully.");
    }

    private static void updatePatient() {
        System.out.print("Enter Patient ID to update: ");
        String id = scanner.nextLine();
        if (database.containsKey(id)) {
            System.out.print("Enter New Name: ");
            database.get(id).setName(scanner.nextLine());
            System.out.println("Name updated successfully.");
        } else {
            System.out.println("Patient ID not found!");
        }
    }

    private static void deletePatient() {
        System.out.print("Enter Patient ID to delete: ");
        String id = scanner.nextLine();
        if (database.remove(id) != null) {
            System.out.println("Patient deleted successfully.");
        } else {
            System.out.println("Patient ID not found!");
        }
    }

    private static void showPatient() {
        System.out.print("Enter Patient ID to view: ");
        String id = scanner.nextLine();
        if (database.containsKey(id)) {
            database.get(id).showDetails();
        } else {
            System.out.println("Patient ID not found!");
        }
    }
}