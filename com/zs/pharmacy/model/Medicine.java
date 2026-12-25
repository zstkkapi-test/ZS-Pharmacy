package com.zs.pharmacy;

import java.util.List;

public class Medicine {
    private String id;
    private String name;
    private String brand;
    private String composition;
    private List<String> uses;
    private String scheduleType;       // "Morning,Afternoon, Night - After food / Before food"
    private boolean prescriptionNeeded;
    private int stock;
    private double price;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getComposition() { return composition; }
    public void setComposition(String composition) { this.composition = composition; }

    public List<String> getUses() { return uses; }
    public void setUses(List<String> uses) { this.uses = uses; }

    public String getScheduleType() { return scheduleType; }
    public void setScheduleType(String scheduleType) { this.scheduleType = scheduleType; }

    public boolean isPrescriptionNeeded() { return prescriptionNeeded; }
    public void setPrescriptionNeeded(boolean prescriptionNeeded) { this.prescriptionNeeded = prescriptionNeeded; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    @Override
    public String toString() {
        return "Id: " + id
                + ", name: " + name
                + ", brand: " + brand
                + ", composition: " + composition
                + ", uses: " + uses
                + ", scheduleType: " + scheduleType
                + ", prescriptionNeeded: " + prescriptionNeeded
                + ", stock: " + stock
                + ", price: " + price;
    }
}
