package ebanking;

import java.util.Scanner;
import ebanking.controllers.*;

/**
 * Main Entry Point for the E-Banking Application
 * 
 * This application demonstrates object-oriented programming concepts:
 * - MVC (Model-View-Controller) architecture
 * - Inheritance and polymorphism (User types, Transaction types)
 * - Data persistence with JSON
 * - GUI and Terminal interfaces
 */
public class Main {
    public static void main(String[] args) {
        
        // Create scanner for user input
        Scanner scanner = new Scanner(System.in);
        
        // Display mode selection menu
        System.out.println("Select Application Mode:");
        System.out.println("1 - GUI Mode");
        System.out.println("2 - Terminal Mode");
        System.out.print("Enter choice: ");

        // Get valid choice (1 or 2)
        int choice = -1;
        while (choice != 1 && choice != 2) {
            try {
                choice = Integer.parseInt(scanner.nextLine());
                if (choice != 1 && choice != 2) {
                    System.out.print("Invalid choice. Please enter 1 or 2: ");
                }
            }
            catch (NumberFormatException e) {
                System.out.print("Invalid input. Please enter 1 or 2: ");
            }
        }

        // Start the appropriate controller based on user choice
        switch(choice) {
            case 1:
                // Start GUI mode (Swing interface)
                SwingController guiController = new SwingController();
                guiController.start();
                break;
            case 2:
                // Start Terminal mode (Command-line interface)
                TerminalController cliController = new TerminalController();
                cliController.start();
                break;
        }
        
        scanner.close();
    }
}