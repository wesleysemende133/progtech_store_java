package com.progtech.backend.core.port.input;

import com.progtech.backend.core.domain.Product;
import java.util.List;

public interface GetSellerProductsUseCase {
    List<Product> getProductsBySeller(Long sellerId);
}