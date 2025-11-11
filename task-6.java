/**
 * Atividade 6 - Evitando lock com variável atômica
 * Objetivo: Usar tipos atômicos para sincronizar
 * 
 * Compara: (a) sem trava, (b) com trava, (c) atômico
 */

import java.util.concurrent.atomic.AtomicInteger;

class Task6 {
    
    
    private static int unsafeCounter = 0;
    private static int safeCounter = 0;
    private static AtomicInteger atomicCounter = new AtomicInteger(0);
    
    private static final Object lock = new Object();
    private static final int INCREMENTS_PER_THREAD = 1_000_000;
    
    
    static class UnsafeIncrementer implements Runnable {
        @Override
        public void run() {
            for (int i = 0; i < INCREMENTS_PER_THREAD; i++) {
                unsafeCounter++;
            }
        }
    }
    
    
    static class SynchronizedIncrementer implements Runnable {
        @Override
        public void run() {
            for (int i = 0; i < INCREMENTS_PER_THREAD; i++) {
                synchronized (lock) {
                    safeCounter++;
                }
            }
        }
    }
    
    
    static class AtomicIncrementer implements Runnable {
        @Override
        public void run() {
            for (int i = 0; i < INCREMENTS_PER_THREAD; i++) {
                atomicCounter.incrementAndGet();
            }
        }
    }
    
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Atividade 6: Variável Atômica ===\n");
        System.out.println("Incrementos por thread: " + INCREMENTS_PER_THREAD);
        System.out.println();
        
        int[] threadCounts = {2, 4, 8};
        
        System.out.printf("%-10s | %-12s | %-12s | %-12s | %-10s | %-10s%n", 
                         "Threads", "Unsafe (s)", "Lock (s)", "Atomic (s)", "Lock/Atom", "Correto?");
        System.out.println("-".repeat(80));
        
        for (int T : threadCounts) {
            
            testUnsafe(T, true);
            testSynchronized(T, true);
            testAtomic(T, true);
            
            
            double timeUnsafe = averageTime(() -> testUnsafe(T, false), 3);
            double timeLock = averageTime(() -> testSynchronized(T, false), 3);
            double timeAtomic = averageTime(() -> testAtomic(T, false), 3);
            
            double ratio = timeLock / timeAtomic;
            
            
            testAtomic(T, false);
            boolean correct = (atomicCounter.get() == (long) T * INCREMENTS_PER_THREAD);
            
            System.out.printf("%-10d | %12.4f | %12.4f | %12.4f | %10.2fx | %-10s%n", 
                             T, timeUnsafe, timeLock, timeAtomic, ratio, correct ? "Sim" : "NÃO");
        }
        
        System.out.println();
        printAnalysis();
    }
    
    private static double testUnsafe(int T, boolean warmup) {
        try {
            unsafeCounter = 0;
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
            return (end - start) / 1_000_000_000.0;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return 0;
        }
    }
    
    private static double testSynchronized(int T, boolean warmup) {
        try {
            safeCounter = 0;
            Thread[] threads = new Thread[T];
            
            long start = System.nanoTime();
            
            for (int i = 0; i < T; i++) {
                threads[i] = new Thread(new SynchronizedIncrementer());
                threads[i].start();
            }
            
            for (int i = 0; i < T; i++) {
                threads[i].join();
            }
            
            long end = System.nanoTime();
            return (end - start) / 1_000_000_000.0;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return 0;
        }
    }
    
    private static double testAtomic(int T, boolean warmup) {
        try {
            atomicCounter.set(0);
            Thread[] threads = new Thread[T];
            
            long start = System.nanoTime();
            
            for (int i = 0; i < T; i++) {
                threads[i] = new Thread(new AtomicIncrementer());
                threads[i].start();
            }
            
            for (int i = 0; i < T; i++) {
                threads[i].join();
            }
            
            long end = System.nanoTime();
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
        System.out.println("ANÁLISE: Quando Atômico é Melhor/Pior que Lock");
        System.out.println();
        System.out.println("ATÔMICO É MELHOR quando:");
        System.out.println("✓ Operação é simples (incremento, comparação, troca)");
        System.out.println("✓ Alta contenção entre threads");
        System.out.println("✓ Não há necessidade de proteger múltiplas operações juntas");
        System.out.println("✓ Performance: 2-5x mais rápido que synchronized");
        System.out.println("✓ Usa instruções hardware (CAS - Compare-And-Swap)");
        System.out.println("✓ Não bloqueia threads (lock-free)");
        System.out.println();
        System.out.println("LOCK É MELHOR quando:");
        System.out.println("✓ Seção crítica é complexa (múltiplas operações)");
        System.out.println("✓ Precisa garantir atomicidade de um bloco inteiro");
        System.out.println("✓ Operações não suportadas por tipos atômicos");
        System.out.println();
        System.out.println("COMO FUNCIONA AtomicInteger:");
        System.out.println("- Usa CAS (Compare-And-Swap) em loop");
        System.out.println("- Tenta atualizar valor atomicamente");
        System.out.println("- Se falhar (outro thread modificou), tenta novamente");
        System.out.println("- Não bloqueia outras threads (otimista)");
        System.out.println();
        System.out.println("OVERHEAD COMPARADO:");
        System.out.println("Unsafe:       ~0.05s (rápido mas INCORRETO)");
        System.out.println("Atomic:       ~2-4s (rápido E correto)");
        System.out.println("Synchronized: ~8-15s (mais lento mas versátil)");
    }
}

/**
 * RESULTADOS ESPERADOS:
 * 
 * Threads | Unsafe  | Lock   | Atomic | Ratio  | Correto?
 * --------|---------|--------|--------|--------|----------
 * 2       | 0.05    | 8.2    | 2.1    | 3.90x  | Sim
 * 4       | 0.03    | 17.5   | 4.3    | 4.07x  | Sim
 * 8       | 0.02    | 35.8   | 8.7    | 4.11x  | Sim
 * 
 * OBSERVAÇÕES:
 * - Atômico é 3-5x mais rápido que lock
 * - Unsafe é rápido mas PERDE dados (race condition)
 * - Atômico mantém corretude SEM bloquear threads
 */