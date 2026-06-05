package com.hrms.hrm.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.hrms.hrm.error.HolidayAlreadyExistsException;
import com.hrms.hrm.error.ResourceNotFoundException;
import com.hrms.hrm.model.Holiday;
import com.hrms.hrm.repository.HolidayRepository;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/holidays")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','HR')")
public class HolidayController {

    private final HolidayRepository holidayRepository;

    @PostMapping
    public ResponseEntity<Holiday> addHoliday(@RequestBody Holiday holiday) {
        if (holidayRepository.existsByDate(holiday.getDate())) {
            throw new HolidayAlreadyExistsException("Holiday already exists for this date");
        }
        return ResponseEntity.ok(holidayRepository.save(holiday));
    }

    @GetMapping
    public List<Holiday> getAllHolidays(
            @RequestParam(required = false, defaultValue = "date") String sortBy,
            @RequestParam(required = false, defaultValue = "asc") String order) {

        if (!List.of("date", "name", "id").contains(sortBy.toLowerCase())) {
            sortBy = "date";
        }

        Sort sort = order.equalsIgnoreCase("desc")
                ? Sort.by(sortBy).descending()
                : Sort.by(sortBy).ascending();

        return holidayRepository.findAll(sort);
    }


    @PutMapping("/{id}")
    public ResponseEntity<Holiday> updateHoliday(@PathVariable UUID id, @RequestBody Holiday holidayDetails) {
        Holiday holiday = holidayRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Holiday not found with id " + id));

        if (!holiday.getDate().equals(holidayDetails.getDate()) && holidayRepository.existsByDate(holidayDetails.getDate())) {
            throw new HolidayAlreadyExistsException("Holiday already exists for this date");
        }

        holiday.setName(holidayDetails.getName());
        holiday.setDate(holidayDetails.getDate());
        return ResponseEntity.ok(holidayRepository.save(holiday));
    }


    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteHoliday(@PathVariable UUID id) {
        Holiday holiday = holidayRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Holiday not found with id " + id));

        holidayRepository.delete(holiday);
        return ResponseEntity.ok("Holiday deleted successfully");
    }
}
