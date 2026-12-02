package courier;

public class Clerk extends User {
    public Clerk() {
        super(0, "Head Clerk");
    }

    @Override
    public void showProfile() {
        System.out.println("Role: Clerk | ID: " + getId() + " | Name: " + getName());
    }
}