package finance.menu;

import finance.dao.PaymentDAO;
import finance.dao.ProfileDAO;
import finance.dao.SubscriptionDAO;

import finance.model.Profile;
import finance.model.Subscription;
import finance.model.Payment;
import finance.model.SubscriptionStatus;
import finance.model.BillingCycle;
import finance.model.Category;


import finance.utilities.InputValidator;
import finance.utilities.SubscriptionSelector;
import finance.utilities.TerminalUtils;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class SubscriptionMenu {

    private Profile selectedProfile;
    private SubscriptionDAO subscriptionDAO;
    private Scanner scanner;
    private SubscriptionSelector subselector;

    public SubscriptionMenu(Profile selectedProfile, SubscriptionDAO subscriptionDAO, Scanner scanner) {
        this.selectedProfile = selectedProfile;
        this.subscriptionDAO = subscriptionDAO;
        this.scanner = scanner;
        this.subselector = new SubscriptionSelector(subscriptionDAO, scanner, selectedProfile, true);
    }

    

    public void addSubscription() {
        System.out.print("Enter subscription name: ");
        String name = scanner.nextLine();
        System.out.print("Enter subscription price: ");
        BigDecimal amount = scanner.nextBigDecimal();
        scanner.nextLine();
        System.out.print("Enter subscription start date (YYYY-MM-DD): ");
        String startDateStr = scanner.nextLine();
        BillingCycle billingCycle = InputValidator.readEnum(scanner, BillingCycle.class, "Enter billing cycle (MONTHLY/YEARLY): ");
        Category category = InputValidator.readEnum(scanner, Category.class, "Enter subscription category (ENTERTAINMENT/UTILITIES/EDUCATION/HEALTH/OTHER): ");
        SubscriptionStatus status = SubscriptionStatus.PENDING; // Default status
        LocalDate nextRenewalDate = null;

        Subscription subscription = new Subscription(name, amount, billingCycle, category, status, LocalDate.parse(startDateStr), nextRenewalDate, selectedProfile);

        try {
            subscriptionDAO.addSubscription(subscription, selectedProfile.getId());
            System.out.println("Subscription added successfully.");
        } catch (Exception e) {
            System.out.println("Error adding subscription: " + e.getMessage());
        }
    }

    public void deleteSubscription() {
        Subscription subscription;

        try {
            subscription = subselector.selectSubscription();
        } catch (Exception e) {
            System.out.println("Error retrieving subscriptions");
            return;
        };

        if (subscription == null) {
            return;
        }

        try {
            subscriptionDAO.deleteSubscription(subscription.getId(), selectedProfile.getId());
            System.out.println("Subscription deleted successfully.");
        } catch (Exception e) {
            System.out.println("Error deleting subscription: " + e.getMessage());
        }
    }

    public void viewAllSubscriptions() {
        try {
            List<Subscription> subscriptions = subscriptionDAO.getAllSubscriptions(selectedProfile.getId());

            System.out.println("\n========== YOUR SUBSCRIPTIONS ==========");
            System.out.println("Profile: " + selectedProfile.getName());
            
            if (subscriptions.isEmpty()) {
                System.out.println("No subscriptions found for this profile.");
            } 

            else {
                 for (int i = 0; i < subscriptions.size(); i++) {
                    Subscription s = subscriptions.get(i);

                    System.out.printf(              // didn't know java had c-style printf lmao
                        "%d. %-15s | %.2f | %-8s | %s%n",
                        i + 1,
                        s.getName(),
                        s.getPrice(),
                        s.getBillingCycle(),
                        s.getStatus()
                   );
                }
           }
        } catch (Exception e) {
            System.out.println("Error retrieving subscriptions: " + e.getMessage());
        }
   }

   public void viewSubscriptionDetails() {
         Subscription subscription;

        try {
            subscription = subselector.selectSubscription();
        } catch (Exception e) {
            System.out.println("Error retrieving subscriptions");
            return;
        };

        if (subscription == null) {
            return;
        }

        System.out.println("\n========== SUBSCRIPTION DETAILS ==========");
        System.out.println("Name: " + subscription.getName());
        System.out.println("Price: " + subscription.getPrice());
        System.out.println("Billing Cycle: " + subscription.getBillingCycle());
        System.out.println("Category: " + subscription.getCategory());
        System.out.println("Status: " + subscription.getStatus());
        System.out.println("Start Date: " + subscription.getStartDate());
        System.out.println("Next Renewal Date: " + subscription.getNextRenewalDate());
    }

    public void updateSubscription() {                // to be thought abt  12/07/26
        Subscription subscription;

        try {
            subscription = subselector.selectSubscription();

            if (subscription == null) {
                return;
            }

            System.out.print("Enter new subscription name (current: " + subscription.getName() + "): ");
            String name = scanner.nextLine();
            System.out.print("Enter new subscription price (current: " + subscription.getPrice() + "): ");
            BigDecimal amount = scanner.nextBigDecimal();
            scanner.nextLine(); 
            System.out.print("Enter new subscription start date (YYYY-MM-DD) (current: " + subscription.getStartDate() + "): ");
            String startDateStr = scanner.nextLine();
            BillingCycle billingCycle = InputValidator.readEnum(scanner, BillingCycle.class, "Enter new billing cycle (MONTHLY/YEARLY) (current: " + subscription.getBillingCycle() + "): ");
            Category category = InputValidator.readEnum(scanner, Category.class, "Enter new subscription category (ENTERTAINMENT/PRODUCTIVITY/UTILITIES/EDUCATION/HEALTH/OTHER) (current: " + subscription.getCategory() + "): ");

            subscription.updateDetails(name, amount, billingCycle, category, LocalDate.parse(startDateStr));  // user not allowed to change status and renewaldate 12/11/26

            subscriptionDAO.updateSubscription(subscription, selectedProfile.getId());
            System.out.println("Subscription updated successfully.");
        } catch (Exception e) {
            System.out.println("Error updating subscription: " + e.getMessage());
        }
    }

    public void CancelSubscription() {
         Subscription subscription;

        try {
            subscription = subselector.selectSubscription();
        } catch (Exception e) {
            System.out.println("Error retrieving subscriptions");
            return;
        };

        if (subscription == null) {
            return;
        }

        try {
            subscription.cancel();
            subscriptionDAO.changeSubscriptionStatus(subscription.getId(), selectedProfile.getId(), SubscriptionStatus.CANCELED);
            System.out.println("Subscription status updated successfully.");

        } catch (SQLException e) {
            System.out.println("Error changing subscription status: " + e.getMessage());
        }

        }

    public void searchSubscriptionsByDateRange() {
        System.out.print("Enter start date (YYYY-MM-DD): ");
        String startDateStr = scanner.nextLine();
        System.out.print("Enter end date (YYYY-MM-DD): ");
        String endDateStr = scanner.nextLine();

        try {
            LocalDate startDate = LocalDate.parse(startDateStr);
            LocalDate endDate = LocalDate.parse(endDateStr);

            List<Subscription> subscriptions = subscriptionDAO.getAllSubscriptionsByRange(selectedProfile.getId(), startDate, endDate);

            if (subscriptions.isEmpty()) {
                System.out.println("No subscriptions found in the specified date range.");
            } else {
                System.out.println("\n========== SUBSCRIPTIONS WITH RANGE ==========");
                for (Subscription s : subscriptions) {
                    System.out.printf("%-15s | %.2f | %-8s | %s%n",
                            s.getName(),
                            s.getPrice(),
                            s.getBillingCycle(),
                            s.getStatus());
                }
            }
        } catch (Exception e) {
            System.out.println("Error retrieving subscriptions: " + e.getMessage());
        }
    }

    public void displaySubscriptionMenu() {
        while (true) {
            System.out.println("========== SUBSCRIPTION MANAGEMENT ==========");
            System.out.println("1. Add Subscription");
            System.out.println("2. View all subscriptions");
            System.out.println("3. View subscription details");
            System.out.println("4. Update subscription");
            System.out.println("5. Cancel subscription");
            System.out.println("6. Delete subscription");
            System.out.println("7. Search subscriptions by date range");
            System.out.println("\n");
            System.out.println("0. Return");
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

            } while (choice < 0 || choice > 7);

            switch (choice) {
                case 1:
                    TerminalUtils.clearScreen();
                    addSubscription();
                    TerminalUtils.pause(scanner);
                    TerminalUtils.clearScreen();
                    break;
                case 2:
                    TerminalUtils.clearScreen();
                    viewAllSubscriptions();
                    TerminalUtils.pause(scanner);
                    TerminalUtils.clearScreen();
                    break;
                case 3:
                    TerminalUtils.clearScreen();
                    viewSubscriptionDetails();
                    TerminalUtils.pause(scanner);
                    TerminalUtils.clearScreen();
                    break;
                case 4:
                    TerminalUtils.clearScreen();
                    updateSubscription();
                    TerminalUtils.pause(scanner);
                    TerminalUtils.clearScreen();
                    break;
                case 5:
                    TerminalUtils.clearScreen();
                    CancelSubscription();
                    TerminalUtils.pause(scanner);
                    TerminalUtils.clearScreen();
                    break;
                case 6:
                    TerminalUtils.clearScreen();
                    deleteSubscription();
                    TerminalUtils.pause(scanner);
                    TerminalUtils.clearScreen();
                    break;
                case 7:
                    TerminalUtils.clearScreen();
                    searchSubscriptionsByDateRange();
                    TerminalUtils.pause(scanner);
                    TerminalUtils.clearScreen();
                    break;
                case 0:
                    return; // return to the previous menu
                default:
                    System.out.println("Please enter a valid option");
            }
        }
    }
    
}
