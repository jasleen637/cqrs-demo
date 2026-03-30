package org.example.service;

import org.example.dto.ProductEvent;
import org.example.entity.Product;
import org.example.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

@Service
public class ProductCommandService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    public Product createProduct(ProductEvent productEvent) {
        Product productDO =  productRepository.save(productEvent.getProduct());
        ProductEvent event = new ProductEvent("CreateProduct", productDO);
        kafkaTemplate.send("product-event-topic", event);
        return productDO;
    }

    public Product updateProduct(Long id, ProductEvent product){
        Product existingProduct = productRepository.findById(id).get();
        existingProduct.setName(product.getProduct().getName());
        existingProduct.setDescription(product.getProduct().getDescription());
        existingProduct.setPrice(product.getProduct().getPrice());
        Product productDo = productRepository.save(existingProduct);
        ProductEvent event = new ProductEvent("UpdateProduct", productDo);
        kafkaTemplate.send("product-event-topic", event);
        return productDo;
    }
}