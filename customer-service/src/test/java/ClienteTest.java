import domain.model.Cliente;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClienteTest {

    @Test
    void shouldCreateClienteSuccessfully() {
        Cliente cliente = new Cliente(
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

        assertEquals(1L, cliente.getClienteId());
        assertEquals("Jose Lema", cliente.getNombre());
        assertEquals("Masculino", cliente.getGenero());
        assertEquals(30, cliente.getEdad());
        assertEquals("1234567890", cliente.getIdentificacion());
        assertEquals("Otavalo", cliente.getDireccion());
        assertEquals("0987654321", cliente.getTelefono());
        assertEquals("hashed-password", cliente.getPasswordHash());
        assertTrue(cliente.isEstado());
    }

    @Test
    void shouldRejectClienteWithoutName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Cliente(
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
                () -> new Cliente(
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
                () -> new Cliente(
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
        Cliente cliente = createCliente();

        cliente.desactivar();

        assertFalse(cliente.isEstado());
    }

    @Test
    void shouldActivateCliente() {
        Cliente cliente = createCliente();
        cliente.desactivar();

        cliente.activar();

        assertTrue(cliente.isEstado());
    }

    private Cliente createCliente() {
        return new Cliente(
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