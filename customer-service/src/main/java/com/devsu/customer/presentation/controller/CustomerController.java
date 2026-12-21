package com.devsu.customer.presentation.controller;

import com.devsu.customer.application.dto.request.UpdateCustomerRequest;
import com.devsu.customer.application.dto.response.CustomerResponse;
import com.devsu.customer.application.port.in.CreateCustomerUseCase;
import com.devsu.customer.application.port.in.DeactivateCustomerUseCase;
import com.devsu.customer.application.port.in.GetAllCustomersUseCase;
import com.devsu.customer.application.port.in.GetCustomerUseCase;
import com.devsu.customer.application.port.in.UpdateCustomerUseCase;
import com.devsu.customer.presentation.dto.request.ChangeCustomerStatusHttpRequest;
import com.devsu.customer.presentation.dto.request.CreateCustomerHttpRequest;
import com.devsu.customer.presentation.dto.request.UpdateCustomerHttpRequest;
import com.devsu.customer.presentation.mapper.CustomerPresentationMapper;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/clientes")
public class CustomerController {

    private final CreateCustomerUseCase createCustomerUseCase;
    private final GetCustomerUseCase getCustomerUseCase;
    private final GetAllCustomersUseCase getAllCustomersUseCase;
    private final UpdateCustomerUseCase updateCustomerUseCase;
    private final DeactivateCustomerUseCase deactivateCustomerUseCase;
    private final CustomerPresentationMapper mapper;

    public CustomerController(
            CreateCustomerUseCase createCustomerUseCase,
            GetCustomerUseCase getCustomerUseCase,
            GetAllCustomersUseCase getAllCustomersUseCase,
            UpdateCustomerUseCase updateCustomerUseCase,
            DeactivateCustomerUseCase deactivateCustomerUseCase,
            CustomerPresentationMapper mapper
    ) {
        this.createCustomerUseCase = createCustomerUseCase;
        this.getCustomerUseCase = getCustomerUseCase;
        this.getAllCustomersUseCase = getAllCustomersUseCase;
        this.updateCustomerUseCase = updateCustomerUseCase;
        this.deactivateCustomerUseCase = deactivateCustomerUseCase;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> create(
            @Valid @RequestBody CreateCustomerHttpRequest request
    ) {
        CustomerResponse response = createCustomerUseCase.create(
                mapper.toCreateRequest(request)
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAll() {
        return ResponseEntity.ok(getAllCustomersUseCase.getAll());
    }

    @GetMapping("/{clienteId}")
    public ResponseEntity<CustomerResponse> getById(
            @PathVariable("clienteId") Long clienteId
    ) {
        return ResponseEntity.ok(
                getCustomerUseCase.getById(clienteId)
        );
    }

    @PutMapping("/{clienteId}")
    public ResponseEntity<CustomerResponse> update(
            @PathVariable("clienteId") Long clienteId,
            @Valid @RequestBody UpdateCustomerHttpRequest request
    ) {
        CustomerResponse response = updateCustomerUseCase.update(
                clienteId,
                mapper.toUpdateRequest(request)
        );

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{clienteId}/estado")
    public ResponseEntity<CustomerResponse> changeStatus(
            @PathVariable("clienteId") Long clienteId,
            @Valid @RequestBody ChangeCustomerStatusHttpRequest request
    ) {
        CustomerResponse currentCustomer =
                getCustomerUseCase.getById(clienteId);

        UpdateCustomerRequest updateRequest = new UpdateCustomerRequest(
                currentCustomer.nombre(),
                currentCustomer.genero(),
                currentCustomer.edad(),
                currentCustomer.identificacion(),
                currentCustomer.direccion(),
                currentCustomer.telefono(),
                request.estado()
        );

        CustomerResponse response = updateCustomerUseCase.update(
                clienteId,
                updateRequest
        );

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{clienteId}")
    public ResponseEntity<Void> deactivate(
            @PathVariable("clienteId") Long clienteId
    ) {
        deactivateCustomerUseCase.deactivate(clienteId);

        return ResponseEntity.noContent().build();
    }

}