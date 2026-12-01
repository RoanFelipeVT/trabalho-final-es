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
}
