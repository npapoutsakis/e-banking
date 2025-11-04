package ebanking;

import ebanking.controller.cli.MainCliController;
import ebanking.model.services.BankService;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        BankService bankService = BankService.getInstance();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nΕφαρμογή τερματίζεται... Αποθήκευση δεδομένων.");
            bankService.shutdownSystem();
        }));

        System.out.println("Επιλέξτε τρόπο λειτουργίας:");
        System.out.println("1. Γραφικό Περιβάλλον (GUI)");
        System.out.println("2. Γραμμή Εντολών (CLI)");
        Scanner scanner = new Scanner(System.in);
        String choice = scanner.nextLine();

        if (choice.equals("1")) {
            System.out.println("GUI Mode not implemented yet. Starting CLI...");

            MainCliController cliController = new MainCliController();
            cliController.start();

        }
        else {
            MainCliController cliController = new MainCliController();
            cliController.start();
        }
    }
}