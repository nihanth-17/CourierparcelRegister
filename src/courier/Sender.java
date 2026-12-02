package courier;

public class Sender extends User {
    private final String phone;

    public Sender(int id, String name, String phone) {
        super(id, name);
        this.phone = phone;
    }

    public String getPhone() { return phone; }

    @Override
    public void showProfile() {
        System.out.println("ID: " + getId() + " | Name: " + getName() + " | Phone: " + phone);
    }
}