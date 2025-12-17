package ebanking;

import ebanking.controllers.Controller;
// import ebanking.controllers.Controller;
// import ebanking.model.services.BankService;
import ebanking.model.services.SampleDataInit;
// import ebanking.model.services.SimulationService;
import javax.swing.UIManager;
// import java.time.LocalDate;

public class Main {
    public static void main(String[] args) throws Exception {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        
        // Initialize sample data - Force initialization for testing
        // IMPORTANT: Delete JSON files in src/ebanking/data/ before running if you want fresh data
        SampleDataInit dataInit = new SampleDataInit();
        System.out.println("=".repeat(80));
        System.out.println("Initializing sample data...");
        System.out.println("=".repeat(80));
        dataInit.initializeAllSampleData();
        System.out.println("=".repeat(80));
        System.out.println();
        
        // Run simulation for 180 days (6 months) to test standing orders
        // System.out.println("\n" + "=".repeat(80));
        // System.out.println("RUNNING SIMULATION");
        // System.out.println("=".repeat(80));
        // BankService bankService = BankService.getInstance();
        // SimulationService simulation = new SimulationService();
        // simulation.setBankService(bankService);
        // simulation.runSimulation(LocalDate.of(2026, 1, 1), 180);
        // System.out.println("=".repeat(80));
        // System.out.println();
        
        Controller controller = new Controller();
        controller.start();
    }
} 