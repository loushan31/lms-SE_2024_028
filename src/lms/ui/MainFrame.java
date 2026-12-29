package lms.ui;

import lms.Model.LibraryItem;
import lms.Model.Member;
import lms.Service.LibraryController;
import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MainFrame extends JFrame {

    private final LibraryController controller;

    private DefaultTableModel tableModel;
    private JTable itemTable;

    private JComboBox<String> typeBox;
    private JComboBox<String> memberBox;

    private JTextField idField;
    private JTextField titleField;
    private JTextField detailField;
    private JTextField searchField;

    private JLabel statusLabel;

    public MainFrame(LibraryController controller) {

        this.controller = controller;

        setTitle("Library Management System");
        setSize(820, 460);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10, 10));

        ((JPanel) getContentPane()).setBorder(
                new EmptyBorder(10, 10, 10, 10)
        );

        // NORTH - Heading and Search
        JPanel northPanel = new JPanel(new BorderLayout());

        JLabel heading = new JLabel("Library Management System");
        heading.setFont(new Font("Arial", Font.BOLD, 20));
        heading.setHorizontalAlignment(JLabel.CENTER);

        northPanel.add(heading, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER)
        );

        searchField = new JTextField(20);

        JButton searchButton = new JButton("Search");

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        northPanel.add(searchPanel, BorderLayout.SOUTH);

        add(northPanel, BorderLayout.NORTH);

        // CENTER - Library Items Table
        String[] columns = {
                "ID", "Title", "Type", "Detail", "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        itemTable = new JTable(tableModel);

        itemTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        JScrollPane scrollPane = new JScrollPane(itemTable);

        add(scrollPane, BorderLayout.CENTER);

        // WEST - Add Item Form
        JPanel formPanel = new JPanel(
                new GridLayout(0, 2, 6, 8)
        );

        formPanel.setBorder(
                BorderFactory.createTitledBorder("New Item")
        );

        typeBox = new JComboBox<>(
                new String[]{"Book", "DVD", "Magazine"}
        );

        idField = new JTextField(12);
        titleField = new JTextField(12);
        detailField = new JTextField(12);

        JButton addButton = new JButton("Add Item");

        formPanel.add(new JLabel("Type:"));
        formPanel.add(typeBox);

        formPanel.add(new JLabel("ID:"));
        formPanel.add(idField);

        formPanel.add(new JLabel("Title:"));
        formPanel.add(titleField);

        formPanel.add(new JLabel("Detail:"));
        formPanel.add(detailField);

        formPanel.add(new JLabel(""));
        formPanel.add(addButton);

        JPanel westPanel = new JPanel(new BorderLayout());

        westPanel.add(formPanel, BorderLayout.NORTH);

        add(westPanel, BorderLayout.WEST);

        // SOUTH - Status, Member and Buttons
        JPanel bottomPanel = new JPanel(new BorderLayout());

        statusLabel = new JLabel("Ready");

        memberBox = new JComboBox<>();

        for (Member member : controller.getMembers()) {
            memberBox.addItem(
                    member.getMemberId() + " - " + member.getName()
            );
        }

        JButton borrowButton = new JButton("Borrow");
        JButton returnButton = new JButton("Return");
        JButton reportButton = new JButton("Loan Report");

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        buttonPanel.add(new JLabel("Member:"));
        buttonPanel.add(memberBox);
        buttonPanel.add(borrowButton);
        buttonPanel.add(returnButton);
        buttonPanel.add(reportButton);

        bottomPanel.add(statusLabel, BorderLayout.WEST);
        bottomPanel.add(buttonPanel, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);

        // Button Events
        addButton.addActionListener(e -> onAdd());

        borrowButton.addActionListener(e -> onBorrow());

        returnButton.addActionListener(e -> onReturn());

        searchButton.addActionListener(e -> refreshTable());

        searchField.addActionListener(e -> refreshTable());

        reportButton.addActionListener(e -> onLoanReport());

        refreshTable();
    }

    // Refresh the Library Items Table
    public void refreshTable() {

        tableModel.setRowCount(0);

        for (LibraryItem item : controller.search(searchField.getText())) {

            String type = item.getClass().getSimpleName();

            String detail = controller.getItemDetail(item);

            String status = "Available";

            if (item.isBorrowed() && item.getBorrower() != null) {
                status = "On loan: " +
                        item.getBorrower().getName();
            }

            Object[] row = {
                    item.getId(),
                    item.getTitle(),
                    type,
                    detail,
                    status
            };

            tableModel.addRow(row);
        }
    }

    // Add New Item
    private void onAdd() {

        try {
            String type = (String) typeBox.getSelectedItem();

            String id = idField.getText().trim();

            String title = titleField.getText().trim();

            String detail = detailField.getText().trim();

            controller.addItem(type, id, title, detail);

            idField.setText("");
            titleField.setText("");
            detailField.setText("");

            refreshTable();

            statusLabel.setText(id + " added successfully");

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Invalid Input",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    // Borrow Selected Item
    private void onBorrow() {

        int row = itemTable.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select an item first.",
                    "No Item Selected",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        if (memberBox.getSelectedItem() == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select a member.",
                    "No Member Selected",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        String itemId = tableModel.getValueAt(row, 0).toString();

        String selectedMember = memberBox.getSelectedItem().toString();

        String memberId = selectedMember.split(" - ", 2)[0];

        try {

            controller.borrow(itemId, memberId);

            refreshTable();

            statusLabel.setText(
                    itemId + " borrowed by " + memberId
            );

        } catch (ItemNotAvailableException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Borrowing Error",
                    JOptionPane.WARNING_MESSAGE
            );

            statusLabel.setText(
                    "Cannot borrow: " + e.getMessage()
            );

        } catch (MemberNotFoundException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Member Error",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    // Return Selected Item
    private void onReturn() {

        int row = itemTable.getSelectedRow();

        if (row == -1) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select an item first.",
                    "No Item Selected",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        String itemId = tableModel.getValueAt(row, 0).toString();

        try {

            controller.giveBack(itemId);

            refreshTable();

            statusLabel.setText(
                    itemId + " returned successfully"
            );

        } catch (ItemNotAvailableException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Return Error",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (MemberNotFoundException e) {

            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Member Error",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    // Display Loan Report
    private void onLoanReport() {

        String report = controller.loanReport();

        JOptionPane.showMessageDialog(
                this,
                report,
                "Loan Report",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
