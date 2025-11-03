package ebanking.model.orders;

import ebanking.model.transactions.Transaction; // 1. Import το "Command"
import java.time.LocalDate;

/**
 * Υλοποιεί την Πάγια Εντολή, σύμφωνα με την εκφώνηση.
 *
 * Αυτή η κλάση είναι ένας "Invoker" στο πλαίσιο του Command Pattern.
 * "Κρατάει" (encapsulates) ένα αντικείμενο Transaction
 * και το εκτελεί σε τακτά χρονικά διαστήματα, όπως απαιτεί η
 * προσομοίωση του συστήματος.
 */
public class StandingOrder {

    // --- 1. ATTRIBUTES (Χαρακτηριστικά) ---

    /**
     * Μοναδικό ID για την πάγια εντολή (για χρήση από το DAO).
     */
    private final String orderId;

    /**
     * Η συχνότητα επανάληψης σε ημέρες (π.χ. 30 για μηνιαία).
     */
    private final int frequencyInDays;

    /**
     * Η ημερομηνία που ο χρήστης όρισε ως πρώτη εκτέλεση.
     */
    private final LocalDate startDate;

    /**
     * Η *επόμενη* προγραμματισμένη ημερομηνία εκτέλεσης.
     * Αυτό το πεδίο αλλάζει κάθε φορά που η εντολή εκτελείται.
     */
    private LocalDate nextExecutionDate;

    /**
     * Σημαία (flag) που δείχνει αν η εντολή είναι ενεργή.
     * Γίνεται false αν ο χρήστης την ακυρώσει ή αν αποτύχει (π.χ. λόγω υπολοίπου).
     */
    private boolean isActive;

    /**
     * Η "καρδιά" του Command Pattern:
     * Η αποθηκευμένη συναλλαγή (το "Command") που θα εκτελεστεί.
     * Η StandingOrder δεν ξέρει τι είναι (Payment, SimpleTransfer, κλπ),
     * ξέρει μόνο ότι έχει μια μέθοδο .execute().
     */
    private final Transaction transactionToExecute;

    // --- 2. CONSTRUCTOR (Δημιουργία) ---

    /**
     * Constructor για τη δημιουργία μιας νέας πάγιας εντολής.
     *
     * @param orderId Ένα μοναδικό ID (π.χ. "so-001")
     * @param transactionToExecute Το έτοιμο αντικείμενο Transaction (Command) προς εκτέλεση
     * @param startDate Η ημερομηνία πρώτης εκτέλεσης
     * @param frequencyInDays Η συχνότητα επανάληψης σε ημέρες (π.χ. 30)
     */
    public StandingOrder(String orderId, Transaction transactionToExecute, LocalDate startDate, int frequencyInDays) {
        this.orderId = orderId;
        this.transactionToExecute = transactionToExecute;
        this.startDate = startDate;
        this.frequencyInDays = frequencyInDays;

        // Αρχικοποίηση των μεταβλητών κατάστασης
        this.nextExecutionDate = startDate; // Η πρώτη εκτέλεση είναι στην ημερομηνία έναρξης
        this.isActive = true;           // Ξεκινάει ως ενεργή
    }

    // --- 3. LOGIC (Η Κύρια Λογική) ---

    /**
     * Αυτή είναι η βασική μέθοδος-λογική της κλάσης.
     * Καλείται από την υπηρεσία προσομοίωσης (SimulationService)
     * *κάθε μέρα* που περνάει.
     *
     * @param currentDate Η τρέχουσα ημερομηνία της προσομοίωσης
     */
    public void checkAndExecute(LocalDate currentDate) {

        // Έλεγχος 1: Αν η εντολή είναι ανενεργή, μην κάνεις τίποτα.
        if (!this.isActive) {
            return;
        }

        // Έλεγχος 2: Έχει έρθει η ώρα;
        // (Είναι η σημερινή ημερομηνία ίση ή μεταγενέστερη της προγραμματισμένης;)
        if (currentDate.isEqual(this.nextExecutionDate) || currentDate.isAfter(this.nextExecutionDate)) {

            // Έλεγχος 3: Εκτέλεση του "Command"
            boolean success = this.transactionToExecute.execute();

            // Έλεγχος 4: Ενημέρωση κατάστασης
            if (success) {
                // Αν πέτυχε (π.χ. υπήρχε υπόλοιπο),
                // προγραμμάτισε την επόμενη εκτέλεση.
                updateNextExecutionDate();
            } else {
                // Αν απέτυχε (π.χ. ανεπαρκές υπόλοιπο),
                // απενεργοποίησέ την για να μην προσπαθεί ξανά κάθε μέρα.
                this.cancelOrder();
            }
        }
    }

    /**
     * Βοηθητική μέθοδος που υπολογίζει την επόμενη ημερομηνία εκτέλεσης.
     */
    private void updateNextExecutionDate() {
        this.nextExecutionDate = this.nextExecutionDate.plusDays(this.frequencyInDays);
    }

    /**
     * Ακυρώνει (απενεργοποιεί) την πάγια εντολή.
     */
    public void cancelOrder() {
        this.isActive = false;
    }

    // --- 4. GETTERS (Για τα DAOs και το View) ---

    public String getOrderId() {
        return orderId;
    }

    public Transaction getTransactionToExecute() {
        return transactionToExecute;
    }

    public int getFrequencyInDays() {
        return frequencyInDays;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getNextExecutionDate() {
        return nextExecutionDate;
    }

    public boolean isActive() {
        return isActive;
    }
}