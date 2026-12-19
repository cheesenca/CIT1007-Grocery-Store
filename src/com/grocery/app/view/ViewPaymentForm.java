package com.grocery.app.view;

import com.grocery.app.controller.PaymentController;
import com.grocery.app.controller.impl.PaymentImpl;
import com.grocery.app.model.Payment;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Frame;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class ViewPaymentForm extends JDialog {

    private static final long serialVersionUID = 1L;

    private final transient PaymentController controller = new PaymentImpl();

    private final DefaultTableModel tableModel = FormUtil.readOnlyModel("Payment ID", "Order ID", "Total", "Discount", "Net Total", "Cash", "Balance");
    
    private final JTable table = new JTable(tableModel);

    public ViewPaymentForm(Frame parent, boolean modal) {
        super(parent, "View Payments", modal);
        buildUi();
        FormUtil.run(this, this::load);
        pack();
        setLocationRelativeTo(parent);
    }

    private void buildUi() {
        table.setName("tblPayments");
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        FormUtil.formatMoneyColumns(table, 2, 3, 4, 5, 6);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(680, 240));
        scroll.setBorder(BorderFactory.createEmptyBorder(12, 12, 0, 12));

        setLayout(new BorderLayout());
        add(scroll, BorderLayout.CENTER);
        add(FormUtil.buttonBar(
                FormUtil.button("Refresh", "btnRefresh", e -> FormUtil.run(this, this::load)),
                FormUtil.button("Delete Payment", "btnDelete", e -> onDelete()),
                FormUtil.button("Close", "btnClose", e -> dispose())), BorderLayout.SOUTH);
    }

    private void load() throws java.sql.SQLException {
        tableModel.setRowCount(0);
        for (Payment p : controller.getAllPayments()) {
            tableModel.addRow(new Object[]{p.getPid(), p.getOrderId(), p.getTotal(), p.getDiscount(),
                p.getNetTotal(), p.getCash(), p.getBalance()});
        }
    }

    private void onDelete() {
        FormUtil.run(this, () -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                throw new IllegalArgumentException("Pilih pembayaran di tabel terlebih dahulu.");
            }
            String pid = String.valueOf(tableModel.getValueAt(row, 0));
            if (JOptionPane.showConfirmDialog(this, "Delete payment " + pid + "?", "Confirm",
                    JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
                return;
            }
            if (controller.deletePayment(pid)) {
                FormUtil.info(this, "Payment deleted.");
            } else {
                FormUtil.info(this, "Payment not found.");
            }
            load();
        });
    }
}