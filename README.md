# Atividades Avaliativas - Programação Concorrente em Java

## Descrição

Este repositório contém a implementação completa de 12 atividades avaliativas de programação concorrente em Java, abordando desde conceitos básicos de threads até técnicas avançadas de sincronização e paralelização.

## Pré-requisitos

- Java JDK 11 ou superior
- Terminal ou Prompt de comando

## Instruções de Compilação e Execução

**IMPORTANTE:** Todos os arquivos devem ser compilados antes da execução usando `javac`.

Para cada atividade, execute os seguintes comandos:

```bash
# Compilar
javac task-X.java

# Executar
java TaskX
```

---

## Lista de Atividades

### Atividade 1 - Uma Thread Hello

**Arquivo:** `task-1.java`

```bash
javac task-1.java
java Atividade1_HelloThread
```

**Captura de tela:** [Images/task-1.png](Images/task-1.png)

**Objetivo:** Demonstra criação, inicialização e ciclo de vida de uma thread.

**Conceitos:** NEW, RUNNABLE, TERMINATED, Thread.start(), Thread.join()

---

### Atividade 2 - N Threads com Índice

**Arquivo:** `task-2.java`

```bash
javac task-2.java
java Task2
```

**Captura de tela:** [Images/task-2.png](Images/task-2.png)

**Objetivo:** Criar N threads e passar o índice como parâmetro para cada uma.

**Testes:** N=5 e N=10

**Conceitos:** Passagem de dados via construtor, array de threads

---

### Atividade 3 - Race Condition

**Arquivo:** `task-3.java`

```bash
javac task-3.java
java Task3
```

**Captura de tela:** [Images/task-3.png](Images/task-3.png)

**Objetivo:** Demonstrar condição de corrida em contador compartilhado.

**Resultado esperado:** Valor final MENOR que o esperado devido a interleaving.

**Conceitos:** Race condition, operações não atômicas, interleaving

---

### Atividade 4 - Exclusão Mútua

**Arquivo:** `task-4.java`

```bash
javac task-4.java
java Task4
```

**Captura de tela:** [Images/task-4.png](Images/task-4.png)

**Objetivo:** Corrigir race condition usando synchronized.

**Análise:** Compara tempo de execução sem lock vs com lock.

**Conceitos:** synchronized, exclusão mútua, overhead de sincronização

---

### Atividade 5 - Granularidade do Lock

**Arquivo:** `task-5.java`

```bash
javac task-5.java
java Task5
```

**Captura de tela:** [Images/task-5.png](Images/task-5.png)

**Objetivo:** Medir o impacto de diferentes níveis de granularidade.

**Estratégias testadas:**
- Granularidade fina: lock a cada incremento
- Granularidade média: lock a cada bloco de 1000 incrementos
- Granularidade grossa: lock uma vez no final

**Resultado esperado:** Granularidade grossa é 10-100x mais rápida.

---

### Atividade 6 - Variável Atômica

**Arquivo:** `task-6.java`

```bash
javac task-6.java
java Task6
```

**Captura de tela:** [Images/task-6.png](Images/task-6.png)

**Objetivo:** Comparar AtomicInteger vs synchronized vs sem proteção.

**Resultado esperado:** Atômico é 3-5x mais rápido que lock.

**Conceitos:** AtomicInteger, CAS (Compare-And-Swap), lock-free programming

---

### Atividade 7 - Barreira de Sincronização

**Arquivo:** `task-7.java`

```bash
javac task-7.java
java Task7
```

**Captura de tela:** [Images/task-7.png](Images/task-7.png)

**Objetivo:** Usar CyclicBarrier para sincronizar threads em duas fases.

**Garantia:** Nenhuma thread inicia Fase 2 antes de todas completarem Fase 1.

**Conceitos:** CyclicBarrier, sincronização de fases, barrier.await()

---

### Atividade 8 - Produtor-Consumidor

**Arquivo:** `task-8.java`

```bash
javac task-8.java
java Task8
```

**Captura de tela:** [Images/task-8.png](Images/task-8.png)

**Objetivo:** Implementar padrão produtor-consumidor com BlockingQueue.

**Configuração:** 2 produtores + 2 consumidores, 200 itens totais.

**Conceitos:** BlockingQueue, padrão sentinela, operações bloqueantes (put/take)

---

### Atividade 9 - Soma Paralela de Vetor

**Arquivo:** `task-9.java`

```bash
javac task-9.java
java Task9
```

**Captura de tela:** [Images/task-9.png](Images/task-9.png)

**Objetivo:** Paralelizar soma de vetor usando padrão map-reduce.

**Tamanho do vetor:** 100 milhões de elementos

**Medições:** 1, 2, 4, 8 threads com cálculo de speedup e eficiência.

**Tempo estimado de execução:** 2-5 minutos total

