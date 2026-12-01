package in.ashokit.service;


import in.ashokit.dto.InventoryResponse;
import in.ashokit.dto.OrderLineItemsDto;
import in.ashokit.dto.OrderRequest;
import in.ashokit.entity.Order;
import in.ashokit.entity.OrderLineItems;
import in.ashokit.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    public Mono<String> placeOrder(OrderRequest orderRequest) {

        Order order = getOrderObject(orderRequest);

        //collecting all skuCodes from the order which user requested
        List<String> skuCodes = order.getOrderLineItemsList().stream()
                .map(OrderLineItems::getSkuCode).toList();


        //check in inventory if that order is available in stock or not
        WebClient webClient = WebClient.create();
        Mono<String> mono = webClient.get()
                .uri("http://localhost:8091/api/inventory/stock",
                        uriBuilder -> uriBuilder.queryParam("skuCode", skuCodes).build())
                .retrieve()
                .bodyToMono(InventoryResponse[].class)
                .map(inventoryResponseArray -> {

                    boolean allProductsInStock =
                            Arrays.stream(inventoryResponseArray)
                                    .allMatch(inventoryResponse -> inventoryResponse.getIsInStock()==true);

                    if (!allProductsInStock) {
                        return "Out of stock, please try again later...";
                    } else {
                        orderRepository.save(order);
                        return "Order Placed Successfully";
                    }
                });
        return mono;

    }

    private Order getOrderObject(OrderRequest orderRequest) {
        List<OrderLineItemsDto> orderLineItemsListDto = orderRequest.getOrderLineItemsListDto();
        List<OrderLineItems> orderLineItemsList = new ArrayList<>();

        for(OrderLineItemsDto dto : orderLineItemsListDto) {
            OrderLineItems  orderLineItems = mapToOrderLineItem(dto);
            orderLineItemsList.add(orderLineItems);
        }

        Order order = new Order();
        order.setOrderNumber(UUID.randomUUID().toString());
        order.setOrderLineItemsList(orderLineItemsList);

        return order;

    }

    private OrderLineItems mapToOrderLineItem(OrderLineItemsDto dto) {
        OrderLineItems orderLineItems = new OrderLineItems();
        orderLineItems.setSkuCode(dto.getSkuCode());
        orderLineItems.setQuantity(dto.getQuantity());
        orderLineItems.setPrice(dto.getPrice());
        return orderLineItems;
    }
}
