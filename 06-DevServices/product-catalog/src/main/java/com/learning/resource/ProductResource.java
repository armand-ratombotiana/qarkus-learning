package com.learning.resource;

import com.learning.entity.Product;
import com.learning.service.CacheService;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;

import java.math.BigDecimal;
import java.util.List;

/**
 * Product REST API demonstrating DevServices (PostgreSQL + Redis)
 */
@Path("/api/products")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductResource {

    private static final Logger LOG = Logger.getLogger(ProductResource.class);

    @Inject
    CacheService cacheService;

    @GET
    public List<Product> getAllProducts() {
        LOG.info("Fetching all products");
        return Product.listAll();
    }

    @GET
    @Path("/{id}")
    public Response getProductById(@PathParam("id") Long id) {
        LOG.infof("Fetching product by id: %d", id);

        // Try cache first
        String cacheKey = "product:" + id;
        String cachedName = cacheService.get(cacheKey);
        if (cachedName != null) {
            LOG.infof("Cache HIT for product: %d", id);
        } else {
            LOG.infof("Cache MISS for product: %d", id);
        }

        Product product = Product.findById(id);
        if (product == null) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity("Product not found with id: " + id)
                .build();
        }

        // Update cache
        cacheService.set(cacheKey, product.name);

        return Response.ok(product).build();
    }

    @GET
    @Path("/category/{category}")
    public List<Product> getProductsByCategory(@PathParam("category") String category) {
        LOG.infof("Fetching products by category: %s", category);
        return Product.findByCategory(category);
    }

    @GET
    @Path("/active")
    public List<Product> getActiveProducts() {
        LOG.info("Fetching active products");
        return Product.findActiveProducts();
    }

    @GET
    @Path("/in-stock")
    public List<Product> getInStockProducts() {
        LOG.info("Fetching in-stock products");
        return Product.findInStock();
    }

    @GET
    @Path("/search")
    public List<Product> searchProducts(@QueryParam("name") String name) {
        LOG.infof("Searching products with name: %s", name);
        if (name == null || name.trim().isEmpty()) {
            return Product.listAll();
        }
        return Product.searchByName(name);
    }

    @GET
    @Path("/price-range")
    public List<Product> getProductsByPriceRange(
        @QueryParam("min") @DefaultValue("0") BigDecimal minPrice,
        @QueryParam("max") @DefaultValue("1000000") BigDecimal maxPrice
    ) {
        LOG.infof("Fetching products in price range: %s - %s", minPrice, maxPrice);
        return Product.findByPriceRange(minPrice, maxPrice);
    }

    @GET
    @Path("/count")
    public long countProducts() {
        long count = Product.count();
        LOG.infof("Total products: %d", count);
        return count;
    }

    @GET
    @Path("/count/category/{category}")
    public long countByCategory(@PathParam("category") String category) {
        long count = Product.countByCategory(category);
        LOG.infof("Products in category %s: %d", category, count);
        return count;
    }

    @POST
    @Transactional
    public Response createProduct(@Valid Product product) {
        LOG.infof("Creating product: %s", product.name);
        product.persist();
        LOG.infof("Product created with id: %d", product.id);

        // Track creation in cache
        cacheService.increment("stats:products:created");

        return Response.status(Response.Status.CREATED).entity(product).build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Response updateProduct(@PathParam("id") Long id, @Valid Product updatedProduct) {
        LOG.infof("Updating product: %d", id);

        Product product = Product.findById(id);
        if (product == null) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity("Product not found with id: " + id)
                .build();
        }

        product.name = updatedProduct.name;
        product.description = updatedProduct.description;
        product.price = updatedProduct.price;
        product.category = updatedProduct.category;
        product.stock = updatedProduct.stock;
        product.active = updatedProduct.active;

        // Invalidate cache
        cacheService.delete("product:" + id);

        LOG.infof("Product updated: %d", id);
        return Response.ok(product).build();
    }

    @PATCH
    @Path("/{id}/stock")
    @Transactional
    public Response updateStock(
        @PathParam("id") Long id,
        @QueryParam("quantity") @DefaultValue("0") Integer quantity
    ) {
        LOG.infof("Updating stock for product %d: %d", id, quantity);

        Product product = Product.findById(id);
        if (product == null) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity("Product not found with id: " + id)
                .build();
        }

        product.stock = quantity;
        cacheService.delete("product:" + id);

        return Response.ok(product).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response deleteProduct(@PathParam("id") Long id) {
        LOG.infof("Deleting product: %d", id);

        Product product = Product.findById(id);
        if (product == null) {
            return Response.status(Response.Status.NOT_FOUND)
                .entity("Product not found with id: " + id)
                .build();
        }

        product.delete();
        cacheService.delete("product:" + id);
        cacheService.increment("stats:products:deleted");

        LOG.infof("Product deleted: %d", id);
        return Response.noContent().build();
    }
}
