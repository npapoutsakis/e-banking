package ebanking;

import ebanking.controllers.Controller;
import ebanking.model.services.SampleDataInit;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) throws Exception {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        
        // run only the first time to initialize sample data
        // comment out after first run
//        SampleDataInit dataInit = new SampleDataInit();
//        dataInit.setup();
        
        Controller controller = new Controller();
        controller.start();
    }
}