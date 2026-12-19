package com.grocery.app.view;

import com.grocery.app.controller.ItemController;
import com.grocery.app.controller.impl.ItemImpl;
import com.grocery.app.model.Item;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.GridBagLayout;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class ManageItemForm extends JDialog {

    private static final long serialVersionUID = 1L;

    private final transient ItemController controller = new ItemImpl();

    private final JTextField txtCode = new JTextField(12);
    private final JTextField txtDescription = new JTextField(24);
    private final JTextField txtQty = new JTextField(8);
    private final JTextField txtPrice = new JTextField(12);

    private final DefaultTableModel tableModel = FormUtil.readOnlyModel("Code", "Description", "Qty (stock)", "Unit Price");
    private final JTable table = new JTable(tableModel);

    public ManageItemForm(Frame parent, boolean modal) {
        super(parent, "Manage Item", modal);
        buildUi();
        loadTable();
        pack();
        setLocationRelativeTo(parent);
    }

    private void buildUi() {
        txtCode.setName("txtCode");
        txtDescription.setName("txtDescription");
        txtQty.setName("txtQty");
        txtPrice.setName("txtPrice");
        table.setName("tblItems");

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));
        FormUtil.addRow(form, 0, "Item Code", txtCode);
        FormUtil.addRow(form, 1, "Description", txtDescription);
        FormUtil.addRow(form, 2, "Qty (stock)", txtQty);
        FormUtil.addRow(form, 3, "Unit Price", txtPrice);

        FormUtil.formatMoneyColumns(table, 3);
        table.getColumnModel().getColumn(1).setPreferredWidth(260);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int r = table.getSelectedRow();
                txtCode.setText(String.valueOf(tableModel.getValueAt(r, 0)));
                txtDescription.setText(String.valueOf(tableModel.getValueAt(r, 1)));
                txtQty.setText(String.valueOf(tableModel.getValueAt(r, 2)));
                txtPrice.setText(String.valueOf(tableModel.getValueAt(r, 3)));
            }
        });
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(560, 200));
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

        JPanel buttons = FormUtil.buttonBar(
                FormUtil.button("Add", "btnAdd", e -> onAdd()),
                FormUtil.button("Update", "btnUpdate", e -> onUpdate()),
                FormUtil.button("Delete", "btnDelete", e -> onDelete()),
                FormUtil.button("Search", "btnSearch", e -> onSearch()),
                FormUtil.button("Clear", "btnClear", e -> clearForm()));

        setLayout(new BorderLayout());
        add(form, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    private void onAdd() {
        FormUtil.run(this, () -> {
            if (controller.addItem(readForm())) {
                FormUtil.info(this, "Item added.");
                clearForm();
                loadTable();
            } else {
                FormUtil.info(this, "Item was not added.");
            }
        });
    }

    private void onUpdate() {
        FormUtil.run(this, () -> {
            if (controller.updateItem(readForm())) {
                FormUtil.info(this, "Item updated.");
                loadTable();
            } else {
                FormUtil.info(this, "Item code not found.");
            }
        });
    }

    private void onDelete() {
        String code = txtCode.getText().trim();
        if (code.isEmpty()) {
            FormUtil.info(this, "Isi Item Code atau pilih baris di tabel.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Delete item " + code + "?", "Confirm",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        FormUtil.run(this, () -> {
            if (controller.deleteItem(code)) {
                FormUtil.info(this, "Item deleted.");
                clearForm();
                loadTable();
            } else {
                FormUtil.info(this, "Item code not found.");
            }
        });
    }

    private void onSearch() {
        FormUtil.run(this, () -> {
            Item i = controller.searchItem(txtCode.getText().trim());
            if (i == null) {
                FormUtil.info(this, "Item not found.");
            } else {
                txtDescription.setText(i.getDescription());
                txtQty.setText(String.valueOf(i.getQty()));
                txtPrice.setText(String.valueOf(i.getUnitPrice()));
            }
        });
    }

    private Item readForm() {
        int qty;
        double price;
        try {
            qty = Integer.parseInt(txtQty.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Qty harus berupa bilangan bulat.");
        }
        try {
            price = Double.parseDouble(txtPrice.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Unit price harus berupa angka.");
        }
        return new Item(txtCode.getText().trim(), txtDescription.getText().trim(), qty, price);
    }

    private void clearForm() {
        txtCode.setText("");
        txtDescription.setText("");
        txtQty.setText("");
        txtPrice.setText("");
        table.clearSelection();
        txtCode.requestFocus();
    }

    private void loadTable() {
        tableModel.setRowCount(0);
        try {
            for (Item i : controller.getAllItems()) {
                tableModel.addRow(new Object[]{i.getCode(), i.getDescription(), i.getQty(), i.getUnitPrice()});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}