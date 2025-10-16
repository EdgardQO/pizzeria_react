package com.platzi.pizza.service;
import com.platzi.pizza.persistence.entity.CustomerEntity;
import com.platzi.pizza.persistence.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
public class CustomerService {
    private final CustomerRepository customerRepository;
    @Autowired
    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }
    //usando el @Query de Repository
    public CustomerEntity findByPhone(String phone){
        return this.customerRepository.findByPhone(phone);
    }

    public List<CustomerEntity> getAll(){
        return this.customerRepository.findAll();
    }
    public CustomerEntity get(String idCustomer){
        return this.customerRepository.findById(idCustomer).orElse(null);
    }
    public CustomerEntity save(CustomerEntity customer){
        return this.customerRepository.save(customer);
    }
}
