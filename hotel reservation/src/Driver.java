package model;

public class Driver {
    public static void main(String[] args) {
        try {
            Customer validCustomer = new Customer("FirstName", "SecondName", "j@domain.com");
            System.out.println(validCustomer);
        } catch (IllegalArgumentException e) {
            System.out.println("Error with valid email: " + e.getMessage());
        }

        try {
            Customer invalidCustomer = new Customer("FirstName", "SecondName", "email");
            System.out.println(invalidCustomer);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid email caught successfully: " + e.getMessage());
        }
   }
}