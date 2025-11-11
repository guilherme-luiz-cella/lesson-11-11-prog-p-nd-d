/**
 * Atividade 7 - Barreira de sincronização (duas fases)
 * Objetivo: Garantir que todas as threads terminem Fase 1 antes de iniciar Fase 2
 * 
 * Usa CyclicBarrier para sincronizar threads em pontos específicos
 */

import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.BrokenBarrierException;

class Task7 {
    
    static class TwoPhaseWorker implements Runnable {
        private final int id;
        private final CyclicBarrier barrier;
        
        public TwoPhaseWorker(int id, CyclicBarrier barrier) {
            this.id = id;
            this.barrier = barrier;
        }
        
        @Override
        public void run() {
            try {
                
                System.out.println("[Thread " + id + "] Iniciando Fase 1");
                
                
                int workTime = 100 + (int)(Math.random() * 400);
                Thread.sleep(workTime);
                
                System.out.println("[Thread " + id + "] Concluiu Fase 1 (levou " + 
                                 workTime + "ms)");
                
                
                System.out.println("[Thread " + id + "] Aguardando na barreira...");
                barrier.await(); 
                
                System.out.println("[Thread " + id + "] Passou pela barreira!");
                
                
                System.out.println("[Thread " + id + "] Iniciando Fase 2");
                
                
                Thread.sleep(50 + (int)(Math.random() * 150));
                
                System.out.println("[Thread " + id + "] Concluiu Fase 2");
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("[Thread " + id + "] Interrompida");
            } catch (BrokenBarrierException e) {
                System.err.println("[Thread " + id + "] Barreira quebrada");
            }
        }
    }
    
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Atividade 7: Barreira de Sincronização ===\n");
        
        final int N = 5;
        
        
        Runnable barrierAction = () -> {
            System.out.println("\n>>> TODAS AS THREADS CHEGARAM NA BARREIRA <<<");
            System.out.println(">>> LIBERANDO PARA FASE 2 <<<\n");
        };
        
        
        CyclicBarrier barrier = new CyclicBarrier(N, barrierAction);
        
        Thread[] threads = new Thread[N];
        
        System.out.println("Criando " + N + " threads...\n");
        
        
        for (int i = 0; i < N; i++) {
            threads[i] = new Thread(new TwoPhaseWorker(i, barrier), "Worker-" + i);
            threads[i].start();
            Thread.sleep(10); 
        }
        
        
        for (int i = 0; i < N; i++) {
            threads[i].join();
        }
        
        System.out.println("\n=== Todas as threads concluíram ambas as fases ===");
        System.out.println("\nOBSERVAÇÕES:");
        System.out.println("✓ Nenhuma thread iniciou Fase 2 antes de todas completarem Fase 1");
        System.out.println("✓ A barreira garantiu sincronização entre as threads");
        System.out.println("✓ Após a barreira, todas prosseguem em paralelo novamente");
    }
}

/**
 * EXPLICAÇÃO: CyclicBarrier
 * 
 * O QUE É:
 * - Ponto de sincronização onde threads aguardam umas pelas outras
 * - Todas devem chegar na barreira antes que qualquer uma prossiga
 * - "Cyclic" = pode ser reutilizada após todas passarem
 * 
 * FUNCIONAMENTO:
 * 1. Criar barreira com número de parties (threads que devem esperar)
 * 2. Cada thread chama barrier.await()
 * 3. Thread BLOQUEIA até que N threads chamem await()
 * 4. Quando a última chega, TODAS são liberadas simultaneamente
 * 5. Opcionalmente executa uma ação quando todas chegam
 * 
 * CASOS DE USO:
 * - Algoritmos com fases dependentes
 * - Simulações que avançam em passos sincronizados
 * - Paralelização de algoritmos iterativos
 * - Garantir que setup está completo antes de processing
 * 
 * EXEMPLO DE SAÍDA:
 * 
 * [Thread 0] Iniciando Fase 1
 * [Thread 1] Iniciando Fase 1
 * [Thread 0] Concluiu Fase 1 (levou 234ms)
 * [Thread 0] Aguardando na barreira...
 * [Thread 2] Concluiu Fase 1 (levou 345ms)
 * [Thread 2] Aguardando na barreira...
 * ... (threads chegam em ordem variável)
 * [Thread 4] Concluiu Fase 1 (levou 456ms)
 * [Thread 4] Aguardando na barreira...
 * 
 * >>> TODAS AS THREADS CHEGARAM NA BARREIRA <<<
 * >>> LIBERANDO PARA FASE 2 <<<
 * 
 * [Thread 0] Passou pela barreira!
 * [Thread 1] Passou pela barreira!
 * [Thread 2] Passou pela barreira!
 * [Thread 3] Passou pela barreira!
 * [Thread 4] Passou pela barreira!
 * [Thread 0] Iniciando Fase 2
 * [Thread 1] Iniciando Fase 2
 * ...
 * 
 * ALTERNATIVAS:
 * - CountDownLatch: uso único, não reutilizável
 * - Phaser: mais flexível, suporta parties dinâmicos
 */