package com.library.service;

import com.library.model.Borrowable;
import com.library.model.libraryItem;

import java.util.ArrayList;

public class Library {
    private ArrayList<libraryItem> items = new ArrayList<>();
    private int nextId = 1;

    public int generateId() {
        int id = nextId;
        nextId++;
        return id;
    }

    public void add(libraryItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item cannot be null.");
        }
        items.add(item);
    }

    public boolean remove(int id) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId() == id) {
                items.remove(i);
                return true;
            }
        }
        return false;
    }

    public boolean update(libraryItem newItem) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId() == newItem.getId()) {
                items.set(i, newItem);
                return true;
            }
        }
        return false;
    }

    public libraryItem findById(int id) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId() == id) {
                return items.get(i);
            }
        }
        return null;
    }

    public ArrayList<libraryItem> getAll() {
        return new ArrayList<>(items);
    }

    public ArrayList<libraryItem> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAll();
        }

        String text = keyword.trim().toLowerCase();
        ArrayList<libraryItem> results = new ArrayList<>();

        for (int i = 0; i < items.size(); i++) {
            libraryItem item = items.get(i);
            String title = item.getTitle().toLowerCase();
            String creator = item.getCreator().toLowerCase();

            if (title.contains(text) || creator.contains(text)) {
                results.add(item);
            }
        }
        return results;
    }

    public void borrow(int id, String name) {
        libraryItem item = findById(id);
        if (!(item instanceof Borrowable)) {
            throw new IllegalArgumentException("This item cannot be borrowed.");
        }
        Borrowable borrowable = (Borrowable) item;
        borrowable.borrow(name);
    }

    public void returnItem(int id) {
        libraryItem item = findById(id);
        if (!(item instanceof Borrowable)) {
            throw new IllegalArgumentException("This item cannot be returned.");
        }
        Borrowable borrowable = (Borrowable) item;
        borrowable.returnItem();
    }
}