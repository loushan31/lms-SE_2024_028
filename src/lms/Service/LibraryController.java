package lms.Service;

import lms.Model.*;
import lms.exception.ItemNotAvailableException;
import java.util.List;
import java.util.Map;

import java.util.List;

public class LibraryController {

    private final Library library;

    public LibraryController(Library library) {
        this.library = library;
    }

    public void addItem(String type, String id, String title, String detail) {

        if (library.hasItem(id)) {
            throw new IllegalArgumentException(
                    "Item ID already exists.");
        }

        LibraryItem item;

        switch (type) {
            case "Book":
                item = new Book(id, title, detail);
                break;

            case "DVD":
                try {
                    int minutes = Integer.parseInt(detail.trim());
                    item = new DVD(id, title, minutes);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException(
                            "Duration must be a whole number");
                }
                break;

            case "Magazine":
                try {
                    int issue = Integer.parseInt(detail.trim());
                    item = new Magazine(id, title, issue);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException(
                            "Issue number must be a whole number");
                }
                break;

            default:
                throw new IllegalArgumentException(
                        "Invalid item type");
        }

        library.addItem(item);
    }

    public void borrow(String itemId, String memberId)
            throws ItemNotAvailableException {

        library.borrowItem(itemId, memberId);
    }

    public void giveBack(String itemId)
            throws ItemNotAvailableException {

        library.returnItem(itemId);
    }

    public List<LibraryItem> getItems() {
        return library.getItems();
    }

    public List<Member> getMembers() {
        return library.getMembers();
    }

    public String getItemDetail(LibraryItem item) {

        if (item instanceof Book book) {
            return book.getAuthor();
        }

        if (item instanceof DVD dvd) {
            return dvd.getDurationMinutes() + " min";
        }

        if (item instanceof Magazine magazine) {
            return "Issue " + magazine.getIssueNumber();
        }

        return "";
    }
    public List<LibraryItem> search(String text) {

        if (text == null || text.isBlank()) {
            return library.getItems();
        }

        return library.search(text);
    }

    public String loanReport() {

        StringBuilder report = new StringBuilder();

        report.append("Items currently on loan:\n");

        Map<String, Long> loans = library.loansPerMember();

        if (loans.isEmpty()) {
            report.append("No items currently borrowed.\n");
        } else {
            for (Map.Entry<String, Long> entry : loans.entrySet()) {
                report.append(entry.getKey())
                        .append(": ")
                        .append(entry.getValue())
                        .append("\n");
            }
        }

        report.append("\nAvailable: ")
                .append(library.availableItems().size());

        report.append("\n\nBorrowed book titles:\n");

        List<String> titles = library.borrowedBookTitles();

        if (titles.isEmpty()) {
            report.append("None");
        } else {
            for (String title : titles) {
                report.append("- ").append(title).append("\n");
            }
        }

        return report.toString();
    }

}
