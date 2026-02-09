package UI;

import api.HotelResource;
import model.Customer;
import model.IRoom;
import model.Reservation;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainMenu {
    private static final Scanner scanner = new Scanner(System.in);
    private static final HotelResource hotelResource = HotelResource.getInstance(); // singleton instance
    public static void displayMainMenu() {
        boolean running = true;
        while (running) {
            showOptions();
            try {
                int selection = Integer.parseInt(scanner.nextLine());
                running = executeOption(selection);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number between 1 and 5.");
            }
        }
    }

    private static void showOptions() {
        System.out.println("\nWelcome to the Hotel Reservation Application");
        System.out.println("-------------------------------------------------------");
        System.out.println("1. Find and Reserve a Room");
        System.out.println("2. See My Reservations");
        System.out.println("3. Create an Account");
        System.out.println("4. Admin Menu");
        System.out.println("5. Exit");
        System.out.println("-------------------------------------------------------");
        System.out.println("Please select an option (1-5): ");
    }

    private static boolean executeOption(int selection) {
        switch (selection) {
            case 1 -> findAndReserveARoom();
            case 2 -> seeMyReservations();
            case 3 -> createAccount();
            case 4 -> runAdminMenu();
            case 5 -> {
                System.out.println("Goodbye! Thank you for using our service.");
                return false;
            }
            default -> System.out.println("Please enter a valid option between 1 and 5.");
        }
        return true;
    }

    // ==================== Account & Reservation Methods ====================

    private static void createAccount() {
        String email = null;
        boolean validEmail = false;

        while (!validEmail) {
            try {
                System.out.println("Enter Email (format: name@domain.com): ");
                email = scanner.nextLine();

                System.out.println("Enter First Name: ");
                String firstName = scanner.nextLine();

                System.out.println("Enter Last Name: ");
                String lastName = scanner.nextLine();

                hotelResource.createCustomer(email, firstName, lastName);
                System.out.println("Account created successfully!");
                validEmail = true;
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid email or already exists. Try again.");
            }
        }
    }


    private static void seeMyReservations() {
        System.out.println("Enter your registered email: ");
        String email = scanner.nextLine();
        Customer customer = hotelResource.getCustomer(email); // call via instance

        if (customer == null) {
            System.out.println("No account found with this email.");
            return;
        }

        Collection<Reservation> reservations = hotelResource.getCustomerReservations(email);
        if (reservations.isEmpty()) {
            System.out.println("You have no reservations at the moment.");
        } else {
            for (Reservation reservation : reservations) {
                System.out.println(reservation);
            }
        }
    }

    private static void findAndReserveARoom() {
        Date checkInDate = getValidDate("Check-in");
        Date checkOutDate = getValidDate("Check-out", checkInDate);

        Collection<IRoom> availableRooms = hotelResource.findRooms(checkInDate, checkOutDate);
        if (availableRooms.isEmpty()) {
            // Recommend alternative dates (+7 days)
            Date newCheckIn = addDays(checkInDate, 7);
            Date newCheckOut = addDays(checkOutDate, 7);
            availableRooms = hotelResource.findRooms(newCheckIn, newCheckOut);
            if (!availableRooms.isEmpty()) {
                System.out.println("Rooms available for alternative dates: " + newCheckIn + " to " + newCheckOut);
                checkInDate = newCheckIn;
                checkOutDate = newCheckOut;
            } else {
                System.out.println("No rooms available for the selected dates or alternative dates.");
                return;
            }
        }

        // Display rooms
        for (IRoom room : availableRooms) {
            System.out.println(room);
        }

        System.out.println("Do you want to book a room? (y/n): ");
        String choice = scanner.nextLine();
        if (!choice.equalsIgnoreCase("y") && !choice.equalsIgnoreCase("yes")) {
            return;
        }

        Customer customer = getCustomerForReservation();
        if (customer == null) return;

        IRoom room = getRoomSelection(availableRooms);
        if (room == null) return;

        Reservation reservation = hotelResource.bookRoom(customer.getEmail(), room, checkInDate, checkOutDate);
        if (reservation != null) {
            System.out.println("Room booked successfully!");
            System.out.println(reservation);
        } else {
            System.out.println("Failed to book room. It might have been reserved already.");
        }
    }

    private static Customer getCustomerForReservation() {
        System.out.println("Do you already have an account? (y/n): ");
        String hasAccount = scanner.nextLine();
        String email;
        if (hasAccount.equalsIgnoreCase("y") || hasAccount.equalsIgnoreCase("N")) {
            System.out.println("Enter your email: ");
            email = scanner.nextLine();
        } else {
            createAccount();
            return getCustomerForReservation(); // After creating, call again
        }
        Customer customer = hotelResource.getCustomer(email);
        if (customer == null) {
            System.out.println("No account found with this email.");
        }
        return customer;
    }


    private static IRoom getRoomSelection(Collection<IRoom> availableRooms) {
        while (true) {
            System.out.println("Enter the room number you want to reserve: ");
            String roomNumber = scanner.nextLine();
            IRoom room = hotelResource.getARoom(roomNumber);
            if (room == null) {
                System.out.println("Room does not exist. Try again.");
            } else if (!availableRooms.contains(room)) {
                System.out.println("Room not available. Choose a different room.");
            } else {
                return room;
            }
        }
    }

    private static Date getValidDate(String type) {
        return getValidDate(type, null);
    }

    private static Date getValidDate(String type, Date afterDate) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        sdf.setLenient(false);
        Date date = null;
        while (true) {
            if (type.equals("Check-in")) {
                System.out.println(type + " date (dd/MM/yyyy) [e.g., 18/08/2025]: ");
            } else {
                System.out.println(type + " date (dd/MM/yyyy) [e.g., 20/08/2025]: ");
            }
            String input = scanner.nextLine();
            try {
                date = sdf.parse(input);

                // Remove time portion from both dates
                Calendar calInput = Calendar.getInstance();
                calInput.setTime(date);
                calInput.set(Calendar.HOUR_OF_DAY, 0);
                calInput.set(Calendar.MINUTE, 0);
                calInput.set(Calendar.SECOND, 0);
                calInput.set(Calendar.MILLISECOND, 0);

                Calendar calToday = Calendar.getInstance();
                calToday.set(Calendar.HOUR_OF_DAY, 0);
                calToday.set(Calendar.MINUTE, 0);
                calToday.set(Calendar.SECOND, 0);
                calToday.set(Calendar.MILLISECOND, 0);

                if (type.equals("Check-in") && calInput.before(calToday)) {
                    System.out.println("Check-in date cannot be in the past.");
                } else if (afterDate != null && date.before(afterDate)) {
                    System.out.println("Check-out date cannot be before check-in date.");
                } else {
                    break;
                }
            } catch (ParseException e) {
                System.out.println("Invalid date format. Try again.");
            }
        }
        return date;
    }

    private static Date addDays(Date date, int days) {
        Calendar cal = Calendar.getInstance();
        cal.setTime(date);
        cal.add(Calendar.DATE, days);
        return cal.getTime();
    }

    // ==================== Admin Menu ====================

    private static void runAdminMenu() {
        boolean running = true;
        while (running) {
            try {
                AdminMenu.showOptions();
                int selection = Integer.parseInt(scanner.nextLine());
                running = AdminMenu.executeAdminOptions(scanner, selection);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number between 1 and 5.");
            }
        }
    }
}
