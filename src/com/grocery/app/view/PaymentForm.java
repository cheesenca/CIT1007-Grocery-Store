package com.grocery.app.view;

import com.grocery.app.controller.PaymentController;
import com.grocery.app.controller.impl.PaymentImpl;
import com.grocery.app.model.OrderSummary;
import com.grocery.app.model.Payment;
import com.grocery.app.view.FormUtil.Choice;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public class PaymentForm extends JDialog {

    private static final long serialVersionUID = 1L;

    private final transient PaymentController controller = new PaymentImpl();

    private final JLabel lblPaymentId = FormUtil.label("-", "lblPaymentId");
    private final JComboBox<Choice<OrderSummary>> cmbOrder = new JComboBox<>();
    private final JLabel lblTotal = FormUtil.label("0.00", "lblTotal");
    private final JTextField txtDiscount = new JTextField("0", 12);
    private final JLabel lblNet = FormUtil.label("0.00", "lblNet");
    private final JTextField txtCash = new JTextField(12);
    private final JLabel lblBalance = FormUtil.label("-", "lblBalance");
    private final Color normalColor = lblBalance.getForeground();

    public PaymentForm(Frame parent, boolean modal) {
        super(parent, "Payment", modal);
        buildUi();
        FormUtil.run(this, this::reload);
        pack();
        setLocationRelativeTo(parent);
    }

    private void buildUi() {
        cmbOrder.setName("cmbOrder");
        txtDiscount.setName("txtDiscount");
        txtCash.setName("txtCash");
        lblNet.setFont(lblNet.getFont().deriveFont(Font.BOLD));
        lblBalance.setFont(lblBalance.getFont().deriveFont(Font.BOLD));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(14, 14, 6, 14));
        FormUtil.addRow(form, 0, "Payment ID", lblPaymentId);
        FormUtil.addRow(form, 1, "Order (unpaid)", cmbOrder);
        FormUtil.addRow(form, 2, "Order total", lblTotal);
        FormUtil.addRow(form, 3, "Discount", txtDiscount);
        FormUtil.addRow(form, 4, "Net total", lblNet);
        FormUtil.addRow(form, 5, "Cash", txtCash);
        FormUtil.addRow(form, 6, "Change / balance", lblBalance);

        cmbOrder.addActionListener(e -> recalc());
        FormUtil.onTextChange(txtDiscount, this::recalc);
        FormUtil.onTextChange(txtCash, this::recalc);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(FormUtil.buttonBar(
                FormUtil.button("Pay", "btnPay", e -> onPay()),
                FormUtil.button("Close", "btnClose", e -> dispose())), BorderLayout.SOUTH);
    }

    private void reload() throws SQLException {
        cmbOrder.removeAllItems();
        List<OrderSummary> unpaid = controller.getUnpaidOrders();
        for (OrderSummary s : unpaid) {
            cmbOrder.addItem(new Choice<>(s, s.getOrderId() + " - " + s.getCustomerName()
                    + " (" + FormUtil.money(s.getTotal()) + ")"));
        }
        lblPaymentId.setText(controller.nextPaymentId());
        txtDiscount.setText("0");
        txtCash.setText("");
        recalc();
    }

    private void recalc() {
        int idx = cmbOrder.getSelectedIndex();
        if (idx < 0) {
            lblTotal.setText("-");
            lblNet.setText("-");
            lblBalance.setText("-");
            return;
        }
        double total = cmbOrder.getItemAt(idx).value.getTotal();
        lblTotal.setText(FormUtil.money(total));
        double discount = parse(txtDiscount.getText(), 0);
        double cash = parse(txtCash.getText(), Double.NaN);
        if (Double.isNaN(discount)) {
            lblNet.setText("-");
            lblBalance.setText("-");
            return;
        }
        double net = Math.max(0, total - discount);
        lblNet.setText(FormUtil.money(net));
        if (Double.isNaN(cash)) {
            lblBalance.setText("-");
            lblBalance.setForeground(normalColor);
        } else if (cash < net) {
            lblBalance.setText("Short by " + FormUtil.money(net - cash));
            lblBalance.setForeground(Color.RED);
        } else {
            lblBalance.setText(FormUtil.money(cash - net));
            lblBalance.setForeground(normalColor);
        }
    }

    private static double parse(String text, double blank) {
        String t = text.trim();
        if (t.isEmpty()) {
            return blank;
        }
        try {
            return Double.parseDouble(t);
        } catch (NumberFormatException e) {
            return Double.NaN;
        }
    }

    private void onPay() {
        FormUtil.run(this, () -> {
            int idx = cmbOrder.getSelectedIndex();
            if (idx < 0) {
                throw new IllegalArgumentException("Tidak ada order yang belum dibayar.");
            }
            double discount = parse(txtDiscount.getText(), 0);
            double cash = parse(txtCash.getText(), Double.NaN);
            if (Double.isNaN(discount)) {
                throw new IllegalArgumentException("Discount harus berupa angka.");
            }
            if (Double.isNaN(cash)) {
                throw new IllegalArgumentException("Cash harus diisi dengan angka.");
            }
            Payment p = controller.pay(cmbOrder.getItemAt(idx).value.getOrderId(), discount, cash);
            FormUtil.info(this, "Payment " + p.getPid() + " saved. Change: " + FormUtil.money(p.getBalance()));
            reload();
        });
    }
}