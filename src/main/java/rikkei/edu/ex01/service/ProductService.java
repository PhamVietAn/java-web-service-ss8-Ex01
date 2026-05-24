package rikkei.edu.ex01.service;


import rikkei.edu.ex01.model.dto.InventoryResponse;
import rikkei.edu.ex01.model.dto.StockRequest;
import rikkei.edu.ex01.model.entity.Product;

import java.util.List;

public interface ProductService {

    Product stockIn(StockRequest request, String username, String role);

    Product stockOut(StockRequest request, String username, String role);

    InventoryResponse inspectInventory(String username, String role);

    void deleteProduct(Long id, String username, String role);

    List<Product> getAllProducts();

    Product createProduct(Product product);
}