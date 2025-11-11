/**
 * Atividade 3 - Condição de corrida na prática
 * Objetivo: Observar race condition em variável compartilhada
 * 
 * Demonstra como incrementos não atômicos causam perda de dados
 */

class Task3 {
    
    private static int counter = 0;
    
    private static final int INCREMENTS_PER_THREAD = 1_000_000;
    
    static class CounterIncrementer implements Runnable {
        @Override
        public void run() {
            for (int i = 0; i < INCREMENTS_PER_THREAD; i++) {
                counter++;
            }
        }
    }
    
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Atividade 3: Race Condition ===\n");
        int[] threadCounts = {2, 4, 8};
        
        for (int T : threadCounts) {
            System.out.println("--- Teste com " + T + " threads ---");
            testRaceCondition(T);
            System.out.println();
        }
    }
    
    private static void testRaceCondition(int T) throws InterruptedException {
        counter = 0;
        
        long expected = (long) T * INCREMENTS_PER_THREAD;
        
        Thread[] threads = new Thread[T];
        
        long startTime = System.nanoTime();
        
        for (int i = 0; i < T; i++) {
            threads[i] = new Thread(new CounterIncrementer());
            threads[i].start();
        }
        
        for (int i = 0; i < T; i++) {
            threads[i].join();
        }
        
        long endTime = System.nanoTime();
        double timeSeconds = (endTime - startTime) / 1_000_000_000.0;
        
        long obtained = counter;
        
        long lost = expected - obtained;
        double lossPercentage = (lost * 100.0) / expected;
        
        System.out.println("Threads: " + T);
        System.out.println("Incrementos por thread: " + INCREMENTS_PER_THREAD);
        System.out.println("Valor esperado: " + expected);
        System.out.println("Valor obtido: " + obtained);
        System.out.println("Perda: " + lost + " (" + String.format("%.2f%%", lossPercentage) + ")");
        System.out.println("Tempo: " + String.format("%.3f", timeSeconds) + " segundos");
    }
}

/**
 * EXPLICAÇÃO: Por que ocorre perda? (Interleaving)
 * 
 * A operação "counter++" NÃO É ATÔMICA. Ela envolve 3 etapas:
 * 
 * 1. LER o valor atual de counter da memória
 * 2. INCREMENTAR o valor lido
 * 3. ESCREVER o novo valor de volta na memória
 * 
 * EXEMPLO DE RACE CONDITION:
 * 
 * Suponha counter = 100
 * 
 * Thread A                    Thread B
 * ---------                   ---------
 * 1. LÊ counter (100)
 *                            2. LÊ counter (100)
 * 3. Incrementa (101)
 *                            4. Incrementa (101)
 * 5. Escreve 101
 *                            6. Escreve 101  <- SOBRESCREVE!
 * 
 * Resultado: counter = 101 (deveria ser 102)
 * PERDEU-SE 1 INCREMENTO!
 * 
 * Com milhões de operações e múltiplas threads, essas perdas se acumulam.
 * 
 * QUANTO MAIOR O NÚMERO DE THREADS:
 * - Maior a contenção pelo recurso compartilhado
 * - Maior a probabilidade de interleaving
 * - Maior a perda percentual
 * 
 * RESULTADOS ESPERADOS:
 * - Com 2 threads: ~5-15% de perda
 * - Com 4 threads: ~20-40% de perda
 * - Com 8 threads: ~40-70% de perda
 * (valores variam conforme hardware e SO)
 */