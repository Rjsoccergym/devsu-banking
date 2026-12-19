import com.devsu.customer.domain.model.Customer;

import com.devsu.customer.application.port.out.CustomerTransactionPort;
import com.devsu.customer.application.port.out.CustomerRepositoryPort;
import com.devsu.customer.application.port.out.PasswordHasherPort;

import com.devsu.customer.application.dto.response.CustomerResponse;
import com.devsu.customer.application.dto.request.CreateCustomerRequest;
import com.devsu.customer.application.dto.request.UpdateCustomerRequest;

import com.devsu.customer.application.service.CustomerApplicationService;
import com.devsu.customer.application.exception.CustomerNotFoundException;
import com.devsu.customer.application.exception.DuplicateIdentificationException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

public class CustomerApplicationServiceTest {

    private CustomerRepositoryPort customerRepository;
    private PasswordHasherPort passwordHasher;
    private CustomerTransactionPort customerTransaction;

    private CustomerApplicationService service;

    @BeforeEach
    void setUp() {
        customerRepository = mock(CustomerRepositoryPort.class);
        passwordHasher = mock(PasswordHasherPort.class);
        customerTransaction = mock(CustomerTransactionPort.class);

        service = new CustomerApplicationService(
                customerRepository,
                passwordHasher,
                customerTransaction
        );
    }

    @Test
    void shouldCreateCustomerSuccessfully() {

        CreateCustomerRequest request = new CreateCustomerRequest(
                "Jose Lema",
                "Masculino",
                30,
                "1234567890",
                "Otavalo",
                "0987654321",
                "1234",
                true
        );

        when(customerRepository.existsByIdentificacion("1234567890"))
                .thenReturn(false);

        when(passwordHasher.hash("1234"))
                .thenReturn("hashed-password");

        when(customerTransaction.saveWithEvent(
                any(Customer.class),
                eq("CUSTOMER_CREATED")
        )).thenAnswer(invocation -> {
            Customer customer = invocation.getArgument(0);

            return new Customer(
                    1L,
                    customer.getNombre(),
                    customer.getGenero(),
                    customer.getEdad(),
                    customer.getIdentificacion(),
                    customer.getDireccion(),
                    customer.getTelefono(),
                    customer.getPasswordHash(),
                    customer.isEstado()
            );
        });

        CustomerResponse response = service.create(request);

        assertEquals(1L, response.clienteId());
        assertEquals("Jose Lema", response.nombre());
        assertTrue(response.estado());

        verify(passwordHasher).hash("1234");

        verify(customerTransaction).saveWithEvent(
                any(Customer.class),
                eq("CUSTOMER_CREATED")
        );

        verify(customerRepository).existsByIdentificacion("1234567890");
    }

    @Test
    void shouldRejectDuplicateIdentification() {

        CreateCustomerRequest request = new CreateCustomerRequest(
                "Jose Lema",
                "Masculino",
                30,
                "1234567890",
                "Otavalo",
                "0987654321",
                "1234",
                true
        );

        when(customerRepository.existsByIdentificacion("1234567890"))
                .thenReturn(true);

        assertThrows(
                DuplicateIdentificationException.class,
                () -> service.create(request)
        );

        verifyNoInteractions(passwordHasher, customerTransaction);
        verify(customerRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenCustomerDoesNotExist() {

        when(customerRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                CustomerNotFoundException.class,
                () -> service.getById(99L)
        );
    }

    @Test
    void shouldDeactivateCustomer() {

        Customer customer = new Customer(
                1L,
                "Jose Lema",
                "Masculino",
                30,
                "1234567890",
                "Otavalo",
                "0987654321",
                "hashed-password",
                true
        );

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(customerTransaction.saveWithEvent(
                any(Customer.class),
                eq("CUSTOMER_DEACTIVATED")
        )).thenAnswer(invocation -> invocation.getArgument(0));

        service.deactivate(1L);

        assertFalse(customer.isEstado());

        verify(customerTransaction).saveWithEvent(
                customer,
                "CUSTOMER_DEACTIVATED"
        );

        verify(customerRepository, never()).save(any());
    }

    @Test
    void shouldRejectUpdateWithAnotherCustomerIdentification() {

        Customer customer = new Customer(
                1L,
                "Jose Lema",
                "Masculino",
                30,
                "1234567890",
                "Otavalo",
                "0987654321",
                "hashed-password",
                true
        );

        UpdateCustomerRequest request = new UpdateCustomerRequest(
                "Jose Lema",
                "Masculino",
                30,
                "9999999999",
                "Otavalo",
                "0987654321",
                true
        );

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(customerRepository
                .existsByIdentificacionAndClienteIdNot("9999999999", 1L))
                .thenReturn(true);

        assertThrows(
                DuplicateIdentificationException.class,
                () -> service.update(1L, request)
        );

        verify(customerRepository, never()).save(any());
        verifyNoInteractions(customerTransaction);
    }

    @Test
    void shouldUpdateCustomerSuccessfully() {

        Customer customer = new Customer(
                1L,
                "Jose Lema",
                "Masculino",
                30,
                "1234567890",
                "Otavalo",
                "0987654321",
                "hashed-password",
                true
        );

        UpdateCustomerRequest request = new UpdateCustomerRequest(
                "Jose Lema Actualizado",
                "Masculino",
                31,
                "1234567890",
                "Otavalo",
                "0987654321",
                true
        );

        when(customerRepository.findById(1L))
                .thenReturn(Optional.of(customer));

        when(customerRepository
                .existsByIdentificacionAndClienteIdNot("1234567890", 1L))
                .thenReturn(false);

        when(customerTransaction.saveWithEvent(
                any(Customer.class),
                eq("CUSTOMER_UPDATED")
        )).thenAnswer(invocation -> invocation.getArgument(0));

        CustomerResponse response = service.update(1L, request);

        assertEquals("Jose Lema Actualizado", response.nombre());
        assertEquals(31, response.edad());

        verify(customerTransaction).saveWithEvent(
                customer,
                "CUSTOMER_UPDATED"
        );
    }
}
