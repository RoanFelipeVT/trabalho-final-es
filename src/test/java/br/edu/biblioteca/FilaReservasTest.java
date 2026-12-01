package br.edu.biblioteca;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Optional;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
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

    @Test
    @DisplayName("R3: professores mantêm entre si a ordem de chegada")
    void professoresMantemOrdemDeChegadaEntreSi() {
        fila.reservar("prof-carla", TipoUsuario.PROFESSOR);
        fila.reservar("prof-davi", TipoUsuario.PROFESSOR);
        fila.reservar("prof-elisa", TipoUsuario.PROFESSOR);

        assertEquals(Optional.of("prof-carla"), fila.proximo());
        assertEquals(Optional.of("prof-davi"), fila.proximo());
        assertEquals(Optional.of("prof-elisa"), fila.proximo());
    }

    @Test
    @DisplayName("R3: exemplo do enunciado — aluno A, aluno B, professor C, professor D => C, D, A, B")
    void exemploDoEnunciadoOrdemCDAB() {
        fila.reservar("A", TipoUsuario.ALUNO);
        fila.reservar("B", TipoUsuario.ALUNO);
        fila.reservar("C", TipoUsuario.PROFESSOR);
        fila.reservar("D", TipoUsuario.PROFESSOR);

        assertEquals(Optional.of("C"), fila.proximo());
        assertEquals(Optional.of("D"), fila.proximo());
        assertEquals(Optional.of("A"), fila.proximo());
        assertEquals(Optional.of("B"), fila.proximo());
        // Depois do último atendimento a fila volta a ficar vazia.
        assertEquals(Optional.empty(), fila.proximo());
    }

    @Test
    @DisplayName("R3: estudante que chega depois de professores fica atrás deles")
    void estudanteNovoFicaAtrasDeProfessoresEEstudantes() {
        fila.reservar("prof-carla", TipoUsuario.PROFESSOR);
        fila.reservar("ana", TipoUsuario.ALUNO);
        fila.reservar("prof-davi", TipoUsuario.PROFESSOR);
        fila.reservar("bia", TipoUsuario.ALUNO);

        // Intercalar chegadas não pode misturar os grupos: professores primeiro.
        assertEquals(Optional.of("prof-carla"), fila.proximo());
        assertEquals(Optional.of("prof-davi"), fila.proximo());
        assertEquals(Optional.of("ana"), fila.proximo());
        assertEquals(Optional.of("bia"), fila.proximo());
    }

    // ------------------------------------------------------------------
    // R4 — Visitantes não podem reservar
    // ------------------------------------------------------------------

    @Test
    @DisplayName("R4: visitante tentando reservar lança IllegalStateException")
    void visitanteNaoPodeReservar() {
        assertThrows(IllegalStateException.class,
                () -> fila.reservar("visitante-1", TipoUsuario.VISITANTE));
    }

    @Test
    @DisplayName("R4: reserva de visitante recusada não entra na fila")
    void reservaDeVisitanteRecusadaNaoAlteraAFila() {
        fila.reservar("ana", TipoUsuario.ALUNO);

        assertThrows(IllegalStateException.class,
                () -> fila.reservar("visitante-1", TipoUsuario.VISITANTE));

        // A fila deve continuar exatamente como estava antes da tentativa.
        assertEquals(1, fila.tamanho());
        assertEquals(Optional.of("ana"), fila.proximo());
        assertEquals(Optional.empty(), fila.proximo());
    }

    // ------------------------------------------------------------------
    // R5 — Usuário duplicado
    // ------------------------------------------------------------------

    @Test
    @DisplayName("R5: mesmo estudante reservando duas vezes lança IllegalStateException")
    void estudanteDuplicadoLancaExcecao() {
        fila.reservar("ana", TipoUsuario.ALUNO);

        assertThrows(IllegalStateException.class,
                () -> fila.reservar("ana", TipoUsuario.ALUNO));
    }

    @Test
    @DisplayName("R5: mesmo professor reservando duas vezes lança IllegalStateException")
    void professorDuplicadoLancaExcecao() {
        fila.reservar("prof-carla", TipoUsuario.PROFESSOR);

        assertThrows(IllegalStateException.class,
                () -> fila.reservar("prof-carla", TipoUsuario.PROFESSOR));
    }

    @Test
    @DisplayName("R5: duplicidade vale entre tipos — o mesmo nome não entra como aluno e como professor")
    void duplicidadeValeEntreTiposDeUsuario() {
        fila.reservar("ana", TipoUsuario.ALUNO);

        // O usuário é identificado pelo nome, não pelo tipo informado.
        assertThrows(IllegalStateException.class,
                () -> fila.reservar("ana", TipoUsuario.PROFESSOR));
    }

    @Test
    @DisplayName("R5: reserva duplicada recusada não altera a fila")
    void reservaDuplicadaRecusadaNaoAlteraAFila() {
        fila.reservar("ana", TipoUsuario.ALUNO);
        fila.reservar("bia", TipoUsuario.ALUNO);

        assertThrows(IllegalStateException.class,
                () -> fila.reservar("ana", TipoUsuario.ALUNO));

        assertEquals(2, fila.tamanho());
        assertEquals(Optional.of("ana"), fila.proximo());
        assertEquals(Optional.of("bia"), fila.proximo());
        assertEquals(Optional.empty(), fila.proximo());
    }

    // ------------------------------------------------------------------
    // R6 — Capacidade máxima: cinco reservas
    // ------------------------------------------------------------------

    /** Enche a fila com exatamente cinco estudantes (u1..u5). */
    private void encherFilaComCincoEstudantes() {
        for (int i = 1; i <= 5; i++) {
            fila.reservar("u" + i, TipoUsuario.ALUNO);
        }
    }

    @Test
    @DisplayName("R6: sexta reserva de estudante lança IllegalStateException (fila com exatamente cinco)")
    void sextaReservaDeEstudanteLancaExcecao() {
        encherFilaComCincoEstudantes();

        // Fronteira: com cinco a fila ainda está dentro do limite...
        assertEquals(5, fila.tamanho());
        // ...e a sexta é recusada.
        assertThrows(IllegalStateException.class,
                () -> fila.reservar("u6", TipoUsuario.ALUNO));
    }

    @Test
    @DisplayName("R6: o limite vale também para professor (fila cheia recusa qualquer tipo)")
    void sextaReservaDeProfessorTambemLancaExcecao() {
        encherFilaComCincoEstudantes();

        // Professor tem prioridade na ordem, mas não fura o limite de capacidade.
        assertThrows(IllegalStateException.class,
                () -> fila.reservar("prof-carla", TipoUsuario.PROFESSOR));
    }

    @Test
    @DisplayName("R6: o limite conta professores e estudantes juntos")
    void limiteContaProfessoresEEstudantesJuntos() {
        fila.reservar("prof-1", TipoUsuario.PROFESSOR);
        fila.reservar("prof-2", TipoUsuario.PROFESSOR);
        fila.reservar("prof-3", TipoUsuario.PROFESSOR);
        fila.reservar("ana", TipoUsuario.ALUNO);
        fila.reservar("bia", TipoUsuario.ALUNO);

        assertThrows(IllegalStateException.class,
                () -> fila.reservar("caio", TipoUsuario.ALUNO));
    }

    @Test
    @DisplayName("R6: sexta reserva recusada não altera a fila")
    void sextaReservaRecusadaNaoAlteraAFila() {
        encherFilaComCincoEstudantes();

        assertThrows(IllegalStateException.class,
                () -> fila.reservar("prof-carla", TipoUsuario.PROFESSOR));

        // Continuam as cinco reservas originais, na ordem original.
        assertEquals(5, fila.tamanho());
        assertEquals(Optional.of("u1"), fila.proximo());
    }

    @Test
    @DisplayName("R6: atender alguém libera uma vaga, mas o limite continua valendo")
    void atenderLiberaVagaMasLimiteContinuaValendo() {
        encherFilaComCincoEstudantes();
        fila.proximo(); // libera uma vaga: sobram quatro

        fila.reservar("u6", TipoUsuario.ALUNO); // volta a ter cinco
        assertEquals(5, fila.tamanho());

        assertThrows(IllegalStateException.class,
                () -> fila.reservar("u7", TipoUsuario.ALUNO));
    }

    // ------------------------------------------------------------------
    // R7 — Cancelamento
    // ------------------------------------------------------------------

    @Test
    @DisplayName("R7: cancelar o primeiro da fila devolve true e mantém a ordem dos demais")
    void cancelarPrimeiroDaFila() {
        fila.reservar("ana", TipoUsuario.ALUNO);
        fila.reservar("bia", TipoUsuario.ALUNO);
        fila.reservar("caio", TipoUsuario.ALUNO);

        assertTrue(fila.cancelar("ana"));

        assertEquals(2, fila.tamanho());
        assertEquals(Optional.of("bia"), fila.proximo());
        assertEquals(Optional.of("caio"), fila.proximo());
    }

    @Test
    @DisplayName("R7: cancelar alguém do meio da fila devolve true e mantém a ordem dos demais")
    void cancelarUsuarioDoMeioDaFila() {
        fila.reservar("ana", TipoUsuario.ALUNO);
        fila.reservar("bia", TipoUsuario.ALUNO);
        fila.reservar("caio", TipoUsuario.ALUNO);

        assertTrue(fila.cancelar("bia"));

        assertEquals(2, fila.tamanho());
        assertEquals(Optional.of("ana"), fila.proximo());
        assertEquals(Optional.of("caio"), fila.proximo());
    }

    @Test
    @DisplayName("R7: cancelar o último da fila devolve true e mantém a ordem dos demais")
    void cancelarUltimoDaFila() {
        fila.reservar("ana", TipoUsuario.ALUNO);
        fila.reservar("bia", TipoUsuario.ALUNO);
        fila.reservar("caio", TipoUsuario.ALUNO);

        assertTrue(fila.cancelar("caio"));

        assertEquals(2, fila.tamanho());
        assertEquals(Optional.of("ana"), fila.proximo());
        assertEquals(Optional.of("bia"), fila.proximo());
    }

    @Test
    @DisplayName("R7: cancelar uma reserva de professor funciona e preserva a prioridade dos outros")
    void cancelarProfessorPreservaPrioridadeDosDemais() {
        fila.reservar("ana", TipoUsuario.ALUNO);
        fila.reservar("prof-carla", TipoUsuario.PROFESSOR);
        fila.reservar("prof-davi", TipoUsuario.PROFESSOR);

        assertTrue(fila.cancelar("prof-carla"));

        // prof-davi continua na frente da estudante ana.
        assertEquals(Optional.of("prof-davi"), fila.proximo());
        assertEquals(Optional.of("ana"), fila.proximo());
    }

    @Test
    @DisplayName("R7: cancelar usuário que não está na fila devolve false e não altera a fila")
    void cancelarUsuarioInexistenteDevolveFalse() {
        fila.reservar("ana", TipoUsuario.ALUNO);

        assertFalse(fila.cancelar("zeca"));

        assertEquals(1, fila.tamanho());
        assertEquals(Optional.of("ana"), fila.proximo());
    }

    @Test
    @DisplayName("R7: cancelar a mesma reserva duas vezes devolve true e depois false")
    void cancelarDuasVezesAMesmaReserva() {
        fila.reservar("ana", TipoUsuario.ALUNO);

        assertTrue(fila.cancelar("ana"));
        // A reserva já não existe mais.
        assertFalse(fila.cancelar("ana"));
    }

    @Test
    @DisplayName("R7: cancelar libera vaga em fila cheia e permite nova reserva")
    void cancelarLiberaVagaEmFilaCheia() {
        encherFilaComCincoEstudantes();

        assertTrue(fila.cancelar("u3"));

        fila.reservar("u6", TipoUsuario.ALUNO);
        assertEquals(5, fila.tamanho());
    }

    @Test
    @DisplayName("R7: quem cancelou pode reservar novamente (volta ao fim da fila)")
    void usuarioQueCancelouPodeReservarDeNovo() {
        fila.reservar("ana", TipoUsuario.ALUNO);
        fila.reservar("bia", TipoUsuario.ALUNO);

        fila.cancelar("ana");
        fila.reservar("ana", TipoUsuario.ALUNO); // não é duplicata: a anterior foi cancelada

        // ana perdeu o lugar original e entrou no fim.
        assertEquals(Optional.of("bia"), fila.proximo());
        assertEquals(Optional.of("ana"), fila.proximo());
    }

    // ------------------------------------------------------------------
    // R8 — Posição (começa em 1; 0 quando o usuário não está na fila)
    // ------------------------------------------------------------------

    @Test
    @DisplayName("R8: posição de estudantes começa em 1 e segue a ordem de chegada")
    void posicaoComecaEmUmESegueOrdemDeChegada() {
        fila.reservar("ana", TipoUsuario.ALUNO);
        fila.reservar("bia", TipoUsuario.ALUNO);
        fila.reservar("caio", TipoUsuario.ALUNO);

        assertEquals(1, fila.posicao("ana"));
        assertEquals(2, fila.posicao("bia"));
        assertEquals(3, fila.posicao("caio"));
    }

    @Test
    @DisplayName("R8: usuário que não está na fila tem posição 0")
    void usuarioForaDaFilaTemPosicaoZero() {
        fila.reservar("ana", TipoUsuario.ALUNO);

        assertEquals(0, fila.posicao("zeca"));
    }

    @Test
    @DisplayName("R8: posição considera a prioridade — professor novo passa a ser o 1º e empurra estudantes")
    void posicaoConsideraPrioridadeDeProfessores() {
        fila.reservar("ana", TipoUsuario.ALUNO);
        fila.reservar("bia", TipoUsuario.ALUNO);
        fila.reservar("prof-carla", TipoUsuario.PROFESSOR);
        fila.reservar("prof-davi", TipoUsuario.PROFESSOR);

        // Ordem de atendimento: prof-carla, prof-davi, ana, bia.
        assertEquals(1, fila.posicao("prof-carla"));
        assertEquals(2, fila.posicao("prof-davi"));
        assertEquals(3, fila.posicao("ana"));
        assertEquals(4, fila.posicao("bia"));
    }

    @Test
    @DisplayName("R8: posição diminui para quem estava atrás de um usuário cancelado")
    void posicaoAposCancelamento() {
        fila.reservar("ana", TipoUsuario.ALUNO);
        fila.reservar("bia", TipoUsuario.ALUNO);
        fila.reservar("caio", TipoUsuario.ALUNO);

        fila.cancelar("ana");

        assertEquals(0, fila.posicao("ana")); // quem cancelou já não está na fila
        assertEquals(1, fila.posicao("bia"));
        assertEquals(2, fila.posicao("caio"));
    }

    @Test
    @DisplayName("R8: posição diminui depois de atendimento por proximo()")
    void posicaoAposAtendimentoPorProximo() {
        fila.reservar("ana", TipoUsuario.ALUNO);
        fila.reservar("bia", TipoUsuario.ALUNO);

        fila.proximo(); // atende ana

        assertEquals(0, fila.posicao("ana")); // já foi atendida
        assertEquals(1, fila.posicao("bia"));
    }

    @Test
    @DisplayName("R8: posição do último com a fila cheia é 5")
    void posicaoDoUltimoComFilaCheia() {
        encherFilaComCincoEstudantes();

        assertEquals(5, fila.posicao("u5"));
    }

    // ------------------------------------------------------------------
    // R8 — Validação de argumentos (IllegalArgumentException)
    // ------------------------------------------------------------------

    @ParameterizedTest(name = "reservar com usuário inválido [{0}] lança IllegalArgumentException")
    @NullSource
    @ValueSource(strings = {"", " ", "     ", "\t", "\n"})
    @DisplayName("R8: reservar com usuário nulo, vazio ou só espaços lança IllegalArgumentException")
    void reservarComUsuarioInvalidoLancaExcecao(String usuarioInvalido) {
        assertThrows(IllegalArgumentException.class,
                () -> fila.reservar(usuarioInvalido, TipoUsuario.ALUNO));
    }

    @Test
    @DisplayName("R8: reservar com tipo nulo lança IllegalArgumentException")
    void reservarComTipoNuloLancaExcecao() {
        assertThrows(IllegalArgumentException.class,
                () -> fila.reservar("ana", null));
    }

    @Test
    @DisplayName("R8: reserva recusada por argumento inválido não altera a fila")
    void reservaComArgumentoInvalidoNaoAlteraAFila() {
        assertThrows(IllegalArgumentException.class,
                () -> fila.reservar("   ", TipoUsuario.ALUNO));
        assertThrows(IllegalArgumentException.class,
                () -> fila.reservar("ana", null));

        // Nada pode ter sido enfileirado nas tentativas inválidas.
        assertEquals(0, fila.tamanho());
        assertEquals(Optional.empty(), fila.proximo());
    }

    @ParameterizedTest(name = "posicao com usuário inválido [{0}] lança IllegalArgumentException")
    @NullSource
    @ValueSource(strings = {"", " ", "     ", "\t"})
    @DisplayName("R8: posicao com usuário nulo, vazio ou só espaços lança IllegalArgumentException")
    void posicaoComUsuarioInvalidoLancaExcecao(String usuarioInvalido) {
        // Mesma validação de reservar(): inválido não vira "posição 0".
        assertThrows(IllegalArgumentException.class,
                () -> fila.posicao(usuarioInvalido));
    }

    @ParameterizedTest(name = "cancelar com usuário inválido [{0}] lança IllegalArgumentException")
    @NullSource
    @ValueSource(strings = {"", " ", "     ", "\t"})
    @DisplayName("R8: cancelar com usuário nulo, vazio ou só espaços lança IllegalArgumentException")
    void cancelarComUsuarioInvalidoLancaExcecao(String usuarioInvalido) {
        // Mesma validação de reservar(): inválido não vira "false".
        assertThrows(IllegalArgumentException.class,
                () -> fila.cancelar(usuarioInvalido));
    }
}
