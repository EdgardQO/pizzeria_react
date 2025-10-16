package com.platzi.pizza.persistence.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "pizza_order")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_order", nullable = false)
    private Integer idOrder;

    @Column(name = "id_customer", nullable = false, length = 15)
    private String idCustomer;

    /*MYSQL -> DATETIME*/
    /*POSTGRESL -> TIMESTAMP*/
    @Column(name = "date", nullable = false, columnDefinition = "TIMESTAMP")
    private LocalDateTime date;

    @Column(nullable = false, columnDefinition = "DECIMAL(6,2)")
    private double total;

    @Column(nullable = false, columnDefinition = "CHAR(1)")
    private String method;

    @Column(name = "additional_notes", length = 200)
    private String additionalNotes;

    //una orden relacionada con un costumer
    @OneToOne(fetch = FetchType.LAZY)//tipo de recuperacion = lazy -> sigfinica que no cargue la relación hasta que se use
    @JoinColumn(name = "id_customer", referencedColumnName = "id_customer", insertable = false, updatable = false)
    //Podemos usar el @JsonIgnore tambien para decidir que queremos traer cuando se haga un GET
    @JsonIgnore
    private CustomerEntity customer;

    //Un orden entity puede tener muchos OrderItemEntity
    //mapeado por el valor de la tabla hija que es order
    @OneToMany(mappedBy = "order", fetch = FetchType.EAGER)/*eager -> cuando tratemos de recuperar
    un OrderEntity automaticamente nos trae esta relacion*/
    @OrderBy("price ASC") //para cuando llamemos a un GET que use los items, lo ordene de manera ascendente por el precio
    private List<OrderItemEntity> items;
    /*Se usó JsonIgnore en OrdenItemEntity porque al momento de traer todas las ordenes se genera un llamado infinito
    * porque se llama a la orden, pero como hay relacion entre OrderEntity y OrderItemEntity y
    * tambien hay relacion en OrderItemEntity con OrderEntity (viceversa) se genera el siguiente llamado
    * OrderEntity -> OrderItemEntity -> Order ->OrderItemEntity -> ...*/
}
