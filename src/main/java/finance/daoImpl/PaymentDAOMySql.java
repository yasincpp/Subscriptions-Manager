package finance.daoImpl;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;
import java.sql.Date;

import finance.dao.PaymentDAO;
import finance.dao.SubscriptionDAO;
import finance.model.Payment;
import finance.model.Subscription;
import finance.model.PaymentMethod;
import finance.model.PaymentStatus;

public class PaymentDAOMySql extends AbstractDAO implements PaymentDAO {

    private SubscriptionDAO subscriptionDAO;

    public PaymentDAOMySql(SubscriptionDAO subscriptionDAO) throws SQLException {
        super();
        this.subscriptionDAO = subscriptionDAO;
    }

    @Override
    public void addPayment(int profileId, Payment payment) throws SQLException {
        String sql = "INSERT INTO payment (amount, paid_on, method, status, subscription_id) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setBigDecimal(1, payment.getAmount());
            pst.setDate(2, java.sql.Date.valueOf(payment.getPaidOn()));
            pst.setString(3, payment.getMethod().name());
            pst.setString(4, payment.getStatus().name());
            pst.setInt(5, payment.getSubscription().getId());
            pst.executeUpdate();
        }
    }

    @Override
    public void updatePayment(Payment payment) throws SQLException {
        String sql = "UPDATE payment SET paid_on = ?, method = ?, status = ?, subscription_id = ?, amount = ? WHERE id = ?";

        
        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setDate(1, java.sql.Date.valueOf(payment.getPaidOn()));
            pst.setString(2, payment.getMethod().name());
            pst.setString(3, payment.getStatus().name());
            pst.setInt(4, payment.getSubscription().getId());
            pst.setBigDecimal(5, payment.getSubscription().getPrice());
            pst.setInt(6, payment.getId());

            pst.executeUpdate();
        }
    }

    @Override
    public Payment getPaymentById(int paymentId, Subscription sub) throws SQLException {
        String sql = "SELECT * FROM payment WHERE id = ?";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setInt(1, paymentId);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    BigDecimal amount = rs.getBigDecimal("amount");
                    Date date = rs.getDate("paid_on");

                    PaymentMethod method = PaymentMethod.valueOf(rs.getString("method"));
                    PaymentStatus status = PaymentStatus.valueOf(rs.getString("status"));

                    return new Payment(paymentId, amount, date.toLocalDate(), method, status, sub);
                }
            }
        }
        return null;
    }

    @Override
    public List<Payment> getAllPaymentsBySubscriptionId(int subscriptionId, int profileId) throws SQLException {
        String sql = "SELECT * FROM payment WHERE subscription_id = ?";

        List<Payment> payments = new ArrayList<>();

        Subscription subscription = subscriptionDAO.getSubscriptionById(subscriptionId, profileId);

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setInt(1, subscriptionId);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    BigDecimal amount = rs.getBigDecimal("amount");
                    Date date = rs.getDate("paid_on");
                    PaymentStatus status = PaymentStatus.valueOf(rs.getString("status"));
                    PaymentMethod method = PaymentMethod.valueOf(rs.getString("method"));

                    payments.add(new Payment(id, amount, date.toLocalDate(), method, status, subscription));
                }
            }
        }
        return payments;
    }

    @Override
    public List<Payment> getAllPayments(int profileId) throws SQLException {
        String sql = """ 
                    SELECT p.* FROM payment p
                    JOIN subscription s ON p.subscription_id = s.id
                    WHERE s.profile_id = ?
                    """;
        List<Payment> payments = new ArrayList<>();


        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setInt(1, profileId);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    BigDecimal amount = rs.getBigDecimal("amount");
                    Date date = rs.getDate("paid_on");
                    PaymentStatus status = PaymentStatus.valueOf(rs.getString("status"));
                    PaymentMethod method = PaymentMethod.valueOf(rs.getString("method"));
                    int subscriptionId = rs.getInt("subscription_id");

                    Subscription subscription = subscriptionDAO.getSubscriptionById(subscriptionId, profileId);


                    payments.add(new Payment(id, amount, date.toLocalDate(), method, status, subscription));
                }
            }
        }
        return payments;
    }

    @Override
    public List<Payment> getAllPaymentsByRange(int profileId, LocalDate startDate, LocalDate endDate) throws SQLException {
        String sql = """ 
                    SELECT p.* FROM payment p
                    JOIN subscription s ON p.subscription_id = s.id
                    WHERE s.profile_id = ? AND p.paid_on BETWEEN ? AND ?
                    """;

        List<Payment> payments = new ArrayList<>();

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setInt(1, profileId);
            pst.setDate(2, java.sql.Date.valueOf(startDate));
            pst.setDate(3, java.sql.Date.valueOf(endDate));
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    BigDecimal amount = rs.getBigDecimal("amount");
                    Date date = rs.getDate("paid_on");
                    PaymentStatus status = PaymentStatus.valueOf(rs.getString("status"));
                    PaymentMethod method = PaymentMethod.valueOf(rs.getString("method"));
                    int subscriptionId = rs.getInt("subscription_id");

                    Subscription subscription = subscriptionDAO.getSubscriptionById(subscriptionId, profileId);

                    payments.add(new Payment(id, amount, date.toLocalDate(), method, status, subscription));
                }
            }
        }
        return payments;
    }

}
