
import javax.swing.*;
import java.awt.*;

abstract class Account {
    private double balance;
    private int pin;

    Account(double balance, int pin) {
        this.balance = balance;
        this.pin = pin;
    }

    boolean authenticate(int p) {
        return pin == p;
    }

    double getBalance() {
        return balance;
    }

    void deposit(double amount) {
        if (amount > 0)
            balance += amount;
        else
            throw new IllegalArgumentException("Invalid amount!");
    }

    void withdraw(double amount) {
        if (amount <= 0)
            throw new IllegalArgumentException("Invalid amount!");
        if (amount > balance)
            throw new IllegalArgumentException("Insufficient balance!");
        balance -= amount;
    }

    abstract void displayDetails();
}

class ATMAccount extends Account {
    ATMAccount(double balance, int pin) {
        super(balance, pin);
    }

    @Override
    void displayDetails() {
        JOptionPane.showMessageDialog(null,
            "ATM Account\nBalance: Rs. " + getBalance());
    }
}

public class ATM {
    public static void main(String[] args) {
        ATMAccount account = new ATMAccount(5000, 1234);

        int pin = Integer.parseInt(
            JOptionPane.showInputDialog("Enter your ATM PIN:"));

        if (!account.authenticate(pin)) {
            JOptionPane.showMessageDialog(null, "Invalid PIN!");
            return;
        }

        JFrame frame = new JFrame("ATM Simulation");
        frame.setSize(350, 350);
        frame.setLayout(new GridLayout(5, 1, 10, 10));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel title = new JLabel("WELCOME TO ATM",
            SwingConstants.CENTER);
        frame.add(title);

        JButton balance = new JButton("Check Balance");
        JButton deposit = new JButton("Deposit Money");
        JButton withdraw = new JButton("Withdraw Money");
        JButton exit = new JButton("Exit");

        frame.add(balance);
        frame.add(deposit);
        frame.add(withdraw);
        frame.add(exit);

        balance.addActionListener(e -> account.displayDetails());

        deposit.addActionListener(e -> {
            try {
                double amount = Double.parseDouble(
                    JOptionPane.showInputDialog("Enter deposit amount:"));
                account.deposit(amount);
                JOptionPane.showMessageDialog(frame, "Deposit Successful!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, ex.getMessage());
            }
        });

        withdraw.addActionListener(e -> {
            try {
                double amount = Double.parseDouble(
                    JOptionPane.showInputDialog("Enter withdrawal amount:"));
                account.withdraw(amount);
                JOptionPane.showMessageDialog(frame, "Withdrawal Successful!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(frame, ex.getMessage());
            }
        });

        exit.addActionListener(e -> {
            JOptionPane.showMessageDialog(frame, "Thank you for using ATM!");
            System.exit(0);
        });

        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }
}
