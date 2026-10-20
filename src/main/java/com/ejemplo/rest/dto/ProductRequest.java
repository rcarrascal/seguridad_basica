package com.ejemplo.rest.dto;

import java.math.BigDecimal;

public record ProductRequest(String name, BigDecimal price, Integer stock) {}
