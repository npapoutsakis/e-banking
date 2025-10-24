package ebanking.users;

import ebanking.enums.UserType;
import java.util.ArrayList;

public class PhysicalPerson extends User {

    private ArrayList<?> orders;

    public PhysicalPerson(String userId, String username, String password) {
        super(userId, username, password);
        this.orders = new ArrayList<>();
    }

    public ArrayList<?> getOrders() {
        return this.orders;
    }

    public void addOrder(Object order) {
//        this.orders.add();
    }

    public void removeOrder(Object order) {
        this.orders.remove(order);
    }

    @Override
    public UserType getUserType() {
        return UserType.PERSON;
    }

}