**Conceitos:** Map-reduce, divisão de trabalho, agregação de resultados

---

### Atividade 10 - Estimativa de π (Monte Carlo)

**Arquivo:** `task-10.java`

```bash
javac task-10.java
java Task10
```

**Captura de tela:** [Images/task-10.png](Images/task-10.png)

**Objetivo:** Estimar π usando método Monte Carlo paralelizado.

**Medições:** 1, 2, 4, 8 threads com diferentes tamanhos de trabalho (10M e 100M pontos).

**Tempo estimado de execução:** 3-7 minutos total

**Conceitos:** Simulação Monte Carlo, ThreadLocalRandom, problema embaraçosamente paralelo

---

### Atividade 11 - Pool de Threads

**Arquivo:** `task-11.java`

```bash
javac task-11.java
java Task11
```

**Captura de tela:** [Images/task-11.png](Images/task-11.png)

**Objetivo:** Comparar criação manual de threads vs ThreadPoolExecutor.

**Configuração:** 1000 tarefas pequenas, pool de 4 threads.

**Resultado esperado:** Pool 30-60% mais rápido para muitas tarefas pequenas.

**Tempo estimado de execução:** 1-3 minutos total

**Conceitos:** ExecutorService, reutilização de threads, redução de overhead

---

### Atividade 12 - Leitores-Escritores

**Arquivo:** `task-12.java`

```bash
javac task-12.java
java Task12
```

**Captura de tela:** [Images/task-12.png](Images/task-12.png)

**Objetivo:** Usar ReadWriteLock para otimizar acesso concorrente.

**Configuração:** 5 leitores + 2 escritores operando sobre estrutura compartilhada.

**Análise:** Demonstra por que leitores-escritores escala melhor que lock único.

**Conceitos:** ReadWriteLock, read lock (shared), write lock (exclusive)

---

## Capturas de Tela

Todas as capturas de tela das execuções estão disponíveis no diretório `Images/`:

- `Images/task-1.png` - Execução da Atividade 1
- `Images/task-2.png` - Execução da Atividade 2
- `Images/task-3.png` - Execução da Atividade 3
- `Images/task-4.png` - Execução da Atividade 4
- `Images/task-5.png` - Execução da Atividade 5
- `Images/task-6.png` - Execução da Atividade 6
- `Images/task-7.png` - Execução da Atividade 7
- `Images/task-8.png` - Execução da Atividade 8
- `Images/task-9.png` - Execução da Atividade 9
- `Images/task-10.png` - Execução da Atividade 10
- `Images/task-11.png` - Execução da Atividade 11
- `Images/task-12.png` - Execução da Atividade 12

---

## Boas Práticas Implementadas

### Compilação Obrigatória

- **TODOS os arquivos devem ser compilados** com `javac` antes da execução
- O Java não executa arquivos `.java` diretamente
- A compilação gera arquivos `.class` que são executados pela JVM

### Medição de Tempo

- Utiliza `System.nanoTime()` para alta resolução
- 3-5 execuções por teste
- Primeira execução descartada (aquecimento JIT)
- Média das execuções válidas

### Verificação de Corretude

- Compara resultado paralelo com versão sequencial
- Valida ausência de perda de dados
- Testa múltiplos cenários (diferentes números de threads)

### Documentação

- Código extensivamente comentado
- Explicações detalhadas de cada conceito
- Documentação do comportamento esperado
- Análise de trade-offs e limitações

### Cálculo de Métricas de Performance

Para as atividades 9, 10 e 11:

**Speedup (S):**
```
S = Ts / Tp
```
Onde:
- Ts: tempo sequencial (1 thread)
- Tp: tempo paralelo (p threads)
- Ideal: S = p (speedup linear)

**Eficiência (E):**
```
E = S / p
```
Onde:
- Mede o aproveitamento dos processadores
- Ideal: 1.0 (100%)
- Prático: 0.7-0.9 (70-90%)

---

## Relatórios de Medição

### Atividade 9 - Soma de Vetor

**Tabela de Resultados Esperados:**

| Threads | Tempo (s) | Speedup | Eficiência |
|---------|-----------|---------|------------|
| 1       | 0.3500    | 1.00    | 100%       |
| 2       | 0.1900    | 1.84    | 92%        |
| 4       | 0.1100    | 3.18    | 80%        |
| 8       | 0.0700    | 5.00    | 63%        |

**Análise:** A eficiência diminui com o aumento de threads devido a:
- Contenção de memória e cache
- Overhead de criação de threads
- Bandwidth limitado de memória
- Lei de Amdahl (partes sequenciais)

### Atividade 10 - Monte Carlo π

**Tabela de Resultados Esperados:**

