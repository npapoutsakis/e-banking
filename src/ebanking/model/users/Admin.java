package ebanking.model.users;

import ebanking.model.enums.UserType;
import java.time.LocalDate;

public class Admin extends User {
    
    private String systemDate; // Store as string for JSON serialization

    public Admin(String userId, String username, String password) {
        super(userId, username, password);
        super.userType = UserType.ADMIN;
        this.systemDate = LocalDate.now().toString();
    }
    
    public String getSystemDate() {
        return systemDate;
    }
    
    public void setSystemDate(String systemDate) {
        this.systemDate = systemDate;
    }

    @Override
    public String toString() {
        return "Admin{" + "userId=" + userId + ", username='" + username + ", password='" + password + ", systemDate='" + systemDate + "'}";
    }
}
