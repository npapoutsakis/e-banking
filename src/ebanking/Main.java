package ebanking;

import ebanking.controllers.Controller;
import ebanking.model.services.SampleDataInit;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) throws Exception {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        
        SampleDataInit dataInit = new SampleDataInit();
        dataInit.initializeAllSampleData();
        
        Controller controller = new Controller();
        controller.start();
    }
}