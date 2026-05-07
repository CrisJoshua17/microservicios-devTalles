package com.ecommerce.inventory_service.service;

import java.util.List;

import com.ecommerce.inventory_service.dto.InventoryRequestDTO;
import com.ecommerce.inventory_service.dto.InventoryResponseDTO;

public interface InventoryService {
    boolean isInStock(String sku, Integer quantity);

    InventoryResponseDTO createInventory(InventoryRequestDTO inventoryRequest);

    List<InventoryResponseDTO> getAllInventory();

    InventoryResponseDTO updateInventory(Long id, InventoryRequestDTO inventoryRequest);

    void deleteInventory(Long id);

    void reduceStock(String sku, Integer quantity);
}