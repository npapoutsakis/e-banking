package ebanking.model.users;

public class Business extends User {
    private String businessName;

    public Business(String userId, String username, String password, String businessName) {
        super(userId, username, password);
        this.businessName = businessName;
    }

    public String getBusinessName() {
        return businessName;
    }
    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }

    @Override
    public String toString() {
        return "Business{" +
                "userId='" + userId + '\'' +
                "businessName='" + businessName + '\'' +
                ", username='" + username + '\'' +
                ", password='" + password + '\'' +
                '}';
    }
}
