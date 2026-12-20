
package yann.projet.ebankservice.services;

import org.springframework.stereotype.Service;
import yann.projet.ebankservice.entities.BankAccount;
import yann.projet.ebankservice.feign.CustomerRestClient;
import yann.projet.ebankservice.model.Customer;
import yann.projet.ebankservice.repository.BankAccountRepository;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class EbankService {

    private final BankAccountRepository accountRepository;
    private final CustomerRestClient customerRestClient;

    public EbankService(BankAccountRepository accountRepository,
                        CustomerRestClient customerRestClient) {
        this.accountRepository = accountRepository;
        this.customerRestClient = customerRestClient;
    }

    public List<BankAccount> getAllBankAccount() {
        return accountRepository.findAll();
    }

    public BankAccount getBankAccountById(String id) {
        BankAccount bankAccount = accountRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Account not found"));

        bankAccount.setCustomer(
                customerRestClient.getCustomerById(
                        bankAccount.getCustomerId()
                )
        );

        return bankAccount;
    }

    public BankAccount save(BankAccount bankAccount) {
        try {

            Customer customer = customerRestClient.getCustomerById(bankAccount.getCustomerId());
            bankAccount.setId(UUID.randomUUID().toString());
            bankAccount.setCreatedAt(new Date());

            return accountRepository.save(bankAccount);
        } catch (Exception e) {
            throw new RuntimeException(e.getCause());
        }

    }
}
