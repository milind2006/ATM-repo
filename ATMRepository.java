import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

/**
 * Database/backend layer. All SQL uses PreparedStatement.
 * Balance changes and transaction records are committed atomically.
 */
public class ATMRepository {

    public boolean authenticate(String accountNumber, String pin) throws SQLException {
        String sql = "SELECT pin_hash FROM accounts WHERE account_number = ? AND active = TRUE";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && constantTimeEquals(rs.getString("pin_hash"), sha256(pin));
            }
        }
    }

    public BigDecimal getBalance(String accountNumber) throws SQLException {
        String sql = "SELECT balance FROM accounts WHERE account_number = ? AND active = TRUE";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new SQLException("Account not found.");
                return rs.getBigDecimal("balance");
            }
        }
    }

    public void deposit(String accountNumber, BigDecimal amount) throws SQLException {
        validateAmount(amount);
        updateBalanceAndRecord(accountNumber, amount, "DEPOSIT");
    }

    public void withdraw(String accountNumber, BigDecimal amount) throws SQLException {
        validateAmount(amount);
        updateBalanceAndRecord(accountNumber, amount.negate(), "WITHDRAWAL");
    }

    private void updateBalanceAndRecord(String accountNumber, BigDecimal change,
                                        String transactionType) throws SQLException {
        String lockSql = "SELECT balance FROM accounts WHERE account_number = ? AND active = TRUE FOR UPDATE";
        String updateSql = "UPDATE accounts SET balance = ? WHERE account_number = ?";
        String insertSql = "INSERT INTO transactions(account_number, transaction_type, amount, balance_after) VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                BigDecimal current;
                try (PreparedStatement lock = con.prepareStatement(lockSql)) {
                    lock.setString(1, accountNumber);
                    try (ResultSet rs = lock.executeQuery()) {
                        if (!rs.next()) throw new SQLException("Account not found.");
                        current = rs.getBigDecimal("balance");
                    }
                }

                BigDecimal next = current.add(change);
                if (next.compareTo(BigDecimal.ZERO) < 0) {
                    throw new IllegalArgumentException("Insufficient balance!");
                }

                try (PreparedStatement update = con.prepareStatement(updateSql)) {
                    update.setBigDecimal(1, next);
                    update.setString(2, accountNumber);
                    update.executeUpdate();
                }

                try (PreparedStatement insert = con.prepareStatement(insertSql)) {
                    insert.setString(1, accountNumber);
                    insert.setString(2, transactionType);
                    insert.setBigDecimal(3, change.abs());
                    insert.setBigDecimal(4, next);
                    insert.executeUpdate();
                }

                con.commit();
            } catch (Exception ex) {
                con.rollback();
                if (ex instanceof SQLException) throw (SQLException) ex;
                if (ex instanceof IllegalArgumentException) throw (IllegalArgumentException) ex;
                throw new SQLException("Transaction failed.", ex);
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Enter an amount greater than zero.");
        }
        if (amount.scale() > 2) {
            throw new IllegalArgumentException("Amount can have at most two decimal places.");
        }
    }

    public String getRecentTransactions(String accountNumber) throws SQLException {
        String sql = "SELECT transaction_type, amount, balance_after, created_at " +
                     "FROM transactions WHERE account_number = ? " +
                     "ORDER BY transaction_id DESC LIMIT 10";
        StringBuilder result = new StringBuilder();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.append(rs.getTimestamp("created_at"))
                          .append(" | ").append(rs.getString("transaction_type"))
                          .append(" | Rs. ").append(rs.getBigDecimal("amount"))
                          .append(" | Balance: Rs. ").append(rs.getBigDecimal("balance_after"))
                          .append('\n');
                }
            }
        }
        return result.length() == 0 ? "No transactions yet." : result.toString();
    }

    private static String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (byte b : bytes) hex.append(String.format("%02x", b));
            return hex.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 is not available.", ex);
        }
    }

    private static boolean constantTimeEquals(String a, String b) {
        if (a == null || b == null) return false;
        return MessageDigest.isEqual(a.getBytes(StandardCharsets.UTF_8),
                                     b.getBytes(StandardCharsets.UTF_8));
    }
}
