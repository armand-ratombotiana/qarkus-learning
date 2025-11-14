package com.learning.resource;

import io.smallrye.mutiny.Multi;
import io.smallrye.mutiny.Uni;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.TextNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.jboss.logging.Logger;

import java.time.Duration;
import java.util.List;
import java.util.Random;

/**
 * Examples demonstrating Mutiny Uni and Multi patterns
 */
@Path("/api/reactive")
@Produces(MediaType.APPLICATION_JSON)
public class ReactiveExamplesResource {

    private static final Logger LOG = Logger.getLogger(ReactiveExamplesResource.class);
    private static final Random RANDOM = new Random();

    // ====================
    // Uni Examples (0 or 1 item)
    // ====================

    @GET
    @Path("/uni/simple")
    public Uni<TextNode> simpleUni() {
        LOG.info("Simple Uni example");
        return Uni.createFrom().item(new TextNode("Hello from Uni!"));
    }

    @GET
    @Path("/uni/delayed")
    public Uni<TextNode> delayedUni() {
        LOG.info("Delayed Uni example");
        return Uni.createFrom().item(new TextNode("Delayed response"))
            .onItem().delayIt().by(Duration.ofSeconds(2));
    }

    @GET
    @Path("/uni/transform")
    public Uni<TextNode> transformUni(@QueryParam("name") @DefaultValue("World") String name) {
        LOG.infof("Transform Uni example: %s", name);
        return Uni.createFrom().item(name)
            .onItem().transform(n -> "Hello, " + n + "!")
            .onItem().transform(String::toUpperCase)
            .onItem().transform(TextNode::new);
    }

    @GET
    @Path("/uni/failure")
    public Uni<TextNode> failureUni() {
        LOG.info("Failure handling Uni example");
        return Uni.createFrom().<TextNode>failure(new RuntimeException("Simulated error"))
            .onFailure().recoverWithItem(new TextNode("Recovered from failure!"));
    }

    @GET
    @Path("/uni/retry")
    public Uni<TextNode> retryUni() {
        LOG.info("Retry Uni example");
        return Uni.createFrom().item(() -> {
                if (RANDOM.nextInt(3) > 0) { // 66% chance of failure
                    LOG.warn("Simulated failure, will retry...");
                    throw new RuntimeException("Random failure");
                }
                return "Success after retries!";
            })
            .onFailure().retry().atMost(3)
            .onFailure().recoverWithItem("Failed after 3 retries")
            .onItem().transform(TextNode::new);
    }

    // ====================
    // Multi Examples (0 to N items)
    // ====================

    @GET
    @Path("/multi/simple")
    @Produces(MediaType.APPLICATION_JSON)
    public Uni<ArrayNode> simpleMulti() {
        LOG.info("Simple Multi example");
        return Multi.createFrom().items(1, 2, 3, 4, 5)
            .collect().asList()
            .onItem().transform(list -> {
                ArrayNode array = JsonNodeFactory.instance.arrayNode();
                list.forEach(array::add);
                return array;
            });
    }

    @GET
    @Path("/multi/range")
    public Uni<ArrayNode> rangeMulti(@QueryParam("start") @DefaultValue("1") int start,
                                     @QueryParam("end") @DefaultValue("10") int end) {
        LOG.infof("Range Multi example: %d to %d", start, end);
        return Multi.createFrom().range(start, end)
            .collect().asList()
            .onItem().transform(list -> {
                ArrayNode array = JsonNodeFactory.instance.arrayNode();
                list.forEach(array::add);
                return array;
            });
    }

    @GET
    @Path("/multi/stream")
    @Produces(MediaType.SERVER_SENT_EVENTS)
    public Multi<String> streamMulti() {
        LOG.info("Streaming Multi example (SSE)");
        return Multi.createFrom().ticks().every(Duration.ofSeconds(1))
            .onItem().transform(tick -> "Event " + tick)
            .select().first(10); // Only 10 events
    }

    @GET
    @Path("/multi/transform")
    public Uni<ArrayNode> transformMulti() {
        LOG.info("Transform Multi example");
        return Multi.createFrom().items("apple", "banana", "cherry")
            .onItem().transform(String::toUpperCase)
            .onItem().transform(s -> "Fruit: " + s)
            .collect().asList()
            .onItem().transform(list -> {
                ArrayNode array = JsonNodeFactory.instance.arrayNode();
                list.forEach(array::add);
                return array;
            });
    }

