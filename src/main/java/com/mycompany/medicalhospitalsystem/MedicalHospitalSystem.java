/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.medicalhospitalsystem;
//The imports
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Scanner;
/**
 *
 * @author Student
 */

              //This is my Medicare Hospital patient admission system its a console application

public class MedicalHospitalSystem {
    
       //ENUM FOR PATIENT CATEGORY
    enum PatientCategory {
        INPATIENT, OUTPATIENT, EMERGENCY
    }

    //  CUSTOM EXCEPTIONS 
    // FIX: these were plain (non-static) inner classes. Since main() is static,
    // Java cannot new-up a non-static inner class without an existing
    // MedicalHospitalSystem instance ("non-static variable this cannot be
    // referenced from a static context"). Marking them "static" makes them
    // static nested classes, which behave like normal top-level classes and
    // can be used freely from a static main().
    static class PatientNotFoundException extends Exception {
        public PatientNotFoundException(String message) { super(message); }
    }
    static class BedNotAvailableException extends Exception {
        public BedNotAvailableException(String message) { super(message); }
    }
    static class InvalidPatientDataException extends Exception {
        public InvalidPatientDataException(String message) { super(message); }
    }

    //  BASE PATIENT CLASS 
    static class Patient {
        protected int patientId;
        protected String firstName;
        protected String lastName;
        protected int age;
        protected String gender;
        protected String medicalCondition;
        protected PatientCategory category;
        protected LocalDate admissionDate;

        public Patient(int patientId, String firstName, String lastName, int age, String gender,
                       String medicalCondition, PatientCategory category, LocalDate admissionDate)
                       throws InvalidPatientDataException {
            if (patientId <= 0) throw new InvalidPatientDataException("Patient ID must be positive.");
            if (firstName == null || firstName.trim().isEmpty()) throw new InvalidPatientDataException("First name cannot be empty.");
            if (lastName == null || lastName.trim().isEmpty()) throw new InvalidPatientDataException("Last name cannot be empty.");
            if (age < 0 || age > 150) throw new InvalidPatientDataException("Invalid age.");

            this.patientId = patientId;
            this.firstName = firstName;
            this.lastName = lastName;
            this.age = age;
            this.gender = gender;
            this.medicalCondition = medicalCondition;
            this.category = category;
            this.admissionDate = admissionDate;
        }

        public void displayDetails() {
            System.out.printf("ID: %d | Name: %s %s | Age: %d | Gender: %s | Category: %s%n",
                    patientId, firstName, lastName, age, gender, category);
            System.out.printf(" Condition: %s | Admitted: %s%n", medicalCondition, admissionDate);
        }

        // Getters and Setters
        public int getPatientId() { return patientId; }
        public String getFirstName() { return firstName; }
        public void setFirstName(String firstName) { this.firstName = firstName; }
        public String getLastName() { return lastName; }
        public void setLastName(String lastName) { this.lastName = lastName; }
        public void setAge(int age) { this.age = age; }
        public void setGender(String gender) { this.gender = gender; }
        public void setMedicalCondition(String medicalCondition) { this.medicalCondition = medicalCondition; }
        public PatientCategory getCategory() { return category; }
    }

    // INPATIENT SUBCLASS 
    static class InPatient extends Patient {
        private int wardNumber;
        private int bedNumber; // 1 to 20. 0 means no bed yet

        public InPatient(int patientId, String firstName, String lastName, int age, String gender,
                         String medicalCondition, LocalDate admissionDate, int wardNumber, int bedNumber)
                         throws InvalidPatientDataException {
            super(patientId, firstName, lastName, age, gender, medicalCondition, PatientCategory.INPATIENT, admissionDate);
            this.wardNumber = wardNumber;
            this.bedNumber = bedNumber;
        }

        @Override
        public void displayDetails() { // OVERRIDE
            super.displayDetails();
            if(bedNumber > 0)
                System.out.printf(" Ward: %d | Bed: BO%d%n", wardNumber, bedNumber);
            else
                System.out.printf(" Ward: %d | Bed: Not Allocated%n", wardNumber);
        }

        public int getBedNumber() { return bedNumber; }
        public void setBedNumber(int bedNumber) { this.bedNumber = bedNumber; }
        public int getWardNumber() { return wardNumber; }
    }

    // BED CLASS 
    static class Bed {
        private int bedNumber; // 1 to 20
        private boolean occupied;
        private int patientId;

        public Bed(int bedNumber) {
            this.bedNumber = bedNumber;
            this.occupied = false;
            this.patientId = -1;
        }

        public void occupy(int patientId) {
            this.occupied = true;
            this.patientId = patientId;
        }

        public void vacate() {
            this.occupied = false;
            this.patientId = -1;
        }

        public boolean isOccupied() { return occupied; }
        public int getBedNumber() { return bedNumber; }
        public int getPatientId() { return patientId; }

        public String getDisplay() {
            return occupied? String.format("B%-2d[X]", bedNumber) : String.format("BO%-2d", bedNumber);
        }
    }

