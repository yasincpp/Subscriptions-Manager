package finance.utilities;

import java.sql.SQLException;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

import finance.dao.PaymentDAO;
import finance.model.Payment;
import finance.model.Profile;

public class PaymentSelector {
    private PaymentDAO paymentDAO;
    private Scanner scanner;
    private Profile selectedProfile;

    public PaymentSelector(PaymentDAO paymentDAO, Scanner scanner, Profile selectedProfile) {
        this.paymentDAO = paymentDAO;
        this.scanner = scanner;
        this.selectedProfile = selectedProfile;
    }

    public Payment selectPayment() throws SQLException{
        List<Payment> payments =
                paymentDAO.getAllPayments(selectedProfile.getId());

        if (payments.isEmpty()) {
            System.out.println("No payments found.");
            return null;
        }

        for (int i = 0; i < payments.size(); i++) {
            Payment s = payments.get(i);

            System.out.printf("%d. %s | %s | %s | %s | %s%n",
                    i + 1, s.getPaidOn(), s.getAmount(), s.getMethod(), s.getStatus(), s.getSubscription().getName());
        }
        System.out.print("\n");
        System.out.print("Select a payment: ");

        int choice;

        try {
            choice = scanner.nextInt();
            scanner.nextLine();
        } catch (InputMismatchException e) {
            System.out.println("Invalid input. Please enter a number.");
            scanner.nextLine();
            return null;
        }

        if (choice < 1 || choice > payments.size()) {
            System.out.println("Invalid selection.");
            return null;
        }

        return payments.get(choice - 1);
    }
    
}
