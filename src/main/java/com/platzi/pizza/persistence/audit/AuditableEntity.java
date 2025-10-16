package com.platzi.pizza.persistence.audit;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.LocalDateTime;

@MappedSuperclass
public class AuditableEntity {
    @Column(name = "created_date")
    @CreatedDate
    //@JsonIgnore //para que no se muestren cuando el usuario hace un GET
    private LocalDateTime createdDate;
    @Column(name = "modified_date")
    @LastModifiedDate
    //@JsonIgnore //para que no se muestren cuando el usuario hace un GET
    private LocalDateTime modifiedDate;
}
