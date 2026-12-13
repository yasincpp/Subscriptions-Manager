package finance.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Payment {

    private int id;
    private BigDecimal amount;
    private LocalDate paidOn;
    private PaymentMethod method;
    private PaymentStatus status;
    private Subscription subscription;


    public Payment(int id, BigDecimal amount, LocalDate paidOn, PaymentMethod method, PaymentStatus status, Subscription subscription) {
        this.id = id;
        this.amount = amount;
        this.paidOn = paidOn;
        this.method = method;
        this.status = status;
        this.subscription = subscription;
    } // get from db

    public Payment(BigDecimal amount, LocalDate paidOn, PaymentMethod method, PaymentStatus status, Subscription subscription) {
        this.amount = amount;
        this.paidOn = paidOn;
        this.method = method;
        this.status = status;
        this.subscription = subscription;
    } // add in db

    public int getId() {
        return id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getPaidOn() {
        return paidOn;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public Subscription getSubscription() {
        return subscription;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public void setPaidOn(LocalDate paidOn) {
        this.paidOn = paidOn;
    }

    public void setMethod(PaymentMethod method) {
        this.method = method;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public boolean isPaymentSuccessful() {
        return this.status == PaymentStatus.PAID;
    }

    public void updatePaymentDetails(BigDecimal amount, LocalDate paid_on, PaymentMethod method, PaymentStatus status, Subscription subscription) {
        this.amount = amount;
        this.paidOn = paid_on;
        this.method = method;
        this.status = status;
        this.subscription = subscription;
    }
}
