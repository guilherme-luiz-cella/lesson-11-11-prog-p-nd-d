/**
 * Atividade 5 - Variando a granularidade do lock
 * Objetivo: Medir o impacto da granularidade na performance
 * 
 * Três estratégias:
 * a) Lock a cada incremento (granularidade fina)
 * b) Lock a cada bloco de N incrementos (granularidade média)
 * c) Lock uma vez no final (granularidade grossa)
 */

class Task5 {
    
    private static int counter = 0;
    private static final Object lock = new Object();
    private static final int INCREMENTS_PER_THREAD = 1_000_000;
    private static final int BLOCK_SIZE = 1000;
    
    
    static class FineGrained implements Runnable {
        @Override
        public void run() {
            for (int i = 0; i < INCREMENTS_PER_THREAD; i++) {
                synchronized (lock) {
                    counter++;
                }
            }
        }
    }
    
    
    static class MediumGrained implements Runnable {
        @Override
        public void run() {
            int localCounter = 0;
            
            for (int i = 0; i < INCREMENTS_PER_THREAD; i++) {
                localCounter++;
                
                
                if ((i + 1) % BLOCK_SIZE == 0) {
                    synchronized (lock) {
                        counter += localCounter;
                    }
                    localCounter = 0;
                }
            }
            
            
            if (localCounter > 0) {
                synchronized (lock) {
                    counter += localCounter;
                }
            }
        }
    }
    
    
    static class CoarseGrained implements Runnable {
        @Override
        public void run() {
            int localCounter = 0;
            
            
            for (int i = 0; i < INCREMENTS_PER_THREAD; i++) {
                localCounter++;
            }
            
            
            synchronized (lock) {
                counter += localCounter;
            }
        }
    }
    
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Atividade 5: Variando Granularidade do Lock ===\n");
        System.out.println("Incrementos por thread: " + INCREMENTS_PER_THREAD);
        System.out.println("Tamanho do bloco (médio): " + BLOCK_SIZE);
        System.out.println();
        
        int[] threadCounts = {2, 4, 8};
        
        
        System.out.printf("%-10s | %-12s | %-12s | %-12s%n", 
                         "Threads", "Fina (s)", "Média (s)", "Grossa (s)");
        System.out.println("-".repeat(55));
        
        for (int T : threadCounts) {
            
            runTest(T, "fine", true);
            runTest(T, "medium", true);
            runTest(T, "coarse", true);
            
            
            double timeFine = averageTime(() -> runTest(T, "fine", false), 3);
            double timeMedium = averageTime(() -> runTest(T, "medium", false), 3);
            double timeCoarse = averageTime(() -> runTest(T, "coarse", false), 3);
            
            System.out.printf("%-10d | %12.4f | %12.4f | %12.4f%n", 
                             T, timeFine, timeMedium, timeCoarse);
        }
        
        System.out.println();
        printAnalysis();
    }
    
    private static double runTest(int T, String granularity, boolean warmup) {
        try {
            counter = 0;
            Thread[] threads = new Thread[T];
            
            long start = System.nanoTime();
            
            for (int i = 0; i < T; i++) {
                switch (granularity) {
                    case "fine":
                        threads[i] = new Thread(new FineGrained());
                        break;
                    case "medium":
                        threads[i] = new Thread(new MediumGrained());
                        break;
                    case "coarse":
                        threads[i] = new Thread(new CoarseGrained());
                        break;
                }
                threads[i].start();
            }
            
            for (int i = 0; i < T; i++) {
                threads[i].join();
            }
            
            long end = System.nanoTime();
            
            
            if (!warmup) {
                long expected = (long) T * INCREMENTS_PER_THREAD;
                if (counter != expected) {
                    System.err.println("ERRO: Esperado " + expected + ", obtido " + counter);
                }
            }
            
            return (end - start) / 1_000_000_000.0;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return 0;
        }
    }
    
    private static double averageTime(java.util.function.Supplier<Double> test, int runs) {
        double sum = 0;
        for (int i = 0; i < runs; i++) {
            sum += test.get();
        }
        return sum / runs;
    }
    
    private static void printAnalysis() {
        System.out.println("ANÁLISE DE CONTENÇÃO E OVERHEAD:");
        System.out.println();
        System.out.println("1. GRANULARIDADE FINA (lock a cada incremento):");
        System.out.println("   - MÁXIMA contenção");
        System.out.println("   - Milhões de aquisições/liberações de lock");
        System.out.println("   - Serialização quase completa");
        System.out.println("   - Tempo: MUITO LENTO (pior caso)");
        System.out.println();
        System.out.println("2. GRANULARIDADE MÉDIA (lock a cada bloco):");
        System.out.println("   - Contenção moderada");
        System.out.println("   - Milhares de aquisições de lock");
        System.out.println("   - Balanceamento entre paralelismo e sincronização");
        System.out.println("   - Tempo: MÉDIO (melhor trade-off)");
        System.out.println();
        System.out.println("3. GRANULARIDADE GROSSA (lock uma vez):");
        System.out.println("   - MÍNIMA contenção");
        System.out.println("   - Apenas T aquisições de lock (uma por thread)");
        System.out.println("   - Máximo paralelismo nas operações locais");
        System.out.println("   - Tempo: RÁPIDO (melhor caso)");
        System.out.println();
        System.out.println("CONCLUSÃO:");
        System.out.println("- Granularidade grossa é muito mais rápida (10-100x)");
        System.out.println("- Reduzir sincronização = aumentar paralelismo");
        System.out.println("- Acumular localmente antes de atualizar compartilhado é essencial");
        System.out.println("- Trade-off: granularidade fina permite atualizações mais frequentes");
    }
}

/**
 * RESULTADOS ESPERADOS (exemplo com 4 threads):
 * 
 * Threads | Fina (s)  | Média (s) | Grossa (s)
 * --------|-----------|-----------|------------
 * 2       |   8.5     |   0.12    |   0.06
 * 4       |  18.2     |   0.25    |   0.03
 * 8       |  35.7     |   0.48    |   0.02
 * 
 * SPEEDUP EM RELAÇÃO À FINA:
 * - Média: ~50-100x mais rápida
 * - Grossa: ~200-500x mais rápida
 */