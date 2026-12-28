package com.harshkumar.banking.accounts.service.impl;

import com.harshkumar.banking.accounts.dto.AccountsDto;
import com.harshkumar.banking.accounts.dto.CardsDto;
import com.harshkumar.banking.accounts.dto.CustomerDetailsDto;
import com.harshkumar.banking.accounts.dto.LoansDto;
import com.harshkumar.banking.accounts.entity.Accounts;
import com.harshkumar.banking.accounts.entity.Customer;
import com.harshkumar.banking.accounts.exception.ResourceNotFoundException;
import com.harshkumar.banking.accounts.mapper.AccountsMapper;
import com.harshkumar.banking.accounts.mapper.CustomerMapper;
import com.harshkumar.banking.accounts.repository.AccountsRepository;
import com.harshkumar.banking.accounts.repository.CustomerRepository;
import com.harshkumar.banking.accounts.service.ICustomersService;
import com.harshkumar.banking.accounts.service.client.CardsClient;
import com.harshkumar.banking.accounts.service.client.LoansClient;
import lombok.AllArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class CustomersServiceImpl implements ICustomersService {

    private static final Logger logger = LoggerFactory.getLogger(CustomersServiceImpl.class);
    private AccountsRepository accountsRepository;
    private CustomerRepository customerRepository;
    private CardsClient cardsClient;
    private LoansClient loansClient;


    @Override
    public CustomerDetailsDto fetchCustomerDetails(String mobileNumber) {
        logger.debug("Looking up customer by mobileNumber: {}", mobileNumber.replaceAll(".(?=.{4})", "*"));
        Customer customer = customerRepository.findByMobileNumber(mobileNumber).orElseThrow(
                () -> new ResourceNotFoundException("Customer", "mobileNumber", mobileNumber)
        );
        Accounts accounts = accountsRepository.findByCustomerId(customer.getCustomerId()).orElseThrow(
                () -> new ResourceNotFoundException("Account", "customerId", customer.getCustomerId().toString())
        );

        CustomerDetailsDto customerDetailsDto = CustomerMapper.mapToCustomerDetailsDto(customer, new CustomerDetailsDto());
        customerDetailsDto.setAccountsDto(AccountsMapper.mapToAccountsDto(accounts, new AccountsDto()));

        logger.debug("Calling loans service for mobileNumber: {}", mobileNumber.replaceAll(".(?=.{4})", "*"));
        ResponseEntity<LoansDto> loansDtoResponseEntity = loansClient.fetchLoanDetails(mobileNumber);
        if(null != loansDtoResponseEntity) {
            customerDetailsDto.setLoansDto(loansDtoResponseEntity.getBody());
        } else {
            logger.warn("Loans service call failed or fell back for mobileNumber: {}", mobileNumber.replaceAll(".(?=.{4})", "*"));
        }

        logger.debug("Calling cards service for mobileNumber: {}", mobileNumber.replaceAll(".(?=.{4})", "*"));
        ResponseEntity<CardsDto> cardsDtoResponseEntity = cardsClient.fetchCardDetails(mobileNumber);
        if(null != cardsDtoResponseEntity) {
            customerDetailsDto.setCardsDto(cardsDtoResponseEntity.getBody());
        } else {
            logger.warn("Cards service call failed or fell back for mobileNumber: {}", mobileNumber.replaceAll(".(?=.{4})", "*"));
        }
        return customerDetailsDto;

    }
}
