package ebanking.view.gui;

import ebanking.model.accounts.Account;
import javax.swing.*;
import java.awt.*;

/**
 * Βοηθητική κλάση που λέει στο JList *πώς* να "ζωγραφίσει"
 * ένα αντικείμενο Account.
 */
public class AccountListRenderer extends DefaultListCellRenderer {
    @Override
    public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
        Component renderer = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
        if (value instanceof Account) {
            Account acc = (Account) value;
            String displayText = String.format("<html><b>%s</b><br/>  Υπόλοιπο: %.2f EUR</html>",
                    acc.getAccountNumber(), acc.getBalance());
            setText(displayText);
            setIcon(UIManager.getIcon("Tree.leafIcon"));
        }
        return renderer;
    }
}