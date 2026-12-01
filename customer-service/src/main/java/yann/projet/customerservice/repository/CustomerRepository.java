package yann.projet.customerservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import yann.projet.customerservice.entities.Customer;

public interface CustomerRepository extends JpaRepository <Customer, Long>{
}
