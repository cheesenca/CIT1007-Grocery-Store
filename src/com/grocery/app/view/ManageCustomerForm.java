package com.grocery.app.view;

import com.grocery.app.controller.CustomerController;
import com.grocery.app.controller.impl.CustomerImpl;
import com.grocery.app.model.Customer;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Frame;
import java.awt.GridBagLayout;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class ManageCustomerForm extends JDialog {

    private final CustomerController controller = new CustomerImpl();

    private final JTextField txtId = new JTextField(12);
    private final JTextField txtName = new JTextField(20);
    private final JTextField txtAddress = new JTextField(20);
    private final JTextField txtSalary = new JTextField(12);

    private final DefaultTableModel tableModel = FormUtil.readOnlyModel("ID", "Name", "Address", "Salary");
    private final JTable table = new JTable(tableModel);

    public ManageCustomerForm(Frame parent, boolean modal) {
        super(parent, "Manage Customer", modal);
        buildUi();
        loadTable();
        pack();
        setLocationRelativeTo(parent);
    }

    private void buildUi() {
        txtId.setName("txtId");
        txtName.setName("txtName");
        txtAddress.setName("txtAddress");
        txtSalary.setName("txtSalary");
        table.setName("tblCustomers");

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 12, 6, 12));
        FormUtil.addRow(form, 0, "Customer ID", txtId);
        FormUtil.addRow(form, 1, "Name", txtName);
        FormUtil.addRow(form, 2, "Address", txtAddress);
        FormUtil.addRow(form, 3, "Salary", txtSalary);

        FormUtil.formatMoneyColumns(table, 3);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                fillFormFromRow(table.getSelectedRow());
            }
        });
        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(520, 180));
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

        JButton btnAdd = FormUtil.button("Add", "btnAdd", e -> onAdd());
        JButton btnUpdate = FormUtil.button("Update", "btnUpdate", e -> onUpdate());
        JButton btnDelete = FormUtil.button("Delete", "btnDelete", e -> onDelete());
        JButton btnSearch = FormUtil.button("Search", "btnSearch", e -> onSearch());
        JButton btnClear = FormUtil.button("Clear", "btnClear", e -> clearForm());
        JPanel buttons = FormUtil.buttonBar(btnAdd, btnUpdate, btnDelete, btnSearch, btnClear);

        setLayout(new BorderLayout());
        add(form, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    private void onAdd() {
        FormUtil.run(this, () -> {
            Customer c = readForm();
            if (controller.addCustomer(c)) {
                JOptionPane.showMessageDialog(this, "Customer added.");
                clearForm();
                loadTable();
            } else {
                JOptionPane.showMessageDialog(this, "Customer was not added.");
            }
        });
    }

    private void onUpdate() {
        FormUtil.run(this, () -> {
            Customer c = readForm();
            if (controller.updateCustomer(c)) {
                JOptionPane.showMessageDialog(this, "Customer updated.");
                loadTable();
            } else {
                JOptionPane.showMessageDialog(this, "Customer ID not found.");
            }
        });
    }

    private void onDelete() {
        String id = txtId.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Isi Customer ID atau pilih baris di tabel.");
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this, "Delete customer " + id + "?",
                "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        FormUtil.run(this, () -> {
            if (controller.deleteCustomer(id)) {
                JOptionPane.showMessageDialog(this, "Customer deleted.");
                clearForm();
                loadTable();
            } else {
                JOptionPane.showMessageDialog(this, "Customer ID not found.");
            }
        });
    }

    private void onSearch() {
        FormUtil.run(this, () -> {
            Customer c = controller.searchCustomer(txtId.getText().trim());
            if (c == null) {
                JOptionPane.showMessageDialog(this, "Customer not found.");
            } else {
                txtName.setText(c.getName());
                txtAddress.setText(c.getAddress());
                txtSalary.setText(String.valueOf(c.getSalary()));
            }
        });
    }

    private Customer readForm() {
        double salary;
        try {
            salary = Double.parseDouble(txtSalary.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Salary harus berupa angka.");
        }
        return new Customer(txtId.getText().trim(), txtName.getText().trim(),
                txtAddress.getText().trim(), salary);
    }

    private void fillFormFromRow(int row) {
        txtId.setText(String.valueOf(tableModel.getValueAt(row, 0)));
        txtName.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        txtAddress.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        txtSalary.setText(String.valueOf(tableModel.getValueAt(row, 3)));
    }

    private void clearForm() {
        txtId.setText("");
        txtName.setText("");
        txtAddress.setText("");
        txtSalary.setText("");
        table.clearSelection();
        txtId.requestFocus();
    }

    private void loadTable() {
        tableModel.setRowCount(0);
        try {
            List<Customer> list = controller.getAllCustomers();
            for (Customer c : list) {
                tableModel.addRow(new Object[]{c.getId(), c.getName(), c.getAddress(), c.getSalary()});
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}