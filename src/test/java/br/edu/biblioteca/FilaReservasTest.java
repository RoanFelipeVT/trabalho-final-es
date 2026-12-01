package br.edu.biblioteca;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Testes da Fase 3 (Fila de Reservas), escritos seguindo TDD.
 *
 * Convenção de usuários: "ALUNO" representa o estudante do enunciado. Os nomes
 * usados nos testes (ana, bia, carlos...) são apenas identificadores.
 * Os resultados esperados vêm sempre do enunciado (regras R1 a R8).
 */
class FilaReservasTest {

    private FilaReservas fila;

    /** Cada teste começa com uma fila nova, para que um teste não afete outro. */
    @BeforeEach
    void criarFila() {
        fila = new FilaReservas();
    }

    // ------------------------------------------------------------------
    // R1 — Fila inicialmente vazia
    // ------------------------------------------------------------------

    @Test
    @DisplayName("R1: fila recém-criada tem tamanho zero")
    void filaNovaTemTamanhoZero() {
        assertEquals(0, fila.tamanho());
    }

    @Test
    @DisplayName("R1: proximo() em fila vazia devolve Optional.empty()")
    void proximoEmFilaVaziaDevolveOptionalVazio() {
        // Não deve lançar exceção nem devolver null: o contrato é Optional vazio.
        assertEquals(Optional.empty(), fila.proximo());
    }

    // ------------------------------------------------------------------
    // R2 — Ordem de atendimento (primeiro a reservar, primeiro a ser atendido)
    // ------------------------------------------------------------------

    @Test
    @DisplayName("R2: cada reserva aceita aumenta o tamanho da fila em um")
    void reservaAceitaAumentaTamanho() {
        fila.reservar("ana", TipoUsuario.ALUNO);
        assertEquals(1, fila.tamanho());

        fila.reservar("bia", TipoUsuario.ALUNO);
        assertEquals(2, fila.tamanho());
    }

    @Test
    @DisplayName("R2: proximo() remove e devolve o primeiro estudante da fila")
    void proximoRemoveEDevolvePrimeiroEstudante() {
        fila.reservar("ana", TipoUsuario.ALUNO);
        fila.reservar("bia", TipoUsuario.ALUNO);

        assertEquals(Optional.of("ana"), fila.proximo());
        // "remove": depois do atendimento, só resta a segunda reserva.
        assertEquals(1, fila.tamanho());
    }

    @Test
    @DisplayName("R2: estudantes são atendidos na ordem em que reservaram")
    void estudantesSaoAtendidosNaOrdemDeChegada() {
        fila.reservar("ana", TipoUsuario.ALUNO);
        fila.reservar("bia", TipoUsuario.ALUNO);
        fila.reservar("caio", TipoUsuario.ALUNO);

        assertEquals(Optional.of("ana"), fila.proximo());
        assertEquals(Optional.of("bia"), fila.proximo());
        assertEquals(Optional.of("caio"), fila.proximo());
    }

    @Test
    @DisplayName("R2: chamar proximo() repetidamente esvazia a fila e depois devolve vazio")
    void proximoRepetidoAteEsvaziarAFila() {
        fila.reservar("ana", TipoUsuario.ALUNO);
        fila.reservar("bia", TipoUsuario.ALUNO);

        fila.proximo();
        fila.proximo();

        assertEquals(0, fila.tamanho());
        // Uma chamada a mais, com a fila já vazia, não pode falhar.
        assertEquals(Optional.empty(), fila.proximo());
    }

    // ------------------------------------------------------------------
    // R3 — Prioridade dos professores
    // ------------------------------------------------------------------

    @Test
    @DisplayName("R3: professor recém-chegado fica na frente de estudantes que já aguardam")
    void professorPassaNaFrenteDeEstudantesQueAguardam() {
        fila.reservar("ana", TipoUsuario.ALUNO);
        fila.reservar("bia", TipoUsuario.ALUNO);
        fila.reservar("prof-carla", TipoUsuario.PROFESSOR);

        // O professor chegou por último, mas é atendido primeiro...
        assertEquals(Optional.of("prof-carla"), fila.proximo());
        // ...e os estudantes seguem na ordem original.
        assertEquals(Optional.of("ana"), fila.proximo());
        assertEquals(Optional.of("bia"), fila.proximo());
    }
}
