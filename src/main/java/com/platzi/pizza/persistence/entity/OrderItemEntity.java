package com.platzi.pizza.persistence.entity;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "order_item")
//Usamos esto para decir que hay 2 claves primarias
@IdClass(OrderItemId.class)
@Getter
@Setter
@NoArgsConstructor
public class OrderItemEntity {
    @Id
    @Column(name = "id_order", nullable = false)
    private Integer idOrder;

    @Id
    @Column(name = "id_item", nullable = false)
    private Integer idItem;

    @Column(name = "id_pizza", nullable = false)
    private Integer idPizza;

    @Column(nullable = false, columnDefinition = "Decimal(2,1)")
    private Double quantity;

    @Column(nullable = false, columnDefinition = "Decimal(5,2)")
    private Double price;

    //una orden puede tener muchos items
    @ManyToOne
    @JoinColumn(name = "id_order", referencedColumnName = "id_order", insertable = false, updatable = false)
    /*Se usó @JsonIgnore
     * en OrdenItemEntity porque al momento de traer todas las ordenes se genera un llamado infinito
     * porque se llama a la orden, pero como hay relacion entre OrderEntity y OrderItemEntity y
     * tambien hay relacion en OrderItemEntity con OrderEntity (viceversa) se genera el siguiente llamado
     * OrderEntity -> OrderItemEntity -> Order ->OrderItemEntity -> ...*/
    @JsonIgnore //Para que cuando serialicemos no tome en cuenta este objeto no tome en cuenta a lo de OrderEntity
    //Esto se mejora usando un DTO (ya en proyectos donde se simula la clase OrderEntity para no exponer nuestras entidades
    //a través de un servicio Rest
    private OrderEntity order;


    //un orden item puede tener solo una pizza
    @OneToOne
    /*no se inserten ni actualicen pizzas en la bd -> insertable = false
    * updatable = false*/
    @JoinColumn(name = "id_pizza", referencedColumnName = "id_pizza", insertable = false, updatable = false)
    private PizzaEntity pizza;
}