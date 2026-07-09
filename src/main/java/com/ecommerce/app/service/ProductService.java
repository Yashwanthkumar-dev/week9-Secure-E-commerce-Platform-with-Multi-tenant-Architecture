package com.ecommerce.app.service;

import com.ecommerce.app.dto.Response.ProductResponse;
import com.ecommerce.app.exception.ResourceNotFoundException;
import com.ecommerce.app.exception.UserNotFoundException;
import com.ecommerce.app.model.CategoryEntity;
import com.ecommerce.app.model.ProductEntity;
import com.ecommerce.app.model.TenantEntity;
import com.ecommerce.app.repository.CategoryRepository;
import com.ecommerce.app.repository.ProductRepository;
import com.ecommerce.app.repository.TenantRepository;
import com.ecommerce.app.security.tenant.TenantContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepo;

    @Autowired
    private CategoryRepository catRepo;

    @Autowired
    private TenantRepository tenantRepo;


    // ========== reuse code =========

    public ProductEntity getIdOrThrow(Long id) {
        return productRepo.findByIdAndTenantId(id, TenantContext.getTenantId())
                .orElseThrow(() ->
                        new RuntimeException("Category not found"));
    }

    // ======== create product ===========

    public ResponseEntity<?> createProduct(String name, String description, Float price, int stock, Long categoryId, MultipartFile image) throws IOException {

        CategoryEntity category = catRepo.findById(categoryId).orElseThrow(
                () -> new ResourceNotFoundException(
                        "category was not found"
                )
        );
        String uploadDir = "productUpload";
        File directory = new File(uploadDir);
        if (!directory.exists()) {
            directory.mkdir();
        }
        String imageName = image.getOriginalFilename();
        Path filePath = Paths.get(uploadDir, imageName);

        Files.write(filePath, image.getBytes());

        ProductEntity product = new ProductEntity();
        TenantEntity tenant = tenantRepo.findById(TenantContext.getTenantId())
                .orElseThrow(() -> new RuntimeException("Tenant not found"));

        product.setTenant(tenant);
        product.setName(name);
        product.setImage(imageName);
        product.setCreatedAt(LocalDateTime.now());
        product.setDescription(description);
        product.setPrice(price);
        product.setCategory(category);
        product.setStock(stock);
        productRepo.save(product);
        return ResponseEntity.ok("product was created");
    }

    // =========== get all products ================
    public ResponseEntity<?> getAllProducts() {
        List<ProductEntity> products =
                productRepo.findByTenantId(TenantContext.getTenantId());

        return ResponseEntity.ok(products);
    }

    //    ================== get  product by  id ===========
    public ResponseEntity<?> getAllProductsById(Long id) {
        ProductEntity product = getIdOrThrow(id);
        return ResponseEntity.ok(product);
    }

    //     ================== update product by id ================
    public ResponseEntity<?> updateProductById(Long id, String name, String description, Float price, int stock) {
        ProductEntity product = getIdOrThrow(id);
        product.setName(name);
        product.setPrice(price);
        product.setDescription(description);
        product.setStock(stock);
        product.setUpdatedAt(LocalDateTime.now());
        productRepo.save(product);
        return ResponseEntity.ok("Product was updated");
    }

    //    ============= delete product by id ================
    public ResponseEntity<?> deleteProductById(Long id) {
        ProductEntity product = getIdOrThrow(id);
        productRepo.delete(product);
        return ResponseEntity.ok("product deleted successfully");
    }

    //    =============== get products by category id ============
    public ResponseEntity<?> getProductByCategoryId(Long id) {
        CategoryEntity cat = catRepo.findById(id).orElseThrow(
                () -> new RuntimeException(
                        "Category was not found"
                )
        );
        List<ProductResponse> product = cat.getProducts()
                .stream().map(
                        (p) -> new ProductResponse(
                                p.getName(),
                                p.getDescription(),
                                p.getImage(),
                                p.getPrice(),
                                p.getStock()
                        ))
                .toList();

        return ResponseEntity.ok(product);

    }
}
