package domain.model;

import lombok.Getter;

import domain.exception.MovimientoInvalidoException;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
public class Movimiento {

    private final Long id;
    private final LocalDateTime fecha;
    private final TipoMovimiento tipo;
    private final BigDecimal valor;
    private final BigDecimal saldo;

    public Movimiento(
            Long id,
            LocalDateTime fecha,
            TipoMovimiento tipo,
            BigDecimal valor,
            BigDecimal saldo
    ) {
        if (fecha == null) {
            throw new MovimientoInvalidoException(
                    "La fecha del movimiento es obligatoria"
            );
        }

        if (tipo == null) {
            throw new MovimientoInvalidoException(
                    "El tipo de movimiento es obligatorio"
            );
        }

        if (valor == null || valor.compareTo(BigDecimal.ZERO) <= 0) {
            throw new MovimientoInvalidoException(
                    "El valor del movimiento debe ser mayor que cero"
            );
        }

        if (saldo == null || saldo.compareTo(BigDecimal.ZERO) < 0) {
            throw new MovimientoInvalidoException(
                    "El saldo del movimiento no puede ser negativo"
            );
        }

        this.id = id;
        this.fecha = fecha;
        this.tipo = tipo;
        this.valor = valor;
        this.saldo = saldo;
    }

}
