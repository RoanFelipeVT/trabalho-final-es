# Análise de Testes de Caixa-Branca — Biblioteca

## 1. Introdução

A segunda fase do projeto consiste na realização de testes de caixa-branca (*White-Box Testing*) sobre a classe `RegrasBiblioteca`.

Diferentemente dos testes de caixa-preta, que verificam o comportamento do sistema considerando entradas e saídas, os testes de caixa-branca analisam a estrutura interna do código-fonte, observando suas condições, decisões, repetições e caminhos de execução.

O objetivo desta etapa é:

- Analisar o fluxo de execução dos métodos selecionados.
- Construir os grafos de fluxo de controle (CFG).
- Calcular a complexidade ciclomática, representada por V(G).
- Identificar os caminhos independentes de cada método.
- Relacionar os caminhos identificados aos testes automatizados.
- Verificar a cobertura de instruções e desvios utilizando JaCoCo.

## 2. Metodologia utilizada

Foram selecionados três métodos da classe `RegrasBiblioteca`, conforme solicitado no enunciado:

1. `multaCentavos`
2. `podeRenovar`
3. `multaTotalCentavos`

### 2.1. Convenção para o cálculo de V(G)

Para calcular a complexidade ciclomática, foi utilizada a convenção estabelecida pelo professor:

- Cada `if` representa um nó de decisão.
- Cada `for` representa um nó de decisão.
- Cada `while` representa um nó de decisão.
- Cada `case` representa um nó de decisão.
- Cada operador ternário (`? :`) representa um nó de decisão.
- Os operadores `&&` e `||` não são contabilizados separadamente.
- Chamadas de métodos não são consideradas nós de decisão.

Dessa forma, a complexidade ciclomática é calculada a partir da quantidade de decisões existentes no método, seguindo a convenção da disciplina.

### 2.2. Fórmulas utilizadas

Foram utilizadas as três fórmulas solicitadas:

**Fórmula 1 — Quantidade de decisões**

V(G) = P + 1

Onde:
- P = quantidade de nós de decisão.

**Fórmula 2 — Arestas e nós**

V(G) = E - N + 2

Onde:
- E = quantidade de arestas do grafo.
- N = quantidade de nós do grafo.

Para manter a contagem consistente, os grafos utilizam um nó de saída comum, reunindo os possíveis encerramentos da execução.

**Fórmula 3 — Regiões do grafo**

V(G) = R

Onde:
- R = quantidade de regiões existentes no grafo, incluindo a região externa.

As três fórmulas devem apresentar o mesmo resultado.

---

# 3. Análise do método `multaCentavos`

## 3.1. Objetivo do método

O método `multaCentavos` calcula o valor da multa de um empréstimo de acordo com o tipo de usuário e a quantidade de dias de atraso.

Na implementação atual, existe uma condição específica para professores. Em seguida, outra condição determina qual fórmula será utilizada para calcular a multa.

## 3.2. Código analisado

```java
public int multaCentavos(TipoUsuario tipo, int diasAtraso) {
    exigirTipo(tipo);

    int dias = diasAtraso;

    // Verifica se o usuário é professor.
    // Caso seja, aplica um desconto de dois dias no atraso.
    if (tipo == TipoUsuario.PROFESSOR) {
        dias = Math.max(0, diasAtraso - 2);
    }

    int multa;

    // Escolhe a fórmula de cálculo conforme a quantidade de dias.
    if (dias <= 11) {
        multa = dias * 100;
    } else {
        multa = 1000 + (dias - 10) * 200;
    }

    return multa;
}
```

## 3.3. Identificação dos nós de decisão

Foram identificados dois nós de decisão:

| Decisão | Estrutura | Descrição |
|---|---|---|
| D1 | `if (tipo == TipoUsuario.PROFESSOR)` | Verifica se o usuário é professor. |
| D2 | `if (dias <= 11)` | Define qual fórmula de multa será utilizada. |

A chamada `exigirTipo(tipo)` não é contabilizada como decisão deste método, pois representa uma chamada de outro método.

A chamada `Math.max()` também não é contabilizada como decisão.

Portanto, temos **2 nós de decisão**.

## 3.4. Grafo de fluxo de controle (CFG)

