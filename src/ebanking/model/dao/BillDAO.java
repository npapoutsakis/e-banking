package ebanking.model.dao;

import com.google.gson.*;
import ebanking.model.bill.Bill;
import ebanking.model.bill.BillBuilder;
import ebanking.model.users.Business;
import ebanking.model.users.Person;
import ebanking.model.users.User;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

public class BillDAO implements DAO<Bill, String> {

    private final String FILE_PATH;
    private static BillDAO instance;
    private final Gson gson;
    private List<Bill> bills;

    private BillDAO() {
        this.FILE_PATH = "src/ebanking/data/bills.json";
        this.bills = new ArrayList<>();

        JsonDeserializer<User> userDeserializer = (json, typeOfT, context) -> {
            JsonObject jsonObject = json.getAsJsonObject();

            if (jsonObject.has("firstName"))
                return context.deserialize(jsonObject, Person.class);
            else if (jsonObject.has("businessName"))
                return context.deserialize(jsonObject, Business.class);

            return null;
        };

        JsonDeserializer<Bill> billDeserializer = (json, typeOfT, context) -> {
            JsonObject obj = json.getAsJsonObject();

            String billId = obj.get("billId").getAsString();
            double amount = obj.get("amount").getAsDouble();
            String dueDate = obj.get("dueDate").getAsString();
            Business issuer = context.deserialize(obj.get("issuer"), Business.class);
            String payerUserId;
            if (obj.has("payerUserId")) {
                payerUserId = obj.get("payerUserId").getAsString();
            } else if (obj.has("payerIban")) {
                payerUserId = obj.get("payerIban").getAsString();
            } else {
                payerUserId = "";
            }

            BillBuilder builder = new BillBuilder(billId)
                    .withAmount(amount)
                    .withDueDate(dueDate)
                    .fromBusiness(issuer)
                    .toPerson(payerUserId);
            
            // Load optional attributes if present
            if (obj.has("rfCode")) {
                builder.withRfCode(obj.get("rfCode").getAsString());
            }
            if (obj.has("billNumber")) {
                builder.withBillNumber(obj.get("billNumber").getAsString());
            }
            if (obj.has("issueDate")) {
                builder.withIssueDate(obj.get("issueDate").getAsString());
            }
            
            Bill bill = builder.build();
            if (obj.has("isPaid")) {
                bill.setPaid(obj.get("isPaid").getAsBoolean());
            }
            if (obj.has("isOverdue")) {
                bill.setOverdue(obj.get("isOverdue").getAsBoolean());
            }
            return bill;
        };

        this.gson = new GsonBuilder()
                .registerTypeAdapter(User.class, userDeserializer)
                .registerTypeAdapter(Bill.class, billDeserializer)
                .setPrettyPrinting()
                .create();

        this.load();
    }

    public static BillDAO getInstance() {
        if (instance == null) {
            instance = new BillDAO();
        }
        return instance;
    }

    @Override
    public void load() {
        try {
            FileReader reader = new FileReader(FILE_PATH);
            Bill[] loadedBills = gson.fromJson(reader, Bill[].class);

            if (loadedBills != null) {
                this.bills = new ArrayList<>(List.of(loadedBills));
            } else {
                this.bills = new ArrayList<>();
            }
            reader.close();
//            for (Bill bill : this.bills) {
//                System.out.println(bill.toString());
//            }
        } catch (Exception e) {
            this.bills = new ArrayList<>();
            System.err.println("Could not load Bills from " + FILE_PATH + ". Creating new file." + e.getMessage());
        }
    }

    @Override
    public void save() {
        try {
            FileWriter writer = new FileWriter(FILE_PATH);
            gson.toJson(this.bills, writer);
            writer.flush();
            writer.close();
        }
        catch (Exception e) {
            System.err.println("Could not save Bills to " + FILE_PATH + ": " + e.getMessage());
        }
    }

    @Override
    public void insert(Bill entity) {
        this.bills.add(entity);
    }

    @Override
    public void remove(Bill entity) {
        this.bills.remove(entity);
    }

    @Override
    public Bill getEntity(String billId) {
        for (Bill bill : this.bills) {
            if (bill.getBillId().equals(billId)) {
                return bill;
            }
        }
        return null;
    }

    @Override
    public List<Bill> getEntities() {
        return this.bills;
    }


    public List<Bill> getUnpaidBillsByPayerUserId(String payerUserId) {
        List<Bill> unpaid = new ArrayList<>();
        for (Bill bill : this.bills) {
            if (bill.getPayerUserId().equals(payerUserId) && !bill.isPaid()) {
                unpaid.add(bill);
            }
        }
        return unpaid;
    }
    
    /**
     * Get bills that have been issued (issue date <= current date).
     * Bills with future issue dates are not visible yet.
     * @param currentDate The current system date
     * @return List of issued bills
     */
    public List<Bill> getIssuedBills(String currentDate) {
        List<Bill> issued = new ArrayList<>();
        for (Bill bill : this.bills) {
            String issueDate = bill.getIssueDate();
            if (issueDate != null && issueDate.compareTo(currentDate) <= 0) {
                issued.add(bill);
            }
        }
        return issued;
    }
    
    /**
     * Get unpaid bills for a payer that have been issued.
     * @param payerUserId The user ID of the payer
     * @param currentDate The current system date
     * @return List of unpaid, issued bills
     */
    public List<Bill> getUnpaidIssuedBillsByPayerUserId(String payerUserId, String currentDate) {
        List<Bill> unpaid = new ArrayList<>();
        for (Bill bill : this.bills) {
            String issueDate = bill.getIssueDate();
            if (bill.getPayerUserId().equals(payerUserId) && !bill.isPaid() 
                && issueDate != null && issueDate.compareTo(currentDate) <= 0) {
                unpaid.add(bill);
            }
        }
        return unpaid;
    }
}