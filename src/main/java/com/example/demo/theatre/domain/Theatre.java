package com.example.demo.theatre.domain;

/**
 * Domain entity representing a B2B theatre partner's venue.
 */
public class Theatre {
    private Long id;
    private String name;
    private String city;
    private String address;
    private int totalCapacity;
    private String contactEmail;
    private boolean active;

    public Theatre() {}

    public Theatre(Long id, String name, String city, String address,
                   int totalCapacity, String contactEmail, boolean active) {
        this.id = id; this.name = name; this.city = city; this.address = address;
        this.totalCapacity = totalCapacity; this.contactEmail = contactEmail; this.active = active;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public int getTotalCapacity() { return totalCapacity; }
    public void setTotalCapacity(int totalCapacity) { this.totalCapacity = totalCapacity; }
    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}