    // HOSPITAL SYSTEM 
    static class HospitalSystem {
        private ArrayList<Patient> patients;
        private Bed[] beds; // 20 beds
        private static final int TOTAL_BEDS = 20;
        private static final int ROWS = 4;
        private static final int COLS = 5;

        public HospitalSystem() {
            patients = new ArrayList<>();
            beds = new Bed[TOTAL_BEDS];
            for (int i = 0; i < TOTAL_BEDS; i++) {
                beds[i] = new Bed(i + 1);
            }
        }

        // FEATURE 1: PATIENT MANAGEMENT 
        public void registerPatient(Patient p) {
            patients.add(p);
            System.out.println("Patient registered successfully.");
        }

        public Patient searchById(int id) throws PatientNotFoundException {
            for (Patient p : patients) {
                if (p.getPatientId() == id) return p;
            }
            throw new PatientNotFoundException("Patient with ID " + id + " not found.");
        }

        public void updatePatient(int id, Scanner scanner) {
            try {
                Patient p = searchById(id);
                System.out.print("Enter new First Name: ");
                p.setFirstName(scanner.nextLine());
                System.out.print("Enter new Last Name: ");
                p.setLastName(scanner.nextLine());
                System.out.print("Enter new Age: ");
                p.setAge(Integer.parseInt(scanner.nextLine()));
                System.out.print("Enter new Gender: ");
                p.setGender(scanner.nextLine());
                System.out.print("Enter new Medical Condition: ");
                p.setMedicalCondition(scanner.nextLine());
                System.out.println("Patient details updated.");
            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }
        }

        public void deletePatient(int id) {
            try {
                Patient p = searchById(id);
                if (p.getCategory() == PatientCategory.INPATIENT) {
                    int bedNum = ((InPatient)p).getBedNumber();
                    if(bedNum > 0) releaseBed(bedNum);
                }
                patients.remove(p);
                System.out.println("Patient deleted.");
            } catch (PatientNotFoundException e) {
                System.err.println("Error: " + e.getMessage());
            }
        }

        public void displayAllPatients() {
            if (patients.isEmpty()) {
                System.out.println("No patients registered.");
                return;
            }
            for (Patient p : patients) {
                p.displayDetails();
                System.out.println("--------------------");
            }
        }

        //  FEATURE 2: BED MANAGEMENT 
        public void allocateBed(int patientId) {
            try {
                Patient p = searchById(patientId);
                if (p.getCategory()!= PatientCategory.INPATIENT) {
                    System.err.println("Error: Only INPATIENTS can be allocated a bed.");
                    return;
                }
                InPatient ip = (InPatient) p;
                if(ip.getBedNumber() > 0){
                    System.err.println("Error: Patient already has bed BO" + ip.getBedNumber());
                    return;
                }

                for (Bed bed : beds) {
                    if (!bed.isOccupied()) {
                        bed.occupy(patientId);
                        ip.setBedNumber(bed.getBedNumber());
                        System.out.printf("Bed BO%d allocated to %s %s%n", bed.getBedNumber(), p.getFirstName(), p.getLastName());
                        return;
                    }
                }
                throw new BedNotAvailableException("No beds available in the ward.");
            } catch (Exception e) {
                System.err.println("Allocation Error: " + e.getMessage());
            }
        }

        public void releaseBed(int bedNumber) {
            if (bedNumber < 1 || bedNumber > TOTAL_BEDS) {
                System.err.println("Invalid bed number.");
                return;
            }
            beds[bedNumber - 1].vacate();
            // Also update patient
            for(Patient p : patients){
                if(p.getCategory() == PatientCategory.INPATIENT && ((InPatient)p).getBedNumber() == bedNumber){
                    ((InPatient)p).setBedNumber(0);
                }
            }
            System.out.printf("Bed BO%d released.%n", bedNumber);
        }

        public void displayWardLayout() {
            System.out.println("\n WARD LAYOUT 4x5 ");
            for (int i = 0; i < ROWS; i++) {
                for (int j = 0; j < COLS; j++) {
                    System.out.print(beds[i * COLS + j].getDisplay() + " ");
                }
                System.out.println();
            }
            System.out.println("Legend: BO# = Available | B#X = Occupied");
        }

        public void displayAvailableBeds() {
            System.out.print("Available Beds: ");
            for (Bed bed : beds) if (!bed.isOccupied()) System.out.print("BO" + bed.getBedNumber() + " ");
            System.out.println("\nTotal Available: " + getAvailableBedCount());
        }

        public void displayOccupiedBeds() {
            System.out.print("Occupied Beds: ");
            for (Bed bed : beds) if (bed.isOccupied()) System.out.print("B" + bed.getBedNumber() + " ");
            System.out.println("\nTotal Occupied: " + getOccupiedBedCount());
        }

        private int getAvailableBedCount() {
            int count = 0;
            for (Bed bed : beds) if (!bed.isOccupied()) count++;
            return count;
        }

