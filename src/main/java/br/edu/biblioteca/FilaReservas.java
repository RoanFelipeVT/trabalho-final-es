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
        if (tipo == TipoUsuario.PROFESSOR) {
            // Professor tem prioridade: entra na frente da fila.
            fila.add(0, usuario);
        } else {
            // Estudante entra no fim da fila (ordem de chegada).
            fila.add(usuario);
        }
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
        if (fila.isEmpty()) {
            return Optional.empty();
        }
        // Atende e remove quem está na frente da fila.
        return Optional.of(fila.remove(0));
    }
}
