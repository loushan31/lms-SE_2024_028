package lms.Service;

import lms.Model.*;
import lms.exception.ItemNotAvailableException;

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
}
