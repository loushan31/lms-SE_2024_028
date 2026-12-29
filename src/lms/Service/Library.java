package lms.Service;

import lms.Model.*;
import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Library {

    private final Repository<LibraryItem> items =
            new Repository<>(LibraryItem::getId);

    private final Repository<Member> members =
            new Repository<>(Member::getMemberId);

    public void addItem(LibraryItem item) {
        items.add(item);
    }

    public void addItem(Book book) {
        items.add(book);
    }

    public void addItem(DVD dvd) {
        items.add(dvd);
    }

    public void addMember(Member member) {
        members.add(member);
    }

    public boolean hasItem(String id) {
        return items.exists(id);
    }

    public Member findMember(String memberId) {
        return members.findById(memberId)
                .orElseThrow(() ->
                        new MemberNotFoundException(memberId));
    }

    public LibraryItem findItem(String itemId)
            throws ItemNotAvailableException {

        return items.findById(itemId)
                .orElseThrow(() ->
                        new ItemNotAvailableException(
                                "No item with id '" + itemId + "'"));
    }

    public void borrowItem(String itemId, String memberId)
            throws ItemNotAvailableException {

        LibraryItem item = findItem(itemId);
        Member member = findMember(memberId);

        item.loan(member);
    }

    public void returnItem(String itemId)
            throws ItemNotAvailableException {

        LibraryItem item = findItem(itemId);
        item.returnItem();
    }

    public void lend(Loanable thing, Member member)
            throws ItemNotAvailableException {

        thing.loan(member);
    }

    public void reserveIfPossible(LibraryItem item, Member member) {

        if (item instanceof Reservable reservable) {
            reservable.reserve(member);
        }
    }

    public void printMembersByActivity() {
        List<Member> sortedMembers =
                new ArrayList<>(members.findAll());

        Collections.sort(sortedMembers);

        for (Member member : sortedMembers) {
            System.out.println(
                    member.getName() + " (" +
                            member.getBorrowedCount() + " borrowed)");
        }
    }

    public List<LibraryItem> getItems() {
        return items.findAll();
    }

    public List<Member> getMembers() {
        return members.findAll();
    }

    // Search by title, ID or book author
    public List<LibraryItem> search(String text) {

        String keyword = text == null
                ? ""
                : text.toLowerCase().trim();

        return items.search(item -> {

            boolean match =
                    item.getTitle().toLowerCase().contains(keyword)
                            || item.getId().toLowerCase().contains(keyword);

            if (item instanceof Book book) {
                match = match ||
                        book.getAuthor().toLowerCase()
                                .contains(keyword);
            }

            return match;
        });
    }

    // Count currently borrowed items for each member
    public Map<String, Long> loansPerMember() {

        return items.findAll()
                .stream()
                .filter(LibraryItem::isBorrowed)
                .collect(Collectors.groupingBy(
                        item -> item.getBorrower().getName(),
                        TreeMap::new,
                        Collectors.counting()
                ));
    }

    // Available items sorted by title
    public List<LibraryItem> availableItems() {

        return items.findAll()
                .stream()
                .filter(item -> !item.isBorrowed())
                .sorted(Comparator.comparing(
                        LibraryItem::getTitle))
                .toList();
    }

    // Own stream query: borrowed book titles
    public List<String> borrowedBookTitles() {

        return items.findAll()
                .stream()
                .filter(LibraryItem::isBorrowed)
                .filter(item -> item instanceof Book)
                .map(LibraryItem::getTitle)
                .sorted()
                .toList();
    }
}
