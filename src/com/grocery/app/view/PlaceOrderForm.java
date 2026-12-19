package com.grocery.app.view;

import com.grocery.app.controller.CustomerController;
import com.grocery.app.controller.ItemController;
import com.grocery.app.controller.OrderController;
import com.grocery.app.controller.impl.CustomerImpl;
import com.grocery.app.controller.impl.ItemImpl;
import com.grocery.app.controller.impl.OrderImpl;
import com.grocery.app.model.Customer;
import com.grocery.app.model.Item;
import com.grocery.app.model.Order;
import com.grocery.app.model.OrderDetail;
import com.grocery.app.view.FormUtil.Choice;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridBagLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.table.DefaultTableModel;

public class PlaceOrderForm extends JDialog {

    private static final long serialVersionUID = 1L;

    private final transient OrderController orderController = new OrderImpl();
    private final transient CustomerController customerController = new CustomerImpl();
    private final transient ItemController itemController = new ItemImpl();

    private final JLabel lblOrderId = FormUtil.label("-", "lblOrderId");
    private final JSpinner spnDate = new JSpinner(new SpinnerDateModel());
    private final JComboBox<Choice<Customer>> cmbCustomer = new JComboBox<>();
    private final JComboBox<Choice<Item>> cmbItem = new JComboBox<>();
    private final JTextField txtQty = new JTextField("1", 5);

    private final DefaultTableModel cartModel = FormUtil.readOnlyModel("Code", "Description", "Qty", "Unit Price", "Subtotal");
    private final JTable tblCart = new JTable(cartModel);
    private final JLabel lblTotal = FormUtil.label("Total: 0.00", "lblTotal");

    public PlaceOrderForm(Frame parent, boolean modal) {
        super(parent, "Place Order", modal);
        buildUi();
        FormUtil.run(this, this::reload);
        pack();
        setLocationRelativeTo(parent);
    }

