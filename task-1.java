/**
 * Atividade 1 - Uma thread "hello"
 * Objetivo: Criar, iniciar e aguardar o término de uma thread
 * 
 * Ciclo de vida da thread em Java:
 * 1. NEW: Thread criada mas não iniciada
 * 2. RUNNABLE: Após chamar start(), pronta ou em execução
 * 3. TERMINATED: Após concluir o método run()
 */

class Atividade1_HelloThread {
    static class HelloTask implements Runnable {
        @Override
        public void run() {
            System.out.println("Olá! Estou executando na thread: " + 
                             Thread.currentThread().getName());
            System.out.println("Thread ID: " + Thread.currentThread().getId());
        }
    }
    
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Atividade 1: Uma Thread Hello ===\n");
        
        HelloTask task = new HelloTask();
        
        Thread thread = new Thread(task, "MinhaThread");
        
        System.out.println("Estado inicial: " + thread.getState());
        
        thread.start();
        System.out.println("Estado após start(): " + thread.getState());
        
        thread.join(); 
        
        System.out.println("Estado final: " + thread.getState());
        System.out.println("\nThread concluída com sucesso!");
    }
}