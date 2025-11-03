package ebanking.view.gui;

import ebanking.model.bill.Bill;
import javax.swing.*;
import java.awt.*;

/**
 * Βοηθητική κλάση που λέει στο JList *πώς* να "ζωγραφίσει"
 * ένα αντικείμενο Bill.
 */
public class BillListRenderer extends DefaultListCellRenderer {
    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
        Component renderer = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        if (value instanceof Bill) {
            Bill bill = (Bill) value;
            String displayText = String.format("<html><b>%.2f EUR</b> (Λήξη: %s)<br/>  <i>Από: %s</i></html>",
                    bill.getAmount(), bill.getDueDate(), bill.getIssuer().getBusinessName());
            setText(displayText);
            setIcon(UIManager.getIcon("FileView.hardDriveIcon"));
        }
        return renderer;
    }
}