package com.library.model;

public class Magazine extends libraryItem implements Borrowable {
    private int issueNumber;
    private String borrowerName;

    public Magazine(int id, String title, int year, int issueNumber){
        super(id, title, year);
        if(issueNumber < 1){
            throw new IllegalArgumentException("Issue number must be a positive whole number.");
        }
        this.issueNumber = issueNumber;
        this.borrowerName = null;
    }

    public int getIssueNumber(){
        return issueNumber;
    }

    public void setIssueNumber(int issueNumber){
        if(issueNumber < 1){
            throw new IllegalArgumentException("Issue number must be a positive whole number.");
        }
        this.issueNumber = issueNumber;
    }

    @Override
    public void borrow(String name){
        if(borrowerName != null){
            throw new IllegalStateException("This magazine is already borrowed by " + borrowerName + ".");
        }
        if(name == null || name.trim().isEmpty()){
            throw new IllegalArgumentException("Borrower name cannot be empty.");
        }
        borrowerName = name.trim();
    }

    @Override
    public void returnItem(){
        if(borrowerName == null){
            throw new IllegalStateException("This magazine is not currently borrowed.");
        }
        borrowerName = null;
    }

    @Override
    public boolean isBorrowed(){return borrowerName != null;}

    @Override
    public String getBorrowerName(){return borrowerName;}

    @Override
    public String getDetails(){
        String status = "Available";
        if(isBorrowed()){
            status = "Borrowed by " + borrowerName;
        }
        return "Magazine: \"" + getTitle() + "\"\nIssue: #" + issueNumber + "\nYear: " + getYear() + "\nStatus: " + status;
    }

    @Override
    public String getCreator(){return "";}

    @Override
    public String getSummary(){
        return "#" + getId() + " " + getTitle() + " (Issue #" + issueNumber + ")";
    }

    @Override
    public int getReturnDays(){return 7;}

    @Override
    public String toString(){
        return "Magazine[id=" + getId() + ", title=" + getTitle() + ", year=" + getYear() + ", issue=" + issueNumber + ", borrowed=" + isBorrowed() + "]";
    }
}