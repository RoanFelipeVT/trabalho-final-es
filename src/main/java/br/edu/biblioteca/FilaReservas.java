package br.edu.biblioteca;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Fila de reservas da biblioteca (Fase 3).
 *
 * Esqueleto apenas com a API pública exigida pelo enunciado. Nenhuma regra de
 * negócio existe ainda: cada método será implementado ciclo a ciclo (TDD),
 * somente depois de haver um teste vermelho que o exija.
 */
public class FilaReservas {

    /** Usuários aguardando, do primeiro (índice 0) ao último. */
    private final List<String> fila = new ArrayList<>();

    public void reservar(String usuario, TipoUsuario tipo) {
        throw new UnsupportedOperationException("não implementado");
    }

    public int tamanho() {
        return fila.size();
    }

    public int posicao(String usuario) {
        throw new UnsupportedOperationException("não implementado");
    }

    public boolean cancelar(String usuario) {
        throw new UnsupportedOperationException("não implementado");
    }

    public Optional<String> proximo() {
        // Sem ninguém aguardando, não há quem atender.
        return Optional.empty();
    }
}
