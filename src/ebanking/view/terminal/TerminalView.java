package ebanking.view.terminal;

public class MainMenuViewCLI {

    public MainMenuViewCLI() {

    }

    public void display() {
        System.out.println("=== E-Banking Main Menu ===");
        System.out.println("1. View Account Balance");
        System.out.println("2. Transfer Funds");
        System.out.println("3. View Transaction History");
        System.out.println("4. Exit");
        System.out.print("Please select an option: ");
    }


}