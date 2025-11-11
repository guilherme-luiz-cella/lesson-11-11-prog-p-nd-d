/**
 * Atividade 11 - Pool de threads (Executors)
 * Objetivo: Reduzir overhead de criação/encerramento repetidos
 * 
 * Compara criação manual de threads vs ThreadPoolExecutor
 */

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

class Task11 {
    
    private static final AtomicLong somaGlobal = new AtomicLong(0);
    
    
    static class ProcessadorBloco implements Runnable {
        private final int[] dados;
        private final int inicio;
        private final int fim;
        
        public ProcessadorBloco(int[] dados, int inicio, int fim) {
            this.dados = dados;
            this.inicio = inicio;
            this.fim = fim;
        }
        
        @Override
        public void run() {
            long somaLocal = 0;
            for (int i = inicio; i < fim; i++) {
                somaLocal += dados[i];
                
                somaLocal += Math.sqrt(dados[i]);
            }
            somaGlobal.addAndGet((long) somaLocal);
        }
    }
    
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Atividade 11: Pool de Threads ===\n");
        
        
        final int TAMANHO_ARRAY = 10_000_000;
        final int TAMANHO_BLOCO = 10_000;
        final int NUM_TAREFAS = TAMANHO_ARRAY / TAMANHO_BLOCO; 
        final int POOL_SIZE = 4;
        
        System.out.println("Configuração:");
        System.out.println("- Tamanho do array: " + TAMANHO_ARRAY);
        System.out.println("- Tamanho do bloco: " + TAMANHO_BLOCO);
        System.out.println("- Número de tarefas: " + NUM_TAREFAS);
        System.out.println("- Tamanho do pool: " + POOL_SIZE);
        System.out.println();
        
        
        System.out.println("Gerando array de dados...");
        int[] dados = new int[TAMANHO_ARRAY];
        for (int i = 0; i < TAMANHO_ARRAY; i++) {
            dados[i] = i % 100 + 1;
        }
        System.out.println("Array gerado.\n");
        
        
        System.out.printf("%-25s | %-15s | %-20s%n", 
                         "Abordagem", "Tempo (s)", "Overhead");
        System.out.println("-".repeat(65));
        
        
        testarThreadsPorTarefa(dados, NUM_TAREFAS, TAMANHO_BLOCO);
        testarThreadPool(dados, NUM_TAREFAS, TAMANHO_BLOCO, POOL_SIZE);
        
        
        double[] temposManual = new double[3];
        for (int i = 0; i < 3; i++) {
            temposManual[i] = testarThreadsPorTarefa(dados, NUM_TAREFAS, TAMANHO_BLOCO);
        }
        double tempoManual = (temposManual[0] + temposManual[1] + temposManual[2]) / 3.0;
        
        
        double[] temposPool = new double[3];
        for (int i = 0; i < 3; i++) {
            temposPool[i] = testarThreadPool(dados, NUM_TAREFAS, TAMANHO_BLOCO, POOL_SIZE);
        }
        double tempoPool = (temposPool[0] + temposPool[1] + temposPool[2]) / 3.0;
        
        double overhead = ((tempoManual - tempoPool) / tempoPool) * 100;
        
        System.out.printf("%-25s | %15.4f | %20s%n", 
                         "Thread por tarefa", tempoManual, "-");
        System.out.printf("%-25s | %15.4f | %19.1f%%%n", 
                         "Thread Pool", tempoPool, overhead);
        
