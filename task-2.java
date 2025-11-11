/**
 * Atividade 2 - N threads imprimindo o próprio índice
 * Objetivo: Criar N threads e passar um argumento (o índice)
 * 
 * Demonstra como passar dados para threads através do construtor
 */

class Task2 {
    
    static class IndexPrinter implements Runnable {
        private final int index;
        
        public IndexPrinter(int index) {
            this.index = index;
        }
        
        @Override
        public void run() {
            System.out.println("Thread " + index + " executando (Thread: " + 
                             Thread.currentThread().getName() + ")");
            
            try {
                Thread.sleep(10 + (int)(Math.random() * 50));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            
            System.out.println("Thread " + index + " finalizando");
        }
    }
    
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Atividade 2: N Threads com Índice ===\n");
        
        int[] testSizes = {5, 10};
        
        for (int N : testSizes) {
            System.out.println("\n--- Executando com N = " + N + " ---\n");
            runWithNThreads(N);
            Thread.sleep(100); 
        }
    }
    
    private static void runWithNThreads(int N) throws InterruptedException {
     
        Thread[] threads = new Thread[N];
        
        for (int i = 0; i < N; i++) {
            IndexPrinter task = new IndexPrinter(i);
            
            threads[i] = new Thread(task, "Worker-" + i);
            
            threads[i].start();
        }
        
        for (int i = 0; i < N; i++) {
            threads[i].join();
        }
        
        System.out.println("\nTodas as " + N + " threads concluídas!");
    }
}