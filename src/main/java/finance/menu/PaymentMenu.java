package finance.menu;

import finance.dao.PaymentDAO;
import finance.dao.SubscriptionDAO;
import finance.model.SubscriptionStatus;

import finance.model.Payment;
import finance.model.PaymentMethod;
import finance.model.Profile;
import finance.model.Subscription;
import finance.model.PaymentStatus;

import finance.utilities.SubscriptionSelector;
import finance.utilities.TerminalUtils;
import finance.utilities.InputValidator;
import finance.utilities.PaymentSelector;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class PaymentMenu {

    private PaymentDAO paymentDAO;
    private SubscriptionDAO subscriptionDAO;
    private Profile selectedProfile;
    private SubscriptionSelector subselector;
    private PaymentSelector payselector;
    private Scanner scanner;


    public PaymentMenu(Profile selectedProfile, PaymentDAO paymentDAO, SubscriptionDAO subscriptionDAO, Scanner scanner) {
        this.selectedProfile = selectedProfile;
        this.paymentDAO = paymentDAO;
        this.scanner = scanner;
        this.subscriptionDAO = subscriptionDAO;
        this.payselector = new PaymentSelector(paymentDAO, scanner, selectedProfile);
        this.subselector = new SubscriptionSelector(subscriptionDAO, scanner, selectedProfile, false);
    }

    private void processPayment(Payment payment) { // modifies subscription too, design choice: only when a payment is paid, a subscription's startdate, renewaldate is calculated and status is updated if pending or expired
        if (payment.getStatus() != PaymentStatus.PAID) {
            return;
        }

        Subscription subscription = payment.getSubscription();

        if (subscription.getStatus() == SubscriptionStatus.PENDING || subscription.getStatus() == SubscriptionStatus.EXPIRED) {
            try {
                subscription.setStatus(SubscriptionStatus.ACTIVE);
                subscription.setStartDate(payment.getPaidOn());
                subscription.setNextRenewalDate(subscription.calculateNextRenewalDate(subscription.getStartDate(), subscription.getBillingCycle()));

                subscriptionDAO.updateSubscription(subscription, selectedProfile.getId());
            } catch (SQLException e) {
                System.out.println("Error updating subscription: " + e.getMessage());
            }
        }

        else if (subscription.getStatus() == SubscriptionStatus.ACTIVE) {  // if already active, update nextrenewaldate
            subscription.setNextRenewalDate(subscription.calculateNextRenewalDate(subscription.getStartDate(), subscription.getBillingCycle()));
        }
    }
    private void addPayment() {

        Subscription subscription;
        
        try {
            subscription = subselector.selectSubscription();
        } catch (SQLException e) {
            System.out.println("Not able to get subscription " + e.getMessage());
            return;
        }

        if (subscription == null) {
            return;
        }

        LocalDate paymentDate;
        System.out.println("Please enter the payment's date (YYYY-MM-DD): ");
        String date = scanner.nextLine();
        PaymentMethod method = InputValidator.readEnum(scanner, PaymentMethod.class, "Enter a payment method (CREDIT_CARD / DEBIT_CARD / CASH / OTHER): ");
        PaymentStatus status = InputValidator.readEnum(scanner, PaymentStatus.class, "Enter your payment's status (PENDING / PAID / FAILED): ");

        try {
            paymentDate = LocalDate.parse(date);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format");
            return;
        }

        Payment payment = new Payment(subscription.getPrice(), paymentDate, method, status, subscription);

        try {
            paymentDAO.addPayment(subscription.getId(), payment);
            

        } catch (SQLException e) {
            System.out.print("Failed to add payment: " + e.getMessage());
            return;
        }

        processPayment(payment);
    }
    private void updatePayment() {
        Payment payment;
        Subscription subscription;

        try {
            payment = payselector.selectPayment();
        } catch (SQLException e) {
            System.out.println("Not able to get payment " + e.getMessage());
            return;
        }

        if (payment == null) {
            return;
        }

        LocalDate paymentDate;
        System.out.println("Please enter the payment's date (YYYY-MM-DD): ");
        String date = scanner.nextLine();
        PaymentMethod method = InputValidator.readEnum(scanner, PaymentMethod.class, "Enter a payment method (CREDIT_CARD / DEBIT_CARD / CASH / OTHER): ");
        PaymentStatus status;
        
        if (payment.getStatus() == PaymentStatus.PENDING) {   // only allow changing the status of pending payments
            status = InputValidator.readEnum(scanner, PaymentStatus.class, "Enter your payment's status (PENDING / PAID / FAILED): ");
        }
        else {
            status = payment.getStatus();
        }
        try {
            subscription = subselector.selectSubscription(payment.getSubscription());
        } catch (SQLException e) {
            System.out.println("Not able to get subscription " + e.getMessage());
            return;
        }


        try {
            paymentDate = LocalDate.parse(date);
        } catch (DateTimeParseException e) {
            System.out.println("Invalid date format");
            return;
        }

        payment.updatePaymentDetails(subscription.getPrice(), paymentDate, method, status, subscription);   // updating a payment's subscription modifies amount aswell, it follows subscription's price
        
        try {
            paymentDAO.updatePayment(payment);
            

        } catch (SQLException e) {
            System.out.print("Failed to add payment: " + e.getMessage());
            return;
        }

        processPayment(payment); // update the subscription's status too if payment is PAID

    }

    private void displayPayments(List<Payment> payments) {
            System.out.println("\n========== YOUR PAYMENTS ==========");
            System.out.println("Profile: " + selectedProfile.getName());
            
            if (payments.isEmpty()) {
                System.out.println("No payments found for this profile.");
            } 

            else {
                 for (int i = 0; i < payments.size(); i++) {
                    Payment s = payments.get(i);

                    System.out.printf(             
                        "%d. %-12s | %.2f | %-12s | %s | %s%n",
                        i + 1,
                        s.getPaidOn(),
                        s.getAmount(),
                        s.getMethod(),
                        s.getStatus(),
                        s.getSubscription().getName()
                   );
                }
           }
    }

    private void viewAllPayments() {
        try {

        List<Payment> payments = paymentDAO.getAllPayments(selectedProfile.getId());
        displayPayments(payments);

        } catch (Exception e) {
            System.out.println("Error retrieving payments: " + e.getMessage());
        }
   }

   private void viewPaymentsBySubscription() {
    try {
        Subscription selectedsub = subselector.selectSubscription();

        if (selectedsub == null) {
            return;
        }

        List<Payment> payments = paymentDAO.getAllPaymentsBySubscriptionId(selectedsub.getId(), selectedProfile.getId());

        displayPayments(payments);
        } catch (Exception e) {
            System.out.println("Error retrieving payments: " + e.getMessage());
        }
   }

   private void viewPaymentsByRange() {
        System.out.print("Enter start date (YYYY-MM-DD): ");
        String startDateStr = scanner.nextLine();
        System.out.print("Enter end date (YYYY-MM-DD): ");
        String endDateStr = scanner.nextLine();
       try {

            LocalDate startDate = LocalDate.parse(startDateStr);
            LocalDate endDate = LocalDate.parse(endDateStr);
            List<Payment> payments = paymentDAO.getAllPaymentsByRange(selectedProfile.getId(), startDate, endDate);

            displayPayments(payments);

        } catch (Exception e) {
            System.out.println("Error retrieving payments: " + e.getMessage());
        }
   }


    public void showPaymentMenu() {
         while (true) {
            System.out.println("========== PAYMENT MANAGEMENT ==========");
            System.out.println("1. Add payment");
            System.out.println("2. Update payment");
            System.out.println("3. View all payments");
            System.out.println("4. View payments by subscription");
            System.out.println("5. Search payments by date range");
            System.out.println("\n");
            System.out.println("0. Return");
            System.out.println("\n");
            System.out.print("Enter your choice: ");

            int choice;

            do {
                try {
                    System.out.print("Enter your choice: ");
                    choice = scanner.nextInt();
                    scanner.nextLine();

                    if (choice < 0 || choice > 5) {
                        System.out.println("Please enter a valid option.");
                    }

                } catch (InputMismatchException e) {
                    System.out.println("Invalid input. Please enter a number.");
                    scanner.nextLine();
                    choice = -1;
                }

            } while (choice < 0 || choice > 5);

            
            switch (choice) {
                case 1:
                    TerminalUtils.clearScreen();
                    addPayment();
                    TerminalUtils.pause(scanner);      
                    TerminalUtils.clearScreen();   
                    break;
                case 2:
                    TerminalUtils.clearScreen();
                    updatePayment();
                    TerminalUtils.pause(scanner);
                    TerminalUtils.clearScreen();
                    break;
                case 3:
                    TerminalUtils.clearScreen();
                    viewAllPayments();
                    TerminalUtils.pause(scanner);    
                    TerminalUtils.clearScreen();             
                    break;
                case 4:
                    TerminalUtils.clearScreen();
                    viewPaymentsBySubscription();
                    TerminalUtils.pause(scanner);
                    TerminalUtils.clearScreen();
                    break;
                case 5:
                    TerminalUtils.clearScreen();
                    viewPaymentsByRange(); 
                    TerminalUtils.pause(scanner);    
                    TerminalUtils.clearScreen();             
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Please enter a valid option");
            }


    }
  }
}
