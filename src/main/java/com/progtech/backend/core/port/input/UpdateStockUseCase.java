package com.progtech.backend.core.port.input;

public interface UpdateStockUseCase {
    
    record StockUpdateCommand(
        Long productId,
        Integer quantityChange,
        boolean decrease
    ) {}

    void updateStock(StockUpdateCommand command);
}