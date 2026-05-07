package com.ecommerce.product_service.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;

import com.ecommerce.product_service.dto.ProductRequestDTO;
import com.ecommerce.product_service.dto.PublicResponseDTO;
import com.ecommerce.product_service.exception.ResourceNotFoundException;
import com.ecommerce.product_service.mapper.ProductMapper;
import com.ecommerce.product_service.model.Product;
import com.ecommerce.product_service.repository.ProductRepository;
import com.ecommerce.product_service.service.ProductService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    private final ProductMapper productMapper;

    @Override
    public PublicResponseDTO createProduct(ProductRequestDTO productRequestDTO) {
        Product product = productMapper.toProduct(productRequestDTO);
        Product savedProduct = productRepository.save(product);
        log.info("Producto creado exitosamente: {}", savedProduct);
        return productMapper.toProductResponseDTO(savedProduct);
    }

    @Override
    public List<PublicResponseDTO> getAllProducts() {
        log.info("Obteniendo todos los productos");
        return productRepository.findAll().stream().map(productMapper::toProductResponseDTO).toList();
    }

    @Override
    public PublicResponseDTO getProductById(String id) {
        return productRepository.findById(id).map(productMapper::toProductResponseDTO)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "id", id));

    }

    @Override
    public PublicResponseDTO updateProduct(String id, ProductRequestDTO productRequestDTO) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "id", id));
        productMapper.updateProduct(productRequestDTO, product);
        Product updatedProduct = productRepository.save(product);
        log.info("Producto actualizado exitosamente: {}", updatedProduct);
        return productMapper.toProductResponseDTO(updatedProduct);
    }

    @Override
    public void deleteProduct(String id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto", "id", id));
        productRepository.delete(product);
        log.info("Producto eliminado exitosamente: {}", product);
    }

}
