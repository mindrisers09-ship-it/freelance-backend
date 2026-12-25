package com.certed.trainerbackend.controller;

import com.certed.trainerbackend.dto.SubscriptionProductRequest;
import com.certed.trainerbackend.entity.SubscriptionProduct;
import com.certed.trainerbackend.service.SubscriptionProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/subscription-products")
@CrossOrigin(origins = "*")
public class SubscriptionProductController {

    private final SubscriptionProductService service;

    public SubscriptionProductController(
            SubscriptionProductService service
    ) {
        this.service = service;
    }

    // CREATE
    @PostMapping
    public ResponseEntity<SubscriptionProduct> create(
            @RequestBody SubscriptionProductRequest request
    ) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(service.create(request));
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<SubscriptionProduct> update(
            @PathVariable Long id,
            @RequestBody SubscriptionProductRequest request
    ) {

        return ResponseEntity.ok(
                service.update(id, request)
        );
    }

    // GET ALL
    @GetMapping
    public ResponseEntity<List<SubscriptionProduct>> getAll() {

        return ResponseEntity.ok(
                service.getAll()
        );
    }

    // GET ACTIVE
    @GetMapping("/active")
    public ResponseEntity<List<SubscriptionProduct>> getActive() {

        return ResponseEntity.ok(
                service.getActive()
        );
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<SubscriptionProduct> getById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                service.getById(id)
        );
    }

    // GET BY USER TYPE
    @GetMapping("/user-type/{userType}")
    public ResponseEntity<List<SubscriptionProduct>> getByUserType(
            @PathVariable SubscriptionProduct.UserType userType
    ) {

        return ResponseEntity.ok(
                service.getByUserType(userType)
        );
    }

    // GET ACTIVE BY USER TYPE
    @GetMapping("/user-type/{userType}/active")
    public ResponseEntity<List<SubscriptionProduct>> getActiveByUserType(
            @PathVariable SubscriptionProduct.UserType userType
    ) {

        return ResponseEntity.ok(
                service.getActiveByUserType(userType)
        );
    }

    // ACTIVATE
    @PatchMapping("/{id}/activate")
    public ResponseEntity<SubscriptionProduct> activate(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                service.activate(id)
        );
    }

    // DEACTIVATE
    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<SubscriptionProduct> deactivate(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                service.deactivate(id)
        );
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable Long id
    ) {

        service.delete(id);

        return ResponseEntity.noContent().build();
    }
}