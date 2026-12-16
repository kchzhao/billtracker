package com.example.billtracker.bill;

import java.util.List;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.billtracker.bill.BillDtos.BillRequest;
import com.example.billtracker.bill.BillDtos.BillResponse;
import com.example.billtracker.bill.BillDtos.PaymentResponse;

import jakarta.validation.Valid;
@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/bills")
public class BillController {

    private final BillService service;

    public BillController(BillService service) {
        this.service = service;
    }

    // @AuthenticationPrincipal Jwt: Spring Security has already checked the token's signature
    // and expiry, and hands us the token. Its "subject" is the user's id (set in JwtService).

    @GetMapping
    public List<BillResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return service.list(userId(jwt));
    }

    @GetMapping("/{id}")
    public BillResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return service.get(userId(jwt), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BillResponse create(@AuthenticationPrincipal Jwt jwt, @Valid @RequestBody BillRequest request) {
        return service.create(userId(jwt), request);
    }

    @PutMapping("/{id}")
    public BillResponse update(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id,
                               @Valid @RequestBody BillRequest request) {
        return service.update(userId(jwt), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        service.delete(userId(jwt), id);
    }

    @PostMapping("/{id}/pay")
    public BillResponse pay(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return service.markPaid(userId(jwt), id);
    }

    @GetMapping("/{id}/payments")
    public List<PaymentResponse> payments(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return service.payments(userId(jwt), id);
    }

    private static Long userId(Jwt jwt) {
        return Long.valueOf(jwt.getSubject());
    }
}