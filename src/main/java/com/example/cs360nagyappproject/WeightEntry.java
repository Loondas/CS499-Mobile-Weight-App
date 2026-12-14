package com.example.cs360nagyappproject;

public class WeightEntry {
    private final long id;
    private final long userId;
    private final String weight;
    private final String date;

    public WeightEntry(long id, long userId, String weight, String date) {
        this.id = id;
        this.userId = userId;
        this.weight = weight;
        this.date = date;
    }

    public long getId() {
        return id;
    }

    public String getWeight() {
        return weight;
    }

    public String getDate() {
        return date;
    }
}
