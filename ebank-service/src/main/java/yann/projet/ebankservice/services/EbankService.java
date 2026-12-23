
package yann.projet.ebankservice.services;

import org.springframework.stereotype.Service;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;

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

    public EbankService(
            BankAccountRepository accountRepository,
            CustomerRestClient customerRestClient) {

        this.accountRepository = accountRepository;
        this.customerRestClient = customerRestClient;
    }

    @McpTool(description = "Get all bank accounts")
    public List<BankAccount> getAllBankAccount() {

        return accountRepository.findAll();
    }

    @McpTool(description = "Get a bank account by id")
    public BankAccount getBankAccountById(
            @McpToolParam(description = "The bank account id")
            String id) {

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


    @McpTool(description = "Save a new bank Account")
    public BankAccount save(@McpToolParam(description = "The bank account to save (balance, type, customer)")BankAccount bankAccount) {

        Customer customer = customerRestClient.getCustomerById(
                bankAccount.getCustomerId()
        );

        bankAccount.setId(UUID.randomUUID().toString());
        bankAccount.setCreatedAt(new Date());

        return accountRepository.save(bankAccount);
    }
}
