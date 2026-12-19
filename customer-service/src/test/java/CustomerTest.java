import com.devsu.customer.domain.model.Customer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CustomerTest {

    @Test
    void shouldCreateClienteSuccessfully() {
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

        assertEquals(1L, customer.getClienteId());
        assertEquals("Jose Lema", customer.getNombre());
        assertEquals("Masculino", customer.getGenero());
        assertEquals(30, customer.getEdad());
        assertEquals("1234567890", customer.getIdentificacion());
        assertEquals("Otavalo", customer.getDireccion());
        assertEquals("0987654321", customer.getTelefono());
        assertEquals("hashed-password", customer.getPasswordHash());
        assertTrue(customer.isEstado());
    }

    @Test
    void shouldRejectClienteWithoutName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Customer(
                        1L,
                        " ",
                        "Masculino",
                        30,
                        "1234567890",
                        "Otavalo",
                        "0987654321",
                        "hashed-password",
                        true
                )
        );
    }

    @Test
    void shouldRejectClienteWithNegativeAge() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Customer(
                        1L,
                        "Jose Lema",
                        "Masculino",
                        -1,
                        "1234567890",
                        "Otavalo",
                        "0987654321",
                        "hashed-password",
                        true
                )
        );
    }

    @Test
    void shouldRejectClienteWithoutPasswordHash() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Customer(
                        1L,
                        "Jose Lema",
                        "Masculino",
                        30,
                        "1234567890",
                        "Otavalo",
                        "0987654321",
                        null,
                        true
                )
        );
    }

    @Test
    void shouldDeactivateCliente() {
        Customer customer = createCliente();

        customer.desactivar();

        assertFalse(customer.isEstado());
    }

    @Test
    void shouldActivateCliente() {
        Customer customer = createCliente();
        customer.desactivar();

        customer.activar();

        assertTrue(customer.isEstado());
    }

    private Customer createCliente() {
        return new Customer(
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
    }
}