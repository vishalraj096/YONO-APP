package com.app.yono_app.account;

import com.app.yono_app.common.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AccountService {

    private final UserAccountRepository userAccountRepository;

    public AccountService(UserAccountRepository userAccountRepository) {
        this.userAccountRepository = userAccountRepository;
    }

    public Map<String, Object> getBalance() {
        UserAccount user = getCurrentUser();
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("accountNumber", user.getAccountNumber());
        response.put("balance", user.getBalance());
        return response;
    }

    @Transactional
    public Map<String, Object> deposit(BigDecimal amount) {
        UserAccount user = getCurrentUser();
        user.setBalance(user.getBalance().add(amount));
        userAccountRepository.save(user);
        return balanceResponse("Amount deposited successfully", user);
    }

    @Transactional
    public Map<String, Object> withdraw(BigDecimal amount) {
        UserAccount user = getCurrentUser();
        if (user.getBalance().compareTo(amount) < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Insufficient funds");
        }
        user.setBalance(user.getBalance().subtract(amount));
        userAccountRepository.save(user);
        return balanceResponse("Amount withdrawn successfully", user);
    }

    @Transactional
    public Map<String, Object> transfer(TransferRequest request) {
        UserAccount sender = getCurrentUser();
        UserAccount receiver = userAccountRepository.findByAccountNumberAndActiveTrue(request.getToAccountNumber())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Receiver account not found"));

        if (sender.getAccountNumber().equals(receiver.getAccountNumber())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cannot transfer to same account");
        }

        if (sender.getBalance().compareTo(request.getAmount()) < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Insufficient funds");
        }

        sender.setBalance(sender.getBalance().subtract(request.getAmount()));
        receiver.setBalance(receiver.getBalance().add(request.getAmount()));

        userAccountRepository.save(sender);
        userAccountRepository.save(receiver);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Transfer successful");
        response.put("fromAccount", sender.getAccountNumber());
        response.put("toAccount", receiver.getAccountNumber());
        response.put("transferredAmount", request.getAmount());
        response.put("updatedBalance", sender.getBalance());
        return response;
    }

    @Transactional
    public Map<String, Object> updateContact(UpdateContactRequest request) {
        if ((request.getEmail() == null || request.getEmail().isBlank())
                && (request.getMobileNumber() == null || request.getMobileNumber().isBlank())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Provide email or mobile number to update");
        }

        UserAccount user = getCurrentUser();

        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            if (!request.getEmail().equalsIgnoreCase(user.getEmail()) && userAccountRepository.existsByEmail(request.getEmail())) {
                throw new ApiException(HttpStatus.CONFLICT, "Email already exists");
            }
            user.setEmail(request.getEmail());
        }

        if (request.getMobileNumber() != null && !request.getMobileNumber().isBlank()) {
            if (!request.getMobileNumber().equals(user.getMobileNumber())
                    && userAccountRepository.existsByMobileNumber(request.getMobileNumber())) {
                throw new ApiException(HttpStatus.CONFLICT, "Mobile number already exists");
            }
            user.setMobileNumber(request.getMobileNumber());
        }

        userAccountRepository.save(user);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Contact updated successfully");
        response.put("email", user.getEmail());
        response.put("mobileNumber", user.getMobileNumber());
        return response;
    }

    @Transactional
    public Map<String, Object> addService(ServiceType serviceType) {
        UserAccount user = getCurrentUser();

        if (serviceType == ServiceType.DEBIT_CARD) {
            if (user.isDebitCard()) {
                throw new ApiException(HttpStatus.CONFLICT, "User already has a debit card");
            }
            user.setDebitCard(true);
        } else if (serviceType == ServiceType.CHEQUE_BOOK) {
            if (user.isChequeBook()) {
                throw new ApiException(HttpStatus.CONFLICT, "User already has a cheque book");
            }
            user.setChequeBook(true);
        } else if (serviceType == ServiceType.PASSBOOK) {
            if (user.isPassbook()) {
                throw new ApiException(HttpStatus.CONFLICT, "User already has a passbook");
            }
            user.setPassbook(true);
        }

        userAccountRepository.save(user);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Service added successfully");
        response.put("serviceType", serviceType);
        return response;
    }

    @Transactional
    public Map<String, Object> closeAccount() {
        UserAccount user = getCurrentUser();
        user.setActive(false);
        userAccountRepository.save(user);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Account closed successfully");
        response.put("accountNumber", user.getAccountNumber());
        return response;
    }

    private UserAccount getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Unauthorized user");
        }

        String principal = authentication.getName();

        return userAccountRepository.findByUsernameAndActiveTrue(principal)
                .or(() -> userAccountRepository.findByEmailAndActiveTrue(principal))
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Active account not found"));
    }

    private Map<String, Object> balanceResponse(String message, UserAccount user) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", message);
        response.put("accountNumber", user.getAccountNumber());
        response.put("updatedBalance", user.getBalance());
        return response;
    }
}

