package ebanking.model.dao;

import com.google.gson.*;
import ebanking.model.orders.StandingOrder;
import ebanking.model.users.Business;
import ebanking.model.users.Person;
import ebanking.model.users.User;

import java.io.FileReader;
import java.io.FileWriter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class StandingOrderDAO implements DAO<StandingOrder, String> {

    private final String FILE_PATH;
    private static StandingOrderDAO instance;
    private final Gson gson;
    private List<StandingOrder> standingOrders;

    // Private Constructor (Singleton)
    private StandingOrderDAO() {
        this.FILE_PATH = DataPathHelper.getDataPath("standingOrders.json");
        this.standingOrders = new ArrayList<>();

        // --- User Deserializer ---
        JsonDeserializer<User> userDeserializer = (json, typeOfT, context) -> {
            JsonObject jsonObject = json.getAsJsonObject();
            if (jsonObject.has("firstName")) {
                return context.deserialize(jsonObject, Person.class);
            } else if (jsonObject.has("businessName")) {
                return context.deserialize(jsonObject, Business.class);
            }
            return null;
        };

        // --- Gson Builder ---
        this.gson = new GsonBuilder()
                // LocalDate serialization
                .registerTypeAdapter(LocalDate.class, (JsonDeserializer<LocalDate>) (json, type, context) ->
                        LocalDate.parse(json.getAsString()))
                .registerTypeAdapter(LocalDate.class, (JsonSerializer<LocalDate>) (src, type, context) ->
                        new JsonPrimitive(src.toString()))
                // User deserializer
                .registerTypeAdapter(User.class, userDeserializer)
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