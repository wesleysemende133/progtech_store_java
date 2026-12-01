package com.progtech.backend.adapter.input.rest;

import com.progtech.backend.core.port.input.CalculateDeliveryFeeUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/delivery")
public class DeliveryFeeController {

    private final CalculateDeliveryFeeUseCase calculateDeliveryFeeUseCase;

    public DeliveryFeeController(CalculateDeliveryFeeUseCase calculateDeliveryFeeUseCase) {
        this.calculateDeliveryFeeUseCase = calculateDeliveryFeeUseCase;
    }

    @PostMapping("/fee-estimate")
    public ResponseEntity<CalculateDeliveryFeeUseCase.FeeEstimateResult> estimateFee(
            @RequestBody CalculateDeliveryFeeUseCase.FeeEstimateCommand command) {
        var result = calculateDeliveryFeeUseCase.calculateFee(command);
        return ResponseEntity.ok(result);
    }
}