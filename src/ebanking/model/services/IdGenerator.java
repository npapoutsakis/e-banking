package ebanking.model.services;

import ebanking.model.accounts.Account;
import ebanking.model.bill.Bill;
import ebanking.model.dao.AccountDAO;
import ebanking.model.dao.BillDAO;
import ebanking.model.dao.StandingOrderDAO;
import ebanking.model.dao.UserDAO;
import ebanking.model.orders.StandingOrder;
import ebanking.model.users.User;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class IdGenerator {

    private static IdGenerator instance;
    private int lastUserId = 1000;
    private int lastBillId = 0;
    private int lastOrderId = 0;
    private long lastAccountNumber = 0L;

    private IdGenerator() {
        try {
            for (User user : UserDAO.getInstance().getEntities()) {
                int id = Integer.parseInt(user.getUserId());
                if (id > lastUserId) {
                    lastUserId = id;
                }
            }
        } 
        catch (Exception e) {
            System.err.println("No numeric User IDs found to scan.");
        }

        Pattern numberPattern = Pattern.compile("(\\d+)");
        try {
            for (Bill bill : BillDAO.getInstance().getEntities()) {
                Matcher m = numberPattern.matcher(bill.getBillId());
                if (m.find()) {
                    int id = Integer.parseInt(m.group(0));
                    if (id > lastBillId)
                        lastBillId = id;
                }
            }
        } 
        catch (Exception e) {
            System.err.println("No numeric Bill IDs found to scan.");
        }

        try {
            for (StandingOrder order : StandingOrderDAO.getInstance().getEntities()) {
                Matcher m = numberPattern.matcher(order.getOrderId());
                if (m.find()) {
                    int id = Integer.parseInt(m.group(0));
                    if (id > lastOrderId) lastOrderId = id;
                }
            }
        }
        catch (Exception e) {
            System.err.println("No numeric Order IDs found to scan.");
        }

        try {
            for (Account acc : AccountDAO.getInstance().getEntities()) {
                Matcher m = numberPattern.matcher(acc.getAccountNumber());
                if (m.find()) {
                    long id = Long.parseLong(m.group(0));
                    if (id > lastAccountNumber) {
                        lastAccountNumber = id;
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("No numeric Account Numbers found to scan.");
        }
    }

    public static IdGenerator getInstance() {
        if (instance == null) {
            instance = new IdGenerator();
        }
        return instance;
    }

    public void resetIDs() {
        lastUserId = 1000;
        lastBillId = 0;
        lastOrderId = 0;
        lastAccountNumber = 0L;
    }

    public String generateUserID() {
        lastUserId++;
        return String.valueOf(lastUserId);
    }

    public String generateBillID() {
        lastBillId++;
        return String.format("bill-%03d", lastBillId);
    }

    public String generateOrderID() {
        lastOrderId++;
        return String.format("so-%03d", lastOrderId);
    }

    public String generateAccountID() {
        lastAccountNumber++;
        return "GR" + String.format("%020d", lastAccountNumber);
    }
    
    // Keep old methods for backward compatibility
    // updated after lookign at the sampledata
    public String generatePersonalAccountID() {
        return generateAccountID();
    }

    public String generateBusinessAccountID() {
        return generateAccountID();
    }
}