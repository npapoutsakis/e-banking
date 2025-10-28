package ebanking.model.statement;

public class Statement {

    // immutable fields
    private final String date;
    private final String description;
    private final double amount;
    private final double balanceAfter;

    public Statement(String date, String description, double amount, double balanceAfter) {
        this.date = date;
        this.description = description;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
    }

    // Getters
    public String getDate() {
        return this.date;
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
                ", description='" + description + '\'' +
                ", amount=" + amount +
                ", balanceAfter=" + balanceAfter +
                '}';
    }
}

