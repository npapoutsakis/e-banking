package ebanking.model.users;

import ebanking.model.enums.UserType;

public class Business extends User {
    private String businessName;

    public Business(String userId, String username, String password, String afm, String businessName) {
        super(userId, username, password, afm);
        super.userType = UserType.BUSINESS;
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
                ", afm='" + afm + '\'' +
                ", businessName='" + businessName + '\'' +
                ", username='" + username + '\'' +
                ", password='" + password + '\'' +
                '}';
    }
}
