package com.learning.grpc;

import com.learning.grpc.model.Product;
import io.grpc.stub.StreamObserver;
import io.quarkus.grpc.GrpcService;
import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * gRPC service implementation for Product management.
 */
@GrpcService
public class ProductGrpcService implements ProductService {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProductGrpcService.class);

    // In-memory storage (in production, use a database)
    private final Map<Long, Product> productStore = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public ProductGrpcService() {
        // Initialize with sample data
        initializeSampleData();
    }

    @Override
    public Uni<ProductResponse> getProduct(ProductRequest request) {
        LOGGER.info("Getting product with ID: {}", request.getId());

        Product product = productStore.get(request.getId());

        if (product == null) {
            LOGGER.warn("Product not found: {}", request.getId());
            return Uni.createFrom().failure(
                new RuntimeException("Product not found with ID: " + request.getId())
            );
        }

        ProductResponse response = toProtoResponse(product);
        return Uni.createFrom().item(response);
    }

    @Override
    public Uni<ProductListResponse> listProducts(EmptyRequest request) {
        LOGGER.info("Listing all products. Total: {}", productStore.size());

        List<ProductResponse> products = productStore.values().stream()
            .map(this::toProtoResponse)
            .collect(Collectors.toList());

        ProductListResponse response = ProductListResponse.newBuilder()
            .addAllProducts(products)
            .setTotal(products.size())
            .build();

        return Uni.createFrom().item(response);
    }

    @Override
    public Uni<ProductResponse> createProduct(CreateProductRequest request) {
        LOGGER.info("Creating new product: {}", request.getName());

        Long id = idGenerator.getAndIncrement();
        Product product = new Product(
            id,
            request.getName(),
            request.getDescription(),
            request.getPrice(),
            request.getQuantity(),
            request.getCategory()
        );

        productStore.put(id, product);
        LOGGER.info("Product created with ID: {}", id);

        return Uni.createFrom().item(toProtoResponse(product));
    }

    @Override
    public Uni<ProductResponse> updateProduct(UpdateProductRequest request) {
        LOGGER.info("Updating product with ID: {}", request.getId());

        Product product = productStore.get(request.getId());

        if (product == null) {
            LOGGER.warn("Product not found for update: {}", request.getId());
            return Uni.createFrom().failure(
                new RuntimeException("Product not found with ID: " + request.getId())
            );
        }

        // Update fields
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setQuantity(request.getQuantity());
        product.setCategory(request.getCategory());
        product.setAvailable(request.getAvailable());
        product.setUpdatedAt(Instant.now().toEpochMilli());

        LOGGER.info("Product updated: {}", product.getId());

        return Uni.createFrom().item(toProtoResponse(product));
    }

    @Override
    public Uni<DeleteProductResponse> deleteProduct(ProductRequest request) {
        LOGGER.info("Deleting product with ID: {}", request.getId());

        Product removed = productStore.remove(request.getId());

        if (removed == null) {
            LOGGER.warn("Product not found for deletion: {}", request.getId());
            return Uni.createFrom().item(
                DeleteProductResponse.newBuilder()
                    .setSuccess(false)
                    .setMessage("Product not found with ID: " + request.getId())
                    .build()
            );
        }

        LOGGER.info("Product deleted: {}", request.getId());

        return Uni.createFrom().item(
            DeleteProductResponse.newBuilder()
                .setSuccess(true)
                .setMessage("Product deleted successfully")
                .build()
        );
    }

    @Override
    public Uni<ProductListResponse> searchProducts(SearchRequest request) {
        LOGGER.info("Searching products with query: {}", request.getQuery());

        List<ProductResponse> results = productStore.values().stream()
            .filter(p -> matchesSearchCriteria(p, request))
            .skip(request.getOffset())
            .limit(request.getLimit() > 0 ? request.getLimit() : 100)
            .map(this::toProtoResponse)
            .collect(Collectors.toList());

        LOGGER.info("Search found {} products", results.size());

        ProductListResponse response = ProductListResponse.newBuilder()
            .addAllProducts(results)
            .setTotal(results.size())
            .build();

        return Uni.createFrom().item(response);
    }

    @Override
    public Multi<ProductResponse> streamProducts(EmptyRequest request) {
        LOGGER.info("Streaming all products");

        return Multi.createFrom().items(productStore.values().stream())
            .onItem().transform(this::toProtoResponse)
            .onItem().call(item -> {
                // Simulate streaming delay
                return Uni.createFrom().item(item)
                    .onItem().delayIt().by(Duration.ofMillis(100));
            });
    }

    /**
     * Converts Product domain model to Proto response.
     */
    private ProductResponse toProtoResponse(Product product) {
        return ProductResponse.newBuilder()
            .setId(product.getId())
            .setName(product.getName())
            .setDescription(product.getDescription())
            .setPrice(product.getPrice())
            .setQuantity(product.getQuantity())
            .setCategory(product.getCategory())
            .setAvailable(product.getAvailable())
            .setCreatedAt(product.getCreatedAt())
            .setUpdatedAt(product.getUpdatedAt())
            .build();
    }

    /**
     * Checks if a product matches search criteria.
     */
    private boolean matchesSearchCriteria(Product product, SearchRequest request) {
        // Query matching (name or description)
        if (!request.getQuery().isEmpty()) {
            String query = request.getQuery().toLowerCase();
            boolean nameMatch = product.getName().toLowerCase().contains(query);
            boolean descMatch = product.getDescription().toLowerCase().contains(query);
            if (!nameMatch && !descMatch) {
                return false;
            }
        }

        // Category matching
        if (!request.getCategory().isEmpty()) {
            if (!product.getCategory().equalsIgnoreCase(request.getCategory())) {
                return false;
            }
        }

        // Price range matching
        if (request.getMinPrice() > 0 && product.getPrice() < request.getMinPrice()) {
            return false;
        }
        if (request.getMaxPrice() > 0 && product.getPrice() > request.getMaxPrice()) {
            return false;
        }

        return true;
    }

    /**
     * Initializes sample data.
     */
    private void initializeSampleData() {
        LOGGER.info("Initializing sample product data");

        createSampleProduct("Laptop", "High-performance laptop", 1299.99, 10, "Electronics");
        createSampleProduct("Mouse", "Wireless mouse", 29.99, 50, "Electronics");
        createSampleProduct("Keyboard", "Mechanical keyboard", 89.99, 30, "Electronics");
        createSampleProduct("Monitor", "27-inch 4K monitor", 499.99, 15, "Electronics");
        createSampleProduct("Desk Chair", "Ergonomic office chair", 299.99, 20, "Furniture");
        createSampleProduct("Standing Desk", "Adjustable standing desk", 599.99, 10, "Furniture");
        createSampleProduct("Notebook", "100-page ruled notebook", 5.99, 100, "Stationery");
        createSampleProduct("Pen Set", "Set of 10 pens", 12.99, 75, "Stationery");

        LOGGER.info("Sample data initialized. Total products: {}", productStore.size());
    }

    /**
     * Helper method to create sample products.
     */
    private void createSampleProduct(String name, String description, Double price,
                                     Integer quantity, String category) {
        Long id = idGenerator.getAndIncrement();
        Product product = new Product(id, name, description, price, quantity, category);
        productStore.put(id, product);
    }
}
