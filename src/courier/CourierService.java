package courier;

import java.io.IOException;
import java.util.*;

public class CourierService {
    private final Clerk clerk = new Clerk();
    private final List<Sender> senders = new ArrayList<>();
    private final List<Parcel> parcels = new ArrayList<>();
    private final Set<String> phoneSet = new HashSet<>();

    public CourierService() throws IOException {
        List<Sender> loadedSenders = FileManager.loadSenders();
        for (Sender s : loadedSenders) {
            senders.add(s);
            phoneSet.add(s.getPhone());
        }
        List<Parcel> loadedParcels = FileManager.loadParcels(senders);
        parcels.addAll(loadedParcels);
    }

    public Clerk getClerk() { return clerk; }
    public List<Sender> getAllSenders() { return Collections.unmodifiableList(senders); }
    public List<Parcel> getAllParcels() { return Collections.unmodifiableList(parcels); }

    public boolean phoneExists(String phone) { return phoneSet.contains(phone); }

    public Sender findSenderById(int id) {
        for (Sender s : senders) if (s.getId() == id) return s;
        return null;
    }

    public Parcel findParcelById(int id) {
        for (Parcel p : parcels) if (p.getId() == id) return p;
        return null;
    }

    public int nextSenderId() {
        int max = 0;
        for (Sender s : senders) if (s.getId() > max) max = s.getId();
        return max + 1;
    }

    public int nextParcelId() {
        int max = 0;
        for (Parcel p : parcels) if (p.getId() > max) max = p.getId();
        return max + 1;
    }

    public void registerSender(String name, String phone) throws IOException {
        int id = nextSenderId();
        Sender s = new Sender(id, name, phone);
        senders.add(s);
        phoneSet.add(phone);
        try {
            FileManager.saveSenders(senders);
            System.out.println("Sender " + id + " saved.");
        } catch (IOException e) {
            senders.remove(s);
            phoneSet.remove(phone);
            throw e;
        }
    }

    public void bookParcel(int senderId, String recipient, String destination, int weight) throws IOException {
        int id = nextParcelId();
        Parcel p = new Parcel(id, senderId, recipient, destination, weight, "BOOKED");
        parcels.add(p);
        try {
            FileManager.saveParcels(parcels);
            System.out.printf("Parcel %d saved. Charge: %d rupees | BOOKED%n", id, p.calculateCharge());
        } catch (IOException e) {
            parcels.remove(p);
            throw e;
        }
    }

    public boolean updateStatus(int parcelId, String newStatus) throws IOException {
        Parcel p = findParcelById(parcelId);
        if (p == null) return false;

        String oldStatus = p.getStatus();
        if (!p.changeStatus(newStatus)) return false;

        try {
            FileManager.saveParcels(parcels);
            return true;
        } catch (IOException e) {
            p.changeStatus(oldStatus); // Rollback
            throw e;
        }
    }

    public List<Parcel> getParcelsForSender(int senderId) {
        List<Parcel> result = new ArrayList<>();
        for (Parcel p : parcels) {
            if (p.getSenderId() == senderId) result.add(p);
        }
        return result;
    }

    public void generateReport() throws IOException {
        int booked = 0, dispatched = 0, delivered = 0, totalCharge = 0;
        for (Parcel p : parcels) {
            switch (p.getStatus()) {
                case "BOOKED" -> booked++;
                case "DISPATCHED" -> dispatched++;
                case "DELIVERED" -> delivered++;
            }
            totalCharge += p.calculateCharge();
        }
        FileManager.saveReport(booked, dispatched, delivered, totalCharge);
    }
}