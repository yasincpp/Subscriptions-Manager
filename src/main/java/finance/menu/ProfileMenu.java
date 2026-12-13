package finance.menu;

import finance.dao.PaymentDAO;
import finance.dao.SubscriptionDAO;

import finance.model.Profile;

import finance.utilities.TerminalUtils;

import java.util.InputMismatchException;
import java.util.Scanner;

public class ProfileMenu {

    private SubscriptionMenu subscriptionMenu;
    private PaymentMenu paymentMenu;
    private Profile selectedProfile;
    private Scanner scanner;

    private void viewProfileDetails() {
        System.out.println("Profile ID: " + selectedProfile.getId());
        System.out.println("Profile Name: " + selectedProfile.getName());
        System.out.println("Created At: " + selectedProfile.getCreatedAt());

        System.out.println("\nPress Enter to return to the profile menu...");

        scanner.nextLine(); // wait for user
    }

    public ProfileMenu(Profile selectedProfile, SubscriptionDAO subscriptionDAO, PaymentDAO paymentDAO, Scanner scanner) {
        this.subscriptionMenu = new SubscriptionMenu(selectedProfile, subscriptionDAO, scanner);
        this.paymentMenu = new PaymentMenu(selectedProfile, paymentDAO, subscriptionDAO, scanner);
        this.selectedProfile = selectedProfile;
        this.scanner = scanner;
    }

    public void showProfileMenu() {

        while (true) {
            TerminalUtils.clearScreen();
            System.out.println("========== PROFILE: " + selectedProfile.getName() + " ==========");
            System.out.println("1. View profile details");
            System.out.println("2. Manage subscriptions");
            System.out.println("3. Manage payments");
            System.out.println("4. Financial overview");
            System.out.println("5. Back to Main Menu");
            System.out.println("\n");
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

            } while (choice < 1 || choice > 5);
            
            switch (choice) {
                case 1:
                    TerminalUtils.clearScreen();
                    viewProfileDetails();
                    break;
                case 2:
                    TerminalUtils.clearScreen();
                    subscriptionMenu.displaySubscriptionMenu();
                    break;
                case 3:
                    TerminalUtils.clearScreen();
                    paymentMenu.showPaymentMenu();
                    break;
                case 4:
                    System.out.println("analyticsdao to be implemented later i guess");
                    TerminalUtils.pause(scanner);
                    TerminalUtils.clearScreen();
                    break;
                case 5:
                    return; 
                default:
                    System.out.println("Invalid choice. Please try again.");
                    TerminalUtils.pause(scanner);
                    TerminalUtils.clearScreen();
            }
        }
    }
}
