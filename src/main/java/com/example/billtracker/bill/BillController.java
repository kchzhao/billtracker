package com.example.billtracker.bill;

import java.util.List;

import org.springframework.http.HttpStatus;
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

/*
@RestController means this class handles web requests, and what its methods return is converted to JSON.
@RequestMapping("/api/bills") sets the base path for every method inside.
Constructor injection: public BillController(BillService service). You never write new BillService().
Spring creates the service and passes it in. This is called dependency injection, and it’s one of the most
important Spring ideas to know for interviews.
Method annotations link an HTTP method and path to Java code:
@GetMapping on list() handles GET /api/bills
@GetMapping("/{id}") handles GET /api/bills/5, and @PathVariable Long id captures the 5
@PostMapping with @ResponseStatus(CREATED) handles POST /api/bills and replies 201
@DeleteMapping replies 204 No Content
@Valid @RequestBody BillRequest request: @RequestBody converts the JSON into a BillRequest, and @Valid runs
 the validation rules. If they fail, the method never runs, and the error goes to the exception handler.
POST /{id}/pay uses POST rather than PUT because paying is an action that creates a payment, not an update
 of the bill’s fields.
The controller is deliberately thin. It contains no business rules and delegates everything to BillService.

 */
@RestController
@RequestMapping("/api/bills")
public class BillController {

    private final BillService service;

    public BillController(BillService service) {
        this.service = service;
    }

    @GetMapping
    public List<BillResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public BillResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BillResponse create(@Valid @RequestBody BillRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public BillResponse update(@PathVariable Long id, @Valid @RequestBody BillRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @PostMapping("/{id}/pay")
    public BillResponse pay(@PathVariable Long id) {
        return service.markPaid(id);
    }

    @GetMapping("/{id}/payments")
    public List<PaymentResponse> payments(@PathVariable Long id) {
        return service.payments(id);
    }
}
