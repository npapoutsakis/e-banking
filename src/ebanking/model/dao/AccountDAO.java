package ebanking.model.dao;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonObject;
import ebanking.model.accounts.Account;
import ebanking.model.accounts.BusinessAccount;
import ebanking.model.accounts.PersonalAccount;
import ebanking.model.users.Business;
import ebanking.model.users.Person;
import ebanking.model.users.User;

import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO implements DAO<Account, String> {
    private final String FILE_PATH;
    private static AccountDAO instance;
    private List<Account> accounts;
    private final Gson gson;

    private AccountDAO() {
        this.FILE_PATH = "src/ebanking/data/accounts.json";
        this.accounts = new ArrayList<>();

        JsonDeserializer<User> userDeserializer = (json, typeOfT, context) -> {
            JsonObject jsonObject = json.getAsJsonObject();
            if(jsonObject.has("firstName") || jsonObject.has("lastName")) {
                return context.deserialize(jsonObject, Person.class);
            }
            else if (jsonObject.has("businessName")) {
                return context.deserialize(jsonObject, Business.class);
            }
            return null;
        };

        JsonDeserializer<Account> accountDeserializer = (json, typeOfT, context) -> {
            JsonObject accountObject = json.getAsJsonObject();
            
            // Handle both old format (owner) and new format (owners array)
            if (accountObject.has("owners") && accountObject.get("owners").isJsonArray()) {
                // New format with owners array
                JsonObject firstOwner = accountObject.getAsJsonArray("owners").get(0).getAsJsonObject();
                if(firstOwner.has("firstName")) {
                    return context.deserialize(accountObject, PersonalAccount.class);
                }
                else if (firstOwner.has("businessName")) {
                    return context.deserialize(accountObject, BusinessAccount.class);
                }
            } else if (accountObject.has("owner")) {
                // Old format with single owner - convert to new format
                JsonObject ownerObject = accountObject.getAsJsonObject("owner");
                
                // Create owners array from single owner for backward compatibility
                accountObject.add("owners", new com.google.gson.JsonArray());
                accountObject.getAsJsonArray("owners").add(ownerObject);
                accountObject.remove("owner");
                
                if(ownerObject.has("firstName")) {
                    return context.deserialize(accountObject, PersonalAccount.class);
                }
                else if (ownerObject.has("businessName")) {
                    return context.deserialize(accountObject, BusinessAccount.class);
                }
            }
            return null;
        };
        
        // Backward compatibility for Statement - handle old format without time field
        JsonDeserializer<ebanking.model.statement.Statement> statementDeserializer = (json, typeOfT, context) -> {
            JsonObject obj = json.getAsJsonObject();
            String date = obj.get("date").getAsString();
            String time = obj.has("time") ? obj.get("time").getAsString() : "00:00:00"; // Default time for old data
            String description = obj.get("description").getAsString();
            double amount = obj.get("amount").getAsDouble();
            double balanceAfter = obj.get("balanceAfter").getAsDouble();
            return new ebanking.model.statement.Statement(date, time, description, amount, balanceAfter);
        };

        this.gson = new GsonBuilder()
            .registerTypeAdapter(Account.class, accountDeserializer)
            .registerTypeAdapter(User.class, userDeserializer)
            .registerTypeAdapter(ebanking.model.statement.Statement.class, statementDeserializer)
            .setPrettyPrinting()
            .create();

        // load accounts
        this.load();
    }


    public static AccountDAO getInstance() {
        if (instance == null) {
            instance = new AccountDAO();
        }
        return instance;
    }

    @Override
    public void load() {
        try {
            FileReader reader = new FileReader(FILE_PATH);
            Account[] accounts = gson.fromJson(reader, Account[].class);
            if (accounts == null)
                this.accounts = new ArrayList<>();
            else
                this.accounts = new ArrayList<>(List.of(accounts));
            reader.close();
//            for(Account account : this.accounts) {
//                System.out.println(account.toString());
//            }
        }
        catch (Exception e) {
            this.accounts = new ArrayList<>();
            System.err.println("Error loading accounts");
        }
    }

    @Override
    public void save() {
        FileWriter writer;
        try {
            writer = new FileWriter(FILE_PATH);
            gson.toJson(this.accounts, writer);
            writer.flush();
            writer.close();
        }
        catch (Exception e) {
            System.err.println("Error saving accounts");
        }
    }

    @Override
    public void insert(Account entity) {
        this.accounts.add(entity);
    }

    @Override
    public void remove(Account entity) {
        this.accounts.remove(entity);
    }

    @Override
    public Account getEntity(String key) {
        for (Account account : this.accounts) {
            if (account.getAccountNumber().equals(key)) {
                return account;
            }
        }
        return null;
    }

    @Override
    public List<Account> getEntities() {
        return this.accounts;
    }

}
