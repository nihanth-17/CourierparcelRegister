package courier;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static CourierService service;

    public static void main(String[] args) {
        try {
            service = new CourierService();
        } catch (IOException e) {
            System.out.println("FATAL: Could not load data. " + e.getMessage());
            return;
        }

        boolean exit = false;
        while (!exit) {
            System.out.println("\nMAIN MENU");
            System.out.println("1. Clerk menu");
            System.out.println("2. Sender menu");
            System.out.println("0. Exit");
            int choice = readInt("Choose option: ");

            switch (choice) {
                case 1 -> clerkMenu();
                case 2 -> senderMenu();
                case 0 -> exit = true;
                default -> System.out.println("Invalid choice.");
            }
        }
        System.out.println("Goodbye!");
    }

    private static void clerkMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\nCLERK MENU");
            System.out.println("1. Register sender");
            System.out.println("2. View senders");
            System.out.println("3. Book parcel");
            System.out.println("4. Update parcel status");
            System.out.println("5. View parcels and reports");
            System.out.println("0. Back");
            int choice = readInt("Choose option: ");

            switch (choice) {
                case 1 -> registerSender();
                case 2 -> viewSenders();
                case 3 -> bookParcel();
                case 4 -> updateParcelStatus();
                case 5 -> viewParcelsAndReports();
                case 0 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void senderMenu() {
        System.out.print("Enter sender ID: ");
        int id = readInt("");
        Sender s = service.findSenderById(id);
        if (s == null) {
            System.out.println("No sender found with ID " + id);
            return;
        }

        boolean back = false;
        while (!back) {
            System.out.println("\nSENDER MENU (Logged in: " + s.getName() + ")");
            System.out.println("1. View my profile");
            System.out.println("2. View my parcels");
            System.out.println("0. Back");
            int choice = readInt("Choose option: ");

            switch (choice) {
                case 1 -> s.showProfile();
                case 2 -> viewMyParcels(s.getId());
                case 0 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void registerSender() {
        System.out.print("Enter sender name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) { System.out.println("Name cannot be blank."); return; }

        System.out.print("Enter 10-digit phone: ");
        String phone = scanner.nextLine().trim();
        if (phone.length() != 10 || !phone.matches("\\d+")) {
            System.out.println("Phone must be exactly 10 digits."); return;
        }
        if (service.phoneExists(phone)) {
            System.out.println("Sender phone already exists."); return;
        }

        try {
            service.registerSender(name, phone);
        } catch (IOException e) {
            System.out.println("Error saving: " + e.getMessage());
        }
    }

    private static void viewSenders() {
        List<Sender> senders = service.getAllSenders();
        if (senders.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        System.out.println("--- All Senders ---");
        for (Sender s : senders) {
            s.showProfile();
        }
    }

    private static void bookParcel() {
        int senderId = readInt("Enter Sender ID: ");
        if (service.findSenderById(senderId) == null) {
            System.out.println("No sender found with that ID."); return;
        }

        System.out.print("Enter recipient name: ");
        String recipient = scanner.nextLine().trim();
        if (recipient.isEmpty()) { System.out.println("Recipient cannot be blank."); return; }

        System.out.print("Enter destination: ");
        String dest = scanner.nextLine().trim();
        if (dest.isEmpty()) { System.out.println("Destination cannot be blank."); return; }

        int weight = readInt("Enter weight in grams (1-5000): ");
        if (weight < 1 || weight > 5000) {
            System.out.println("Weight must be between 1 and 5000 grams."); return;
        }

        try {
            service.bookParcel(senderId, recipient, dest, weight);
        } catch (IOException e) {
            System.out.println("Error saving: " + e.getMessage());
        }
    }

    private static void updateParcelStatus() {
        int pId = readInt("Enter Parcel ID to update: ");
        Parcel p = service.findParcelById(pId);
        if (p == null) {
            System.out.println("No parcel found with that ID."); return;
        }

        System.out.println("Current Status: " + p.getStatus());
        System.out.println("Allowed next status: " + (p.getStatus().equals("BOOKED") ? "DISPATCHED" : p.getStatus().equals("DISPATCHED") ? "DELIVERED" : "None"));

        System.out.print("Enter new status (or press Enter to cancel): ");
        String newStatus = scanner.nextLine().trim().toUpperCase();
        if (newStatus.isEmpty()) return;

        try {
            if (service.updateStatus(pId, newStatus)) {
                System.out.println("Parcel " + pId + " updated to " + newStatus);
            } else {
                System.out.println("Invalid status transition.");
            }
        } catch (IOException e) {
            System.out.println("Error saving: " + e.getMessage());
        }
    }

    private static void viewParcelsAndReports() {
        List<Parcel> parcels = service.getAllParcels();
        if (parcels.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        System.out.println("--- All Parcels ---");
        for (Parcel p : parcels) {
            p.showDetails();
        }

        System.out.print("\nSave summary report to report.txt? (y/n): ");
        String ans = scanner.nextLine().trim();
        if (ans.equalsIgnoreCase("y")) {
            try {
                service.generateReport();
                System.out.println("Report saved successfully.");
            } catch (IOException e) {
                System.out.println("Error saving report: " + e.getMessage());
            }
        }
    }

    private static void viewMyParcels(int senderId) {
        List<Parcel> myParcels = service.getParcelsForSender(senderId);
        if (myParcels.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        System.out.println("--- Your Parcels ---");
        for (Parcel p : myParcels) {
            p.showDetails();
        }
    }

    private static int readInt(String prompt) {
        while (true) {
            if (!prompt.isEmpty()) System.out.print(prompt);
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) return -1;
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}