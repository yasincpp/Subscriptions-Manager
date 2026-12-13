package finance;

import finance.dao.ProfileDAO;
import finance.dao.SubscriptionDAO;
import finance.dao.PaymentDAO;

import finance.daoImpl.ProfileDAOMySql;
import finance.daoImpl.SubscriptionDAOMySql;
import finance.daoImpl.PaymentDAOMySql;

import finance.model.Profile;

import finance.utilities.TerminalUtils;
import finance.utilities.ProfileSelector;

import finance.menu.ProfileMenu;

import java.sql.SQLException;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        ProfileDAO profileDAO;
        SubscriptionDAO subscriptionDAO;
        PaymentDAO paymentDAO;
        ProfileMenu profileMenu;
        ProfileSelector profileSelector;

        try {
            profileDAO = new ProfileDAOMySql();
            subscriptionDAO = new SubscriptionDAOMySql();
            paymentDAO = new PaymentDAOMySql(subscriptionDAO);
            profileSelector = new ProfileSelector(profileDAO, scanner);
            
        } catch (SQLException e) {
            System.out.println("Database connection error: " + e.getMessage());
            scanner.close();
            return;
        }

        try {
            subscriptionDAO.expireLateSubscriptions();
        } catch (SQLException e) {
            System.out.println("Error while checking for expired subscriptions: " + e.getMessage());
            return;
        }

        while (true) {
            TerminalUtils.clearScreen();
            System.out.println("\n========== SUBSCRIPTION MANAGER v1.0 ==========");
            System.out.println("1. Create profile");
            System.out.println("2. Select profile");
            System.out.println("3. View profiles");
            System.out.println("4. Delete profile");
            System.out.println("0. Exit");
            System.out.print("\n ");
            System.out.print("Choice: ");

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
                   try {
                        System.out.print("Enter profile name: ");
                        String name = scanner.nextLine();
                        profileDAO.createProfile(name);
                        System.out.println("Profile created successfully.");
                        TerminalUtils.pause(scanner);
                        
                    } catch (SQLException e) {
                        System.out.println("Error creating profile: " + e.getMessage());
                        TerminalUtils.pause(scanner);
                    }
                    break;
                case 2:
                    try {
                        TerminalUtils.clearScreen();
                        Profile selectedProfile = profileSelector.selectProfile();
                        TerminalUtils.clearScreen();
                        
                        if (selectedProfile != null) {
                            profileMenu = new ProfileMenu(selectedProfile, subscriptionDAO, paymentDAO, scanner);
                            profileMenu.showProfileMenu();
                        } else {
                            System.out.println("Please enter a valid profile from the list");
                            TerminalUtils.pause(scanner);
                            continue;
                        }
                    } catch (SQLException e) {
                        System.out.println("Error selecting profile: " + e.getMessage());
                        TerminalUtils.pause(scanner);
                    }
                    break;
                case 3:
                    try {
                        List<Profile> profiles = profileDAO.getAllProfiles();
                        System.out.println("Profiles:");
                        for (Profile p : profiles) {
                            System.out.println("ID: " + p.getId() + ", Name: " + p.getName() + ", Created At: " + p.getCreatedAt());
                        }
                        TerminalUtils.pause(scanner);
                    } catch (SQLException e) {
                        System.out.println("Error retrieving profiles: " + e.getMessage());
                    }
                    break;
                case 4:
                    try {
                        TerminalUtils.clearScreen();
                        Profile selectedProfile = profileSelector.selectProfile();

                        if (selectedProfile != null) {
                            profileDAO.deleteProfile(selectedProfile.getId());
                            System.out.println("Profile deleted successfully.");
                            TerminalUtils.pause(scanner);
                        }
                    } catch (SQLException e) {
                        System.out.println("Error deleting profile: " + e.getMessage());
                        TerminalUtils.pause(scanner);
                    }
                    break;
                case 0:
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid option");
                    TerminalUtils.pause(scanner);
            }
        }
    }
}