    @GET
    @Path("/multi/filter")
    public Uni<ArrayNode> filterMulti() {
        LOG.info("Filter Multi example");
        return Multi.createFrom().range(1, 21)
            .select().where(n -> n % 2 == 0) // Even numbers only
            .collect().asList()
            .onItem().transform(list -> {
                ArrayNode array = JsonNodeFactory.instance.arrayNode();
                list.forEach(array::add);
                return array;
            });
    }

    @GET
    @Path("/multi/collect")
    public Uni<ArrayNode> collectMulti() {
        LOG.info("Collect Multi to List");
        return Multi.createFrom().range(1, 11)
            .onItem().transform(n -> n * n) // Square each number
            .collect().asList()
            .onItem().transform(list -> {
                ArrayNode array = JsonNodeFactory.instance.arrayNode();
                list.forEach(array::add);
                return array;
            });
    }

    // ====================
    // Combining Uni and Multi
    // ====================

    @GET
    @Path("/combine/merge")
    public Uni<ArrayNode> mergeUnis() {
        LOG.info("Merge multiple Unis into Multi");
        Uni<String> uni1 = Uni.createFrom().item("First");
        Uni<String> uni2 = Uni.createFrom().item("Second");
        Uni<String> uni3 = Uni.createFrom().item("Third");

        return Multi.createBy().merging().streams(
            uni1.toMulti(),
            uni2.toMulti(),
            uni3.toMulti()
        ).collect().asList()
            .onItem().transform(list -> {
                ArrayNode array = JsonNodeFactory.instance.arrayNode();
                list.forEach(array::add);
                return array;
            });
    }

    @GET
    @Path("/combine/concatenate")
    public Uni<ArrayNode> concatenateMultis() {
        LOG.info("Concatenate multiple Multis");
        Multi<Integer> multi1 = Multi.createFrom().range(1, 4);
        Multi<Integer> multi2 = Multi.createFrom().range(10, 13);

        return Multi.createBy().concatenating().streams(multi1, multi2)
            .collect().asList()
            .onItem().transform(list -> {
                ArrayNode array = JsonNodeFactory.instance.arrayNode();
                list.forEach(array::add);
                return array;
            });
    }

    // ====================
    // Error Handling
    // ====================

    @GET
    @Path("/error/retry")
    public Uni<TextNode> retryExample() {
        LOG.info("Retry with exponential backoff");
        return Uni.createFrom().item(() -> {
                if (RANDOM.nextBoolean()) {
                    throw new RuntimeException("Random failure");
                }
                return "Success!";
            })
            .onFailure().retry().withBackOff(Duration.ofMillis(100)).atMost(5)
            .onFailure().recoverWithItem("Failed after retries with backoff")
            .onItem().transform(TextNode::new);
    }

    @GET
    @Path("/error/fallback")
    public Uni<TextNode> fallbackExample() {
        LOG.info("Fallback example");
        return Uni.createFrom().<TextNode>failure(new RuntimeException("Primary failed"))
            .onFailure().recoverWithUni(() ->
                Uni.createFrom().item(new TextNode("Fallback response"))
            );
    }

    // ====================
    // Timing and Delays
    // ====================

    @GET
    @Path("/timing/timeout")
    public Uni<TextNode> timeoutExample() {
        LOG.info("Timeout example");
        return Uni.createFrom().item(new TextNode("Slow response"))
            .onItem().delayIt().by(Duration.ofSeconds(5))
            .ifNoItem().after(Duration.ofSeconds(2))
            .recoverWithItem(new TextNode("Timeout! Response took too long"));
    }

    @GET
    @Path("/timing/parallel")
    public Uni<TextNode> parallelExample() {
        LOG.info("Parallel execution example");

        Uni<String> task1 = Uni.createFrom().item("Task 1")
            .onItem().delayIt().by(Duration.ofMillis(100));

        Uni<String> task2 = Uni.createFrom().item("Task 2")
            .onItem().delayIt().by(Duration.ofMillis(200));

        Uni<String> task3 = Uni.createFrom().item("Task 3")
            .onItem().delayIt().by(Duration.ofMillis(150));

        return Uni.combine().all().unis(task1, task2, task3)
            .combinedWith((t1, t2, t3) ->
                new TextNode(String.format("Completed: %s, %s, %s", t1, t2, t3))
            );
    }
}
