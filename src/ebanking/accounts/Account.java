package ebanking.accounts;

public abstract class Account {
    protected String name;
    protected String accountId;
    protected double balance;

    public Account(String name, String accountId, double balance) {
        this.name = name;
        this.accountId = accountId;
        this.balance = balance;
    }
}
