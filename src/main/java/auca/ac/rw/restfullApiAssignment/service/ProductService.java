package auca.ac.rw.restfullApiAssignment.service;

import auca.ac.rw.restfullApiAssignment.dto.request.ProductPatchDTO;
import auca.ac.rw.restfullApiAssignment.dto.request.ProductRequestDTO;
import auca.ac.rw.restfullApiAssignment.dto.response.ProductResponseDTO;
import auca.ac.rw.restfullApiAssignment.exception.BadRequestException;
import auca.ac.rw.restfullApiAssignment.exception.ResourceNotFoundException;
import auca.ac.rw.restfullApiAssignment.modal.ecommerce.Category;
import auca.ac.rw.restfullApiAssignment.modal.ecommerce.Product;
import auca.ac.rw.restfullApiAssignment.repository.CategoryRepository;
import auca.ac.rw.restfullApiAssignment.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    public ProductResponseDTO addNewProduct(ProductRequestDTO requestDTO) {
        Category category = categoryRepository.findById(requestDTO.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with ID: " + requestDTO.getCategoryId()));

        Product product = Product.builder()
                .name(requestDTO.getName())
                .description(requestDTO.getDescription())
                .sku(requestDTO.getSku())
                .price(requestDTO.getPrice())
                .category(category)
                .stockQuantity(requestDTO.getStockQuantity())
                .brand(requestDTO.getBrand())
                .build();

        Product savedProduct = productRepository.save(product);
        return mapToResponseDTO(savedProduct);
    }

    public Page<ProductResponseDTO> getProducts(String brand, Long categoryId, Double minPrice, Double maxPrice,
            Pageable pageable) {
        Specification<Product> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (brand != null && !brand.isEmpty()) {
                predicates.add(cb.equal(root.get("brand"), brand));
            }
            if (categoryId != null) {
                predicates.add(cb.equal(root.get("category").get("id"), categoryId));
            }
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Product> products = productRepository.findAll(spec, pageable);
        return products.map(this::mapToResponseDTO);
    }

    public ProductResponseDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));
        return mapToResponseDTO(product);
    }

    public ProductResponseDTO updateProduct(Long id, ProductRequestDTO requestDTO) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        Category category = categoryRepository.findById(requestDTO.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Category not found with ID: " + requestDTO.getCategoryId()));

        product.setName(requestDTO.getName());
        product.setDescription(requestDTO.getDescription());
        product.setSku(requestDTO.getSku());
        product.setPrice(requestDTO.getPrice());
        product.setCategory(category);
        product.setStockQuantity(requestDTO.getStockQuantity());
        product.setBrand(requestDTO.getBrand());

        Product updatedProduct = productRepository.save(product);
        return mapToResponseDTO(updatedProduct);
    }

    public ProductResponseDTO patchProduct(Long id, ProductPatchDTO patchDTO) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        if (patchDTO.getName() != null) {
            product.setName(patchDTO.getName());
        }
        if (patchDTO.getDescription() != null) {
            product.setDescription(patchDTO.getDescription());
        }
        if (patchDTO.getPrice() != null) {
            product.setPrice(patchDTO.getPrice());
        }
        if (patchDTO.getBrand() != null) {
            product.setBrand(patchDTO.getBrand());
        }
        if (patchDTO.getStockQuantity() != null) {
            product.setStockQuantity(patchDTO.getStockQuantity());
        }
        if (patchDTO.getCategoryId() != null) {
            Category category = categoryRepository.findById(patchDTO.getCategoryId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Category not found with ID: " + patchDTO.getCategoryId()));
            product.setCategory(category);
        }

        Product updatedProduct = productRepository.save(product);
        return mapToResponseDTO(updatedProduct);
    }

    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id: " + id));

        if (product.getStockQuantity() > 0) {
            throw new BadRequestException(
                    "Cannot delete product that is currently in stock. Quantity: " + product.getStockQuantity());
        }

        productRepository.delete(product);
    }

    public List<ProductResponseDTO> getLowStockProducts(int threshold) {
        Specification<Product> spec = (root, query, cb) -> cb.lessThanOrEqualTo(root.get("stockQuantity"), threshold);
        List<Product> products = productRepository.findAll(spec);
        return products.stream().map(this::mapToResponseDTO).collect(Collectors.toList());
    }

    private ProductResponseDTO mapToResponseDTO(Product product) {
        return ProductResponseDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .sku(product.getSku())
                .price(product.getPrice())
                .categoryId(product.getCategory() != null ? product.getCategory().getId() : null)
                .categoryName(product.getCategory() != null ? product.getCategory().getName() : null)
                .stockQuantity(product.getStockQuantity())
                .brand(product.getBrand())
                .createdAt(product.getCreatedAt())
                .updatedAt(product.getUpdatedAt())
                .build();
    }
}