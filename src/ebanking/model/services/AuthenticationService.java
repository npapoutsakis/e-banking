package ebanking.model.services;

import ebanking.model.dao.UserDAO;
import ebanking.model.users.User;

// Auth Service, handle login/logout operations
public class AuthenticationService {

    private static AuthenticationService instance;
    private final UserDAO userDAO;
    private User sessionUser;

    private AuthenticationService() {
        this.userDAO = UserDAO.getInstance();
        this.sessionUser = null;
    }

    public static AuthenticationService getInstance() {
        if (instance == null) {
            instance = new AuthenticationService();
        }
        return instance;
    }

    // Getters & Setters
    public User getSessionUser() {
        return this.sessionUser;
    }

    public void setSessionUser(User sessionUser) {
        this.sessionUser = sessionUser;
    }

    // -------------------- Methods --------------------
    // Login
    public boolean login(String username, String password) {
        for (User user : userDAO.getEntities()) {
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                // user found
                setSessionUser(user);
                return true;
            }
        }
        setSessionUser(null);
        return false;
    }

    // Logout
    public void logout() {
        // assign null -> no user logged in
        setSessionUser(null);
    }

    // is user connected
    public boolean isUserLoggedIn() {
        return getSessionUser() != null;
    }
}