```mermaid
flowchart TD
    A["Início: recebe tipo e dias de atraso"] --> B{"D1: É professor?"}
    B -->|"Sim"| C["Ajusta dias = max(0, diasAtraso - 2)"]
    B -->|"Não"| D{"D2: dias <= 11?"}
    C --> D
    D -->|"Sim"| E["multa = dias * 100"]
    D -->|"Não"| F["multa = 1000 + (dias - 10) * 200"]
    E --> G["Retorna multa"]
    F --> G
    G --> H["Fim"]
```

**Entendendo o grafo:**

- A execução começa recebendo o tipo de usuário e os dias de atraso.
- Na decisão D1, o programa verifica se o usuário é professor.
- Se for professor, o número de dias é ajustado.
- Se não for professor, os dias permanecem iguais.
- Ambos os caminhos chegam à decisão D2.
- Na decisão D2, o programa escolhe uma das duas fórmulas de cálculo.
- Por fim, a multa calculada é retornada.

## 3.5. Cálculo da complexidade ciclomática

**Primeira fórmula:**

V(G) = P + 1

P = 2

V(G) = 2 + 1

**V(G) = 3**

**Segunda fórmula:**

V(G) = E - N + 2

Considerando o grafo:

- E = 9 arestas.
- N = 8 nós.

V(G) = 9 - 8 + 2

**V(G) = 3**

**Terceira fórmula:**

O grafo apresenta três regiões:

- Região 1: caminho inicial e decisão de professor.
- Região 2: caminho alternativo da primeira decisão e continuação para a segunda.
- Região 3: caminhos alternativos do cálculo da multa.

V(G) = R

**V(G) = 3**

Portanto, as três fórmulas apresentam o mesmo resultado:

**Complexidade ciclomática: V(G) = 3.**

## 3.6. Caminhos independentes

Como a complexidade ciclomática é 3, foram identificados três caminhos independentes.

| Caminho | Condições percorridas | Entrada do teste | Resultado esperado da implementação atual |
|---|---|---|---|
| P1 | Não é professor; dias ≤ 11 | ALUNO, 5 | 500 |
| P2 | Não é professor; dias > 11 | ALUNO, 12 | 1400 |
| P3 | É professor; dias ≤ 11 | PROFESSOR, 5 | 300 |

**Explicação dos caminhos:**

- P1: o usuário é aluno, portanto os dias não são ajustados. Como são cinco dias, a primeira fórmula de multa é utilizada.
- P2: o usuário é aluno e possui doze dias de atraso. Como o valor ultrapassa onze, a segunda fórmula é executada.
- P3: o usuário é professor. O código subtrai dois dias do atraso e utiliza a primeira fórmula para calcular a multa.

Esses três caminhos permitem percorrer as alternativas necessárias para formar uma base de caminhos independentes.

## 3.7. Testes automatizados correspondentes

Os testes abaixo representam os caminhos identificados:

```java
@Test
void multaCentavosAlunoAteOnzeDias() {
    // P1: aluno com cinco dias de atraso.
    // Não entra na condição de professor.
    // Executa a fórmula de dias menores ou iguais a onze.
    assertEquals(500,
        regras.multaCentavos(TipoUsuario.ALUNO, 5));
}

@Test
void multaCentavosAlunoAcimaDeOnzeDias() {
    // P2: aluno com doze dias de atraso.
    // Não entra na condição de professor.
    // Executa a fórmula alternativa de cálculo.
    assertEquals(1400,
        regras.multaCentavos(TipoUsuario.ALUNO, 12));
}

@Test
void multaCentavosProfessorAteOnzeDias() {
    // P3: professor com cinco dias de atraso.
    // Entra na condição de professor e ajusta os dias para três.
    // Depois executa a primeira fórmula de cálculo.
    assertEquals(300,
        regras.multaCentavos(TipoUsuario.PROFESSOR, 5));
}
```

**Observação:** os resultados dos testes correspondem à implementação atual. Eles não significam que o comportamento esteja correto em relação ao Anexo A. Os defeitos funcionais identificados na primeira fase devem permanecer registrados em `DEFEITOS.md`.

## 3.8. Resultado da análise

| Indicador | Resultado |
|---|---:|
| Nós de decisão | 2 |
| Complexidade ciclomática | 3 |
| Caminhos independentes | 3 |
| Cobertura de instruções JaCoCo | 100% |
| Cobertura de desvios JaCoCo | 100% |

---

# 4. Análise do método `podeRenovar`

## 4.1. Objetivo do método