    private void buildUi() {
        spnDate.setEditor(new JSpinner.DateEditor(spnDate, "yyyy-MM-dd"));
        spnDate.setName("spnDate");
        cmbCustomer.setName("cmbCustomer");
        cmbItem.setName("cmbItem");
        txtQty.setName("txtQty");
        tblCart.setName("tblCart");
        lblOrderId.setFont(lblOrderId.getFont().deriveFont(Font.BOLD));
        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 15f));

        JPanel header = new JPanel(new GridBagLayout());
        header.setBorder(BorderFactory.createEmptyBorder(12, 12, 4, 12));
        FormUtil.addRow(header, 0, "Order ID", lblOrderId);
        FormUtil.addRow(header, 1, "Date", spnDate);
        FormUtil.addRow(header, 2, "Customer", cmbCustomer);

        JPanel picker = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        picker.add(new JLabel("Item"));
        picker.add(cmbItem);
        picker.add(new JLabel("Qty"));
        picker.add(txtQty);
        picker.add(FormUtil.button("Add to cart", "btnAddToCart", e -> onAddToCart()));

        JPanel north = new JPanel(new BorderLayout());
        north.add(header, BorderLayout.NORTH);
        north.add(picker, BorderLayout.CENTER);

        FormUtil.formatMoneyColumns(tblCart, 3, 4);
        tblCart.getColumnModel().getColumn(1).setPreferredWidth(260);
        JScrollPane scroll = new JScrollPane(tblCart);
        scroll.setPreferredSize(new Dimension(640, 190));
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

        JPanel south = new JPanel(new BorderLayout());
        south.setBorder(BorderFactory.createEmptyBorder(6, 12, 0, 12));
        south.add(lblTotal, BorderLayout.WEST);
        south.add(FormUtil.buttonBar(
                FormUtil.button("Remove selected", "btnRemove", e -> onRemove()),
                FormUtil.button("Clear cart", "btnClearCart", e -> clearCart()),
                FormUtil.button("Place Order", "btnPlace", e -> onPlace())), BorderLayout.EAST);

        setLayout(new BorderLayout());
        add(north, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
    }

    /** Memuat ulang daftar customer, item (stok terbaru), dan ID order berikutnya. */
    private void reload() throws SQLException {
        String keepCustomer = selectedCustomerId();
        String keepItem = selectedItemCode();

        cmbCustomer.removeAllItems();
        for (Customer c : customerController.getAllCustomers()) {
            cmbCustomer.addItem(new Choice<>(c, c.getId() + " - " + c.getName()));
        }
        cmbItem.removeAllItems();
        for (Item i : itemController.getAllItems()) {
            cmbItem.addItem(new Choice<>(i, i.getCode() + " - " + i.getDescription()
                    + "  (stock " + i.getQty() + ", " + FormUtil.money(i.getUnitPrice()) + ")"));
        }
        for (int i = 0; i < cmbCustomer.getItemCount(); i++) {
            if (cmbCustomer.getItemAt(i).value.getId().equals(keepCustomer)) {
                cmbCustomer.setSelectedIndex(i);
            }
        }
        for (int i = 0; i < cmbItem.getItemCount(); i++) {
            if (cmbItem.getItemAt(i).value.getCode().equals(keepItem)) {
                cmbItem.setSelectedIndex(i);
            }
        }
        lblOrderId.setText(orderController.nextOrderId());
    }

    private String selectedCustomerId() {
        int i = cmbCustomer.getSelectedIndex();
        return i < 0 ? null : cmbCustomer.getItemAt(i).value.getId();
    }

    private String selectedItemCode() {
        int i = cmbItem.getSelectedIndex();
        return i < 0 ? null : cmbItem.getItemAt(i).value.getCode();
    }

    private void onAddToCart() {
        FormUtil.run(this, () -> {
            int idx = cmbItem.getSelectedIndex();
            if (idx < 0) {
                throw new IllegalArgumentException("Pilih item terlebih dahulu.");
            }
            Item item = cmbItem.getItemAt(idx).value;
            int qty;
            try {
                qty = Integer.parseInt(txtQty.getText().trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Qty harus berupa bilangan bulat.");
            }
            if (qty <= 0) {
                throw new IllegalArgumentException("Qty harus lebih dari 0.");
            }
            int row = findCartRow(item.getCode());
            int inCart = row >= 0 ? ((Number) cartModel.getValueAt(row, 2)).intValue() : 0;
            if (inCart + qty > item.getQty()) {
                throw new IllegalArgumentException("Stok tidak cukup. Tersedia: " + item.getQty()
                        + ", sudah di keranjang: " + inCart + ".");
            }
            int newQty = inCart + qty;
            if (row >= 0) {                                   
                cartModel.setValueAt(newQty, row, 2);
                cartModel.setValueAt(newQty * item.getUnitPrice(), row, 4);
            } else {
                cartModel.addRow(new Object[]{item.getCode(), item.getDescription(), newQty,
                    item.getUnitPrice(), newQty * item.getUnitPrice()});
            }
            txtQty.setText("1");
            updateTotal();
        });
    }

    private void onRemove() {
        int row = tblCart.getSelectedRow();
        if (row < 0) {
            FormUtil.info(this, "Pilih baris di keranjang yang akan dihapus.");
            return;
        }
        cartModel.removeRow(row);
        updateTotal();
    }

    private void onPlace() {
        FormUtil.run(this, this::placeOrder);
        FormUtil.run(this, this::reload); 
    }

    private void placeOrder() throws SQLException {
        int idx = cmbCustomer.getSelectedIndex();
        if (idx < 0) {
            throw new IllegalArgumentException("Pilih customer terlebih dahulu.");
        }
        List<OrderDetail> lines = new ArrayList<>();
        double total = 0;
        for (int r = 0; r < cartModel.getRowCount(); r++) {
            String code = String.valueOf(cartModel.getValueAt(r, 0));
            int qty = ((Number) cartModel.getValueAt(r, 2)).intValue();
            double price = ((Number) cartModel.getValueAt(r, 3)).doubleValue();
            lines.add(new OrderDetail(null, code, qty, price));
            total += qty * price;
        }
        Order order = orderController.placeOrder(cmbCustomer.getItemAt(idx).value.getId(),
                FormUtil.toLocalDate((Date) spnDate.getValue()), lines);
        FormUtil.info(this, "Order " + order.getId() + " saved. Total: " + FormUtil.money(total));
        clearCart();
    }

    private void clearCart() {
        cartModel.setRowCount(0);
        updateTotal();
    }

    private int findCartRow(String code) {
        for (int r = 0; r < cartModel.getRowCount(); r++) {
            if (code.equals(cartModel.getValueAt(r, 0))) {
                return r;
            }
        }
        return -1;
    }

    private void updateTotal() {
        double total = 0;
        for (int r = 0; r < cartModel.getRowCount(); r++) {
            total += ((Number) cartModel.getValueAt(r, 4)).doubleValue();
        }
        lblTotal.setText("Total: " + FormUtil.money(total));
    }
}