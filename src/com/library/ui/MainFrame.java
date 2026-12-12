package com.library.ui;

import com.library.model.Book;
import com.library.model.Borrowable;
import com.library.model.libraryItem;
import com.library.model.Magazine;
import com.library.service.Library;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;

public class MainFrame extends JFrame {
    private Library library = new Library();
    private String keyword = "";

    private JTextField titleField = new JTextField();
    private JTextField authorField = new JTextField();
    private JTextField yearField = new JTextField();
    private JComboBox<String> genreBox = new JComboBox<>(Book.genres);

    private JTextField searchField = new JTextField(15);

    private DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Title", "Author", "Year", "Genre", "Issue", "Status"}, 0) {
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private JTable table = new JTable(tableModel);

    public MainFrame() {
        setTitle("Personal Library Manager");
        setSize(850, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);

        JPanel formPanel = new JPanel(new GridLayout(4, 2, 5, 5));
        formPanel.add(new JLabel("Title:"));
        formPanel.add(titleField);
        formPanel.add(new JLabel("Author:"));
        formPanel.add(authorField);
        formPanel.add(new JLabel("Year:"));
        formPanel.add(yearField);
        formPanel.add(new JLabel("Genre:"));
        formPanel.add(genreBox);

        JButton addBookButton = new JButton("Add Book");
        JButton addMagazineButton = new JButton("Add Magazine");
        JButton updateButton = new JButton("Update Selected");
        JButton clearButton = new JButton("Clear Form");

        JPanel formButtonPanel = new JPanel(new FlowLayout());
        formButtonPanel.add(addBookButton);
        formButtonPanel.add(addMagazineButton);
        formButtonPanel.add(updateButton);
        formButtonPanel.add(clearButton);

        JButton searchButton = new JButton("Search");
        JButton showAllButton = new JButton("Show All");

        JPanel searchPanel = new JPanel(new FlowLayout());
        searchPanel.add(new JLabel("Search title/author:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.add(formPanel, BorderLayout.NORTH);
        northPanel.add(formButtonPanel, BorderLayout.CENTER);
        northPanel.add(searchPanel, BorderLayout.SOUTH);

        JButton editButton = new JButton("Edit Selected");
        JButton deleteButton = new JButton("Delete Selected");
        JButton borrowButton = new JButton("Borrow");
        JButton returnButton = new JButton("Return");

        JPanel bottomPanel = new JPanel(new FlowLayout());
        bottomPanel.add(editButton);
        bottomPanel.add(deleteButton);
        bottomPanel.add(borrowButton);
        bottomPanel.add(returnButton);

        add(northPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        addBookButton.addActionListener(e -> addBook());
        addMagazineButton.addActionListener(e -> addMagazine());
        updateButton.addActionListener(e -> updateSelected());
        clearButton.addActionListener(e -> clearForm());
        searchButton.addActionListener(e -> search());
        showAllButton.addActionListener(e -> showAll());
        editButton.addActionListener(e -> editSelected());
        deleteButton.addActionListener(e -> deleteSelected());
        borrowButton.addActionListener(e -> borrowSelected());
        returnButton.addActionListener(e -> returnSelected());

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    showDetails();
                }
            }
        });

        refreshTable();
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        ArrayList<libraryItem> items = library.search(keyword);

