package ebanking.model.utils;

import ebanking.model.accounts.Account; // <-- Νέο Import
import ebanking.model.bill.Bill;
import ebanking.model.dao.AccountDAO; // <-- Νέο Import
import ebanking.model.dao.BillDAO;
import ebanking.model.dao.StandingOrderDAO;
import ebanking.model.dao.UserDAO;
import ebanking.model.orders.StandingOrder;
import ebanking.model.users.User;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * (Αναβαθμισμένη Έκδοση 2.0)
 * Υλοποιεί το Singleton Pattern για τη δημιουργία μοναδικών IDs
 * για Users, Bills, StandingOrders ΚΑΙ Accounts (IBANs).
 *
 * Σκανάρει όλα τα DAOs κατά την εκκίνηση για να βρει τα
 * υψηλότερα υπάρχοντα IDs και να συνεχίσει από εκεί.
 */
public class IdGenerator {

    private static IdGenerator instance;

    // Οι μετρητές μας
    private int lastUserId = 1000;
    private int lastBillId = 0;
    private int lastOrderId = 0;
    private long lastAccountNumber = 0L;

    /**
     * Private constructor (Singleton).
     * Σκανάρει ΟΛΑ τα DAOs για να βρει τα τελευταία IDs.
     */
    private IdGenerator() {
        // --- 1. Σκανάρισμα Users ---
        try {
            for (User user : UserDAO.getInstance().getEntities()) {
                int id = Integer.parseInt(user.getUserId());
                if (id > lastUserId) lastUserId = id;
            }
        } catch (Exception e) {
            System.err.println("IdGenerator Info: No numeric User IDs found to scan.");
        }

        // --- 2. Σκανάρισμα Bills ---
        // Pattern για να εξάγουμε μόνο νούμερα από τα IDs
        Pattern numberPattern = Pattern.compile("(\\d+)");
        try {
            for (Bill bill : BillDAO.getInstance().getEntities()) {
                Matcher m = numberPattern.matcher(bill.getBillId());
                if (m.find()) {
                    int id = Integer.parseInt(m.group(0));
                    if (id > lastBillId) lastBillId = id;
                }
            }
        } catch (Exception e) {
            System.err.println("IdGenerator Info: No numeric Bill IDs found to scan.");
        }

        // --- 3. Σκανάρισμα StandingOrders ---
        try {
            for (StandingOrder order : StandingOrderDAO.getInstance().getEntities()) {
                Matcher m = numberPattern.matcher(order.getOrderId());
                if (m.find()) {
                    int id = Integer.parseInt(m.group(0));
                    if (id > lastOrderId) lastOrderId = id;
                }
            }
        } catch (Exception e) {
            System.err.println("IdGenerator Info: No numeric Order IDs found to scan.");
        }

        // --- 4. Σκανάρισμα Accounts (IBANs) ---
        try {
            for (Account acc : AccountDAO.getInstance().getEntities()) {
                Matcher m = numberPattern.matcher(acc.getAccountNumber()); // π.χ. "PTUC000000000000001"
                if (m.find()) {
                    long id = Long.parseLong(m.group(0)); // "000000000000001" -> 1L
                    if (id > lastAccountNumber) {
                        lastAccountNumber = id;
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("IdGenerator Info: No numeric Account Numbers found to scan.");
        }
    }

    public static IdGenerator getInstance() {
        if (instance == null) {
            instance = new IdGenerator();
        }
        return instance;
    }

    public String generateUserID() {
        lastUserId++;
        return String.valueOf(lastUserId); // "1001"
    }

    public String generateBillID() {
        lastBillId++;
        return String.format("bill-%03d", lastBillId); // "bill-001"
    }

    public String generateOrderID() {
        lastOrderId++;
        return String.format("so-%03d", lastOrderId); // "so-001"
    }

    /**
     * [ΝΕΟ] Δημιουργεί ένα μοναδικό IBAN για Personal Account με 15 ψηφία.
     * @return π.χ. "PTUC000000000000001"
     */
    public String generatePersonalAccountID() {
        lastAccountNumber++;
        // %015d σημαίνει: "πάρε έναν long (d) και κάν' τον 15 ψηφία,
        // βάζοντας μηδενικά (0) μπροστά"
        return "PTUC" + String.format("%015d", lastAccountNumber);
    }

    /**
     * [ΝΕΟ] Δημιουργεί ένα μοναδικό IBAN για Business Account με 15 ψηφία.
     * @return π.χ. "BTUC000000000000002"
     */
    public String generateBusinessAccountID() {
        lastAccountNumber++;
        return "BTUC" + String.format("%015d", lastAccountNumber);
    }
}