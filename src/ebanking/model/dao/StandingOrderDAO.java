package ebanking.model.dao;

import com.google.gson.*;
import ebanking.model.accounts.Account;
import ebanking.model.accounts.BusinessAccount;
import ebanking.model.accounts.PersonalAccount;
import ebanking.model.bill.Bill;
import ebanking.model.bill.BillBuilder;
import ebanking.model.orders.StandingOrder;
import ebanking.model.transactions.*; // Import όλες τις συναλλαγές
import ebanking.model.users.Business;
import ebanking.model.users.Person;
import ebanking.model.users.User;

import java.io.FileReader;
import java.io.FileWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class StandingOrderDAO implements DAO<StandingOrder, String> {

    private final String FILE_PATH = "src/ebanking/data/standingOrders.json";
    private static StandingOrderDAO instance;
    private final Gson gson;
    private List<StandingOrder> standingOrders;

    // Private Constructor (Singleton)
    private StandingOrderDAO() {
        this.standingOrders = new ArrayList<>();

        // --- 1. Deserializer για User (Το ξέρουμε) ---
        JsonDeserializer<User> userDeserializer = (json, typeOfT, context) -> {
            JsonObject jsonObject = json.getAsJsonObject();
            if (jsonObject.has("firstName")) {
                return context.deserialize(jsonObject, Person.class);
            } else if (jsonObject.has("businessName")) {
                return context.deserialize(jsonObject, Business.class);
            }
            return null;
        };

        // --- 2. Deserializer για Account (Το ξέρουμε) ---
        JsonDeserializer<Account> accountDeserializer = (json, typeOfT, context) -> {
            JsonObject jsonObject = json.getAsJsonObject();
            JsonObject ownerObject = jsonObject.getAsJsonObject("owner");
            if (ownerObject == null) return null;
            if (ownerObject.has("firstName")) {
                return context.deserialize(jsonObject, PersonalAccount.class);
            } else if (ownerObject.has("businessName")) {
                return context.deserialize(jsonObject, BusinessAccount.class);
            }
            return null;
        };

        // --- 3. Deserializer για Bill (Το ξέρουμε) ---
        JsonDeserializer<Bill> billDeserializer = (json, typeOfT, context) -> {
            JsonObject obj = json.getAsJsonObject();
            String billId = obj.get("billId").getAsString();
            double amount = obj.get("amount").getAsDouble();
            String dueDate = obj.get("dueDate").getAsString();
            Business issuer = context.deserialize(obj.get("issuer"), Business.class);
            String payerIban = obj.get("payerIban").getAsString();

            Bill bill = new BillBuilder(billId)
                    .withAmount(amount)
                    .withDueDate(dueDate)
                    .fromBusiness(issuer)
                    .toPerson(payerIban)
                    .build();
            bill.setIsPaid(obj.get("isPaid").getAsBoolean());
            return bill;
        };

        // --- 4. Deserializer για Transaction (ΔΙΟΡΘΩΜΕΝΗ ΛΟΓΙΚΗ) ---
        JsonDeserializer<Transaction> transactionDeserializer = (json, typeOfT, context) -> {
            JsonObject jsonObject = json.getAsJsonObject();

            // "Μαντεύουμε" τον τύπο της συναλλαγής
            // με βάση τα πεδία, από το ΠΙΟ ΕΙΔΙΚΟ στο ΠΙΟ ΓΕΝΙΚΟ

            // 1. Είναι Payment; (Μόνο αυτό έχει "bill")
            if (jsonObject.has("bill")) {
                return context.deserialize(jsonObject, Payment.class);
            }

            // 2. Είναι InterBankTransfer; (Μόνο αυτό έχει "gateway")
            else if (jsonObject.has("gateway")) {
                // Το GSON θα βάλει "null" στο gateway (επειδή είναι interface)
                // Πρέπει να το φτιάξουμε εμείς.
                InterBankTransfer tx = context.deserialize(jsonObject, InterBankTransfer.class);

                // Διαβάζουμε το IBAN από το JSON για να αποφασίσουμε
                String iban = jsonObject.get("externalIban").getAsString();
                if (iban.startsWith("GR")) {
                    tx.setGateway(new SepaTransfer());
                } else {
                    tx.setGateway(new SwiftTransfer());
                }
                return tx;
            }

            // 3. Είναι SimpleTransfer; (Έχει "destination")
            else if (jsonObject.has("destination")) {
                return context.deserialize(jsonObject, SimpleTransfer.class);
            }

            // 4. Είναι Deposit; (Έχει "target")
            else if (jsonObject.has("target")) {
                return context.deserialize(jsonObject, Deposit.class);
            }

            // 5. Είναι Withdrawal; (Έχει "source" αλλά ΚΑΝΕΝΑ από τα παραπάνω)
            else if (jsonObject.has("source")) {
                return context.deserialize(jsonObject, Withdrawal.class);
            }

            System.err.println("Could not deserialize Transaction: Unknown type");
            return null;
        };

        // --- 5. Ρύθμιση του "Super" GsonBuilder ---
        this.gson = new GsonBuilder()
                // Για να διαβάζει το LocalDate της StandingOrder
                .registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (json, type, context) ->
                        LocalDate.parse(json.getAsString()))
                .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (src, type, context) ->
                        new JsonPrimitive(src.toString()))
                // Όλοι οι custom deserializers μας
                .registerTypeAdapter(User.class, userDeserializer)
                .registerTypeAdapter(Account.class, accountDeserializer)
                .registerTypeAdapter(Bill.class, billDeserializer)
                // Δεν χρειαζόμαστε adapter για το Gateway, το χειρίζεται ο adapter του Transaction
                .registerTypeAdapter(Transaction.class, transactionDeserializer)
                .setPrettyPrinting()
                .create();

        this.load();
    }

    public static StandingOrderDAO getInstance() {
        if (instance == null) {
            instance = new StandingOrderDAO();
        }
        return instance;
    }


    @Override
    public void load() {
        try {
            FileReader reader = new FileReader(FILE_PATH);
            StandingOrder[] loadedOrders = gson.fromJson(reader, StandingOrder[].class);
            if (loadedOrders != null) {
                this.standingOrders = new ArrayList<>(List.of(loadedOrders));
            } else {
                this.standingOrders = new ArrayList<>();
            }
            reader.close();
        }
        catch (Exception e) {
            this.standingOrders = new ArrayList<>();
            System.err.println("Could not load Standing Orders from " + FILE_PATH + ". Creating new file." + e.getMessage());
        }
    }

    @Override
    public void save() {
        try {
            FileWriter writer = new FileWriter(FILE_PATH);
            gson.toJson(this.standingOrders, writer);
            writer.flush();
            writer.close();
        } catch (Exception e) {
            System.err.println("Could not save Standing Orders to " + FILE_PATH + ": " + e.getMessage());
        }
    }

    @Override
    public void insert(StandingOrder entity) {
        this.standingOrders.add(entity);
    }

    @Override
    public void remove(StandingOrder entity) {
        this.standingOrders.remove(entity);
    }

    @Override
    public StandingOrder getEntity(String orderId) {
        for (StandingOrder order : this.standingOrders) {
            if (order.getOrderId().equals(orderId)) {
                return order;
            }
        }
        return null;
    }

    @Override
    public List<StandingOrder> getEntities() {
        return this.standingOrders;
    }
}