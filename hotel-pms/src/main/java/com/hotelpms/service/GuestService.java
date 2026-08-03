package com.hotelpms.service;

import com.hotelpms.dto.GuestRequest;
import com.hotelpms.entity.Guest;

import java.util.List;

public interface GuestService {
    Guest createGuest(GuestRequest request);
    Guest updateGuest(Long id, GuestRequest request);
    Guest getGuestById(Long id);
    List<Guest> getAllGuests();
    List<Guest> searchGuests(String query);
    void deleteGuest(Long id);
}
