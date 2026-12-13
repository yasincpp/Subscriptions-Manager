package finance.dao;

import finance.model.Subscription;
import finance.model.SubscriptionStatus;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public interface SubscriptionDAO {

    void addSubscription(Subscription subscription, int profileId) throws SQLException;

    void updateSubscription(Subscription subscription, int profileId) throws SQLException;

    void changeSubscriptionStatus(int subscriptionId, int profileId, SubscriptionStatus status) throws SQLException;

    void deleteSubscription(int subscriptionId, int profileId) throws SQLException;  // Updated method, a profile can't delete another profile's id, so we need to pass profileId to check

    Subscription getSubscriptionById(int subscriptionId, int profileId) throws SQLException;

    List<Subscription> getAllSubscriptions(int profileId) throws SQLException;

    List<Subscription> getAllSubscriptionsByRange(int profileId, LocalDate startDate, LocalDate endDate) throws SQLException;

    void expireLateSubscriptions() throws SQLException;

}
