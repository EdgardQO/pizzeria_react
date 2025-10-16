package com.platzi.pizza.persistence.entity;
import com.platzi.pizza.persistence.audit.AuditPizzaListener;
import com.platzi.pizza.persistence.audit.AuditableEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.io.Serializable;

@Entity
@Table(name = "pizza")
//Para auditoria -> entre {} cuando son más de 2
@EntityListeners({AuditingEntityListener.class, AuditPizzaListener.class})
@Getter
@Setter
@NoArgsConstructor
//que sea serializable para usar lña auditoria -> //this.currentValue = SerializationUtils.clone(entity);
public class PizzaEntity extends AuditableEntity implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)

    @Column(name = "id_pizza", nullable = false) //se llama id_pizza y no puede ser nulo
    private Integer idPizza;

    /*Como no pusimos un name entonces la columna toma el nombre de la variable,
    * un máximo de 30 caracteres y que sea único*/
    @Column( nullable = false, length = 30, unique = true)
    private String name;

    @Column(nullable = false, length = 150)
    private String description;

    /*5 digitos -> 3 enteros y 2 decimales*/
    @Column(nullable = false, columnDefinition = "Decimal(5,2)")
    private double price;

    // TINYINT para valores booleanos -> en mysql
    // mysql @Column(columnDefinition = "TINYINT")
    /*en postgre no es necesario lo de columdefinition si es boolean*/
    @Column(columnDefinition = "boolean")
    private boolean vegetarian;

    @Column(columnDefinition = "boolean")
    private boolean vegan;

    @Column(columnDefinition = "boolean", nullable = false)
    private boolean available;

    //Para auditoria
    //Cuando se hace un PUT del objeto en api/pizzas
    //en el objeto no se envia createdDate ni modifiedDate
    //se actualiza el campo modifiedDate y asi tambien cuando se crea una pizza desde 0
    //esos 2 campos no se tocan?
//    @Column(name = "created_date")
//    @CreatedDate
//    //@JsonIgnore //para que no se muestren cuando el usuario hace un GET
//    private LocalDateTime createdDate;
//    @Column(name = "modified_date")
//    @LastModifiedDate
//    //@JsonIgnore //para que no se muestren cuando el usuario hace un GET
//    private LocalDateTime modifiedDate;

    //Para una mejor auditoria -> creamos una clase de Auditoria y que las otras clases hereden

    //El toString para auditoria

    @Override
    public String toString() {
        return "PizzaEntity{" +
                "idPizza=" + idPizza +
                ", name='" + name + '\'' +
                ", description='" + description + '\'' +
                ", price=" + price +
                ", vegetarian=" + vegetarian +
                ", vegan=" + vegan +
                ", available=" + available +
                '}';
    }
}
