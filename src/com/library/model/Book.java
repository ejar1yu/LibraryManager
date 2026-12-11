package com.library.model;

public class Book extends libraryItem implements Borrowable {
        public static final String[] genres = {"Fantasy", "Mystery", "Science Fiction", "Fiction", "Non-Fiction",
                "Biography", "History", "Science", "Technology", "Other"};

        private String author;
        private String genre;
        private String borrowerName;

        public Book(int id, String title, String author, int year, String genre) {
            super(id, title, year);
            if (author == null || author.trim().isEmpty()) {
                throw new IllegalArgumentException("Author cannot be empty.");
            }
            if (genre == null || genre.trim().isEmpty()) {
                throw new IllegalArgumentException("Genre must be chosen.");
            }
            this.author = author.trim();
            this.genre = genre.trim();
            this.borrowerName = null;
        }

        public String getAuthor() {
            return author;
        }
        public String getGenre() {
            return genre;
        }


        public void setAuthor(String author) {
        if (author == null || author.trim().isEmpty()) {
            throw new IllegalArgumentException("Author cannot be empty.");
        }
        this.author = author.trim();
        }

        public void setGenre(String genre) {
            if (genre == null || genre.trim().isEmpty()) {
                throw new IllegalArgumentException("Genre must be chosen.");
            }
            this.genre = genre.trim();
        }

        @Override
        public void borrow(String name) {
            if (borrowerName != null) {
                throw new IllegalStateException("This book is already borrowed by " + borrowerName + ".");
            }
            if (name == null || name.trim().isEmpty()) {
                throw new IllegalArgumentException("Borrower name cannot be empty.");
            }
            borrowerName = name.trim();
        }

        @Override
        public void returnItem() {
            if (borrowerName == null) {
                throw new IllegalStateException("This book is not currently borrowed.");
            }
            borrowerName = null;
        }

        @Override
        public boolean isBorrowed() {
            return borrowerName != null;
        }

        @Override
        public String getBorrowerName() {
            return borrowerName;
        }

        @Override
        public String getDetails() {
            String status = "Available";
            if (isBorrowed()) {
                status = "Borrowed by " + borrowerName;
            }
            return "Book: \"" + getTitle() + "\"\nAuthor: " + author + "\nYear: " + getYear()  + "\nGenre: " + genre + "\nStatus: " + status;
        }

        @Override
        public String getCreator() {
            return author;
        }

        @Override
        public String getSummary() {
            return getTitle() + " by " + author;
        }

        @Override
        public int getReturnDays() {
            return 14;
        }

        @Override
        public String toString() {
            return "Book[id=" + getId() + ", title=" + getTitle() + ", author=" + author + ", year=" + getYear() + ", genre=" + genre + ", borrowed=" + isBorrowed() + "]";
        }
    }
