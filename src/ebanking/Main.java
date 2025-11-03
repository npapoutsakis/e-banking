package ebanking;

import ebanking.controller.CLIController;
import ebanking.model.services.BankService;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        BankService bankingService = BankService.getInstance();
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nΕφαρμογή τερματίζεται... Αποθήκευση δεδομένων.");
            bankingService.shutdown();
            System.out.println("Αποθήκευση ολοκληρώθηκε. Γεια σας!");
        }));

        System.out.println("Επιλέξτε τρόπο λειτουργίας:");
        System.out.println("1. Γραφικό Περιβάλλον (GUI)");
        System.out.println("2. Γραμμή Εντολών (CLI)");

        Scanner scanner = new Scanner(System.in);
        String choice = scanner.nextLine();

        if (choice.equals("1")) {
            System.out.println("GUI Mode (Not Implemented Yet). Starting CLI...");
            CLIController cliController = new CLIController();
            cliController.start();

        }
        else {
            CLIController cliController = new CLIController();
            cliController.start();
        }
    }
}