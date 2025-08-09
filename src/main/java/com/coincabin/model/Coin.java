package com.coincabin.model;

public class Coin {
    private Long id;
    private String name;
    private String symbol;
    private double price;

    public Coin() {}

    public Coin(Long id, String name, String symbol, double price) {
        this.id = id;
        this.name = name;
        this.symbol = symbol;
        this.price = price;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSymbol() { return symbol; }
    public void setSymbol(String symbol) { this.symbol = symbol; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
}
