package com.learning.resource;

import com.learning.model.Product;
import com.learning.service.ProductService;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

/**
 * ProductResource provides REST endpoints for product management.
 */
@Path("/api/products")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductResource {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProductResource.class);

    @Inject
    ProductService productService;

    /**
     * Gets all products.
     *
     * @return a Response with list of products
     */
    @GET
    public Response getAllProducts() {
        LOGGER.info("Getting all products");
        List<Product> products = productService.getAllProducts();
        return Response.ok(products).build();
    }

    /**
     * Gets a product by ID.
     *
     * @param id the product ID
     * @return a Response with the product
     */
    @GET
    @Path("/{id}")
    public Response getProductById(@PathParam("id") Long id) {
        LOGGER.info("Getting product with ID: {}", id);
        Optional<Product> product = productService.getProductById(id);
        
        if (product.isPresent()) {
            return Response.ok(product.get()).build();
        }
        
        return Response.status(Response.Status.NOT_FOUND)
                .entity("Product not found")
                .build();
    }

    /**
     * Gets all active products.
     *
     * @return a Response with list of active products
     */
    @GET
    @Path("/active")
    public Response getActiveProducts() {
        LOGGER.info("Getting active products");
        List<Product> products = productService.getActiveProducts();
        return Response.ok(products).build();
    }

    /**
     * Creates a new product.
     *
     * @param product the product to create
     * @return a Response with the created product
     */
    @POST
    public Response createProduct(Product product) {
        LOGGER.info("Creating product: {}", product.name);
        
        try {
            Product createdProduct = productService.createProduct(product);
            return Response.status(Response.Status.CREATED)
                    .entity(createdProduct)
                    .build();
        } catch (Exception e) {
            LOGGER.error("Failed to create product", e);
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Failed to create product: " + e.getMessage())
                    .build();
        }
    }

    /**
     * Updates a product.
     *
     * @param id the product ID
     * @param product the updated product data
     * @return a Response with the updated product
     */
    @PUT
    @Path("/{id}")
    public Response updateProduct(@PathParam("id") Long id, Product product) {
        LOGGER.info("Updating product with ID: {}", id);
        
        Optional<Product> updatedProduct = productService.updateProduct(id, product);
        
        if (updatedProduct.isPresent()) {
            return Response.ok(updatedProduct.get()).build();
        }
        
        return Response.status(Response.Status.NOT_FOUND)
                .entity("Product not found")
                .build();
    }

    /**
     * Deletes a product.
     *
     * @param id the product ID
     * @return a Response with status
     */
    @DELETE
    @Path("/{id}")
    public Response deleteProduct(@PathParam("id") Long id) {
        LOGGER.info("Deleting product with ID: {}", id);
        
        if (productService.deleteProduct(id)) {
            return Response.noContent().build();
        }
        
        return Response.status(Response.Status.NOT_FOUND)
                .entity("Product not found")
                .build();
    }

    /**
     * Health check endpoint.
     *
     * @return a Response with health status
     */
    @GET
    @Path("/health")
    public Response health() {
        return Response.ok("{\"status\": \"UP\", \"service\": \"product-service\"}").build();
    }
}