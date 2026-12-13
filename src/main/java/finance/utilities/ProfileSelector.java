package finance.utilities;

import java.util.InputMismatchException;
import java.util.List;

import finance.model.Profile;
import finance.dao.ProfileDAO;

import java.util.Scanner;

import java.sql.SQLException;


public class ProfileSelector{

    private ProfileDAO profileDAO;
    private Scanner scanner;

    public ProfileSelector(ProfileDAO profileDAO, Scanner scanner) {
        this.profileDAO = profileDAO;
        this.scanner = scanner;
    }

    public Profile selectProfile() throws SQLException{
        List<Profile> profiles =
                profileDAO.getAllProfiles();

        if (profiles.isEmpty()) {
            System.out.println("No profiles found.");
            return null;
        }

        for (int i = 0; i < profiles.size(); i++) {
            Profile s = profiles.get(i);

            System.out.printf("%d. %s | %s%n",
                    i + 1, s.getName(), s.getCreatedAt());
        }
        
        System.out.print("\n");
        System.out.print("Select a profile: ");
        int choice;

        try {
            choice = scanner.nextInt();
            scanner.nextLine();
        } catch (InputMismatchException e) {
            System.out.println("Invalid input. Please enter a number.");
            scanner.nextLine();
            return null;
        }


        if (choice < 1 || choice > profiles.size()) {
            System.out.println("Invalid selection.");
            return null;
        }

        return profiles.get(choice - 1);
    }
}

// added this here instead of subscriptionmenu just to prevent paymentmenu from depending on submenu

//
//       SubscriptionSelector
//         ↑          ↑
//         |          |
// SubscriptionMenu  PaymentMenu