        System.out.println("\n=== ANÁLISE ===\n");
        analisarResultados(NUM_TAREFAS, POOL_SIZE, tempoManual, tempoPool);
    }
    
    
    private static double testarThreadsPorTarefa(int[] dados, int numTarefas, int tamanhoBloco) 
            throws InterruptedException {
        somaGlobal.set(0);
        
        Thread[] threads = new Thread[numTarefas];
        
        long inicio = System.nanoTime();
        
        
        for (int i = 0; i < numTarefas; i++) {
            int start = i * tamanhoBloco;
            int end = start + tamanhoBloco;
            threads[i] = new Thread(new ProcessadorBloco(dados, start, end));
            threads[i].start();
        }
        
        
        for (int i = 0; i < numTarefas; i++) {
            threads[i].join();
        }
        
        long fim = System.nanoTime();
        
        return (fim - inicio) / 1_000_000_000.0;
    }
    
    
    private static double testarThreadPool(int[] dados, int numTarefas, int tamanhoBloco, int poolSize) 
            throws InterruptedException {
        somaGlobal.set(0);
        
        
        ExecutorService executor = Executors.newFixedThreadPool(poolSize);
        
        long inicio = System.nanoTime();
        
        
        for (int i = 0; i < numTarefas; i++) {
            int start = i * tamanhoBloco;
            int end = start + tamanhoBloco;
            executor.submit(new ProcessadorBloco(dados, start, end));
        }
        
        
        executor.shutdown();
        
        
        executor.awaitTermination(1, TimeUnit.HOURS);
        
        long fim = System.nanoTime();
        
        return (fim - inicio) / 1_000_000_000.0;
    }
    
    private static void analisarResultados(int numTarefas, int poolSize, 
                                          double tempoManual, double tempoPool) {
        System.out.println("QUANDO O POOL COMPENSA:");
        System.out.println();
        System.out.println("1. MUITAS TAREFAS PEQUENAS:");
        System.out.println("   - Criar " + numTarefas + " threads tem custo significativo");
        System.out.println("   - Pool reutiliza " + poolSize + " threads");
        System.out.println("   - Overhead de criação: ~" + 
                         String.format("%.1f", (tempoManual - tempoPool)) + "s economizados");
        System.out.println();
        System.out.println("2. OVERHEAD DE CRIAÇÃO DE THREAD:");
        System.out.println("   - Cada thread: alocação de stack, estruturas do kernel");
        System.out.println("   - Pool cria threads apenas uma vez");
        System.out.println("   - Reutilização elimina overhead repetido");
        System.out.println();
        System.out.println("3. CONTROLE DE RECURSOS:");
        System.out.println("   - Limita número de threads concorrentes");
        System.out.println("   - Evita sobrecarga do sistema");
        System.out.println("   - Melhor para servers de longa duração");
        System.out.println();
        System.out.println("4. GANHO DE PERFORMANCE:");
        double ganhoPercentual = ((tempoManual - tempoPool) / tempoManual) * 100;
        System.out.println("   - Pool foi " + String.format("%.1f%%", ganhoPercentual) + " mais rápido");
        System.out.println("   - Speedup: " + String.format("%.2f", tempoManual / tempoPool) + "x");
        System.out.println();
        System.out.println("QUANDO NÃO USAR POOL:");
        System.out.println("✗ Poucas tarefas grandes (overhead de pool não compensa)");
        System.out.println("✗ Tarefas bloqueantes (podem esgotar pool)");
        System.out.println("✗ Necessidade de controle fino sobre cada thread");
        System.out.println();
        System.out.println("TIPOS DE POOLS:");
        System.out.println("- newFixedThreadPool(n): n threads fixas");
        System.out.println("- newCachedThreadPool(): cria threads sob demanda");
        System.out.println("- newSingleThreadExecutor(): apenas 1 thread");
        System.out.println("- newScheduledThreadPool(n): tarefas agendadas");
    }
}

/**
 * THREAD POOL EXECUTOR:
 * 
 * CONCEITO:
 * - Pool de threads reutilizáveis
 * - Threads ficam esperando tarefas em uma fila
 * - Quando tarefa chega, thread disponível a executa
 * - Após conclusão, thread volta ao pool (não é destruída)
 * 
 * VANTAGENS:
 * ✓ Elimina overhead de criação/destruição repetida
 * ✓ Limita número de threads concorrentes
 * ✓ Gerenciamento automático de threads
 * ✓ Fila de tarefas embutida
 * ✓ Melhor performance para muitas tarefas pequenas
 * 
 * MÉTODOS PRINCIPAIS:
 * - submit(Runnable): enfileira tarefa
 * - shutdown(): não aceita mais tarefas
 * - awaitTermination(): espera conclusão
 * - shutdownNow(): interrompe tarefas em execução
 * 
 * RESULTADO ESPERADO:
 * - Thread pool 30-60% mais rápido para muitas tarefas pequenas
 * - Quanto mais tarefas, maior o ganho
 * - Com poucas tarefas grandes, diferença é mínima
 */