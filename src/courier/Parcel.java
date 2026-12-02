package courier;

public class Parcel {
    private final int id;
    private final int senderId;
    private final String recipient;
    private final String destination;
    private final int weightGrams;
    private String status;

    // Demonstration rate bands
    private static final int[] UPPER_LIMITS = {500, 2000, 5000};
    private static final int[] CHARGES = {40, 70, 100};

    public Parcel(int id, int senderId, String recipient, String destination, int weightGrams, String status) {
        this.id = id;
        this.senderId = senderId;
        this.recipient = recipient;
        this.destination = destination;
        this.weightGrams = weightGrams;
        this.status = status;
    }

    public int getId() { return id; }
    public int getSenderId() { return senderId; }
    public String getRecipient() { return recipient; }
    public String getDestination() { return destination; }
    public int getWeightGrams() { return weightGrams; }
    public String getStatus() { return status; }

    public int calculateCharge() {
        for (int i = 0; i < UPPER_LIMITS.length; i++) {
            if (weightGrams <= UPPER_LIMITS[i]) {
                return CHARGES[i];
            }
        }
        return 0; // Should not be reached given validation
    }

    public boolean changeStatus(String newStatus) {
        if (this.status.equals("BOOKED") && newStatus.equals("DISPATCHED")) {
            this.status = newStatus;
            return true;
        } else if (this.status.equals("DISPATCHED") && newStatus.equals("DELIVERED")) {
            this.status = newStatus;
            return true;
        }
        return false; // Invalid transition
    }

    public void showDetails() {
        System.out.printf("Parcel %d | Sender ID: %d | To: %s (%s) | %d grams | Charge: Rs %d | Status: %s%n",
                id, senderId, recipient, destination, weightGrams, calculateCharge(), status);
    }
}