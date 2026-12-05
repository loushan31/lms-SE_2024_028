package lms.ui;

import lms.Model.*;
import lms.Service.Library;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MainFrame extends JFrame {

    private Library library;
    private DefaultTableModel tableModel;
    private JTable itemTable;

    public MainFrame(Library library) {

        this.library = library;

        setTitle("Library Management System");
        setSize(820, 460);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(10, 10));

        // NORTH - heading
        JLabel heading = new JLabel("Library Management System");
        heading.setFont(new Font("Arial", Font.BOLD, 20));
        heading.setHorizontalAlignment(JLabel.CENTER);

        add(heading, BorderLayout.NORTH);

        // CENTER - item table
        String[] columns = {"ID", "Title", "Type", "Detail", "Status"};

        tableModel = new DefaultTableModel(columns, 0);
        itemTable = new JTable(tableModel);

        JScrollPane scrollPane = new JScrollPane(itemTable);
        add(scrollPane, BorderLayout.CENTER);

        // WEST - add item form
        JPanel formPanel = new JPanel(new GridLayout(0, 2, 6, 8));
        formPanel.setBorder(
                BorderFactory.createTitledBorder("New Item")
        );

        JComboBox<String> typeBox = new JComboBox<>(
                new String[]{"Book", "DVD", "Magazine"}
        );

        JTextField idField = new JTextField(12);
        JTextField titleField = new JTextField(12);
        JTextField detailField = new JTextField(12);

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

        // Wrapper stops the form stretching vertically
        JPanel westPanel = new JPanel(new BorderLayout());
        westPanel.add(formPanel, BorderLayout.NORTH);

        add(westPanel, BorderLayout.WEST);

        // SOUTH - status and buttons
        JPanel bottomPanel = new JPanel(new BorderLayout());

        JLabel statusLabel = new JLabel("Ready");

        JButton borrowButton = new JButton("Borrow");
        JButton returnButton = new JButton("Return");

        JPanel buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        buttonPanel.add(borrowButton);
        buttonPanel.add(returnButton);

        bottomPanel.add(statusLabel, BorderLayout.WEST);
        bottomPanel.add(buttonPanel, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);

        // Some spacing around the window
        ((JPanel) getContentPane()).setBorder(
                new EmptyBorder(10, 10, 10, 10)
        );

        refreshTable();
    }

    public void refreshTable() {

        tableModel.setRowCount(0);

        for (LibraryItem item : library.getItems()) {

            String type = item.getClass().getSimpleName();
            String detail = "";

            if (item instanceof Book book) {
                detail = book.getAuthor();

            } else if (item instanceof DVD dvd) {
                detail = dvd.getDurationMinutes() + " min";

            } else if (item instanceof Magazine magazine) {
                detail = "Issue " + magazine.getIssueNumber();
            }

            String status = item.isBorrowed()
                    ? "Borrowed"
                    : "Available";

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
}
