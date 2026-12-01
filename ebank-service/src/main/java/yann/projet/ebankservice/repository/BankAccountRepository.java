package yann.projet.ebankservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import yann.projet.ebankservice.entities.BankAccount;

import java.util.List;

public interface BankAccountRepository extends JpaRepository<BankAccount, String> {

    List<BankAccount> findByCustomerId(Long id);
}
