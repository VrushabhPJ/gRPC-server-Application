package com.example.grpc.service;


import com.example.grpc.repository.ProductRepository;
import org.springframework.stereotype.Service;
import product.*;
import com.example.grpc.model.*;

@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public Product createProduct(CreateProductRequest req) {
        ProductEntity entity = new ProductEntity();
        entity.setName(req.getName());
        entity.setPrice(req.getPrice());
        entity.setDescription(req.getDescription());

        ProductEntity saved = repository.save(entity);
        return mapToProto(saved);
    }

    public Product readProduct(GetProductRequest req) {
        ProductEntity entity = repository.findById(req.getId())
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + req.getId()));
        return mapToProto(entity);
    }

    public Product updateProduct(UpdateProductRequest req) {
        ProductEntity entity = repository.findById(req.getId())
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + req.getId()));

        entity.setName(req.getName());
        entity.setPrice(req.getPrice());
        entity.setDescription(req.getDescription());

        ProductEntity saved = repository.save(entity);
        return mapToProto(saved);
    }

    public DeleteProductResponse deleteProduct(DeleteProductRequest req) {
        if (repository.existsById(req.getId())) {
            repository.deleteById(req.getId());
            return DeleteProductResponse.newBuilder()
                    .setSuccess(true)
                    .setMessage("Product deleted successfully")
                    .build();
        }
        return DeleteProductResponse.newBuilder()
                .setSuccess(false)
                .setMessage("Product not found")
                .build();
    }


    private Product mapToProto(ProductEntity entity) {
        return Product.newBuilder()
                .setId(entity.getId())
                .setName(entity.getName() != null ? entity.getName() : "")
                .setPrice(entity.getPrice() != null ? entity.getPrice() : 0.0)
                .setDescription(entity.getDescription() != null ? entity.getDescription() : "")
                .build();
    }
}
