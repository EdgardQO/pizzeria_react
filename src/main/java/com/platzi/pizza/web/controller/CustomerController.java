package com.platzi.pizza.web.controller;
import com.platzi.pizza.persistence.entity.CustomerEntity;
import com.platzi.pizza.persistence.entity.OrderEntity;
import com.platzi.pizza.service.CustomerService;
import com.platzi.pizza.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {
    private final CustomerService customerService;
    private final OrderService orderService;

    public CustomerController(CustomerService customerService, OrderService orderService){
        this.customerService = customerService;
        this.orderService = orderService;
    }
    @GetMapping
    public ResponseEntity<List<CustomerEntity>> getAll(){
        return ResponseEntity.ok(this.customerService.getAll());
    }
    @GetMapping("/{idCustomer}")
    public ResponseEntity<CustomerEntity> get(@PathVariable String idCustomer){
        return ResponseEntity.ok(this.customerService.get(idCustomer));
    }
    //usando el @Query de Service
    @GetMapping("/phone/{phone}")
    public ResponseEntity<CustomerEntity> getByPhone(@PathVariable String phone){
        return ResponseEntity.ok(this.customerService.findByPhone(phone));
    }
    @PostMapping
    public ResponseEntity<CustomerEntity> add(@RequestBody CustomerEntity customer){
        return ResponseEntity.ok(this.customerService.save(customer));
    }

    //PARA PROBAR LA SEGURIDAD DE MÉTODOS EN SPRING SECURITY CON CONTROL DE ACCESOS POR ROLES
    //Para el SQL nativo de Service
    @GetMapping("/customer/{id}")
    public ResponseEntity<List<OrderEntity>> getCustomerOrders(@PathVariable String id){
        return ResponseEntity.ok(this.orderService.getCustomerOrders(id));
    }
}
