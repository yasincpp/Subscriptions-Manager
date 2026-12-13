
package finance.utilities;

import java.util.Scanner;

public class InputValidator {

    public static <T extends Enum<T>> T readEnum(Scanner scanner, Class<T> enumType, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().toUpperCase();

            try {
                return Enum.valueOf(enumType, input);
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input. Please try again.");
            }
        }
    }
}