        private int getOccupiedBedCount() {
            return TOTAL_BEDS - getAvailableBedCount();
        }

        //  FEATURE 3: REPORTS 
        public void generateReports() {
            int occupied = getOccupiedBedCount();
            double occupancyPercent = ((double) occupied / TOTAL_BEDS) * 100;

            System.out.println("\n WARD REPORT");
            System.out.println("Total Registered Patients: " + patients.size());
            System.out.println("Total Beds: " + TOTAL_BEDS);
            System.out.println("Occupied Beds: " + occupied);
            System.out.println("Available Beds: " + getAvailableBedCount());
            System.out.printf("Ward Occupancy: %.2f%%%n", occupancyPercent);

            System.out.println("\n--- All Patients ---");
            displayAllPatients();

            System.out.println("--- Available Beds ---");
            displayAvailableBeds();

            System.out.println("--- Occupied Beds ---");
            displayOccupiedBeds();
        }
    }
    
    
    
    public static void main(String[] args) {
      
      HospitalSystem hospital = new HospitalSystem();
        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        System.out.println("");
        System.out.println(" MEDICARE HOSPITAL ADMISSION SYSTEM");
        System.out.println(" Ward: 20 Beds | Currency: R");
        System.out.println("");

        while (running) {
            System.out.println("\nMAIN MENU");
            System.out.println("1. Register New Patient");
            System.out.println("2. Search Patient by ID");
            System.out.println("3. Update Patient Details");
            System.out.println("4. Delete Patient");
            System.out.println("5. Display All Patients");
            System.out.println("6. Allocate Bed to InPatient");
            System.out.println("7. Release Bed");
            System.out.println("8. Display Ward Layout");
            System.out.println("9. Display Available Beds");
            System.out.println("10. Display Occupied Beds");
            System.out.println("11. Generate Ward Report");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");

            try {
                int choice = Integer.parseInt(scanner.nextLine());
                switch (choice) {
                    case 1: // Register
                        System.out.print("Enter Patient ID: ");
                        int id = Integer.parseInt(scanner.nextLine());
                        System.out.print("Enter First Name: ");
                        String fname = scanner.nextLine();
                        System.out.print("Enter Last Name: ");
                        String lname = scanner.nextLine();
                        System.out.print("Enter Age: ");
                        int age = Integer.parseInt(scanner.nextLine());
                        System.out.print("Enter Gender: ");
                        String gender = scanner.nextLine();
                        System.out.print("Enter Medical Condition: ");
                        String condition = scanner.nextLine();
                        System.out.print("Enter Category [1=INPATIENT 2=OUTPATIENT 3=EMERGENCY]: ");
                        int catChoice = Integer.parseInt(scanner.nextLine());

                        PatientCategory cat;
                        switch(catChoice){
                            case 1: cat = PatientCategory.INPATIENT; break;
                            case 2: cat = PatientCategory.OUTPATIENT; break;
                            case 3: cat = PatientCategory.EMERGENCY; break;
                            default:
                                System.out.println("Invalid choice. Defaulting to OUTPATIENT");
                                cat = PatientCategory.OUTPATIENT;
                        }
                        LocalDate date = LocalDate.now();

                        if (cat == PatientCategory.INPATIENT) {
                            System.out.print("Enter Ward Number: ");
                            int ward = Integer.parseInt(scanner.nextLine());
                            hospital.registerPatient(new InPatient(id, fname, lname, age, gender, condition, date, ward, 0));
                        } else {
                            hospital.registerPatient(new Patient(id, fname, lname, age, gender, condition, cat, date));
                        }
                        break;
                    case 2:
                        System.out.print("Enter Patient ID: ");
                        hospital.searchById(Integer.parseInt(scanner.nextLine())).displayDetails();
                        break;
                    case 3:
                        System.out.print("Enter Patient ID to update: ");
                        hospital.updatePatient(Integer.parseInt(scanner.nextLine()), scanner);
                        break;
                    case 4:
                        System.out.print("Enter Patient ID to delete: ");
                        hospital.deletePatient(Integer.parseInt(scanner.nextLine()));
                        break;
                    case 5: hospital.displayAllPatients(); break;
                    case 6:
                        System.out.print("Enter InPatient ID to allocate bed: ");
                        hospital.allocateBed(Integer.parseInt(scanner.nextLine()));
                        break;
                    case 7:
                        System.out.print("Enter Bed Number to release 1-20: ");
                        hospital.releaseBed(Integer.parseInt(scanner.nextLine()));
                        break;
                    case 8: hospital.displayWardLayout(); break;
                    case 9: hospital.displayAvailableBeds(); break;
                    case 10: hospital.displayOccupiedBeds(); break;
                    case 11: hospital.generateReports(); break;
                    case 0: running = false; System.out.println("Exiting System..."); break;
                    default: System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.err.println("Invalid input. " + e.getMessage());
            }
        }
        scanner.close();
    }
}
