package ebanking.model.dao;

import ebanking.model.users.Admin;
import ebanking.model.users.Business;
import ebanking.model.users.Person;
import ebanking.model.users.User;
import com.google.gson.*;
import java.io.FileReader;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.List;

// Singleton DAO class for User entities
public class UserDAO implements DAO<User, String> {
    private final String FILE_PATH;
    private static UserDAO instance;
    private final Gson gson;
    private List<User> users;

    private UserDAO() {
        this.FILE_PATH = "src/ebanking/data/users.json";
        this.users = new ArrayList<>();

        JsonDeserializer<User> deserializer = (json, typeOfT, context) -> {
            JsonObject jsonObject = json.getAsJsonObject();
            String userType = jsonObject.get("userType").getAsString();
            String userId = jsonObject.get("userId").getAsString();
            String username = jsonObject.get("username").getAsString();
            String password = jsonObject.get("password").getAsString();
            String afm = jsonObject.get("afm").getAsString();

            // determine type and create object
            if (userType.equals("ADMIN")) {
                Admin admin = new Admin(userId, username, password, afm);
                if (jsonObject.has("systemDate")) {
                    admin.setSystemDate(jsonObject.get("systemDate").getAsString());
                }
                return admin;
            } 
            else if (userType.equals("PERSON")) {
                String firstName = jsonObject.get("firstName").getAsString();
                String lastName = jsonObject.get("lastName").getAsString();
                return new Person(userId, username, password, afm, firstName, lastName);
            } 
            else if (userType.equals("BUSINESS")) {
                String businessName = jsonObject.get("businessName").getAsString();
                return new Business(userId, username, password, afm, businessName);
            }

            return null;
        };

        this.gson = new GsonBuilder()
                .registerTypeAdapter(User.class, deserializer)
                .setPrettyPrinting()
                .create();

        // load whole batch
        this.load();
    }

    // Singleton getInstance
    public static UserDAO getInstance() {
        if (instance == null) {
            instance = new UserDAO();
        }
        return instance;
    }


    // Load users from JSON file all at first, loading occurs only once at the start of the program
    @Override
    public void load() {
        FileReader reader;
        try {
            reader = new FileReader(FILE_PATH);
            User[] users = gson.fromJson(reader, User[].class);
            this.users = new ArrayList<>(List.of(users));
            reader.close();
//            for (User user : this.users) {
//               System.out.println(user.toString());
//            }
        }
        catch (Exception e) {
            // empty list
            this.users = new ArrayList<>();
            System.err.println("Could not load Users");
        }
    }

    // Save this.users to JSON file all at once, saving occurs only once at the end of the program
    @Override
    public void save() {
        FileWriter writer;
        try {
            writer = new FileWriter(FILE_PATH);
            gson.toJson(this.users, writer);
            writer.flush();
            writer.close();
        }
        catch (Exception e) {
            System.err.println("Could not save Users");
        }
    }

    @Override
    public void insert(User entity) {
        this.users.add(entity);
    }

    @Override
    public void remove(User entity) {
        this.users.remove(entity);
    }

    @Override
    public User getEntity(String id) {
        for (User user : this.users) {
            if (user.getUserId().equals(id)) {
                return user;
            }
        }
        return null;
    }

    @Override
    public List<User> getEntities() {
        return this.users;
    }

}
