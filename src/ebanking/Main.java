package ebanking;

import ebanking.controllers.Controller;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) throws Exception {
        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        Controller controller = new Controller();
        controller.start();
    }
} 