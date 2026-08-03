package com.hotelpms.service.impl;

import com.hotelpms.dto.GuestRequest;
import com.hotelpms.entity.Guest;
import com.hotelpms.exception.ResourceNotFoundException;
import com.hotelpms.repository.GuestRepository;
import com.hotelpms.service.GuestService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GuestServiceImpl implements GuestService {

    private final GuestRepository guestRepository;

    @Override
    public Guest createGuest(GuestRequest request) {
        Guest guest = Guest.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .idProofType(request.getIdProofType())
                .idProofNumber(request.getIdProofNumber())
                .address(request.getAddress())
                .build();
        return guestRepository.save(guest);
    }

    @Override
    public Guest updateGuest(Long id, GuestRequest request) {
        Guest guest = getGuestById(id);
        guest.setFullName(request.getFullName());
        guest.setEmail(request.getEmail());
        guest.setPhone(request.getPhone());
        guest.setIdProofType(request.getIdProofType());
        guest.setIdProofNumber(request.getIdProofNumber());
        guest.setAddress(request.getAddress());
        return guestRepository.save(guest);
    }

    @Override
    @Transactional(readOnly = true)
    public Guest getGuestById(Long id) {
        return guestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Guest not found with id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Guest> getAllGuests() {
        return guestRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Guest> searchGuests(String query) {
        return guestRepository.findByEmailContainingIgnoreCaseOrFullNameContainingIgnoreCase(query, query);
    }

    @Override
    public void deleteGuest(Long id) {
        Guest guest = getGuestById(id);
        guestRepository.delete(guest);
    }
}
