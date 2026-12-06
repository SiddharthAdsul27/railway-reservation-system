package com.bandwagon.railway_reservation_system.entity;

import jakarta.persistence.*;


import java.time.LocalTime;

@Entity
@Table(name = "train_stops")
public class TrainStop {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "train_id", nullable = false)
    private Train train;

    @ManyToOne
    @JoinColumn(name = "station_id", nullable = false)
    private Station station;

    @Column(nullable = false)
    private Integer stopOrder;

    @Column
    private LocalTime arrivalTime;
    @Column
    private LocalTime departureTime;
    @Column(nullable = false)
    private Integer distanceFromSourceKm;

    public TrainStop() {
    }

    public LocalTime getArrivalTime() {
        return arrivalTime;
    }

    public void setArrivalTime(LocalTime arrivalTime) {
        this.arrivalTime = arrivalTime;
    }

    public LocalTime getDepartureTime() {
        return departureTime;
    }

    public void setDepartureTime(LocalTime departureTime) {
        this.departureTime = departureTime;
    }

    public Integer getDistanceFromSourceKm() {
        return distanceFromSourceKm;
    }

    public void setDistanceFromSourceKm(Integer distanceFromSourceKm) {
        this.distanceFromSourceKm = distanceFromSourceKm;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Station getStation() {
        return station;
    }

    public void setStation(Station station) {
        this.station = station;
    }

    public Integer getStopOrder() {
        return stopOrder;
    }

    public void setStopOrder(Integer stopOrder) {
        this.stopOrder = stopOrder;
    }

    public Train getTrain() {
        return train;
    }

    public void setTrain(Train train) {
        this.train = train;
    }
}
