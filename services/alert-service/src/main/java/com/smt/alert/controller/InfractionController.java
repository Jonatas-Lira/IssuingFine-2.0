package com.smt.alert.controller;

import com.smt.alert.model.Infraction;
import com.smt.alert.repository.InfractionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/infractions")
@RequiredArgsConstructor
public class InfractionController {

    private final InfractionRepository repository;

    @GetMapping
    public List<Infraction> listAll() {
        return repository.findAll();
    }

    @GetMapping("/plate/{licensePlate}")
    public List<Infraction> byPlate(@PathVariable String licensePlate) {
        return repository.findByLicensePlate(licensePlate);
    }

    @GetMapping("/status/{status}")
    public List<Infraction> byStatus(@PathVariable Infraction.InfractionStatus status) {
        return repository.findByStatus(status);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Infraction> byId(@PathVariable String id) {
        return repository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/count")
    public Long countByLocationAndDate(
            @RequestParam("locationId") String locationId, 
            @RequestParam("date") String date) {
        return repository.countByLocationAndDate(locationId, date);
    }
}