package com.ecommerce.product_service.service;

import java.util.List;

import com.ecommerce.product_service.dto.ProductRequestDTO;
import com.ecommerce.product_service.dto.PublicResponseDTO;

public interface ProductService {

    PublicResponseDTO createProduct(ProductRequestDTO productRequestDTO);

    List<PublicResponseDTO> getAllProducts();

    PublicResponseDTO getProductById(String id);

    PublicResponseDTO updateProduct(String id, ProductRequestDTO productRequestDTO);

    void deleteProduct(String id);

}
