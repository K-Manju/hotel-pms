package com.hotelpms.service.impl;

import com.hotelpms.dto.ReservationRequest;
import com.hotelpms.entity.*;
import com.hotelpms.exception.BadRequestException;
import com.hotelpms.exception.ResourceNotFoundException;
import com.hotelpms.repository.GuestRepository;
import com.hotelpms.repository.InvoiceRepository;
import com.hotelpms.repository.ReservationRepository;
import com.hotelpms.repository.RoomRepository;
import com.hotelpms.service.ReservationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final RoomRepository roomRepository;
    private final GuestRepository guestRepository;
    private final InvoiceRepository invoiceRepository;

    @Override
    public Reservation createReservation(ReservationRequest request) {
        if (!request.getCheckOutDate().isAfter(request.getCheckInDate())) {
            throw new BadRequestException("Check-out date must be after check-in date");
        }

        Guest guest = guestRepository.findById(request.getGuestId())
                .orElseThrow(() -> new ResourceNotFoundException("Guest not found with id: " + request.getGuestId()));

        Room room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + request.getRoomId()));

        List<Room> availableRooms = roomRepository.findAvailableRooms(request.getCheckInDate(), request.getCheckOutDate());
        boolean isAvailable = availableRooms.stream().anyMatch(r -> r.getId().equals(room.getId()));
        if (!isAvailable) {
            throw new BadRequestException("Room " + room.getRoomNumber() + " is not available for the selected dates");
        }

        if (request.getNumberOfGuests() > room.getCapacity()) {
            throw new BadRequestException("Number of guests exceeds room capacity of " + room.getCapacity());
        }

        Reservation reservation = Reservation.builder()
                .guest(guest)
                .room(room)
                .checkInDate(request.getCheckInDate())
                .checkOutDate(request.getCheckOutDate())
                .numberOfGuests(request.getNumberOfGuests())
                .status(ReservationStatus.BOOKED)
                .build();

        return reservationRepository.save(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public Reservation getReservationById(Long id) {
        return reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }

    @Override
    public Reservation checkIn(Long reservationId) {
        Reservation reservation = getReservationById(reservationId);
        if (reservation.getStatus() != ReservationStatus.BOOKED) {
            throw new BadRequestException("Only BOOKED reservations can be checked in. Current status: " + reservation.getStatus());
        }
        reservation.setStatus(ReservationStatus.CHECKED_IN);
        reservation.setActualCheckInTime(LocalDateTime.now());

        Room room = reservation.getRoom();
        room.setStatus(RoomStatus.OCCUPIED);
        roomRepository.save(room);

        return reservationRepository.save(reservation);
    }

    @Override
    public Invoice checkOut(Long reservationId) {
        Reservation reservation = getReservationById(reservationId);
        if (reservation.getStatus() != ReservationStatus.CHECKED_IN) {
            throw new BadRequestException("Only CHECKED_IN reservations can be checked out. Current status: " + reservation.getStatus());
        }
        reservation.setStatus(ReservationStatus.CHECKED_OUT);
        reservation.setActualCheckOutTime(LocalDateTime.now());

        Room room = reservation.getRoom();
        room.setStatus(RoomStatus.AVAILABLE);
        roomRepository.save(room);
        reservationRepository.save(reservation);

        long nights = ChronoUnit.DAYS.between(reservation.getCheckInDate(), reservation.getCheckOutDate());
        if (nights < 1) nights = 1;

        BigDecimal roomCharges = room.getPricePerNight().multiply(BigDecimal.valueOf(nights));
        BigDecimal taxes = roomCharges.multiply(BigDecimal.valueOf(0.12)); // 12% tax
        BigDecimal total = roomCharges.add(taxes);

        Invoice invoice = Invoice.builder()
                .reservation(reservation)
                .roomCharges(roomCharges)
                .taxes(taxes)
                .additionalCharges(BigDecimal.ZERO)
                .totalAmount(total)
                .amountPaid(BigDecimal.ZERO)
                .status(InvoiceStatus.PENDING)
                .build();

        return invoiceRepository.save(invoice);
    }

    @Override
    public Reservation cancelReservation(Long reservationId) {
        Reservation reservation = getReservationById(reservationId);
        if (reservation.getStatus() == ReservationStatus.CHECKED_OUT) {
            throw new BadRequestException("Cannot cancel a reservation that has already been checked out");
        }
        reservation.setStatus(ReservationStatus.CANCELLED);

        if (reservation.getRoom().getStatus() == RoomStatus.OCCUPIED) {
            Room room = reservation.getRoom();
            room.setStatus(RoomStatus.AVAILABLE);
            roomRepository.save(room);
        }

        return reservationRepository.save(reservation);
    }
}
