package finance.dao;

import finance.model.Payment;
import finance.model.Subscription;

import java.time.LocalDate;
import java.util.List;
import java.sql.SQLException;


public interface PaymentDAO {

    public void addPayment(int subscriptionId, Payment payment) throws SQLException;

    public void updatePayment(Payment payment) throws SQLException;

    public Payment getPaymentById(int paymentId, Subscription sub) throws SQLException;

    public List<Payment> getAllPaymentsBySubscriptionId(int subscriptionId, int profileId) throws SQLException;

    public List<Payment> getAllPayments(int profileId) throws SQLException;

    public List<Payment> getAllPaymentsByRange(int profileId, LocalDate startDate, LocalDate endDate) throws SQLException;

}

