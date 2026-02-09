package UI;

import api.HotelResource;
import model.Customer;
import model.IRoom;
import model.Room;
import model.RoomType;

import java.util.Collection;
import java.util.Scanner;

public class AdminMenu {

    private static final HotelResource hotelResource = HotelResource.getInstance();

    public static void showOptions() {
        System.out.println("\n=== ADMIN MENU ===");
        System.out.println("1. View all customers");
        System.out.println("2. View all rooms");
        System.out.println("3. View all reservations");
        System.out.println("4. Add a room");
        System.out.println("5. Back to Main Menu");
        System.out.print("Select an option: ");
    }

    public static boolean executeAdminOptions(Scanner scanner, int selection) {
        switch (selection) {
            case 1 -> viewAllCustomers();
            case 2 -> viewAllRooms();
            case 3 -> viewAllReservations();
            case 4 -> addRoom(scanner);
            case 5 -> {
                return false;
            }
            default -> System.out.println("Please enter a number between 1 and 5.");
        }
        return true;
    }

    private static void viewAllCustomers() {
        Collection<Customer> customers = hotelResource.getAllCustomers();
        if (customers.isEmpty()) {
            System.out.println("No customers found.");
        } else {
            customers.forEach(System.out::println);
        }
    }

    private static void viewAllRooms() {
        Collection<IRoom> rooms = hotelResource.getAllRooms();
        if (rooms.isEmpty()) {
            System.out.println("No rooms found.");
        } else {
            rooms.forEach(System.out::println);
        }
    }

    private static void viewAllReservations() {
        hotelResource.getAllReservations().forEach(System.out::println);
    }

    private static void addRoom(Scanner scanner) {
        boolean addMoreRooms = true;

        while (addMoreRooms) {
            System.out.print("Enter room number: ");
            String roomNumber = scanner.nextLine().trim();

            System.out.print("Enter room price: ");
            double price;
            try {
                price = Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid price. Room not added.");
                continue; // restart loop for next room
            }

            System.out.print("Enter room type (1 for SINGLE, 2 for DOUBLE): ");
            String typeChoice = scanner.nextLine().trim();
            RoomType roomType = null;
            if ("1".equals(typeChoice)) {
                roomType = RoomType.SINGLE;
            } else if ("2".equals(typeChoice)) {
                roomType = RoomType.DOUBLE;
            }

            if (roomType == null) {
                System.out.println("Invalid room type. Room not added.");
                continue;
            }

            IRoom room = new Room(roomNumber, price, roomType);
            hotelResource.addRoom(room);
            System.out.println("Room successfully added!");

            // keep asking until valid input (y/n)
            String choice;
            while (true) {
                System.out.print("Would you like to add another room? (Yes/No): ");
                choice = scanner.nextLine().trim().toLowerCase();
                if (choice.equals("y")) {
                    break; // loop continues, add another room
                } else if (choice.equals("n")) {
                    addMoreRooms = false;
                    break;
                } else {
                    System.out.println("Invalid input. Please enter 'yes/y' or 'no/n'.");
                }
            }
        }
    }
}
