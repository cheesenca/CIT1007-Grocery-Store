package com.grocery.app.view;

import com.grocery.app.controller.OrderController;
import com.grocery.app.controller.impl.OrderImpl;
import com.grocery.app.model.OrderDetail;
import com.grocery.app.model.OrderSummary;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Frame;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class ViewOrderForm extends JDialog {

    private static final long serialVersionUID = 1L;

    private final transient OrderController controller = new OrderImpl();

    private final DefaultTableModel orderModel = FormUtil.readOnlyModel("Order ID", "Customer", "Date", "Total", "Paid");
    private final JTable tblOrders = new JTable(orderModel);
    private final DefaultTableModel detailModel = FormUtil.readOnlyModel("Item Code", "Qty", "Unit Price", "Subtotal");
    private final JTable tblDetails = new JTable(detailModel);

    public ViewOrderForm(Frame parent, boolean modal) {
        super(parent, "View Orders", modal);
        buildUi();
        FormUtil.run(this, this::loadOrders);
        pack();
        setLocationRelativeTo(parent);
    }

    private void buildUi() {
        tblOrders.setName("tblOrders");
        tblDetails.setName("tblDetails");
        tblOrders.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        FormUtil.formatMoneyColumns(tblOrders, 3);
        tblOrders.getColumnModel().getColumn(1).setPreferredWidth(220);
        FormUtil.formatMoneyColumns(tblDetails, 2, 3);
        tblOrders.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                FormUtil.run(this, this::loadDetails);
            }
        });

        JScrollPane top = new JScrollPane(tblOrders);
        top.setPreferredSize(new Dimension(640, 170));
        JScrollPane bottom = new JScrollPane(tblDetails);
        bottom.setPreferredSize(new Dimension(640, 130));
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, top, bottom);
        split.setResizeWeight(0.6);
        split.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));

        setLayout(new BorderLayout());
        add(split, BorderLayout.CENTER);
        add(FormUtil.buttonBar(
                FormUtil.button("Refresh", "btnRefresh", e -> FormUtil.run(this, this::loadOrders)),
                FormUtil.button("Cancel Order", "btnCancel", e -> onCancel()),
                FormUtil.button("Close", "btnClose", e -> dispose())), BorderLayout.SOUTH);
    }

    private void loadOrders() throws java.sql.SQLException {
        orderModel.setRowCount(0);
        detailModel.setRowCount(0);
        for (OrderSummary s : controller.getOrderSummaries()) {
            orderModel.addRow(new Object[]{s.getOrderId(), s.getCustomerId() + " - " + s.getCustomerName(),
                s.getDate(), s.getTotal(), s.isPaid() ? "Yes" : "No"});
        }
    }

    private void loadDetails() throws java.sql.SQLException {
        detailModel.setRowCount(0);
        int row = tblOrders.getSelectedRow();
        if (row < 0) {
            return;
        }
        String orderId = String.valueOf(orderModel.getValueAt(row, 0));
        for (OrderDetail d : controller.getOrderDetails(orderId)) {
            detailModel.addRow(new Object[]{d.getItemCode(), d.getQty(), d.getUnitPrice(), d.getTotal()});
        }
    }

    private void onCancel() {
        FormUtil.run(this, () -> {
            int row = tblOrders.getSelectedRow();
            if (row < 0) {
                throw new IllegalArgumentException("Pilih order di tabel terlebih dahulu.");
            }
            String orderId = String.valueOf(orderModel.getValueAt(row, 0));
            if (JOptionPane.showConfirmDialog(this, "Cancel order " + orderId + " and restore its stock?",
                    "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                return;
            }
            if (controller.cancelOrder(orderId)) {
                FormUtil.info(this, "Order cancelled and stock restored.");
            } else {
                FormUtil.info(this, "Order not found.");
            }
            loadOrders();
        });
    }
}