O método `podeRenovar` verifica se um usuário pode renovar um empréstimo.

A implementação verifica se a quantidade de renovações é negativa, determina o limite de renovações conforme o tipo de usuário e, por fim, avalia as condições para permitir ou não a renovação.

## 4.2. Código analisado

```java
public boolean podeRenovar(TipoUsuario tipo, int renovacoesFeitas,
                           boolean possuiReserva, boolean emAtraso) {
    exigirTipo(tipo);

    // Impede valores negativos de renovações.
    if (renovacoesFeitas < 0) {
        throw new IllegalArgumentException("renovações negativas");
    }

    // Define o limite conforme o tipo de usuário.
    // Professores recebem limite 4; os demais, limite 2.
    int maximo = (tipo == TipoUsuario.PROFESSOR) ? 4 : 2;

    // Verifica as condições para permitir a renovação.
    return renovacoesFeitas < maximo && !possuiReserva && !emAtraso;
}
```

## 4.3. Identificação dos nós de decisão

Foram identificados dois nós de decisão:

| Decisão | Estrutura | Descrição |
|---|---|---|
| D1 | `if (renovacoesFeitas < 0)` | Verifica se a quantidade de renovações é negativa. |
| D2 | Operador ternário | Verifica se o usuário é professor para definir o limite. |

As condições existentes no `return`, incluindo `&&`, não são contabilizadas separadamente para V(G), conforme a convenção definida pelo professor.

Portanto, temos **2 nós de decisão**.

## 4.4. Grafo de fluxo de controle (CFG)

```mermaid
flowchart TD
    A["Início: recebe os dados do empréstimo"] --> B{"D1: Renovações < 0?"}
    B -->|"Sim"| C["Lança IllegalArgumentException"]
    B -->|"Não"| D{"D2: É professor?"}
    D -->|"Sim"| E["Define máximo = 4"]
    D -->|"Não"| F["Define máximo = 2"]
    E --> G["Avalia as condições de renovação"]
    F --> G
    G --> H["Retorna true ou false"]
    C --> I["Fim"]
    H --> I
```

**Entendendo o grafo:**

- O método recebe o tipo de usuário, a quantidade de renovações, a existência de reserva e a situação de atraso.
- A primeira decisão verifica se o número de renovações é negativo.
- Caso seja negativo, o método lança uma exceção.
- Caso contrário, chega à segunda decisão, que define o limite de renovações.
- Se o usuário for professor, o limite será quatro.
- Para os demais usuários, o limite será dois.
- Depois disso, o método avalia as condições finais e retorna `true` ou `false`.

## 4.5. Cálculo da complexidade ciclomática

**Primeira fórmula:**

V(G) = P + 1

P = 2

V(G) = 2 + 1

**V(G) = 3**

**Segunda fórmula:**

V(G) = E - N + 2

Considerando o grafo:

- E = 9 arestas.
- N = 8 nós.

V(G) = 9 - 8 + 2

**V(G) = 3**

**Terceira fórmula:**

O grafo apresenta três regiões:

- Região 1: caminho de entrada e validação das renovações.
- Região 2: caminho alternativo da primeira decisão e definição do limite.
- Região 3: caminhos alternativos da definição do limite.

V(G) = R

**V(G) = 3**

Portanto:

**Complexidade ciclomática: V(G) = 3.**

## 4.6. Caminhos independentes

Como a complexidade ciclomática é 3, foram identificados três caminhos independentes.

| Caminho | Condições percorridas | Entrada do teste | Resultado esperado da implementação atual |
|---|---|---|---|
| P1 | Renovações negativas | ALUNO, -1, false, false | Exceção |
| P2 | Renovações válidas; usuário não é professor | ALUNO, 0, false, false | true |
| P3 | Renovações válidas; usuário é professor | PROFESSOR, 0, false, false | true |

**Explicação dos caminhos:**

- P1: a quantidade de renovações é negativa. O método interrompe a execução e lança uma exceção.
- P2: a quantidade de renovações é válida e o usuário é aluno. O limite é definido como dois.
- P3: a quantidade de renovações é válida e o usuário é professor. O limite é definido como quatro.

Nos caminhos P2 e P3, as demais condições são mantidas favoráveis à renovação para que o método retorne `true`.

## 4.7. Testes automatizados correspondentes

