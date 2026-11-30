import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;

/**
 * Database-connected Swing application.
 * Run this class for the complete MySQL-backed ATM application.
 * The original ATM.java remains unchanged and can still be run separately.
 */
public class ATMApplication extends JFrame {
    private final ATMRepository repository = new ATMRepository();
    private String loggedInAccount;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);

    private final Color navy = new Color(20, 35, 65);
    private final Color blue = new Color(35, 105, 190);

    public ATMApplication() {
        setTitle("ATM Banking System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 470);
        setLocationRelativeTo(null);
        setResizable(false);
        cards.add(createLoginPanel(), "login");
        add(cards);
        cardLayout.show(cards, "login");
    }

    private JPanel createLoginPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(navy);
        JPanel box = new JPanel();
        box.setBackground(Color.WHITE);
        box.setBorder(new EmptyBorder(28, 34, 28, 34));
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel("WELCOME TO ATM");
        heading.setFont(new Font("Arial", Font.BOLD, 25));
        heading.setForeground(navy);
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = new JLabel("Secure Banking System");
        sub.setForeground(Color.GRAY);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextField accountField = new JTextField("1001001001", 18);
        JPasswordField pinField = new JPasswordField(18);
        styleField(accountField);
        styleField(pinField);

        JButton login = new JButton("LOGIN");
        styleButton(login);
        login.setAlignmentX(Component.CENTER_ALIGNMENT);
        login.addActionListener(e -> {
            String account = accountField.getText().trim();
            String pin = new String(pinField.getPassword()).trim();
            if (account.isEmpty() || pin.isEmpty()) {
                showError("Enter account number and PIN.");
                return;
            }
            try {
                if (repository.authenticate(account, pin)) {
                    loggedInAccount = account;
                    cards.add(createDashboardPanel(), "dashboard");
                    cardLayout.show(cards, "dashboard");
                } else {
                    showError("Invalid account number or PIN.");
                    pinField.setText("");
                }
            } catch (SQLException ex) {
                showError(databaseError(ex));
            }
        });

        box.add(heading);
        box.add(Box.createVerticalStrut(7));
        box.add(sub);
        box.add(Box.createVerticalStrut(25));
        box.add(leftLabel("Account number"));
        box.add(accountField);
        box.add(Box.createVerticalStrut(12));
        box.add(leftLabel("ATM PIN"));
        box.add(pinField);
        box.add(Box.createVerticalStrut(22));
        box.add(login);
        panel.add(box);
        return panel;
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBorder(new EmptyBorder(22, 28, 22, 28));
        panel.setBackground(new Color(245, 247, 251));

        JLabel title = new JLabel("ATM DASHBOARD", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setForeground(navy);
        JLabel account = new JLabel("Account: " + loggedInAccount, SwingConstants.CENTER);
        account.setForeground(Color.DARK_GRAY);

        JPanel header = new JPanel(new GridLayout(2, 1, 4, 4));
        header.setOpaque(false);
        header.add(title);
        header.add(account);
        panel.add(header, BorderLayout.NORTH);

        JPanel actions = new JPanel(new GridLayout(3, 2, 12, 12));
        actions.setOpaque(false);
        JButton balance = actionButton("CHECK BALANCE");
        JButton deposit = actionButton("DEPOSIT MONEY");
        JButton withdraw = actionButton("WITHDRAW MONEY");
        JButton history = actionButton("TRANSACTION HISTORY");
        JButton logout = actionButton("LOG OUT");
        JButton exit = actionButton("EXIT");

        balance.addActionListener(e -> showBalance());
        deposit.addActionListener(e -> performAmountAction(true));
        withdraw.addActionListener(e -> performAmountAction(false));
        history.addActionListener(e -> showHistory());
        logout.addActionListener(e -> {
            loggedInAccount = null;
            cards.remove(cards.getComponentCount() - 1);
            cardLayout.show(cards, "login");
        });
        exit.addActionListener(e -> dispose());

        actions.add(balance);
        actions.add(deposit);
        actions.add(withdraw);
        actions.add(history);
        actions.add(logout);
        actions.add(exit);
        panel.add(actions, BorderLayout.CENTER);

        JLabel footer = new JLabel("Please take your card and keep your PIN confidential.",
                                   SwingConstants.CENTER);
        footer.setForeground(Color.GRAY);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private void showBalance() {
        try {
            BigDecimal balance = repository.getBalance(loggedInAccount);
            JOptionPane.showMessageDialog(this, "Available Balance\nRs. " + balance,
                    "Account Balance", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            showError(databaseError(ex));
        }
    }

    private void performAmountAction(boolean isDeposit) {
        String prompt = isDeposit ? "Enter deposit amount:" : "Enter withdrawal amount:";
        String value = JOptionPane.showInputDialog(this, prompt);
        if (value == null) return;
        try {
            BigDecimal amount = new BigDecimal(value.trim());
            if (isDeposit) repository.deposit(loggedInAccount, amount);
            else repository.withdraw(loggedInAccount, amount);

            JOptionPane.showMessageDialog(this,
                    (isDeposit ? "Deposit" : "Withdrawal") + " successful!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            showBalance();
        } catch (NumberFormatException ex) {
            showError("Please enter a valid numeric amount.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        } catch (SQLException ex) {
            showError(databaseError(ex));
        }
    }

    private void showHistory() {
        try {
            JTextArea area = new JTextArea(repository.getRecentTransactions(loggedInAccount), 12, 42);
            area.setEditable(false);
            area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            JOptionPane.showMessageDialog(this, new JScrollPane(area),
                    "Last 10 Transactions", JOptionPane.INFORMATION_MESSAGE);
        } catch (SQLException ex) {
            showError(databaseError(ex));
        }
    }

    private JLabel leftLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(navy);
        label.setFont(new Font("Arial", Font.BOLD, 13));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private void styleField(JComponent field) {
        field.setMaximumSize(new Dimension(320, 36));
        field.setFont(new Font("Arial", Font.PLAIN, 15));
    }

    private void styleButton(JButton button) {
        button.setBackground(blue);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBorder(new EmptyBorder(11, 22, 11, 22));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private JButton actionButton(String text) {
        JButton button = new JButton(text);
        styleButton(button);
        return button;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "ATM", JOptionPane.ERROR_MESSAGE);
    }

    private String databaseError(SQLException ex) {
        return "Could not access MySQL database.\n" +
               "Check that MySQL is running, the database is created, " +
               "and DBConnection.java has the correct username/password.\n\n" +
               "Details: " + ex.getMessage();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ATMApplication().setVisible(true));
    }
}
