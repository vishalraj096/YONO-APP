package com.app.yono_app.account;

import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/accounts/me")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @GetMapping("/balance")
    public ResponseEntity<Map<String, Object>> getBalance() {
        return ResponseEntity.ok(accountService.getBalance());
    }

    @PostMapping("/deposit")
    public ResponseEntity<Map<String, Object>> deposit(@Valid @RequestBody AmountRequest request) {
        return ResponseEntity.ok(accountService.deposit(request.getAmount()));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<Map<String, Object>> withdraw(@Valid @RequestBody AmountRequest request) {
        return ResponseEntity.ok(accountService.withdraw(request.getAmount()));
    }

    @PostMapping("/transfer")
    public ResponseEntity<Map<String, Object>> transfer(@Valid @RequestBody TransferRequest request) {
        return ResponseEntity.ok(accountService.transfer(request));
    }

    @PatchMapping("/contact")
    public ResponseEntity<Map<String, Object>> updateContact(@Valid @RequestBody UpdateContactRequest request) {
        return ResponseEntity.ok(accountService.updateContact(request));
    }

    @PostMapping("/services")
    public ResponseEntity<Map<String, Object>> addService(@Valid @RequestBody ServiceRequest request) {
        return ResponseEntity.ok(accountService.addService(request.getServiceType()));
    }

    @DeleteMapping
    public ResponseEntity<Map<String, Object>> closeAccount() {
        return ResponseEntity.ok(accountService.closeAccount());
    }
}

