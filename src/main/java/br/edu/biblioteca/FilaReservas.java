package br.edu.biblioteca;

import java.util.Optional;

/**
 * Fila de reservas da biblioteca (Fase 3).
 *
 * Esqueleto apenas com a API pública exigida pelo enunciado. Nenhuma regra de
 * negócio existe ainda: cada método será implementado ciclo a ciclo (TDD),
 * somente depois de haver um teste vermelho que o exija.
 */
public class FilaReservas {

    public void reservar(String usuario, TipoUsuario tipo) {
        throw new UnsupportedOperationException("não implementado");
    }

    public int tamanho() {
        throw new UnsupportedOperationException("não implementado");
    }

    public int posicao(String usuario) {
        throw new UnsupportedOperationException("não implementado");
    }

    public boolean cancelar(String usuario) {
        throw new UnsupportedOperationException("não implementado");
    }

    public Optional<String> proximo() {
        throw new UnsupportedOperationException("não implementado");
    }
}