```java
@Test
void naoPermiteRenovacoesNegativas() {
    // P1: valor negativo de renovações.
    // O método deve interromper a execução com uma exceção.
    assertThrows(IllegalArgumentException.class,
        () -> regras.podeRenovar(
            TipoUsuario.ALUNO, -1, false, false));
}

@Test
void podeRenovarAluno() {
    // P2: usuário aluno com renovações válidas.
    // Não possui reserva e não está em atraso.
    // O limite definido pelo código é dois.
    assertTrue(
        regras.podeRenovar(
            TipoUsuario.ALUNO, 0, false, false));
}

@Test
void podeRenovarProfessor() {
    // P3: usuário professor com renovações válidas.
    // Não possui reserva e não está em atraso.
    // O limite definido pelo código é quatro.
    assertTrue(
        regras.podeRenovar(
            TipoUsuario.PROFESSOR, 0, false, false));
}
```

**Observação sobre a implementação:** o código define o limite como quatro para professores e dois para os demais usuários. Além disso, a condição utiliza o operador `<`, o que significa que a quantidade de renovações precisa ser inferior ao limite.

Essa regra apresenta divergências em relação ao comportamento especificado no Anexo A. O objetivo dos testes de caixa-branca é percorrer a implementação existente, não corrigir esses defeitos.

## 4.8. Resultado da análise

| Indicador | Resultado |
|---|---:|
| Nós de decisão | 2 |
| Complexidade ciclomática | 3 |
| Caminhos independentes | 3 |
| Cobertura de instruções JaCoCo | 100% |
| Cobertura de desvios JaCoCo | 100% |

---

# 5. Análise do método `multaTotalCentavos`

## 5.1. Objetivo do método

O método `multaTotalCentavos` calcula a soma das multas de vários empréstimos de um usuário.

A implementação verifica se o vetor de atrasos é nulo, percorre os elementos do vetor para calcular as multas e, ao final, verifica se a soma ultrapassou o teto definido para a multa total.

## 5.2. Código analisado

```java
public int multaTotalCentavos(TipoUsuario tipo, int[] diasAtrasoPorEmprestimo) {
    exigirTipo(tipo);

    // Verifica se o vetor de atrasos foi informado.
    if (diasAtrasoPorEmprestimo == null) {
        throw new IllegalArgumentException("lista de atrasos obrigatória");
    }

    int total = 0;

    // Percorre os atrasos a partir do índice 1.
    // Cada elemento processado tem sua multa adicionada ao total.
    for (int i = 1; i < diasAtrasoPorEmprestimo.length; i++) {
        total += multaCentavos(tipo, diasAtrasoPorEmprestimo[i]);
    }

    // Verifica se a soma ultrapassou o teto da multa total.
    if (total > TETO_MULTA_TOTAL_CENTAVOS) {
        total = TETO_MULTA_CENTAVOS;
    }

    return total;
}
```

## 5.3. Identificação dos nós de decisão

Foram identificados três nós de decisão:

| Decisão | Estrutura | Descrição |
|---|---|---|
| D1 | `if (diasAtrasoPorEmprestimo == null)` | Verifica se o vetor é nulo. |
| D2 | `for (int i = 1; i < diasAtrasoPorEmprestimo.length; i++)` | Controla a repetição para percorrer os atrasos. |
| D3 | `if (total > TETO_MULTA_TOTAL_CENTAVOS)` | Verifica se a soma ultrapassou o teto. |

Portanto, temos **3 nós de decisão**.

## 5.4. Grafo de fluxo de controle (CFG)

```mermaid
flowchart TD
    A["Início: recebe tipo e vetor"] --> B{"D1: Vetor é null?"}
    B -->|"Sim"| C["Lança IllegalArgumentException"]
    B -->|"Não"| D["Inicializa total = 0"]
    D --> E{"D2: Existem elementos para percorrer?"}
    E -->|"Sim"| F["Calcula e soma a multa do elemento"]
    F --> E
    E -->|"Não"| G{"D3: Total > 10.000?"}
    G -->|"Sim"| H["Define total = 5.000"]
    G -->|"Não"| I["Mantém o total calculado"]
    H --> J["Retorna total"]
    I --> J
    C --> K["Fim"]
    J --> K
```

**Entendendo o grafo:**

