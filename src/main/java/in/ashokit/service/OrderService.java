package in.ashokit.service;


import in.ashokit.dto.InventoryResponse;
import in.ashokit.dto.OrderLineItemsDto;
import in.ashokit.dto.OrderRequest;
import in.ashokit.entity.Order;
import in.ashokit.entity.OrderLineItems;
import in.ashokit.feign.InventoryClient;
import in.ashokit.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    @Autowired
    private  OrderRepository orderRepository;

    @Autowired
    private  WebClient.Builder webClientBuilder;


    private final InventoryClient inventoryClient;

    String str;

    public Mono<String> placeOrder(OrderRequest orderRequest) {

        Order order = getOrderObject(orderRequest);

        //collecting all skuCodes from the order which user requested
        List<String> skuCodes = order.getOrderLineItemsList().stream()
                .map(OrderLineItems::getSkuCode).toList();

        Mono<String> stringMono = Mono.fromCallable(() -> {
            ResponseEntity<List<InventoryResponse>> responseEntity = inventoryClient.checkStock(skuCodes);
            List<InventoryResponse> inventoryResponseList = responseEntity.getBody();

            boolean allProductsInStock =
                    inventoryResponseList.stream()
                            .allMatch(inventoryResponse -> inventoryResponse.getIsInStock() == true);

            if (allProductsInStock) {
                orderRepository.save(order);
                return "Order placed successfully";
            } else {
                return "Out of stock, Please try again later";
            }
        }).subscribeOn(Schedulers.boundedElastic());

        return stringMono;


        //check in inventory if that order is available in stock or not
        /*WebClient webClient = WebClient.create();
        Mono<String> mono = webClientBuilder.build().get()
                .uri("http://INVENTORY-API/api/inventory/stock",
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
        return mono;*/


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
