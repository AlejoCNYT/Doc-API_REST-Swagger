package org.adaschool.api.controller.product;

import org.adaschool.api.exception.ProductNotFoundException;
import org.adaschool.api.repository.product.Product;
import org.adaschool.api.repository.product.ProductDto;
import org.adaschool.api.service.product.ProductsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/v1/products/")
public class ProductsController {

    private final ProductsService productsService;

    public ProductsController(ProductsService productsService) {
        this.productsService = productsService;
    }

    @GetMapping("{id}")
    public ResponseEntity<Product> findById(@PathVariable String id) {
        return productsService.findById(id)
                .map(ResponseEntity::ok)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productsService.all());
    }

    @PostMapping
    public ResponseEntity<Void> createProduct(@RequestBody ProductDto productDto) {
        String id = UUID.randomUUID().toString();
        Product product = new Product(
                id,
                productDto.getName(),
                productDto.getDescription(),
                productDto.getCategory(),
                productDto.getPrice()
        );
        // Copia campos adicionales si existen en tu modelo
        product.update(productDto);

        Product created = productsService.save(product);
        URI location = URI.create("/v1/products/" + created.getId());
        return ResponseEntity.created(location).build();
    }

// src/main/java/org/adaschool/api/controller/product/ProductsController.java

    @PutMapping("{id}")
    public ResponseEntity<Product> updateProduct(@PathVariable String id,
                                                 @RequestBody ProductDto productDto) {
        // Obtener la MISMA instancia que mockea el test
        Product existing = productsService.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        // Mutar sus campos con el DTO (el test espera esta mutación)
        existing.update(productDto);

        // Guardar ESA MISMA instancia
        Product saved = productsService.save(existing);

        return ResponseEntity.ok(saved);
    }

    @DeleteMapping("{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable String id) {
        Optional<Product> existing = productsService.findById(id);
        if (existing.isEmpty()) throw new ProductNotFoundException(id);

        productsService.deleteById(id);
        return ResponseEntity.ok().build();
    }
}
