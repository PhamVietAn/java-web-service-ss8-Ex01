package rikkei.edu.ex01.controller;



import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import rikkei.edu.ex01.model.dto.InventoryResponse;
import rikkei.edu.ex01.model.dto.StockRequest;
import rikkei.edu.ex01.model.entity.Product;
import rikkei.edu.ex01.service.ProductService;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    public Product createProduct(@RequestBody Product product) {
        return productService.createProduct(product);
    }

    @GetMapping
    public List<Product> getAllProducts() {
        return productService.getAllProducts();
    }

    @PostMapping("/stock-in")
    public Product stockIn(
            @Valid @RequestBody StockRequest request,
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role
    ) {
        return productService.stockIn(request, username, role);
    }

    @PostMapping("/stock-out")
    public Product stockOut(
            @Valid @RequestBody StockRequest request,
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role
    ) {
        return productService.stockOut(request, username, role);
    }

    @GetMapping("/inspect")
    public InventoryResponse inspectInventory(
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role
    ) {
        return productService.inspectInventory(username, role);
    }

    @DeleteMapping("/{id}")
    public String deleteProduct(
            @PathVariable Long id,
            @RequestHeader("X-User") String username,
            @RequestHeader("X-Role") String role
    ) {
        productService.deleteProduct(id, username, role);
        return "Xoá sản phẩm thành công";
    }
}