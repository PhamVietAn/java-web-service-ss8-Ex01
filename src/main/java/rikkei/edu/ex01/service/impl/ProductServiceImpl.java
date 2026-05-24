package rikkei.edu.ex01.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import rikkei.edu.ex01.model.dto.InventoryResponse;
import rikkei.edu.ex01.model.dto.StockRequest;
import rikkei.edu.ex01.model.entity.Product;
import rikkei.edu.ex01.repository.ProductRepository;
import rikkei.edu.ex01.service.ProductService;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    @Override
    @Transactional
    public Product stockIn(StockRequest request, String username, String role) {
        Product product = productRepository.findBySku(request.getSku())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với SKU: " + request.getSku()));

        productRepository.increaseQuantity(request.getSku(), request.getQuantity());

        product.setQuantity(product.getQuantity() + request.getQuantity());

        return product;
    }

    @Override
    @Transactional
    public Product stockOut(StockRequest request, String username, String role) {
        Product product = productRepository.findBySku(request.getSku())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm với SKU: " + request.getSku()));

        int updatedRows = productRepository.decreaseQuantity(request.getSku(), request.getQuantity());

        if (updatedRows == 0) {
            throw new RuntimeException("Không đủ hàng trong kho để xuất");
        }

        product.setQuantity(product.getQuantity() - request.getQuantity());

        return product;
    }

    @Override
    public InventoryResponse inspectInventory(String username, String role) {
        Integer totalQuantity = productRepository.getTotalQuantity();
        Double totalValue = productRepository.getTotalValue();

        return InventoryResponse.builder()
                .totalQuantity(totalQuantity)
                .totalValue(totalValue)
                .build();
    }

    @Override
    @Transactional
    public void deleteProduct(Long id, String username, String role) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm có id: " + id));

        productRepository.delete(product);
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    public Product createProduct(Product product) {
        productRepository.findBySku(product.getSku()).ifPresent(p -> {
            throw new RuntimeException("SKU đã tồn tại: " + product.getSku());
        });

        return productRepository.save(product);
    }
}