- A execução começa recebendo o tipo de usuário e o vetor de atrasos.
- Na decisão D1, o método verifica se o vetor é nulo.
- Se for nulo, uma exceção é lançada.
- Caso contrário, a variável `total` é inicializada com zero.
- A decisão D2 controla a repetição do `for`.
- Enquanto existirem elementos a serem percorridos, a multa correspondente é calculada e adicionada ao total.
- Quando a repetição termina, a decisão D3 verifica se a soma ultrapassou 10.000 centavos.
- Caso ultrapasse, o total é alterado para 5.000 centavos.
- Caso contrário, o valor calculado é mantido.
- Por fim, o método retorna o total.

## 5.5. Cálculo da complexidade ciclomática

**Primeira fórmula:**

V(G) = P + 1

P = 3

V(G) = 3 + 1

**V(G) = 4**

**Segunda fórmula:**

V(G) = E - N + 2

Considerando o grafo:

- E = 13 arestas.
- N = 11 nós.

V(G) = 13 - 11 + 2

**V(G) = 4**

**Terceira fórmula:**

O grafo apresenta quatro regiões:

- Região 1: caminho inicial e validação do vetor.
- Região 2: caminho alternativo da validação e inicialização do total.
- Região 3: região da repetição do `for`.
- Região 4: decisão de aplicação do teto da multa total.

V(G) = R

**V(G) = 4**

Portanto:

**Complexidade ciclomática: V(G) = 4.**

## 5.6. Caminhos independentes

Como a complexidade ciclomática é 4, foram identificados quatro caminhos independentes.

| Caminho | Condições percorridas | Entrada do teste | Resultado esperado da implementação atual |
|---|---|---|---|
| P1 | Vetor nulo | `null` | Exceção |
| P2 | Vetor não nulo; repetição não executada | `[]` | 0 |
| P3 | Repetição executada; total não ultrapassa o teto | `[0, 1]` | 100 |
| P4 | Repetição executada mais de uma vez; total ultrapassa o teto | `[0, 40, 40]` | 5000 |

**Explicação dos caminhos:**

- P1: o vetor é nulo. A primeira condição é verdadeira e o método lança uma exceção.
- P2: o vetor está vazio. A primeira condição é falsa e o `for` não é executado. O total permanece zero.
- P3: o vetor possui elementos. O `for` é executado e calcula uma multa de 100 centavos. Como o total não ultrapassa 10.000, o valor é mantido.
- P4: o vetor possui dois elementos processados. O `for` executa mais de uma vez, somando 14.000 centavos. Como o total ultrapassa 10.000, a implementação atribui 5.000 centavos ao resultado.

### Observação importante sobre o índice do vetor

A repetição começa com `i = 1`, e não com `i = 0`.

Isso significa que o primeiro elemento do vetor é ignorado durante o cálculo.

Por exemplo:

```java
new int[]{0, 1}
```

O método processa apenas o elemento de índice 1, que possui valor 1.

Esse comportamento é um defeito da implementação, já identificado na primeira fase e registrado em `DEFEITOS.md`.

## 5.7. Testes automatizados correspondentes

```java
@Test
void multaTotalListaNula() {
    // P1: o vetor não foi informado.
    // O método deve lançar uma exceção.
    assertThrows(IllegalArgumentException.class,
        () -> regras.multaTotalCentavos(TipoUsuario.ALUNO, null));
}

@Test
void multaTotalListaVazia() {
    // P2: vetor vazio.
    // O for não é executado e o total permanece zero.
    assertEquals(0,
        regras.multaTotalCentavos(TipoUsuario.ALUNO, new int[]{}));
}

@Test
void multaTotalAbaixoDoTeto() {
    // P3: o for é executado uma vez.
    // Apenas o segundo elemento é processado.
    // O total não ultrapassa o teto.
    assertEquals(100,
        regras.multaTotalCentavos(TipoUsuario.ALUNO, new int[]{0, 1}));
}

@Test
void multaTotalAcimaDoTeto() {
    // P4: o for é executado duas vezes.
    // O total calculado é 14.000 centavos.
    // Como ultrapassa 10.000, o código atribui 5.000.
    assertEquals(5000,
        regras.multaTotalCentavos(TipoUsuario.ALUNO, new int[]{0, 40, 40}));
}
```

**Observação:** o teste P4 também exercita o ramo verdadeiro da condição que limita a multa total. Ele é importante para garantir que esse trecho da implementação seja executado.

Os testes representam o comportamento atual do código e não uma correção da regra de negócio.

