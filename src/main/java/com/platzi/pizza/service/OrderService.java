package com.platzi.pizza.service;

import com.platzi.pizza.persistence.entity.OrderEntity;
import com.platzi.pizza.persistence.projection.OrderSummary;
import com.platzi.pizza.persistence.repository.OrderRepository;
import com.platzi.pizza.service.dto.RandomOrderDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
//uso de SQL nativo abajo
@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private static final String DELIVERY = "D";
    private static final String CARRYOUT = "C";
    private static final String ON_SITE = "S";
    @Autowired
    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }
    public List<OrderEntity> getAll() {
        List<OrderEntity> orders = this.orderRepository.findAll();
        orders.forEach(o -> System.out.println(o.getCustomer().getName()));
        return this.orderRepository.findAll();
    }
    //query method
    public List<OrderEntity> getTodayOrders() {
        //se cargue una variable con la fecha actual a la hora 0:00
        LocalDateTime today = LocalDate.now().atTime(0,0);
        return this.orderRepository.findAllByDateAfter(today);
    }
    public List<OrderEntity> getOutsideOrders() {
        List<String> methods = List.of(DELIVERY,CARRYOUT,ON_SITE);
        //otra maera
        //List<String> methods = Arrays.asList(DELIVERY,CARRYOUT,ON_SITE); //unos arrays como lista
        return this.orderRepository.findAllByMethodIn(methods);
    }
    //Para SQL nativo de Repository
     @Secured("ROLE_ADMIN")//SOLO LOS ADMIN PUEDEN USAR ESTO
    public List<OrderEntity> getCustomerOrders(String idCustomer) {
        return this.orderRepository.findCustomerOrders(idCustomer);
    }
    //Para el @Query personalizado
    public OrderSummary getSummary(int orderId){
        return this.orderRepository.findSummary(orderId);
    }

    //Para el store procedure
    @Transactional
    public boolean saveRandomOrder(RandomOrderDto randomOrderDto){
        return this.orderRepository.saveRandomOrder(randomOrderDto.getIdCustomer(),randomOrderDto.getMethod());
    }
}
