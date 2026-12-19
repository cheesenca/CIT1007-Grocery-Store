package com.grocery.app.view;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

public class Homepage extends JFrame {

    private static final long serialVersionUID = 1L;

    public Homepage() {
        super("Grocery Store");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JLabel title = new JLabel("Grocery Store", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        title.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));

        JPanel menu = new JPanel(new GridLayout(0, 1, 0, 10));
        menu.setBorder(BorderFactory.createEmptyBorder(10, 40, 30, 40));
        menu.add(FormUtil.button("Manage Customer", "btnCustomer", e -> new ManageCustomerForm(this, true).setVisible(true)));
        menu.add(FormUtil.button("Manage Item / Stock", "btnItem", e -> new ManageItemForm(this, true).setVisible(true)));
        menu.add(FormUtil.button("Place Order", "btnPlaceOrder", e -> new PlaceOrderForm(this, true).setVisible(true)));
        menu.add(FormUtil.button("View Orders", "btnViewOrders", e -> new ViewOrderForm(this, true).setVisible(true)));
        menu.add(FormUtil.button("Payment", "btnPayment", e -> new PaymentForm(this, true).setVisible(true)));
        menu.add(FormUtil.button("View Payments", "btnViewPayments", e -> new ViewPaymentForm(this, true).setVisible(true)));
        menu.add(FormUtil.button("Exit", "btnExit", e -> dispose()));

        setLayout(new BorderLayout());
        add(title, BorderLayout.NORTH);
        add(menu, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
    }
}