package com.venkat.orders;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

//import com.venkat.orders.PlaceResult;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.net.URI;
import java.util.List;
import java.util.Optional;

/**
 * TODO 5: annotate the class.
 *   @RestController  = @Controller + @ResponseBody
 *                      (every method's return value becomes the response BODY,
 *                       serialised to JSON by Jackson — not a view name)
 *
 * TODO 6: add @RequestMapping("/orders") so every path below is relative to it.
 *
 * TODO 7: constructor injection again — one parameter, OrderService.
 */

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    // TODO 7: constructor here
    public OrderController(OrderService orderService){
        this.orderService=orderService;
    }
   
    @GetMapping
    public List<OrderResponse> all() {
        return orderService.findAll().stream().map(OrderResponse::from).toList();
    }


    @GetMapping("/{id}")
    @Operation(summary = "Get an order by id")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Order found"),
        @ApiResponse(responseCode = "400", description = "Invalid id — not a positive number",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
        @ApiResponse(responseCode = "404", description = "An order with this id doesn't exists",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })        
    public ResponseEntity<OrderResponse> byId(@PathVariable Long id) {
        return orderService.findById(id)
                .map(OrderResponse::from).map(ResponseEntity::ok)   // 200 + body
                .orElseThrow(() -> new OrderNotFoundException(id)); // 404, no body
    }


   @PostMapping
    @Operation(summary = "Create an order (idempotent on id)")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Order created"),
        @ApiResponse(responseCode = "200", description = "Replay: an order with this id and the same contents already exists; returned unchanged"),
        @ApiResponse(responseCode = "400", description = "Malformed body or failed validation",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
        @ApiResponse(responseCode = "409", description = "An order with this id exists with different contents",
                    content = @Content(schema = @Schema(implementation = ApiError.class)))
    })
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest request) {
        PlaceResult result = orderService.placeOrder(
                request.id(), request.productId(), request.qty(), request.customerType());

        if (result.created()) {
            return ResponseEntity.created(URI.create("/orders/" + result.order().getId()))
                                .body(OrderResponse.from(result.order()));
        }
        return ResponseEntity.ok(OrderResponse.from(result.order()));
    }

    @Hidden
    @GetMapping("/whoami")
    public String whoami() {
        return orderService.getClass().getName();
    }


    @PutMapping("/{id}")
    @Operation(summary = "Update an order’s total (optimistic locking)")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Order details updated successfully"),
        @ApiResponse(responseCode = "400", description = "Malformed body or failed validation",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
        @ApiResponse(responseCode = "404", description = "An order with this id doesn't exists",
                    content = @Content(schema = @Schema(implementation = ApiError.class))),
        @ApiResponse(responseCode = "409", description = "Stale version: the order changed since you read it; body is the current order",
                    content = @Content(schema = @Schema(implementation = OrderResponse.class)))
    })
    public ResponseEntity<OrderResponse> update(@PathVariable Long id,
                                                @Valid @RequestBody UpdateOrderRequest request) {

       
        Order current = orderService.findById(id)
        .orElseThrow(() -> new OrderNotFoundException(id));

        // the long window: between the client's GET and this PUT. Minutes.
        if (!current.getVersion().equals(request.version())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(OrderResponse.from(current));
        }

        Order saved = orderService.updateTotal(id, request.total());
        return ResponseEntity.ok(OrderResponse.from(saved));
    }

    /**
     * A request DTO — deliberately NOT the Order record.
     * The client shouldn't send `total`; the server calculates it.
     * This is the DTO-vs-entity distinction, which is already on your tracker.
     */
    public record CreateOrderRequest(
        @NotNull(message = "id is required")
        @Positive(message = "id must be positive")
        Long id,

        @NotBlank(message = "productId is required")
        String productId,

        @Positive(message = "quantity must be positive")
        int qty,

        @NotNull(message = "customerType is required")
        CustomerType customerType
) { }
}
