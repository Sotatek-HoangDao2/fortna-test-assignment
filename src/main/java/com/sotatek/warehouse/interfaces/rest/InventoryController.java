package com.sotatek.warehouse.interfaces.rest;

import com.sotatek.warehouse.application.service.InventoryService;
import com.sotatek.warehouse.interfaces.rest.dto.ApiResponse;
import com.sotatek.warehouse.interfaces.rest.dto.InventoryResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

    private final InventoryService service;

    public InventoryController(InventoryService service) {
        this.service = service;
    }

    @GetMapping("/{sku}")
    public ApiResponse<InventoryResponse> get(@PathVariable String sku) {
        return ApiResponse.ok(InventoryResponse.from(service.get(sku)));
    }
}
