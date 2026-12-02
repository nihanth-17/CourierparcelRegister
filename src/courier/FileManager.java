package courier;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class FileManager {
    public static final String DATA_DIR = "data";
    public static final String SENDERS_FILE = DATA_DIR + "/senders.txt";
    public static final String PARCELS_FILE = DATA_DIR + "/parcels.txt";
    public static final String REPORT_FILE = DATA_DIR + "/report.txt";

    public static void ensureDataDir() throws IOException {
        Path dir = Paths.get(DATA_DIR);
        if (!Files.exists(dir)) Files.createDirectories(dir);
    }

    public static List<Sender> loadSenders() throws IOException {
        ensureDataDir();
        List<Sender> senders = new ArrayList<>();
        Path path = Paths.get(SENDERS_FILE);
        if (!Files.exists(path)) return senders;

        Set<Integer> seenIds = new HashSet<>();
        Set<String> seenPhones = new HashSet<>();

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            int lineNo = 0;
            while ((line = reader.readLine()) != null) {
                lineNo++;
                if (line.isBlank()) continue;
                String[] f = line.split("\\|", -1);
                if (f.length != 3) throw new IOException("Invalid field count at line " + lineNo);
                try {
                    int id = Integer.parseInt(f[0]);
                    if (id <= 0 || !seenIds.add(id)) throw new IOException("Invalid/Duplicate ID at line " + lineNo);
                    String name = f[1];
                    String phone = f[2];

                    if (name.isBlank() || phone.length() != 10)
                        throw new IOException("Blank name or invalid phone at line " + lineNo);
                    if (!seenPhones.add(phone))
                        throw new IOException("Duplicate phone at line " + lineNo);

                    senders.add(new Sender(id, name, phone));
                } catch (NumberFormatException e) {
                    throw new IOException("Invalid ID format at line " + lineNo);
                }
            }
        }
        return senders;
    }

    public static List<Parcel> loadParcels(List<Sender> senders) throws IOException {
        ensureDataDir();
        List<Parcel> parcels = new ArrayList<>();
        Path path = Paths.get(PARCELS_FILE);
        if (!Files.exists(path)) return parcels;

        Set<Integer> seenIds = new HashSet<>();
        Set<Integer> validSenderIds = new HashSet<>();
        for (Sender s : senders) validSenderIds.add(s.getId());

        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String line;
            int lineNo = 0;
            while ((line = reader.readLine()) != null) {
                lineNo++;
                if (line.isBlank()) continue;
                String[] f = line.split("\\|", -1);
                if (f.length != 6) throw new IOException("Invalid field count at line " + lineNo);
                try {
                    int id = Integer.parseInt(f[0]);
                    int senderId = Integer.parseInt(f[1]);
                    if (id <= 0 || !seenIds.add(id)) throw new IOException("Invalid/Duplicate Parcel ID at line " + lineNo);
                    if (!validSenderIds.contains(senderId)) throw new IOException("Unknown Sender ID at line " + lineNo);

                    String recipient = f[2];
                    String destination = f[3];
                    int weight = Integer.parseInt(f[4]);
                    String status = f[5];

                    if (recipient.isBlank() || destination.isBlank()) throw new IOException("Blank field at line " + lineNo);
                    if (weight < 1 || weight > 5000) throw new IOException("Weight out of bounds at line " + lineNo);
                    if (!status.equals("BOOKED") && !status.equals("DISPATCHED") && !status.equals("DELIVERED"))
                        throw new IOException("Invalid status at line " + lineNo);

                    parcels.add(new Parcel(id, senderId, recipient, destination, weight, status));
                } catch (NumberFormatException e) {
                    throw new IOException("Invalid number format at line " + lineNo);
                }
            }
        }
        return parcels;
    }

    public static void saveSenders(List<Sender> senders) throws IOException {
        ensureDataDir();
        Path target = Paths.get(SENDERS_FILE);
        Path temp = Paths.get(SENDERS_FILE + ".tmp");
        try (BufferedWriter writer = Files.newBufferedWriter(temp)) {
            for (Sender s : senders) {
                writer.write(s.getId() + "|" + s.getName() + "|" + s.getPhone());
                writer.newLine();
            }
        }
        Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
    }

    public static void saveParcels(List<Parcel> parcels) throws IOException {
        ensureDataDir();
        Path target = Paths.get(PARCELS_FILE);
        Path temp = Paths.get(PARCELS_FILE + ".tmp");
        try (BufferedWriter writer = Files.newBufferedWriter(temp)) {
            for (Parcel p : parcels) {
                writer.write(String.join("|",
                        String.valueOf(p.getId()),
                        String.valueOf(p.getSenderId()),
                        p.getRecipient(),
                        p.getDestination(),
                        String.valueOf(p.getWeightGrams()),
                        p.getStatus()));
                writer.newLine();
            }
        }
        Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
    }

    public static void saveReport(int booked, int dispatched, int delivered, int totalCharge) throws IOException {
        ensureDataDir();
        Path target = Paths.get(REPORT_FILE);
        Path temp = Paths.get(REPORT_FILE + ".tmp");
        try (BufferedWriter writer = Files.newBufferedWriter(temp)) {
            writer.write("=== COURIER PARCEL REPORT ===");
            writer.newLine();
            writer.write("BOOKED parcels: " + booked);
            writer.newLine();
            writer.write("DISPATCHED parcels: " + dispatched);
            writer.newLine();
            writer.write("DELIVERED parcels: " + delivered);
            writer.newLine();
            writer.write("Total Booking Charges: Rs " + totalCharge);
            writer.newLine();
        }
        Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
    }
}