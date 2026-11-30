package com.progtech.backend.adapter.input.rest;

import com.progtech.backend.core.port.input.UpdateStockUseCase;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final UpdateStockUseCase updateStockUseCase;

    public InventoryController(UpdateStockUseCase updateStockUseCase) {
        this.updateStockUseCase = updateStockUseCase;
    }

    @PatchMapping("/stock")
    public ResponseEntity<Void> updateStock(@RequestBody StockRequestDTO request) {
        var command = new UpdateStockUseCase.StockUpdateCommand(
            request.productId(),
            request.quantityChange(),
            request.decrease()
        );
        updateStockUseCase.updateStock(command);
        return ResponseEntity.ok().build();
    }

    public record StockRequestDTO(
        Long productId,
        Integer quantityChange,
        boolean decrease
    ) {}
}