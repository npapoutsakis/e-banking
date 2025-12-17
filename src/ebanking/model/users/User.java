package ebanking.model.users;

import ebanking.model.enums.UserType;

public abstract class User {
    protected final String userId;
    protected String username;
    protected String password;
    protected String afm;
    protected UserType userType;

    public User(String userId, String username, String password, String afm) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.afm = afm;
    }

    public String getUsername() {
        return username;
    }
    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }
    public void setPassword(String password) {
        this.password = password;
    }

    public String getUserId() {
        return userId;
    }

    public String getAfm() {
        return afm;
    }

    public void setAfm(String afm) {
        this.afm = afm;
    }

    public UserType getUserType() {
        return userType;
    }

    public abstract String toString();
}
