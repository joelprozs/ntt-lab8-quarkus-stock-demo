package com.example.stock.dto;

import java.math.BigDecimal;

public record StockProductoResponse(
        String sku,
        String nombre,
        Integer stock,
        BigDecimal precio
) {
}
