package com.example.demo.theatre.infrastructure.persistence;

import com.example.demo.show.infrastructure.persistence.ShowJpaEntity;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "theatres")
public class TheatreJpaEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private String city;
    private String address;
    @Column(name = "total_capacity", nullable = false)
    private int totalCapacity;
    @Column(name = "contact_email")
    private String contactEmail;
    @Column(nullable = false)
    private boolean active;

    @OneToMany(mappedBy = "theatre", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<SeatJpaEntity> seats = new ArrayList<>();

    @OneToMany(mappedBy = "theatre", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<ShowJpaEntity> shows = new ArrayList<>();

    public TheatreJpaEntity() {
    }

    public TheatreJpaEntity(Long id, String name, String city, String address, int totalCapacity, String contactEmail, boolean active) {
        this.id = id;
        this.name = name;
        this.city = city;
        this.address = address;
        this.totalCapacity = totalCapacity;
        this.contactEmail = contactEmail;
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String n) {
        this.name = n;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String c) {
        this.city = c;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String a) {
        this.address = a;
    }

    public int getTotalCapacity() {
        return totalCapacity;
    }

    public void setTotalCapacity(int t) {
        this.totalCapacity = t;
    }

    public String getContactEmail() {
        return contactEmail;
    }

    public void setContactEmail(String e) {
        this.contactEmail = e;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean a) {
        this.active = a;
    }

    public List<SeatJpaEntity> getSeats() {
        return seats;
    }

    public void setSeats(List<SeatJpaEntity> s) {
        this.seats = s;
    }

    public List<ShowJpaEntity> getShows() {
        return shows;
    }

    public void setShows(List<ShowJpaEntity> s) {
        this.shows = s;
    }
}
