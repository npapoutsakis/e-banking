package ebanking.model.dao;

import com.google.gson.*;
import ebanking.model.enums.OrderType;
import ebanking.model.orders.StandingOrder;
import ebanking.model.orders.StandingOrderBuilder;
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
        this.FILE_PATH = "src/ebanking/data/standingOrders.json";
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

        // --- StandingOrder Deserializer ---
        JsonDeserializer<StandingOrder> orderDeserializer = (json, typeOfT, context) -> {
            JsonObject obj = json.getAsJsonObject();

            String orderId = (obj.has("orderId") && !obj.get("orderId").isJsonNull()) ? obj.get("orderId").getAsString() : null;
            String friendlyName = (obj.has("friendlyName") && !obj.get("friendlyName").isJsonNull()) ? obj.get("friendlyName").getAsString() : null;
            OrderType orderType = (obj.has("orderType") && !obj.get("orderType").isJsonNull()) ? OrderType.valueOf(obj.get("orderType").getAsString()) : null;
            User owner = (obj.has("owner") && !obj.get("owner").isJsonNull()) ? context.deserialize(obj.get("owner"), User.class) : null;
            String sourceAccountNumber = (obj.has("sourceAccountNumber") && !obj.get("sourceAccountNumber").isJsonNull()) ? obj.get("sourceAccountNumber").getAsString() : null;
            String destinationIdentifier = (obj.has("destinationIdentifier") && !obj.get("destinationIdentifier").isJsonNull()) ? obj.get("destinationIdentifier").getAsString() : null;
            double amount = (obj.has("amount") && !obj.get("amount").isJsonNull()) ? obj.get("amount").getAsDouble() : 0.0;
            String description = (obj.has("description") && !obj.get("description").isJsonNull()) ? obj.get("description").getAsString() : null;
            LocalDate startDate = (obj.has("startDate") && !obj.get("startDate").isJsonNull()) ? LocalDate.parse(obj.get("startDate").getAsString()) : null;
            int frequencyInMonths = (obj.has("frequencyInMonths") && !obj.get("frequencyInMonths").isJsonNull()) ? obj.get("frequencyInMonths").getAsInt() : 0;
            int executionDay = (obj.has("executionDay") && !obj.get("executionDay").isJsonNull()) ? obj.get("executionDay").getAsInt() : 1;
            LocalDate endDate = (obj.has("endDate") && !obj.get("endDate").isJsonNull())
                    ? LocalDate.parse(obj.get("endDate").getAsString())
                    : null;

            // Build using builder pattern
            StandingOrderBuilder builder = new StandingOrderBuilder(orderId)
                    .withOrderType(orderType)
                    .ownedBy(owner)
                    .fromAccount(sourceAccountNumber)
                    .startingOn(startDate)
                    .withFriendlyName(friendlyName)
                    .toDestination(destinationIdentifier)
                    .withAmount(amount)
                    .withDescription(description)
                    .everyMonths(frequencyInMonths)
                    .onDayOfMonth(executionDay)
                    .endingOn(endDate);

            // Add optional fields if present
            if (obj.has("rfCode") && !obj.get("rfCode").isJsonNull()) {
                builder.withRfCode(obj.get("rfCode").getAsString());
            }
            if (obj.has("maxAmount") && !obj.get("maxAmount").isJsonNull()) {
                builder.withMaxAmount(obj.get("maxAmount").getAsDouble());
            }

            StandingOrder order = builder.build();

            // Override calculated fields with saved state if present
            try {
                if (obj.has("nextExecutionDate") && !obj.get("nextExecutionDate").isJsonNull()) {
                    java.lang.reflect.Field nextExecField = StandingOrder.class.getDeclaredField("nextExecutionDate");
                    nextExecField.setAccessible(true);
                    nextExecField.set(order, LocalDate.parse(obj.get("nextExecutionDate").getAsString()));
                }

                if (obj.has("lastExecutionDate") && !obj.get("lastExecutionDate").isJsonNull()) {
                    java.lang.reflect.Field lastExecField = StandingOrder.class.getDeclaredField("lastExecutionDate");
                    lastExecField.setAccessible(true);
                    lastExecField.set(order, LocalDate.parse(obj.get("lastExecutionDate").getAsString()));
                }

                if (obj.has("isActive") && !obj.get("isActive").isJsonNull()) {
                    java.lang.reflect.Field activeField = StandingOrder.class.getDeclaredField("isActive");
                    activeField.setAccessible(true);
                    activeField.set(order, obj.get("isActive").getAsBoolean());
                }
            } catch (NoSuchFieldException | IllegalAccessException e) {
                System.err.println("Error setting standing order fields via reflection: " + e.getMessage());
            }

            return order;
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
                // StandingOrder deserializer
                .registerTypeAdapter(StandingOrder.class, orderDeserializer)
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
//            for (StandingOrder order : this.standingOrders) {
//                System.out.println(order.toString());
//            }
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