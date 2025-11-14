package com.learning.resource;

import com.learning.entity.Product;
import com.learning.service.ProductService;
import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jboss.logging.Logger;

import java.math.BigDecimal;
import java.util.List;

@Path("/api/products")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ProductResource {

    private static final Logger LOG = Logger.getLogger(ProductResource.class);

    @Inject
    ProductService productService;

    @GET
    @Path("/{id}")
    public Response getProduct(@PathParam("id") Long id) {
        LOG.infof("GET /api/products/%d", id);
        long startTime = System.currentTimeMillis();
        
        Product product = productService.getProductById(id);
        
        long duration = System.currentTimeMillis() - startTime;
        LOG.infof("Request completed in %d ms", duration);
        
        if (product == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        
        // Increment view count
        productService.incrementViewCount(id);
        
        return Response.ok(product)
                .header("X-Response-Time", duration + "ms")
                .build();
    }

    @GET
    public Response getAllProducts() {
        LOG.info("GET /api/products");
        long startTime = System.currentTimeMillis();
        
        List<Product> products = productService.getAllActiveProducts();
        
        long duration = System.currentTimeMillis() - startTime;
        LOG.infof("Request completed in %d ms", duration);
        
        return Response.ok(products)
                .header("X-Response-Time", duration + "ms")
                .build();
    }

    @GET
    @Path("/category/{category}")
    public Response getProductsByCategory(@PathParam("category") String category) {
        LOG.infof("GET /api/products/category/%s", category);
        long startTime = System.currentTimeMillis();
        
        List<Product> products = productService.getProductsByCategory(category);
        
        long duration = System.currentTimeMillis() - startTime;
        LOG.infof("Request completed in %d ms", duration);
        
        return Response.ok(products)
                .header("X-Response-Time", duration + "ms")
                .build();
    }

    @GET
    @Path("/search")
    public Response searchProducts(@QueryParam("q") String searchTerm) {
        LOG.infof("GET /api/products/search?q=%s", searchTerm);
        long startTime = System.currentTimeMillis();
        
        List<Product> products = productService.searchProducts(searchTerm);
        
        long duration = System.currentTimeMillis() - startTime;
        LOG.infof("Request completed in %d ms", duration);
        
        return Response.ok(products)
                .header("X-Response-Time", duration + "ms")
                .build();
    }

    @GET
    @Path("/price-range")
    public Response getProductsByPriceRange(
            @QueryParam("min") BigDecimal minPrice,
            @QueryParam("max") BigDecimal maxPrice) {
        LOG.infof("GET /api/products/price-range?min=%s&max=%s", minPrice, maxPrice);
        long startTime = System.currentTimeMillis();
        
        List<Product> products = productService.getProductsByPriceRange(minPrice, maxPrice);
        
        long duration = System.currentTimeMillis() - startTime;
        LOG.infof("Request completed in %d ms", duration);
        
        return Response.ok(products)
                .header("X-Response-Time", duration + "ms")
                .build();
    }

    @POST
    public Response createProduct(@Valid Product product) {
        LOG.info("POST /api/products");
        Product created = productService.createProduct(product);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    public Response updateProduct(@PathParam("id") Long id, @Valid Product product) {
        LOG.infof("PUT /api/products/%d", id);
        Product updated = productService.updateProduct(id, product);
        if (updated == null) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.ok(updated).build();
    }

    @DELETE
    @Path("/{id}")
    public Response deleteProduct(@PathParam("id") Long id) {
        LOG.infof("DELETE /api/products/%d", id);
        boolean deleted = productService.deleteProduct(id);
        if (!deleted) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
        return Response.noContent().build();
    }

    @POST
    @Path("/cache/clear")
    public Response clearCache() {
        LOG.info("POST /api/products/cache/clear");
        productService.clearProductCache();
        return Response.ok().entity("Cache cleared successfully").build();
    }

    @GET
    @Path("/count")
    public Response getProductCount() {
        long count = productService.getProductCount();
        return Response.ok().entity(count).build();
    }
}