        for (int i = 0; i < items.size(); i++) {
            libraryItem item = items.get(i);

            String author = "-";
            String genre = "Magazine";
            String issue = "-";
            if (item instanceof Book) {
                Book book = (Book) item;
                author = book.getAuthor();
                genre = book.getGenre();
            } else if (item instanceof Magazine) {
                Magazine magazine = (Magazine) item;
                issue = String.valueOf(magazine.getIssueNumber());
            }

            String status = "Available";
            if (item instanceof Borrowable) {
                Borrowable b = (Borrowable) item;
                if (b.isBorrowed()) {
                    status = "Borrowed by " + b.getBorrowerName();
                }
            }

            tableModel.addRow(new Object[]{item.getId(), item.getTitle(), author,
                    item.getYear(), genre, issue, status});
        }
    }

    private libraryItem getSelectedItem() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a row first.");
            return null;
        }
        return library.search(keyword).get(row);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private int readYear() {
        try {
            return Integer.parseInt(yearField.getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Year must be a whole number between "
                    + libraryItem.MIN_YEAR + " and " + libraryItem.maxYear() + ".");
        }
    }

    private void clearForm() {
        titleField.setText("");
        authorField.setText("");
        yearField.setText("");
        genreBox.setSelectedIndex(0);
    }

    private void addBook() {
        try {
            int year = readYear();
            Book book = new Book(library.generateId(), titleField.getText(),
                    authorField.getText(), year, (String) genreBox.getSelectedItem());
            library.add(book);
            clearForm();
            refreshTable();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }


    private void addMagazine() {
        try {
            int year = readYear();
            String issueText = JOptionPane.showInputDialog(this, "Issue number:");
            if (issueText == null) {return;}
            int issue = Integer.parseInt(issueText.trim());
            Magazine magazine = new Magazine(library.generateId(), titleField.getText(), year, issue);
            library.add(magazine);
            clearForm();
            refreshTable();
        } catch (NumberFormatException ex) {
            showError("Issue number must be a whole number.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void editSelected() {
        libraryItem item = getSelectedItem();
        if (item == null) {
            return;
        }
        titleField.setText(item.getTitle());
        yearField.setText(String.valueOf(item.getYear()));
        if (item instanceof Book) {
            Book book = (Book) item;
            authorField.setText(book.getAuthor());
            genreBox.setSelectedItem(book.getGenre());
        }
    }

    private void updateSelected() {
        libraryItem old = getSelectedItem();
        if (old == null) {
            return;
        }
        try {
            int year = readYear();
            libraryItem newItem;
            if (old instanceof Book) {
                newItem = new Book(old.getId(), titleField.getText(), authorField.getText(), year, (String) genreBox.getSelectedItem());
            } else {
                Magazine oldMagazine = (Magazine) old;
                newItem = new Magazine(old.getId(), titleField.getText(), year,
                        oldMagazine.getIssueNumber());
            }

            Borrowable oldBorrowable = (Borrowable) old;
            if (oldBorrowable.isBorrowed()) {
                ((Borrowable) newItem).borrow(oldBorrowable.getBorrowerName());
            }

            library.update(newItem);
            clearForm();
            refreshTable();
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteSelected() {
        libraryItem item = getSelectedItem();
        if (item == null) {
            return;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "Delete " + item.getSummary() + "?", "Confirm delete",
                JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            library.remove(item.getId());
            refreshTable();
        }
    }

    private void search() {
        keyword = searchField.getText();
        refreshTable();
    }

    private void showAll() {
        keyword = "";
        searchField.setText("");
        refreshTable();
    }

    private void borrowSelected() {
        libraryItem item = getSelectedItem();
        if (item == null) {
            return;
        }
        if (((Borrowable) item).isBorrowed()) {
            showError("This item is already borrowed.");
            return;
        }
        String name = JOptionPane.showInputDialog(this, "Borrower's name:");
        if (name == null) {
            return;
        }
        try {
            library.borrow(item.getId(), name);
            refreshTable();
            JOptionPane.showMessageDialog(this,
                    "Please return within " + item.getReturnDays() + " days.");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        }
    }

    private void returnSelected() {
        libraryItem item = getSelectedItem();
        if (item == null) {
            return;
        }
        try {
            library.returnItem(item.getId());
            refreshTable();
        } catch (IllegalStateException ex) {
            showError(ex.getMessage());
        }
    }

    private void showDetails() {
        libraryItem item = getSelectedItem();
        if (item != null) {
            JOptionPane.showMessageDialog(this, item.getDetails());
        }
    }
}