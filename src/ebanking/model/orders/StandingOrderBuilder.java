package ebanking.model.orders;

import ebanking.model.enums.OrderType;
import ebanking.model.users.User;
import java.time.LocalDate;


public class StandingOrderBuilder {
    // Required fields
    private String orderId;
    private OrderType orderType;
    private User owner;
    private String sourceAccountNumber;
    private LocalDate startDate;
    
    // Optional fields with defaults
    private String rfCode = null;
    private String friendlyName = "Standing Order";
    private String destinationIdentifier = null;
    private double amount = 0.0;
    private double maxAmount = 0.0;
    private String description = "";
    private int frequencyInMonths = 1;
    private int executionDay = 1;
    private LocalDate endDate = null;
    
    public StandingOrderBuilder(String orderId) {
        this.orderId = orderId;
    }
    
    // Required fields setters
    public StandingOrderBuilder withOrderType(OrderType orderType) {
        this.orderType = orderType;
        return this;
    }
    
    public StandingOrderBuilder ownedBy(User owner) {
        this.owner = owner;
        return this;
    }
    
    public StandingOrderBuilder fromAccount(String sourceAccountNumber) {
        this.sourceAccountNumber = sourceAccountNumber;
        return this;
    }
    
    public StandingOrderBuilder startingOn(LocalDate startDate) {
        this.startDate = startDate;
        return this;
    }
    
    // Optional fields setters
    public StandingOrderBuilder withRfCode(String rfCode) {
        this.rfCode = rfCode;
        return this;
    }
    
    public StandingOrderBuilder withFriendlyName(String friendlyName) {
        this.friendlyName = friendlyName;
        return this;
    }
    
    public StandingOrderBuilder toDestination(String destinationIdentifier) {
        this.destinationIdentifier = destinationIdentifier;
        return this;
    }
    
    public StandingOrderBuilder withAmount(double amount) {
        this.amount = amount;
        return this;
    }
    
    public StandingOrderBuilder withMaxAmount(double maxAmount) {
        this.maxAmount = maxAmount;
        return this;
    }
    
    public StandingOrderBuilder withDescription(String description) {
        this.description = description;
        return this;
    }
    
    public StandingOrderBuilder everyMonths(int frequencyInMonths) {
        this.frequencyInMonths = frequencyInMonths;
        return this;
    }
    
    public StandingOrderBuilder onDayOfMonth(int executionDay) {
        this.executionDay = executionDay;
        return this;
    }
    
    public StandingOrderBuilder endingOn(LocalDate endDate) {
        this.endDate = endDate;
        return this;
    }
    
    // Convenience methods for common patterns
    public StandingOrderBuilder monthly() {
        this.frequencyInMonths = 1;
        return this;
    }
    
    public StandingOrderBuilder bimonthly() {
        this.frequencyInMonths = 2;
        return this;
    }
    
    public StandingOrderBuilder quarterly() {
        this.frequencyInMonths = 3;
        return this;
    }
    
    // Build method
    public StandingOrder build() {
        // Validation
        if (orderId == null || orderId.trim().isEmpty()) {
            throw new IllegalStateException("Order ID is required");
        }
        if (orderType == null) {
            throw new IllegalStateException("Order type is required");
        }
        if (owner == null) {
            throw new IllegalStateException("Owner is required");
        }
        if (sourceAccountNumber == null || sourceAccountNumber.trim().isEmpty()) {
            throw new IllegalStateException("Source account is required");
        }
        if (startDate == null) {
            throw new IllegalStateException("Start date is required");
        }
        
        // Type-specific validation
        switch (orderType) {
            case SIMPLE_TRANSFER:
            case INTERBANK_TRANSFER:
                if (destinationIdentifier == null || destinationIdentifier.trim().isEmpty()) {
                    throw new IllegalStateException("Destination is required for transfers");
                }
                if (amount <= 0) {
                    throw new IllegalStateException("Amount must be positive for transfers");
                }
                break;
            case BILL_PAYMENT:
                if (rfCode == null || rfCode.trim().isEmpty()) {
                    throw new IllegalStateException("RF Code is required for bill payments");
                }
                if (maxAmount <= 0) {
                    throw new IllegalStateException("Max amount must be positive for bill payments");
                }
                break;
        }
        
        // Create the appropriate StandingOrder based on type
        if (orderType == OrderType.BILL_PAYMENT) {
            return new StandingOrder(
                orderId, 
                rfCode, 
                friendlyName, 
                orderType, 
                owner,
                sourceAccountNumber, 
                destinationIdentifier,
                amount, 
                maxAmount, 
                description,
                startDate, 
                frequencyInMonths, 
                executionDay, 
                endDate
            );
        } else {
            return new StandingOrder(
                orderId, 
                friendlyName, 
                orderType, 
                owner,
                sourceAccountNumber, 
                destinationIdentifier,
                amount, 
                description,
                startDate, 
                frequencyInMonths, 
                executionDay, 
                endDate
            );
        }
    }
}
