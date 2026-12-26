package lms.Service;

import lms.Model.*;
import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Library {

    private final List<LibraryItem> items = new ArrayList<>();
    private final List<Member> members = new ArrayList<>();


    public void addItem(LibraryItem item) {
        items.add(item);
    }

    public void addItem(Book book) {
        items.add(book);
    }

    public void addItem(DVD dvd) {
        items.add(dvd);
    }

    public boolean hasItem(String id) {

        for (LibraryItem item : items) {
            if (item.getId().equals(id)) {
                return true;
            }
        }

        return false;
    }


    public void addMember(Member member) {
        members.add(member);
    }


    public Member findMember(String memberId) {

        for (Member member : members) {
            if (member.getMemberId().equals(memberId)) {
                return member;
            }
        }

        throw new MemberNotFoundException(memberId);
    }

    public LibraryItem findItem(String itemId)
            throws ItemNotAvailableException {

        for (LibraryItem item : items) {
            if (item.getId().equals(itemId)) {
                return item;
            }
        }

        throw new ItemNotAvailableException(
                "No item with id '" + itemId + "'");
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

    public List<LibraryItem> getItems() {
        return items;
    }

    public List<Member> getMembers() {
        return members;
    }
}
