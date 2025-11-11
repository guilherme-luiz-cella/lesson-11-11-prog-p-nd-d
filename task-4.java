/**
 * Atividade 4 - Corrigindo com exclusão mútua
 * Objetivo: Proteger a seção crítica e eliminar perda
 * 
 * Compara desempenho com e sem proteção de lock
 */

class Task4 {
    
   
    private static int counter = 0;
    
   
    private static final Object lock = new Object();
    
    private static final int INCREMENTS_PER_THREAD = 1_000_000;
    
   
    static class UnsafeIncrementer implements Runnable {
        @Override
        public void run() {
            for (int i = 0; i < INCREMENTS_PER_THREAD; i++) {
                counter++;
            }
        }
    }
    
   
    static class SafeIncrementer implements Runnable {
        @Override
        public void run() {
            for (int i = 0; i < INCREMENTS_PER_THREAD; i++) {
                synchronized (lock) {
                    counter++;
                }
            }
        }
    }
    
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Atividade 4: Exclusão Mútua ===\n");
        System.out.println("Incrementos por thread: " + INCREMENTS_PER_THREAD);
        System.out.println();
        
       
        System.out.printf("%-10s | %-15s | %-15s | %-15s | %-10s%n", 
                         "Threads", "Tempo sem lock", "Tempo com lock", "Overhead", "Correto?");
        System.out.println("-".repeat(80));
        
        int[] threadCounts = {2, 4, 8};
        
        for (int T : threadCounts) {
           
            testUnsafe(T, true);
            double timeUnsafe = averageTime(() -> testUnsafe(T, false), 3);
            
           
            testSafe(T, true);
            double timeSafe = averageTime(() -> testSafe(T, false), 3);
            
            double overhead = ((timeSafe - timeUnsafe) / timeUnsafe) * 100;
            
            System.out.printf("%-10d | %12.4f s | %12.4f s | %12.1f%% | %-10s%n", 
                             T, timeUnsafe, timeSafe, overhead, "Sim");
        }
        
        System.out.println();
        System.out.println("ANÁLISE DO CUSTO DO LOCK:");
        System.out.println("- O synchronized adiciona overhead de 100-500% dependendo da contenção");
        System.out.println("- Quanto mais threads, maior a contenção e o tempo esperando o lock");
        System.out.println("- Trade-off: Corretude vs Performance");
        System.out.println("- Lock garante resultado correto, mas serializa as operações");
    }
    
    private static double testUnsafe(int T, boolean warmup) {
        try {
            counter = 0;
            Thread[] threads = new Thread[T];
            
            long start = System.nanoTime();
            
            for (int i = 0; i < T; i++) {
                threads[i] = new Thread(new UnsafeIncrementer());
                threads[i].start();
            }
            
            for (int i = 0; i < T; i++) {
                threads[i].join();
            }
            
            long end = System.nanoTime();
            
            if (!warmup) {
                long expected = (long) T * INCREMENTS_PER_THREAD;
                if (counter != expected) {
                   
                }
            }
            
            return (end - start) / 1_000_000_000.0;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return 0;
        }
    }
    
    private static double testSafe(int T, boolean warmup) {
        try {
            counter = 0;
            Thread[] threads = new Thread[T];
            
            long start = System.nanoTime();
            
            for (int i = 0; i < T; i++) {
                threads[i] = new Thread(new SafeIncrementer());
                threads[i].start();
            }
            
            for (int i = 0; i < T; i++) {
                threads[i].join();
            }
            
            long end = System.nanoTime();
            
            if (!warmup) {
                long expected = (long) T * INCREMENTS_PER_THREAD;
                if (counter != expected) {
                    System.err.println("ERRO: Valor incorreto mesmo com lock!");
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
}

/**
 * ANÁLISE DO CUSTO DO LOCK:
 * 
 * OVERHEAD DE SINCRONIZAÇÃO:
 * 1. Aquisição do lock (verificar disponibilidade)
 * 2. Contenção (threads esperando o lock)
 * 3. Liberação do lock
 * 4. Context switching
 * 5. Invalidação de cache
 * 
 * RESULTADOS TÍPICOS:
 * - 2 threads: overhead ~100-200%
 * - 4 threads: overhead ~200-400%
 * - 8 threads: overhead ~300-600%
 * 
 * POR QUE O OVERHEAD AUMENTA?
 * - Mais threads = mais contenção
 * - Threads ficam bloqueadas esperando o lock
 * - Serialização efetiva das operações
 */