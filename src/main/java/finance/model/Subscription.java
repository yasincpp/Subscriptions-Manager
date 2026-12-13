package finance.model;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.math.RoundingMode;
import java.util.List;

public class Subscription {
    private int id;
    private String name;
    private BigDecimal price;
    private BillingCycle billingCycle;
    private Category category;
    private SubscriptionStatus status;
    private LocalDate startDate, nextRenewalDate;
    private Profile profile;

    private List<Payment> payments;

     public Subscription(String name, BigDecimal price, BillingCycle billingCycle, Category category, SubscriptionStatus status, LocalDate startDate, LocalDate nextRenewalDate, Profile profile) {
        this.name = name;
        this.price = price;
        this.billingCycle = billingCycle;
        this.category = category;
        this.status = status;
        this.startDate = startDate;
        this.nextRenewalDate = nextRenewalDate;
        this.profile = profile;
    } // for creating new subscription, id is auto incremented in the db

    public Subscription(int id, String name, BigDecimal price, BillingCycle billingCycle, Category category, SubscriptionStatus status, LocalDate startDate, LocalDate nextRenewalDate, Profile profile) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.billingCycle = billingCycle;
        this.category = category;
        this.status = status;
        this.startDate = startDate;
        this.nextRenewalDate = nextRenewalDate;
        this.profile = profile;
    }  // retrieved from the database

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public BillingCycle getBillingCycle() {
        return billingCycle;
    }

    public Category getCategory() {
        return category;
    }

    public SubscriptionStatus getStatus() {
        return status;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getNextRenewalDate() {
        return nextRenewalDate;
    }

    public Profile getProfile() {
        return profile;
    }

    public void updateDetails(String name, BigDecimal price, BillingCycle billingCycle, Category category, LocalDate startDate) {
        this.name = name;
        this.price = price;
        this.billingCycle = billingCycle;
        this.category = category;
        this.startDate = startDate;

    }

    public void changeStatus(SubscriptionStatus status) {
        this.status = status;
    }

    public BigDecimal monthlyCost() {
        switch (billingCycle) {
            case MONTHLY:
                return price;

            case QUARTERLY:
                return price.divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP);

            case YEARLY:
                return price.divide(BigDecimal.valueOf(12), 2, RoundingMode.HALF_UP);

            default:
                throw new IllegalArgumentException(
                    "Unknown billing cycle: " + billingCycle
                );
        }
    }

    public BigDecimal yearlyCost() {
        switch (billingCycle) {
            case MONTHLY:
                return price.multiply(BigDecimal.valueOf(12));

            case QUARTERLY:
                return price.multiply(BigDecimal.valueOf(4));

            case YEARLY:
                return price;

            default:
                throw new IllegalArgumentException(
                    "Unknown billing cycle: " + billingCycle
                );
        }
    }

    public LocalDate calculateNextRenewalDate(LocalDate startDate, BillingCycle billingCycle) {
        LocalDate nextRenewalDate;

        switch (billingCycle) {
            case MONTHLY:
                nextRenewalDate = startDate.plusMonths(1);
                break;
            case YEARLY:
                nextRenewalDate = startDate.plusYears(1);
                break;
            default:
                throw new IllegalArgumentException("Enter a valid billing cycle please: " + billingCycle);
        }

        return nextRenewalDate;
    }

    public void addPayment(Payment payment) {
        payments.add(payment);
    }

    public List<Payment> getPayments() {
        return payments;
    }

    public void setNextRenewalDate(LocalDate nextRenewalDate) {
        this.nextRenewalDate = nextRenewalDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public void setStatus(SubscriptionStatus status) {
        this.status = status;
    }

    public void cancel() {
        this.status = SubscriptionStatus.CANCELED;
        this.nextRenewalDate = null;
    }
}
