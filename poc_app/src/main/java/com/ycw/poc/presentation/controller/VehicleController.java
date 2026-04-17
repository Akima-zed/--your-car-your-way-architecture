package com.ycw.poc.presentation.controller;

import com.ycw.poc.application.service.VehicleService;
import com.ycw.poc.presentation.dto.VehicleResponse;
import java.math.BigDecimal;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/vehicles")
public class VehicleController {

    private static final Logger log = LoggerFactory.getLogger(VehicleController.class);

    private final VehicleService vehicleService;

    public VehicleController(VehicleService vehicleService) {
        this.vehicleService = vehicleService;
    }

    @GetMapping
    public List<VehicleResponse> search(
        @RequestParam(required = false) String city,
        @RequestParam(required = false) String category,
        @RequestParam(required = false) BigDecimal maxPrice
    ) {
        log.info("vehicle_search city={} category={} maxPrice={}", city, category, maxPrice);
        return vehicleService.search(city, category, maxPrice).stream().map(VehicleResponse::from).toList();
    }
}
