package lms;

import lms.Model.*;
import lms.Service.Library;
import lms.ui.MainFrame;

import javax.swing.SwingUtilities;

public class GuiMain {

    public static void main(String[] args) {

        Library library = new Library();

        // Add sample library items
        Book book1 = new Book(
                "B001", "Clean Code", "Robert C. Martin"
        );

        Book book2 = new Book(
                "B002", "Refactoring", "Martin Fowler"
        );

        DVD dvd1 = new DVD(
                "D001", "Introduction to Algorithms", 120
        );

        Magazine magazine1 = new Magazine(
                "G001", "Software Weekly", 42
        );

        library.addItem(book1);
        library.addItem(book2);
        library.addItem(dvd1);
        library.addItem(magazine1);

        // Add members
        Student student = new Student(
                "M001", "Nadeesha Perera"
        );

        Staff staff = new Staff(
                "M002", "Mr. Kasun Silva"
        );

        library.addMember(student);
        library.addMember(staff);

        // Open the GUI
        SwingUtilities.invokeLater(() -> {
            new MainFrame(library).setVisible(true);
        });
    }
}
