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

public class banking {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Bank bank = new Bank();
        int nextAccNo = 1001;
        int ch;

        do {
            System.out.println("\n----- BANK MENU -----");
            System.out.println("1. Create Account");
            System.out.println("2. Deposit");
            System.out.println("3. Withdraw");
            System.out.println("4. Transfer");
            System.out.println("5. Display Account");
            System.out.println("6. Transaction History");
            System.out.println("7. Show All Accounts");
            System.out.println("8. Exit");
            System.out.print("Enter choice: ");
            ch = sc.nextInt();

            switch (ch) {
                case 1:
                    System.out.print("Enter name: ");
                    sc.nextLine();
                    String name = sc.nextLine();
                    System.out.print("1.Savings  2.Current : ");
                    int type = sc.nextInt();
                    System.out.print("Enter initial amount: ");
                    double amt = sc.nextDouble();

                    Account acc;   // parent reference
                    if (type == 1) {
                        if (amt < 1000) {
                            System.out.println("Minimum 1000 needed for savings account");
                            break;
                        }
                        acc = new SavingsAccount(nextAccNo, name, amt);
                    } else {
                        acc = new CurrentAccount(nextAccNo, name, amt);
                    }
                    bank.addAccount(acc);
                    System.out.println("Account created. Your account number is " + nextAccNo);
                    nextAccNo++;
                    break;

                case 2:
                    System.out.print("Enter account number: ");
                    Account a = bank.search(sc.nextInt());
                    if (a == null) {
                        System.out.println("Account not found");
                        break;
                    }
                    System.out.print("Enter amount: ");
                    a.deposit(sc.nextDouble());
                    break;

                case 3:
                    System.out.print("Enter account number: ");
                    Account b = bank.search(sc.nextInt());
                    if (b == null) {
                        System.out.println("Account not found");
                        break;
                    }
                    System.out.print("Enter amount: ");
                    double w = sc.nextDouble();
                    try {
                        b.withdraw(w);   // calls savings or current withdraw (runtime polymorphism)
                    } catch (InsufficientBalanceException e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;

                case 4:
                    System.out.print("From account: ");
                    int from = sc.nextInt();
                    System.out.print("To account: ");
                    int to = sc.nextInt();
                    System.out.print("Amount: ");
                    double t = sc.nextDouble();
                    bank.transfer(from, to, t);
                    break;

                case 5:
                    System.out.print("Enter account number: ");
                    Account d = bank.search(sc.nextInt());
                    if (d != null)
                        d.display();
                    else
                        System.out.println("Account not found");
                    break;

                case 6:
                    System.out.print("Enter account number: ");
                    Account h = bank.search(sc.nextInt());
                    if (h != null)
                        h.showHistory();
                    else
                        System.out.println("Account not found");
                    break;

                case 7:
                    bank.showAll();
                    break;

                case 8:
                    System.out.println("Thank you!");
                    break;

                default:
                    System.out.println("Wrong choice");
            }
        } while (ch != 8);

        sc.close();
    }
}

