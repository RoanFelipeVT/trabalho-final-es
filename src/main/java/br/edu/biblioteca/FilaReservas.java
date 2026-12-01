package br.edu.biblioteca;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Fila de reservas da biblioteca (Fase 3).
 *
 * Regras principais:
 * - professores têm prioridade sobre estudantes (tipo ALUNO);
 * - dentro de cada grupo vale a ordem de chegada;
 * - visitantes não podem reservar;
 * - não há usuário repetido e a fila comporta no máximo cinco reservas.
 *
 * O usuário é identificado apenas pelo nome informado.
 */
public class FilaReservas {

    /** Capacidade máxima (R6): professores e estudantes contam juntos. */
    private static final int CAPACIDADE_MAXIMA = 5;

    /**
     * Professores aguardando, na ordem de chegada. Fica separada da lista de
     * estudantes para que a prioridade seja garantida pela própria estrutura:
     * qualquer professor é atendido antes de qualquer estudante, e dentro de
     * cada lista vale a ordem de chegada.
     */
    private final List<String> professores = new ArrayList<>();

    /** Estudantes aguardando, na ordem de chegada. */
    private final List<String> estudantes = new ArrayList<>();

    public void reservar(String usuario, TipoUsuario tipo) {
        // R8: argumentos inválidos são rejeitados antes de qualquer regra de negócio.
        validarUsuario(usuario);
        if (tipo == null) {
            throw new IllegalArgumentException("Tipo de usuário não pode ser nulo");
        }
        // R4: visitantes não têm direito a reserva.
        if (tipo == TipoUsuario.VISITANTE) {
            throw new IllegalStateException("Visitantes não podem fazer reservas");
        }
        // R5: o mesmo usuário não pode aparecer duas vezes, em nenhuma das listas.
        if (estaNaFila(usuario)) {
            throw new IllegalStateException("Usuário já possui reserva na fila: " + usuario);
        }
        // R6: fila cheia recusa qualquer tipo de usuário, inclusive professor.
        if (tamanho() >= CAPACIDADE_MAXIMA) {
            throw new IllegalStateException("Fila de reservas cheia (máximo de " + CAPACIDADE_MAXIMA + ")");
        }
        if (tipo == TipoUsuario.PROFESSOR) {
            professores.add(usuario);
        } else {
            estudantes.add(usuario);
        }
    }

    public int tamanho() {
        return professores.size() + estudantes.size();
    }

    public int posicao(String usuario) {
        validarUsuario(usuario);
        // Professores ocupam as primeiras posições, na ordem de chegada.
        int indice = professores.indexOf(usuario);
        if (indice >= 0) {
            return indice + 1;
        }
        // Estudantes vêm depois de todos os professores que aguardam.
        indice = estudantes.indexOf(usuario);
        if (indice >= 0) {
            return professores.size() + indice + 1;
        }
        // Fora da fila: posição 0 (as posições válidas começam em 1).
        return 0;
    }

    public boolean cancelar(String usuario) {
        validarUsuario(usuario);
        // R7: remove da lista em que estiver; true só se realmente havia reserva.
        // O restante da fila mantém a ordem, pois a remoção não reordena ninguém.
        return professores.remove(usuario) || estudantes.remove(usuario);
    }

    public Optional<String> proximo() {
        // Professores são atendidos primeiro (R3).
        if (!professores.isEmpty()) {
            return Optional.of(professores.remove(0));
        }
        if (!estudantes.isEmpty()) {
            return Optional.of(estudantes.remove(0));
        }
        // Sem ninguém aguardando, não há quem atender.
        return Optional.empty();
    }

    /**
     * Validação única do identificador do usuário (R8), usada por todos os
     * métodos que o recebem, para que o comportamento seja consistente.
     */
    private void validarUsuario(String usuario) {
        if (usuario == null || usuario.isBlank()) {
            throw new IllegalArgumentException("Usuário não pode ser nulo, vazio ou em branco");
        }
    }

    /** Indica se o usuário já aguarda, seja como professor ou como estudante. */
    private boolean estaNaFila(String usuario) {
        return professores.contains(usuario) || estudantes.contains(usuario);
    }
}
