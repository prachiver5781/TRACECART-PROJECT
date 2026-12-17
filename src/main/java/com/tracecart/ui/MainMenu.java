package com.tracecart.ui;

import com.tracecart.model.User;
import com.tracecart.service.AuthService;
import com.tracecart.util.Input;

public class MainMenu {
    private final Input in = new Input();
    private final AuthService auth = new AuthService();

    public void start() {
        while (true) {
            try {
                printWelcomeMenu();
                switch (in.number("  Choose an option: ")) {
                    case 1 -> {
                        System.out.println("\n--- CREATE YOUR TRACECART ACCOUNT ---");
                        System.out.println("  Customer email : yourname@gmail.com");
                        System.out.println("  Admin email    : yourname@tracecart.com");
                        System.out.println("  ----------------------------------");
                        auth.register(in.text("  Name     : "), in.text("  Email    : "), in.text("  Password : "));
                        System.out.println("\n  Account registered successfully!");
                    }
                    case 2 -> {
                        System.out.println("\n--- LOGIN TO TRACECART ---");
                        User u = auth.login(in.text("  Email    : "), in.text("  Password : "));
                        if (u == null) System.out.println("\n  Incorrect email or password.");
                        else if (u.getRole().equals("ADMIN")) new AdminMenu(in).start();
                        else new CustomerMenu(in, u).start();
                    }
                    case 0 -> {
                        System.out.println("\n  Thank you for using TraceCart. Goodbye!");
                        return;
                    }
                    default -> System.out.println("  Invalid option. Please choose 0, 1, or 2.");
                }
            } catch (Exception e) {
                System.out.println("\n  Error: " + e.getMessage());
            }
        }
    }

    private void printWelcomeMenu() {
        System.out.println();
        System.out.println("  +------------------------------------------------+");
        System.out.println("  |               WELCOME TO TRACECART             |");
        System.out.println("  +------------------------------------------------+");
        System.out.println("  |                                                |");
        System.out.println("  |   1. Register                                  |");
        System.out.println("  |      Customer : yourname@gmail.com            |");
        System.out.println("  |      Admin    : yourname@tracecart.com        |");
        System.out.println("  |                                                |");
        System.out.println("  |   2. Login                                     |");
        System.out.println("  |   0. Exit                                      |");
        System.out.println("  |                                                |");
        System.out.println("  +------------------------------------------------+");
    }
}
