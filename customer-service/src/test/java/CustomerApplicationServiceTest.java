import domain.model.Customer;
import application.dto.response.CustomerResponse;
import application.dto.request.CreateCustomerRequest;
import application.dto.request.UpdateCustomerRequest;
import application.port.out.CustomerEventPublisherPort;
import application.port.out.CustomerRepositoryPort;
import application.port.out.PasswordHasherPort;
import application.service.CustomerApplicationService;
import application.exception.CustomerNotFoundException;
import application.exception.DuplicateIdentificationException;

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

public class CustomerApplicationServiceTest {

    private CustomerRepositoryPort customerRepository;
    private PasswordHasherPort passwordHasher;
    private CustomerEventPublisherPort eventPublisher;

    private CustomerApplicationService service;

    @BeforeEach
    void setUp() {
        customerRepository = mock(CustomerRepositoryPort.class);
        passwordHasher = mock(PasswordHasherPort.class);
        eventPublisher = mock(CustomerEventPublisherPort.class);

        service = new CustomerApplicationService(
                customerRepository,
                passwordHasher,
                eventPublisher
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

        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> {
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
        verify(customerRepository).save(any(Customer.class));
        verify(eventPublisher).publish(any());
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

        verify(customerRepository, never()).save(any());
        verifyNoInteractions(passwordHasher, eventPublisher);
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

        when(customerRepository.save(any(Customer.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        service.deactivate(1L);

        assertFalse(customer.isEstado());

        verify(customerRepository).save(customer);
        verify(eventPublisher).publish(any());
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
    }
}