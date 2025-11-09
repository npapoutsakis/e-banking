package ebanking.model.statement;

public class Statement {
    private final String date;
    private final String time;
    private final String description;
    private final double amount;
    private final double balanceAfter;

    public Statement(String date, String time, String description, double amount, double balanceAfter) {
        this.date = date;
        this.time = time;
        this.description = description;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
    }

    // Getters
    public String getDate() {
        return this.date;
    }
    
    public String getTime() {
        return this.time;
    }
    
    public String getDateTime() {
        return this.date + " " + this.time;
    }

    public String getDescription() {
        return this.description;
    }

    public double getAmount() {
        return this.amount;
    }

    public double getBalanceAfter() {
        return this.balanceAfter;
    }

    @Override
    public String toString() {
        return "Statement{" +
                "date='" + date + '\'' +
                ", time='" + time + '\'' +
                ", description='" + description + '\'' +
                ", amount=" + amount +
                ", balanceAfter=" + balanceAfter +
                '}';
    }
}

