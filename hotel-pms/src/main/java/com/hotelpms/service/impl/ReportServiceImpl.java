package com.hotelpms.service.impl;

import com.hotelpms.entity.Invoice;
import com.hotelpms.entity.Room;
import com.hotelpms.entity.RoomStatus;
import com.hotelpms.repository.InvoiceRepository;
import com.hotelpms.repository.RoomRepository;
import com.hotelpms.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final RoomRepository roomRepository;
    private final InvoiceRepository invoiceRepository;

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getOccupancyReport() {
        List<Room> allRooms = roomRepository.findAll();
        long total = allRooms.size();
        long occupied = allRooms.stream().filter(r -> r.getStatus() == RoomStatus.OCCUPIED).count();
        long available = allRooms.stream().filter(r -> r.getStatus() == RoomStatus.AVAILABLE).count();
        long maintenance = allRooms.stream().filter(r -> r.getStatus() == RoomStatus.MAINTENANCE).count();

        Map<String, Object> report = new HashMap<>();
        report.put("totalRooms", total);
        report.put("occupiedRooms", occupied);
        report.put("availableRooms", available);
        report.put("maintenanceRooms", maintenance);
        report.put("occupancyRate", total == 0 ? 0.0 : (double) occupied / total * 100);
        return report;
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getRevenueReport() {
        List<Invoice> invoices = invoiceRepository.findAll();
        BigDecimal totalBilled = invoices.stream().map(Invoice::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalCollected = invoices.stream().map(Invoice::getAmountPaid).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal outstanding = totalBilled.subtract(totalCollected);

        Map<String, Object> report = new HashMap<>();
        report.put("totalInvoices", invoices.size());
        report.put("totalBilled", totalBilled);
        report.put("totalCollected", totalCollected);
        report.put("outstandingAmount", outstanding);
        return report;
    }
}
