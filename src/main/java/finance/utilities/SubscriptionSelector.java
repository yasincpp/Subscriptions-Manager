package finance.utilities;

import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;

import finance.model.Profile;
import finance.model.Subscription;
import finance.model.SubscriptionStatus;
import finance.dao.SubscriptionDAO;

import java.util.Scanner;

import java.sql.SQLException;


public class SubscriptionSelector{

    private SubscriptionDAO subscriptionDAO;
    private Scanner scanner;
    private Profile selectedProfile;
    private Boolean showCanceled;

    public SubscriptionSelector(SubscriptionDAO subscriptionDAO, Scanner scanner, Profile selectedProfile, Boolean showCanceled) {
        this.subscriptionDAO = subscriptionDAO;
        this.scanner = scanner;
        this.selectedProfile = selectedProfile;
        this.showCanceled = showCanceled;
    }

    public Subscription selectSubscription() throws SQLException {
        return selectSubscription(null);
    }

    public Subscription selectSubscription(Subscription currentSubscription) throws SQLException{            // show current payment's subscription even if canceled
        List<Subscription> subscriptions =
                subscriptionDAO.getAllSubscriptions(selectedProfile.getId());                                // this allows us to update the payment of canceled subscription but doesn't allow updating a payment and affecting it to another canceled subscription

        List<Subscription> activeSubscriptions = new ArrayList<>();

        if (subscriptions.isEmpty()) {
            System.out.println("No subscriptions found.");
            return null;
        }

        for (Subscription s : subscriptions) {
            boolean isCurrentSubscription = currentSubscription != null && s.getId() == currentSubscription.getId();

            if (!showCanceled && s.getStatus() == SubscriptionStatus.CANCELED && !isCurrentSubscription) {
                continue;
            }

            activeSubscriptions.add(s);

        }

        if (activeSubscriptions.isEmpty()) {
            System.out.println("No available subscriptions found.");
            return null;
        }

        for (int i = 0; i < activeSubscriptions.size(); i++) {
            Subscription s = activeSubscriptions.get(i);

            System.out.printf("%d. %s | %.2f | %s%n",
                    i + 1, s.getName(), s.getPrice(), s.getStatus());
        }

        System.out.print("\n");
        System.out.print("Select a subscription: ");
        int choice;

        try {
            choice = scanner.nextInt();
            scanner.nextLine();
        } catch (InputMismatchException e) {
            System.out.println("Invalid input. Please enter a number.");
            scanner.nextLine();
            return null;
        }


        if (choice < 1 || choice > activeSubscriptions.size()) {
            System.out.println("Invalid selection.");
            return null;
        }

        return activeSubscriptions.get(choice - 1);
    }
}

// added this here instead of subscriptionmenu just to prevent paymentmenu from depending on submenu

//
//       SubscriptionSelector
//         ↑          ↑
//         |          |
// SubscriptionMenu  PaymentMenu