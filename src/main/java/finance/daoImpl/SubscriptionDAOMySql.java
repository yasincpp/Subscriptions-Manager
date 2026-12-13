package finance.daoImpl;

import finance.model.Subscription;
import finance.model.Profile;
import finance.dao.ProfileDAO;
import finance.dao.SubscriptionDAO;
import finance.model.BillingCycle;
import finance.model.SubscriptionStatus;
import finance.model.Category;
import java.sql.Statement;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;


public class SubscriptionDAOMySql extends AbstractDAO implements SubscriptionDAO {

    public SubscriptionDAOMySql() throws SQLException {
        super();
    }

    @Override
    public void addSubscription(Subscription subscription, int profileId) throws SQLException {

        String sql = "INSERT INTO subscription (name, cost, billing_cycle, category, status, start_date, next_renewal_date, profile_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pst = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, subscription.getName());
            pst.setBigDecimal(2, subscription.getPrice());
            pst.setString(3, subscription.getBillingCycle().name());
            pst.setString(4, subscription.getCategory().name());
            pst.setString(5, subscription.getStatus().name());
            pst.setDate(6, java.sql.Date.valueOf(subscription.getStartDate()));
            pst.setNull(7, java.sql.Types.DATE); // null by default, only modifiable by payment
            pst.setInt(8, profileId);
            pst.executeUpdate();

            try (ResultSet keys = pst.getGeneratedKeys()) {
                if (keys.next()) {
                    subscription.setId(keys.getInt(1));
                } else {
                    throw new SQLException("Failed to retrieve generated subscription ID.");
                }
            }
        }
    }

    @Override
    public void updateSubscription(Subscription subscription, int profileId) throws SQLException {
        String sql = "UPDATE subscription SET name = ?, cost = ?, billing_cycle = ?, category = ?, status = ?, start_date = ?, next_renewal_date = ? WHERE id = ? AND profile_id = ?";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setString(1, subscription.getName());
            pst.setBigDecimal(2, subscription.getPrice());
            pst.setString(3, subscription.getBillingCycle().name());
            pst.setString(4, subscription.getCategory().name());
            pst.setString(5, subscription.getStatus().name());
            pst.setDate(6, java.sql.Date.valueOf(subscription.getStartDate()));
            if (subscription.getNextRenewalDate() == null) {
                pst.setNull(7, java.sql.Types.DATE);
             } else {
                pst.setDate(7, java.sql.Date.valueOf(subscription.getNextRenewalDate()));
             }
            pst.setInt(8, subscription.getId());
            pst.setInt(9, profileId);
            pst.executeUpdate();
        }
    }

    @Override
    public void changeSubscriptionStatus(int subscriptionId, int profileId, SubscriptionStatus status) throws SQLException {
        String sql = "UPDATE subscription SET status = ? WHERE id = ? AND profile_id = ?";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setString(1, status.name());
            pst.setInt(2, subscriptionId);
            pst.setInt(3, profileId);
            pst.executeUpdate();
        }
    }


    @Override
    public void deleteSubscription(int subscriptionId, int profileId) throws SQLException {
        String sql = "DELETE FROM subscription WHERE id = ? AND profile_id = ?";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setInt(1, subscriptionId);
            pst.setInt(2, profileId);
            pst.executeUpdate();
        }
    }

    @Override
    public Subscription getSubscriptionById(int subscriptionId, int profileId) throws SQLException {
        String sql = "SELECT * FROM subscription WHERE id = ? AND profile_id = ?";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setInt(1, subscriptionId);
            pst.setInt(2, profileId);
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    String name = rs.getString("name");
                    BigDecimal cost = rs.getBigDecimal("cost");
                    BillingCycle billingCycle = BillingCycle.valueOf(rs.getString("billing_cycle"));
                    Category category = Category.valueOf(rs.getString("category"));
                    LocalDate startDate = rs.getDate("start_date").toLocalDate();
                    Date nextDate = rs.getDate("next_renewal_date");
                    LocalDate nextRenewalDate = (nextDate == null) ? null : nextDate.toLocalDate(); // handles the case where a subscription is init to null
                    SubscriptionStatus status = SubscriptionStatus.valueOf(rs.getString("status"));

                    ProfileDAO profileDAO = new ProfileDAOMySql();
                    Profile profile = profileDAO.getProfileById(profileId);

                    return new Subscription(subscriptionId, name, cost, billingCycle, category, status, startDate, nextRenewalDate, profile);
                }
            }
        }
        return null;
    }

    @Override
    public List<Subscription> getAllSubscriptions(int profileId) throws SQLException {
        String sql = "SELECT * FROM subscription WHERE profile_id = ?";
        List<Subscription> subscriptions = new ArrayList<>();

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setInt(1, profileId);
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    String name = rs.getString("name");
                    BigDecimal cost = rs.getBigDecimal("cost");
                    BillingCycle billingCycle = BillingCycle.valueOf(rs.getString("billing_cycle"));
                    Category category = Category.valueOf(rs.getString("category"));
                    LocalDate startDate = rs.getDate("start_date").toLocalDate();
                    Date nextDate = rs.getDate("next_renewal_date");
                    LocalDate nextRenewalDate = (nextDate == null) ? null : nextDate.toLocalDate(); // handles the case where a subscription is init to null
                    SubscriptionStatus status = SubscriptionStatus.valueOf(rs.getString("status"));
                    int subscriptionId = rs.getInt("id");

                    ProfileDAO profileDAO = new ProfileDAOMySql();
                    Profile profile = profileDAO.getProfileById(profileId);

                    subscriptions.add(new Subscription(subscriptionId, name, cost, billingCycle, category, status, startDate, nextRenewalDate, profile));
                }
            }
        }
        return subscriptions;
    }

    @Override
    public List<Subscription> getAllSubscriptionsByRange(int profileId, LocalDate startDate, LocalDate endDate) throws SQLException {
        String sql = "SELECT * FROM subscription WHERE profile_id = ? AND created_at BETWEEN ? AND ?";
        List<Subscription> subscriptions = new ArrayList<>();

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setInt(1, profileId);
            pst.setDate(1, java.sql.Date.valueOf(startDate));
            pst.setDate(1, java.sql.Date.valueOf(endDate));
            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    int subscriptionId = rs.getInt("id");
                    String name = rs.getString("name");
                    BigDecimal cost = rs.getBigDecimal("cost");
                    BillingCycle billingCycle = BillingCycle.valueOf(rs.getString("billing_cycle"));
                    Category category = Category.valueOf(rs.getString("category"));
                    LocalDate start = rs.getDate("start_date").toLocalDate();
                    Date nextDate = rs.getDate("next_renewal_date");
                    LocalDate nextRenewalDate = (nextDate == null) ? null : nextDate.toLocalDate();  // handles the case where a subscription is init to null
                    SubscriptionStatus status = SubscriptionStatus.valueOf(rs.getString("status"));

                    ProfileDAO profileDAO = new ProfileDAOMySql();
                    Profile profile = profileDAO.getProfileById(profileId);


                    subscriptions.add(new Subscription(subscriptionId, name, cost, billingCycle, category, status, start, nextRenewalDate, profile));
                }
            }
        }
        return subscriptions;
    }

    public void expireLateSubscriptions() throws SQLException {
        String sql = """
            UPDATE subscription
            SET status = 'EXPIRED'
            WHERE status = 'ACTIVE'
            AND next_renewal_date < CURRENT_DATE;
            """;
        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.executeUpdate();
        }
    }

}
