import java.util.ArrayList;
import java.util.List;

class Patient {
    private String id;
    private String name;
    private Doctor assignedDoctor;
    private List<String> records = new ArrayList<>();

    public Patient(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public void setDoctor(Doctor doctor) { this.assignedDoctor = doctor; }
    
    public void addRecord(String diagnosis, String treatment) {
        records.add("Diagnosis: " + diagnosis + " | Treatment: " + treatment);
    }

    public void showDetails() {
        System.out.println("\n--- Patient History: " + name + " (ID: " + id + ") ---");
        System.out.println("Assigned Doctor: " + (assignedDoctor != null ? assignedDoctor : "Not Assigned"));
        if (records.isEmpty()) {
            System.out.println("No records found.");
        } else {
            for (String r : records) System.out.println("- " + r);
        }
    }
}