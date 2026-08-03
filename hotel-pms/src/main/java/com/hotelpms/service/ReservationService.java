package com.hotelpms.service;

import com.hotelpms.dto.ReservationRequest;
import com.hotelpms.entity.Invoice;
import com.hotelpms.entity.Reservation;

import java.util.List;

public interface ReservationService {
    Reservation createReservation(ReservationRequest request);
    Reservation getReservationById(Long id);
    List<Reservation> getAllReservations();
    Reservation checkIn(Long reservationId);
    Invoice checkOut(Long reservationId);
    Reservation cancelReservation(Long reservationId);
}
