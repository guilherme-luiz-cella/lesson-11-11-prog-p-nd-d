/**
 * Atividade 8 - Produtor–Consumidor com fila bloqueante
 * Objetivo: Usar fila thread-safe para coordenar produtores/consumidores
 * 
 * Demonstra o padrão produtor-consumidor usando BlockingQueue
 */

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

class Task8 {
    
   
    private static final AtomicInteger totalProduzido = new AtomicInteger(0);
    private static final AtomicInteger totalConsumido = new AtomicInteger(0);
    
   
    private static final Integer SENTINELA = -1;
    
    static class Produtor implements Runnable {
        private final int id;
        private final BlockingQueue<Integer> fila;
        private final int numItens;
        
        public Produtor(int id, BlockingQueue<Integer> fila, int numItens) {
            this.id = id;
            this.fila = fila;
            this.numItens = numItens;
        }
        
        @Override
        public void run() {
            try {
                System.out.println("[Produtor " + id + "] Iniciando produção");
                
                for (int i = 0; i < numItens; i++) {
                   
                    int item = totalProduzido.incrementAndGet();
                    
                   
                    fila.put(item);
                    
                    if (i % 20 == 0 || i == numItens - 1) {
                        System.out.println("[Produtor " + id + "] Produziu item " + 
                                         item + " (total: " + (i + 1) + "/" + numItens + ")");
                    }
                    
                   
                    Thread.sleep(5 + (int)(Math.random() * 10));
                }
                
                System.out.println("[Produtor " + id + "] Finalizou produção");
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("[Produtor " + id + "] Interrompido");
            }
        }
    }
    
    static class Consumidor implements Runnable {
        private final int id;
        private final BlockingQueue<Integer> fila;
        
        public Consumidor(int id, BlockingQueue<Integer> fila) {
            this.id = id;
            this.fila = fila;
        }
        
        @Override
        public void run() {
            try {
                System.out.println("[Consumidor " + id + "] Pronto para consumir");
                
                int consumidos = 0;
                
                while (true) {
                   
                    Integer item = fila.take();
                    
                   
                    if (item.equals(SENTINELA)) {
                        System.out.println("[Consumidor " + id + "] Recebeu sentinela. Encerrando.");
                       
                        fila.put(SENTINELA);
                        break;
                    }
                    
                   
                    consumidos++;
                    totalConsumido.incrementAndGet();
                    
                    if (consumidos % 20 == 0) {
                        System.out.println("[Consumidor " + id + "] Consumiu " + 
                                         consumidos + " itens (último: " + item + ")");
                    }
                    
                   
                    Thread.sleep(8 + (int)(Math.random() * 15));
                }
                
                System.out.println("[Consumidor " + id + "] Total consumido: " + consumidos);
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("[Consumidor " + id + "] Interrompido");
            }
        }
    }
    
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Atividade 8: Produtor-Consumidor ===\n");
        
        final int NUM_PRODUTORES = 2;
        final int NUM_CONSUMIDORES = 2;
        final int ITENS_POR_PRODUTOR = 100;
        final int CAPACIDADE_FILA = 10;
        
       
        BlockingQueue<Integer> fila = new LinkedBlockingQueue<>(CAPACIDADE_FILA);
        
        System.out.println("Configuração:");
        System.out.println("- Produtores: " + NUM_PRODUTORES);
        System.out.println("- Consumidores: " + NUM_CONSUMIDORES);
        System.out.println("- Itens por produtor: " + ITENS_POR_PRODUTOR);
        System.out.println("- Total de itens: " + (NUM_PRODUTORES * ITENS_POR_PRODUTOR));
        System.out.println("- Capacidade da fila: " + CAPACIDADE_FILA);
        System.out.println();
        
        long startTime = System.currentTimeMillis();
        
       
        Thread[] produtores = new Thread[NUM_PRODUTORES];
        for (int i = 0; i < NUM_PRODUTORES; i++) {
            produtores[i] = new Thread(
                new Produtor(i, fila, ITENS_POR_PRODUTOR), 
                "Produtor-" + i
            );
            produtores[i].start();
        }
        
       
        Thread[] consumidores = new Thread[NUM_CONSUMIDORES];
        for (int i = 0; i < NUM_CONSUMIDORES; i++) {
            consumidores[i] = new Thread(
                new Consumidor(i, fila), 
                "Consumidor-" + i
            );
            consumidores[i].start();
        }
        
       
        for (Thread p : produtores) {
            p.join();
        }
        
        System.out.println("\n=== Todos os produtores finalizaram ===");
        
       
        fila.put(SENTINELA);
        
       
        for (Thread c : consumidores) {
            c.join();
        }
        
        long endTime = System.currentTimeMillis();
        double timeSeconds = (endTime - startTime) / 1000.0;
        
        System.out.println("\n=== RESULTADO FINAL ===");
        System.out.println("Total produzido: " + totalProduzido.get());
        System.out.println("Total consumido: " + totalConsumido.get());
        System.out.println("Tempo total: " + String.format("%.2f", timeSeconds) + " segundos");
        System.out.println("Itens na fila: " + fila.size());
        
       
        int esperado = NUM_PRODUTORES * ITENS_POR_PRODUTOR;
        boolean correto = (totalProduzido.get() == esperado && 
                          totalConsumido.get() == esperado &&
                          fila.size() == 1);
        
        System.out.println("\n✓ Corretude: " + (correto ? "PASSOU" : "FALHOU"));
        System.out.println("✓ Sem travamentos: SIM");
        System.out.println("✓ Todos os itens foram processados: " + 
                         (totalConsumido.get() == esperado ? "SIM" : "NÃO"));
    }
}

/**
 * EXPLICAÇÃO: BlockingQueue
 * 
 * O QUE É:
 * - Fila thread-safe com operações bloqueantes
 * - Produtores e consumidores podem trabalhar concorrentemente
 * - Não requer sincronização manual (lock)
 * 
 * OPERAÇÕES PRINCIPAIS:
 * - put(item): Insere item, BLOQUEIA se fila cheia
 * - take(): Remove item, BLOQUEIA se fila vazia
 * - offer(item): Tenta inserir sem bloquear (retorna false se cheia)
 * - poll(): Tenta remover sem bloquear (retorna null se vazia)
 * 
 * VANTAGENS:
 * ✓ Thread-safe sem código de sincronização
 * ✓ Controle de fluxo automático (backpressure)
 * ✓ Previne sobrecarga de memória (capacidade limitada)
 * ✓ Implementa padrão produtor-consumidor elegantemente
 * 
 * PADRÃO SENTINELA:
 * - Item especial que sinaliza fim do stream
 * - Produtor insere sentinela após produzir tudo
 * - Consumidor detecta sentinela e encerra
 * - Consumidor recoloca sentinela para outros consumidores
 * 
 * IMPLEMENTAÇÕES:
 * - LinkedBlockingQueue: baseada em linked list
 * - ArrayBlockingQueue: baseada em array fixo
 * - PriorityBlockingQueue: com ordenação
 * 
 * COMPORTAMENTO ESPERADO:
 * - Produtores podem estar bloqueados se fila ficar cheia
 * - Consumidores bloqueiam se fila vazia
 * - Balanceamento automático de carga
 * - Sem race conditions ou deadlocks
 */