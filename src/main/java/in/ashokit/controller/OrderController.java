package in.ashokit.controller;



import in.ashokit.dto.OrderRequest;
import in.ashokit.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/order")
@RequiredArgsConstructor
@RefreshScope
public class OrderController {

    private final OrderService orderService ;

   @PostMapping("/create")
   @ResponseStatus(HttpStatus.CREATED)
   public Mono<String> placeOrder(@RequestBody OrderRequest orderRequest) {
       return orderService.placeOrder(orderRequest) ;
   }

}
