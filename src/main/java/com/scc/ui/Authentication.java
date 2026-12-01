package com.scc.ui;

import com.scc.dao.ActivityLogDao;
import com.scc.dao.OrderDao;
import com.scc.dao.ProductDao;
import com.scc.dao.TableDao;
import com.scc.dao.UserDao;
import com.scc.model.User;

import java.util.Scanner;

public class Authentication {
    private final Scanner scanner;
    private final InputHelper in;
    private final UserDao userDao;
    private final OrderDao orderDao;
    private final ProductDao productDao;
    private final TableDao tableDao;
    private final ActivityLogDao logDao;

    public Authentication(UserDao userDao, Scanner scanner) {
        this.scanner = scanner;
        this.in = new InputHelper(scanner);
        this.userDao = userDao;
        this.orderDao = new OrderDao();
        this.productDao = new ProductDao();
        this.tableDao = new TableDao();
        this.logDao = new ActivityLogDao();
    }

    public void start() {
        boolean running = true;
        while (running) {
            System.out.println("\n=====================================================");
            System.out.println("      RESTOBAR ORDERING AND TABLE SYSTEM LOGIN       ");
            System.out.println("=====================================================");
            System.out.println("1. Login");
            System.out.println("2. Register Account");
            System.out.println("0. Exit");

            String choice = in.readLine("Choose an Option: ");
            switch (choice) {
                case "1" -> login();
                case "2" -> register();
                case "0" -> {
                    System.out.println("Exiting system. Goodbye!");
                    running = false;
                }
                default -> System.out.println("-> [ERROR] Invalid Option.");
            }
        }
    }

    private void login() {
        String username = in.readRequired("Username: ");
        String password = in.readRequired("Password: ");

        User user = userDao.login(username, password);
        if (user == null) {
            return;
        }

        System.out.println("\nWelcome, " + user.username() + " (" + user.roles() + ")!");
        logDao.logAction(user.id(), "LOGIN", user.username() + " logged in.");

        routeByRole(user);
    }

    private void register() {
        String username = in.readRequired("Choose a username: ");
        String password = in.readRequired("Choose a password: ");
        String role = chooseRole();
        if (role == null) {
            System.out.println("-> Registration cancelled.");
            return;
        }

        userDao.registerUser(username, password, role);
    }

    private String chooseRole() {
        while (true) {
            System.out.println("Select Role:");
            System.out.println("1. Waiter");
            System.out.println("2. Cashier");
            System.out.println("3. Admin");
            System.out.println("0. Cancel");
            String choice = in.readLine("Choose an Option: ");
            switch (choice) {
                case "1" -> {
                    return "WAITER";
                }
                case "2" -> {
                    return "CASHIER";
                }
                case "3" -> {
                    return "ADMIN";
                }
                case "0" -> {
                    return null;
                }
                default -> System.out.println("[ERROR] Choose 1, 2, 3, or 0.");
            }
        }
    }

    private void routeByRole(User user) {
        String role = user.roles() == null ? "" : user.roles().trim().toUpperCase();
        switch (role) {
            case "WAITER" -> new WaiterUi(in, orderDao, productDao, tableDao, logDao, user).start();
            case "CASHIER" -> new CashierMenu(logDao, scanner, user).display(user);
            case "ADMIN" -> new AdminMenu(userDao, logDao, scanner, user).display(user);
            default -> System.out.println("[ERROR] Unrecognized role: " + user.roles());
        }
    }
}