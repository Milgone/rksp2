package ru.rksp.Kondrya.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public class ParkingEventData {

    @JsonProperty("идентификатор")
    private String identifier;

    @JsonProperty("госномер")
    private String carNumber;

    @JsonProperty("номер_парковки")
    private String parkingNumber;

    @JsonProperty("стоимость")
    private BigDecimal cost;

    @JsonProperty("способ_оплаты")
    private String paymentMethod;

    @JsonProperty("дата_события")
    private String eventDate;

    public ParkingEventData() {
    }

    public String getIdentifier() {
        return identifier;
    }

    public void setIdentifier(String identifier) {
        this.identifier = identifier;
    }

    public String getCarNumber() {
        return carNumber;
    }

    public void setCarNumber(String carNumber) {
        this.carNumber = carNumber;
    }

    public String getParkingNumber() {
        return parkingNumber;
    }

    public void setParkingNumber(String parkingNumber) {
        this.parkingNumber = parkingNumber;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public void setCost(BigDecimal cost) {
        this.cost = cost;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getEventDate() {
        return eventDate;
    }

    public void setEventDate(String eventDate) {
        this.eventDate = eventDate;
    }
}