| Threads | Tempo (s) | π estimado    | Erro        | Speedup |
|---------|-----------|---------------|-------------|---------|
| 1       | 2.4000    | 3.141582      | 0.000010    | 1.00    |
| 2       | 1.2500    | 3.141595      | 0.000002    | 1.92    |
| 4       | 0.6800    | 3.141589      | 0.000004    | 3.53    |
| 8       | 0.3500    | 3.141593      | 0.000001    | 6.86    |

**Análise:** Monte Carlo apresenta excelente escalabilidade por ser um problema embaraçosamente paralelo:
- Não há dependências entre threads
- ThreadLocalRandom evita contenção
- Trabalho maior resulta em melhor amortização de overhead

### Atividade 11 - Thread Pool

**Tabela de Resultados Esperados:**

| Abordagem          | Tempo (s) | Ganho       |
|--------------------|-----------|-------------|
| Thread por tarefa  | 3.5000    | -           |
| Thread Pool        | 2.1000    | 40% mais rápido |

**Análise:** Thread pool apresenta vantagens significativas:
- Elimina overhead de criação/destruição repetida
- Reutiliza recursos (threads)
- Controla número de threads concorrentes
- Mais eficiente para muitas tarefas pequenas

---

## Análise de Limitações de Speedup

### Fatores que impedem speedup ideal:

1. **Overhead de criação de threads**
   - Alocação de stack e estruturas do kernel
   - Context switching entre threads
   - Tempo de inicialização

2. **Contenção de memória**
   - Múltiplas threads competindo por cache
   - False sharing entre cache lines
   - Bandwidth limitado de memória RAM

3. **Lei de Amdahl**
   - Partes sequenciais do código limitam ganhos
   - Criação de threads é sequencial
   - Agregação final de resultados é sequencial

4. **Granularidade do problema**
   - Overhead pode dominar para problemas pequenos
   - Problemas maiores amortizam melhor o custo
   - Operações muito simples sofrem mais com overhead

5. **Sincronização**
   - Locks causam serialização
   - Contenção aumenta com mais threads
   - Barreiras e comunicação entre threads

---

## Troubleshooting

### Erro: "Could not find or load main class"

**Causa:** Arquivo não foi compilado ou classe principal não corresponde ao nome do arquivo

**Solução:**
```bash
# Certifique-se de compilar ANTES de executar
javac task-X.java
java TaskX  # Use o nome da classe, não do arquivo
```

### OutOfMemoryError

**Causa:** Heap insuficiente para vetores grandes

**Solução:**
```bash
javac task-9.java
java -Xmx4g Task9
```

### Performance baixa

**Causa:** Outros aplicativos consumindo recursos

**Solução:** Fechar aplicativos desnecessários durante medições

### Resultados inconsistentes

**Causa:** JIT compiler não aqueceu adequadamente

**Solução:** O código já implementa aquecimento, mas pode aumentar o número de rodadas

### Race conditions não observadas

**Causa:** Número de incrementos muito baixo ou poucas threads

**Solução:** Aumentar INCREMENTS_PER_THREAD na Atividade 3

---

## Estrutura dos Arquivos

```
lesson-11-11-prog-p-nd-d/
├── task-1.java
├── task-2.java
├── task-3.java
├── task-4.java
├── task-5.java
├── task-6.java
├── task-7.java
├── task-8.java
├── task-9.java
├── task-10.java
├── task-11.java
├── task-12.java
├── Images/
│   ├── task-1.png
│   ├── task-2.png
│   ├── task-3.png
│   ├── task-4.png
│   ├── task-5.png
│   ├── task-6.png
│   ├── task-7.png
│   ├── task-8.png
│   ├── task-9.png
│   ├── task-10.png
│   ├── task-11.png
│   └── task-12.png
└── read.md
```

---

## Conceitos de Programação Concorrente Cobertos

- Criação e ciclo de vida de threads
- Passagem de dados para threads
- Race conditions e problemas de sincronização
- Exclusão mútua usando synchronized
- Granularidade de locks e impacto na performance
- Variáveis atômicas (AtomicInteger)
- Barreiras de sincronização (CyclicBarrier)
- Padrão Produtor-Consumidor (BlockingQueue)
- Paralelismo map-reduce
- Thread pools (ExecutorService)
- ReadWriteLock para otimização de leitura
- Medição de performance paralela
- Cálculo de speedup e eficiência
- Análise de escalabilidade

---

## Referências

- Java Concurrency in Practice (Brian Goetz)
- Java Documentation - java.util.concurrent package
- The Art of Multiprocessor Programming (Herlihy & Shavit)

---

## Autor

Implementação completa das atividades avaliativas de Programação Concorrente.

Todos os códigos incluem:
- Comentários explicativos detalhados
- Análise de resultados
- Verificação de corretude
- Medições de performance com aquecimento JIT
- Capturas de tela das execuções