## 5.8. Resultado da análise

| Indicador | Resultado |
|---|---:|
| Nós de decisão | 3 |
| Complexidade ciclomática | 4 |
| Caminhos independentes | 4 |
| Cobertura de instruções JaCoCo | 100% |
| Cobertura de desvios JaCoCo | 100% |

---

# 6. Comparação dos métodos analisados

Após a análise dos três métodos, obtivemos os seguintes resultados:

| Método | Nós de decisão | V(G) | Caminhos independentes |
|---|---:|---:|---:|
| `multaCentavos` | 2 | 3 | 3 |
| `podeRenovar` | 2 | 3 | 3 |
| `multaTotalCentavos` | 3 | 4 | 4 |
| **Total** | **7** | **10** | **10** |

O método `multaTotalCentavos` apresentou a maior complexidade ciclomática entre os três métodos analisados, pois possui três estruturas de decisão, incluindo uma repetição.

A complexidade ciclomática indica a quantidade de caminhos linearmente independentes que devem ser considerados na análise de testes.

Isso não significa que todos os possíveis valores de entrada tenham sido testados, mas que foram identificados os caminhos necessários para formar uma base independente de execução.

---

# 7. Resultados de cobertura do JaCoCo

Após a execução da suíte de testes, foi utilizado o JaCoCo para verificar a cobertura da classe `RegrasBiblioteca`.

O relatório apresentado foi gerado com a versão 0.8.12 do JaCoCo.

## 7.1. Resultado geral

| Indicador | Resultado |
|---|---:|
| Instruções não cobertas | 0 de 183 |
| Cobertura de instruções | 100% |
| Desvios não cobertos | 0 de 40 |
| Cobertura de desvios | 100% |
| Complexidade não coberta | 0 |
| Linhas não cobertas | 0 de 46 |
| Métodos não cobertos | 0 de 9 |

## 7.2. Resultado dos métodos selecionados

| Método | Cobertura de instruções | Cobertura de desvios |
|---|---:|---:|
| `multaCentavos` | 100% | 100% |
| `podeRenovar` | 100% | 100% |
| `multaTotalCentavos` | 100% | 100% |

Os três métodos selecionados alcançaram 100% de cobertura de instruções e de desvios.

## 7.3. Diferença entre V(G) e a complexidade apresentada pelo JaCoCo

É importante observar que o JaCoCo apresenta uma métrica de complexidade baseada em sua própria análise de fluxo de controle.

Por isso, os valores podem ser diferentes daqueles calculados seguindo a convenção específica do professor.

Um exemplo é o método `podeRenovar`:

- Pela convenção do professor, são contabilizados dois nós de decisão: o `if` e o operador ternário. Portanto, V(G) = 3.
- No JaCoCo, a complexidade apresentada é 6, pois sua análise também considera os desvios relacionados às condições booleanas do retorno, incluindo os operadores `&&`.

Assim, os valores não representam um erro de cálculo: são métricas obtidas por critérios diferentes.

O cálculo apresentado neste documento segue a convenção definida para a atividade, enquanto os dados do JaCoCo são apresentados conforme o relatório da ferramenta.

---

# 8. Conclusão

A análise de caixa-branca permitiu estudar o fluxo interno de execução dos três métodos selecionados da classe `RegrasBiblioteca`.

A partir da construção dos grafos de fluxo de controle, foram identificados sete nós de decisão e dez caminhos independentes no conjunto dos métodos analisados.

Os cálculos de complexidade ciclomática foram realizados utilizando as três fórmulas solicitadas, apresentando resultados consistentes:

- `multaCentavos`: V(G) = 3.
- `podeRenovar`: V(G) = 3.
- `multaTotalCentavos`: V(G) = 4.

O relatório do JaCoCo demonstrou 100% de cobertura de instruções e 100% de cobertura de desvios para a classe `RegrasBiblioteca`.

Entretanto, alcançar 100% de cobertura não significa que a implementação esteja livre de defeitos. A cobertura demonstra que as instruções e os desvios foram executados pelos testes, mas não garante que os resultados estejam de acordo com a especificação.

Por esse motivo, os defeitos identificados durante a primeira fase foram mantidos registrados em `DEFEITOS.md`, sem alterações na implementação original.

Com isso, a etapa de análise de caixa-branca foi concluída, utilizando a estrutura interna do código para complementar os testes realizados anteriormente.