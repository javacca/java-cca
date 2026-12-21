import java.util.*;

// custom exception for low balance
class InsufficientBalanceException extends Exception {
    InsufficientBalanceException(String msg) {
        super(msg);
    }
}

interface Interest {
    double calculateInterest();
}

class Transaction {
    static int count = 100;
    int id;
    String type;
    double amount;
    double balance;

    Transaction(String type, double amount, double balance) {
        count++;
        this.id = count;
        this.type = type;
        this.amount = amount;
        this.balance = balance;
    }

    void show() {
        System.out.println(id + "\t" + type + "\t\t" + amount + "\t\t" + balance);
    }
}

abstract class Account {
    private int accNo;
    private String name;
    protected double balance;
    ArrayList<Transaction> history = new ArrayList<>();

    Account(int accNo, String name, double balance) {
        this.accNo = accNo;
        this.name = name;
        this.balance = balance;
        history.add(new Transaction("Opening", balance, balance));
    }

    int getAccNo() {
        return accNo;
    }

    String getName() {
        return name;
    }

    double getBalance() {
        return balance;
    }

    void deposit(double amt) {
        if (amt <= 0) {
            System.out.println("Invalid amount");
            return;
        }
        balance = balance + amt;
        history.add(new Transaction("Deposit", amt, balance));
        System.out.println("Amount deposited. Balance = " + balance);
    }

    // overloading - deposit with a message
    void deposit(double amt, String msg) {
        balance = balance + amt;
        history.add(new Transaction(msg, amt, balance));
    }

    abstract void withdraw(double amt) throws InsufficientBalanceException;

    abstract String getType();

    void display() {
        System.out.println("Account No : " + accNo);
        System.out.println("Name       : " + name);
        System.out.println("Type       : " + getType());
        System.out.println("Balance    : " + balance);
    }

    void showHistory() {
        System.out.println("ID\tType\t\tAmount\t\tBalance");
        for (Transaction t : history) {
            t.show();
        }
    }
}
class SavingsAccount extends Account implements Interest {
    final double MIN_BAL = 1000;
    double rate = 4.0;

    SavingsAccount(int accNo, String name, double balance) {
        super(accNo, name, balance);
    }

    String getType() {
        return "Savings";
    }

    // savings account must keep minimum balance
    void withdraw(double amt) throws InsufficientBalanceException {
        if (balance - amt < MIN_BAL) {
            throw new InsufficientBalanceException("Minimum balance of 1000 must be maintained");
        }
        balance = balance - amt;
        history.add(new Transaction("Withdraw", amt, balance));
        System.out.println("Amount withdrawn. Balance = " + balance);
    }

    public double calculateInterest() {
        return balance * rate / 100;
    }

    void display() {
        super.display();
        System.out.println("Interest   : " + calculateInterest() + " per year");
    }
}

class CurrentAccount extends Account {
    double overdraft = 10000;

    CurrentAccount(int accNo, String name, double balance) {
        super(accNo, name, balance);
    }

    String getType() {
        return "Current";
    }

    // current account can go negative upto overdraft limit
    void withdraw(double amt) throws InsufficientBalanceException {
        if (balance - amt < -overdraft) {
            throw new InsufficientBalanceException("Overdraft limit crossed");
        }
        balance = balance - amt;
        history.add(new Transaction("Withdraw", amt, balance));
        System.out.println("Amount withdrawn. Balance = " + balance);
    }

    void display() {
        super.display();
        System.out.println("Overdraft  : " + overdraft);
    }
}
void display() {
        super.display();
        System.out.println("Overdraft  : " + overdraft);
    }
}

class Bank {
    ArrayList<Account> accounts = new ArrayList<>();

    void addAccount(Account a) {
        accounts.add(a);
    }

    Account search(int accNo) {
        for (Account a : accounts) {
            if (a.getAccNo() == accNo) {
                return a;
            }
        }
        return null;
    }

    void transfer(int from, int to, double amt) {
        Account a1 = search(from);
        Account a2 = search(to);
        if (a1 == null || a2 == null) {
            System.out.println("Account not found");
            return;
        }
        try {
            a1.withdraw(amt);
            a2.deposit(amt, "Received");
            System.out.println("Transfer successful");
        } catch (InsufficientBalanceException e) {
            System.out.println("Transfer failed: " + e.getMessage());
        }
    }

    void showAll() {
        System.out.println("AccNo\tName\t\tType\t\tBalance");
        for (Account a : accounts) {
            System.out.println(a.getAccNo() + "\t" + a.getName() + "\t\t" + a.getType() + "\t\t" + a.getBalance());
        }
    }
}
