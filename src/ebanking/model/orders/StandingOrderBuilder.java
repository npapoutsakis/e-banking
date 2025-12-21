package ebanking.model.orders;

import ebanking.model.enums.OrderType;
import ebanking.model.users.User;
import java.time.LocalDate;

public class StandingOrderBuilder {
    // Required fields
    public String orderId;
    public OrderType orderType;
    public User owner;
    public String sourceAccountNumber;
    public LocalDate startDate;
    public String rfCode = null;
    public String friendlyName = "Standing Order";
    public String destinationIdentifier = null;
    public double amount = 0.0;
    public double maxAmount = 0.0;
    public String description = "";
    public int frequencyInMonths = 1;
    public int executionDay = 1;
    public LocalDate endDate = null;
    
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
        return new StandingOrder(this);
    }
}
