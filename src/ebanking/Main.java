package ebanking;

import ebanking.controller.MainCliController;
import ebanking.controller.gui.LoginController; // <-- Import τον GUI Controller
import ebanking.model.services.BankingService;

import javax.swing.*;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        try {
            // Αυτή η γραμμή λέει στο Swing να "μιμηθεί"
            // το τοπικό Look & Feel (Windows, macOS, Linux)
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            System.err.println("Failed to set system Look and Feel.");
        }
        BankingService bankingService = BankingService.getInstance();

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nΕφαρμογή τερματίζεται... Αποθήκευση δεδομένων.");
            bankingService.shutdown();
        }));

        System.out.println("Επιλέξτε τρόπο λειτουργίας:");
        System.out.println("1. Γραφικό Περιβάλλον (GUI)");
        System.out.println("2. Γραμμή Εντολών (CLI)");

        Scanner scanner = new Scanner(System.in);
        String choice = scanner.nextLine();

        if (choice.equals("1")) {
            // --- ΕΚΚΙΝΗΣΗ ΤΟΥ GUI ---

            // Η εκκίνηση του Swing πρέπει ΠΑΝΤΑ να γίνεται
            // μέσα σε αυτό το ειδικό Thread (invokeLater)
            javax.swing.SwingUtilities.invokeLater(() -> {
                // Φτιάχνουμε τον *πρώτο* Controller,
                // και αυτός αναλαμβάνει από 'δω και πέρα
                new LoginController().start();
            });

        } else {
            // --- ΕΚΚΙΝΗΣΗ ΤΟΥ CLI ---
            MainCliController cliController = new MainCliController();
            cliController.start();
        }
    }
}