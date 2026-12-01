package com.scc.ui;

import com.scc.dao.ActivityLogDao;
import com.scc.dao.OrderDao;
import com.scc.dao.ProductDao;
import com.scc.dao.TableDao;
import com.scc.model.User;

public class WaiterUi {
    private final InputHelper in;
    private final OrderUi orderUi;
    private final ProductUi productUi;
    private final TableUi tableUi;
    private final ActivityLogDao logDao;
    private final User waiter;

    public WaiterUi(InputHelper in, OrderDao orderDao, ProductDao productDao,
                    TableDao tableDao, ActivityLogDao logDao, User waiter) {
        this.in = in;
        this.orderUi = new OrderUi(in, orderDao, productDao, tableDao, logDao, waiter);
        this.productUi = new ProductUi(in, productDao, logDao);
        this.tableUi = new TableUi(in, tableDao, logDao);
        this.logDao = logDao;
        this.waiter = waiter;
    }

    public void start() {
        boolean back = false;
        while (!back) {
            System.out.println("\n----------------------------------");
            System.out.println("       >>> WAITER MENU <<<        ");
            System.out.println("----------------------------------");
            System.out.println("1. View Menu");
            System.out.println("2. View Table Status");
            System.out.println("3. Update Table Status");
            System.out.println("4. Create Order");
            System.out.println("5. View Active Orders");
            System.out.println("6. Manage Order");
            System.out.println("7. View Order History");
            System.out.println("0. Logout");

            String choice = in.readLine("Choose an Option: ");
            switch (choice) {
                case "1" -> productUi.viewMenu();
                case "2" -> tableUi.viewTables();
                case "3" -> tableUi.updateStatus(waiter);
                case "4" -> orderUi.createOrder();
                case "5" -> orderUi.viewActiveOrders();
                case "6" -> orderUi.manageOrder();
                case "7" -> orderUi.history();
                case "0" -> {
                    logDao.logAction(waiter.id(), "LOGOUT", waiter.username() + " logged out.");
                    back = true;
                }
                default -> System.out.println("-> [ERROR] Invalid Option.");
            }
        }
    }
}