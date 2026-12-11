package com.library.model;

import java.time.Year;

public abstract class libraryItem {
    public static final int MIN_YEAR = 1450;
    private int id;
    private String title;
    private int year;

    protected libraryItem(int id, String title, int year){
        if(title == null || title.trim().isEmpty()){
            throw new IllegalArgumentException("Title cannot be empty.");
        }
        if(year < MIN_YEAR || year > Year.now().getValue()){
            throw new IllegalArgumentException("Year must be a whole number between " + MIN_YEAR + " and " + Year.now().getValue() + ".");
        }
        this.id = id;
        this.title = title.trim();
        this.year = year;
    }

    public static int maxYear(){return Year.now().getValue();}
    public int getId(){return id;}
    public String getTitle(){return title;}
    public int getYear(){return year;}

    public void setTitle(String title){
        if(title == null || title.trim().isEmpty()){
            throw new IllegalArgumentException("Title cannot be empty.");
        }
        this.title = title.trim();
    }


    public void setYear(int year){
        if(year < MIN_YEAR || year > Year.now().getValue()){
            throw new IllegalArgumentException("Year must be a whole number between " + MIN_YEAR + " and " + Year.now().getValue() + ".");
        }
        this.year = year;
    }

    public abstract String getDetails();
    public abstract String getCreator();
    public abstract String getSummary();
    public abstract int getReturnDays();

    @Override
    public String toString(){
        return getClass().getSimpleName() + "[id=" + id + ", title=" + title + ", year=" + year + "]";
    }
}