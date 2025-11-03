package ebanking.model.services;

import ebanking.model.dao.UserDAO;
import ebanking.model.users.User;

/**
 * Υλοποιεί το Singleton Pattern για τη διαχείριση της ταυτοποίησης
 * (Authentication) των χρηστών, όπως απαιτεί η εκφώνηση
 *.
 *
 * Αυτή η κλάση διαχειρίζεται την κατάσταση "σύνδεσης" (session)
 * και κρατάει ποιος είναι ο τρέχων χρήστης.
 */
public class AuthenticationService {

    private static AuthenticationService instance;
    private final UserDAO userDAO; // Για να ελέγχει τα στοιχεία

    /**
     * Ο τρέχων συνδεδεμένος χρήστης.
     * Είναι null αν κανείς δεν είναι συνδεδεμένος.
     */
    private User currentUser;

    /**
     * Private constructor (Singleton).
     * Παίρνει το instance του UserDAO.
     */
    private AuthenticationService() {
        this.userDAO = UserDAO.getInstance();
        this.currentUser = null; // Κανείς δεν είναι συνδεδεμένος κατά την εκκίνηση
    }

    /**
     * Επιστρέφει το μοναδικό instance της υπηρεσίας (Singleton).
     */
    public static AuthenticationService getInstance() {
        if (instance == null) {
            instance = new AuthenticationService();
        }
        return instance;
    }

    /**
     * Η κύρια λογική του Login.
     * Ελέγχει τα credentials και, αν είναι σωστά,
     * θέτει τον currentUser.
     *
     * @param username Το username που έδωσε ο χρήστης
     * @param password Το password που έδωσε ο χρήστης
     * @return true αν η σύνδεση πέτυχε, false αν απέτυχε
     */
    public boolean login(String username, String password) {
        // "Περπατάμε" σε όλους τους χρήστες από το DAO
        for (User user : userDAO.getEntities()) {

            // Έλεγχος username και password
            if (user.getUsername().equals(username) && user.getPassword().equals(password)) {
                // Επιτυχία!
                this.currentUser = user; // Θέτουμε τον τρέχοντα χρήστη
                System.out.println("AuthService: Login Successful. Welcome " + user.getUsername());
                return true;
            }
        }

        // Αν φτάσουμε εδώ, ο χρήστης δεν βρέθηκε
        this.currentUser = null; // Για ασφάλεια
        return false;
    }

    /**
     * Εκτελεί αποσύνδεση του τρέχοντος χρήστη.
     */
    public void logout() {
        System.out.println("AuthService: User " + (currentUser != null ? currentUser.getUsername() : "null") + " logged out.");
        this.currentUser = null;
    }

    /**
     * Επιστρέφει το αντικείμενο του τρέχοντος συνδεδεμένου χρήστη.
     * @return Το αντικείμενο User, ή null αν κανείς δεν είναι συνδεδεμένος.
     */
    public User getCurrentUser() {
        return this.currentUser;
    }

    /**
     * Βοηθητική μέθοδος για να ελέγχει γρήγορα αν κάποιος είναι συνδεδεμένος.
     * @return true αν υπάρχει συνδεδεμένος χρήστης.
     */
    public boolean isUserLoggedIn() {
        return this.currentUser != null;
    }
}