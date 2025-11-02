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
    private final String FILE_PATH = "src/ebanking/data/accounts.json";
    private static AccountDAO instance;
    private List<Account> accounts;
    private final Gson gson;

    private AccountDAO() {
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
            JsonObject ownerObject = accountObject.getAsJsonObject("owner");
            if(ownerObject.has("firstName")) {
                return context.deserialize(accountObject, PersonalAccount.class);
            }
            else if (ownerObject.has("businessName")) {
                return context.deserialize(accountObject, BusinessAccount.class);
            }
            return null;
        };

        this.gson = new GsonBuilder()
                .registerTypeAdapter(Account.class, accountDeserializer)
                .registerTypeAdapter(User.class, userDeserializer)
                .setPrettyPrinting()
                .create();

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
