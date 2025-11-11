/**
 * Atividade 12 - Leitores–Escritores
 * Objetivo: Permitir muitas leituras concorrentes e escrita exclusiva
 * 
 * Usa ReadWriteLock para otimizar acesso a estrutura compartilhada
 */

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.Random;

class Task12 {
    
    
    private static final Map<String, String> database = new HashMap<>();
    
    
    private static final ReadWriteLock rwLock = new ReentrantReadWriteLock();
    
    
    private static int totalLeituras = 0;
    private static int totalEscritas = 0;
    
    
    static class Leitor implements Runnable {
        private final int id;
        private final int numOperacoes;
        
        public Leitor(int id, int numOperacoes) {
            this.id = id;
            this.numOperacoes = numOperacoes;
        }
        
        @Override
        public void run() {
            Random rng = new Random();
            
            for (int i = 0; i < numOperacoes; i++) {
                try {
                    
                    rwLock.readLock().lock();
                    
                    try {
                        
                        String chave = "usuario_" + rng.nextInt(10);
                        String valor = database.get(chave);
                        
                        synchronized (Task12.class) {
                            totalLeituras++;
                        }
                        
                        if (i % 10 == 0) {
                            System.out.println("[Leitor " + id + "] Leu chave '" + chave + 
                                             "': " + (valor != null ? valor : "null") +
                                             " (operação " + (i+1) + "/" + numOperacoes + ")");
                        }
                        
                        
                        Thread.sleep(5 + rng.nextInt(10));
                        
                    } finally {
                        
                        rwLock.readLock().unlock();
                    }
                    
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            
            System.out.println("[Leitor " + id + "] Finalizou");
        }
    }
    
    
    static class Escritor implements Runnable {
        private final int id;
        private final int numOperacoes;
        
        public Escritor(int id, int numOperacoes) {
            this.id = id;
            this.numOperacoes = numOperacoes;
        }
        
        @Override
        public void run() {
            Random rng = new Random();
            
            for (int i = 0; i < numOperacoes; i++) {
                try {
                    
                    rwLock.writeLock().lock();
                    
                    try {
                        
                        String chave = "usuario_" + rng.nextInt(10);
                        String valor = "dados_escritor" + id + "_op" + i;
                        database.put(chave, valor);
                        
                        synchronized (Task12.class) {
                            totalEscritas++;
                        }
                        
                        System.out.println("[Escritor " + id + "] Escreveu '" + chave + 
                                         "' = '" + valor + "' (operação " + (i+1) + "/" + 
                                         numOperacoes + ")");
                        
                        
                        Thread.sleep(20 + rng.nextInt(30));
                        
                    } finally {
                        
                        rwLock.writeLock().unlock();
                    }
                    
                    
                    Thread.sleep(50 + rng.nextInt(100));
                    
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            
            System.out.println("[Escritor " + id + "] Finalizou");
        }
    }
    
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Atividade 12: Leitores-Escritores ===\n");
        
        final int NUM_LEITORES = 5;
        final int NUM_ESCRITORES = 2;
        final int OPERACOES_LEITURA = 20;
        final int OPERACOES_ESCRITA = 10;
        
        System.out.println("Configuração:");
        System.out.println("- Leitores: " + NUM_LEITORES + " (cada faz " + 
                         OPERACOES_LEITURA + " leituras)");
        System.out.println("- Escritores: " + NUM_ESCRITORES + " (cada faz " + 
                         OPERACOES_ESCRITA + " escritas)");
        System.out.println();
        
        
        System.out.println("Inicializando banco de dados...");
        for (int i = 0; i < 10; i++) {
            database.put("usuario_" + i, "valor_inicial_" + i);
        }
        System.out.println("Banco inicializado com " + database.size() + " entradas.\n");
        
        long startTime = System.currentTimeMillis();
        
        
        Thread[] leitores = new Thread[NUM_LEITORES];
        for (int i = 0; i < NUM_LEITORES; i++) {
            leitores[i] = new Thread(new Leitor(i, OPERACOES_LEITURA), "Leitor-" + i);
        }
        
        
        Thread[] escritores = new Thread[NUM_ESCRITORES];
        for (int i = 0; i < NUM_ESCRITORES; i++) {
            escritores[i] = new Thread(new Escritor(i, OPERACOES_ESCRITA), "Escritor-" + i);
        }
        
        
        System.out.println("=== Iniciando threads ===\n");
        for (Thread t : leitores) t.start();
        for (Thread t : escritores) t.start();
        
        
        for (Thread t : leitores) t.join();
        for (Thread t : escritores) t.join();
        
        long endTime = System.currentTimeMillis();
        double timeSeconds = (endTime - startTime) / 1000.0;
        
        System.out.println("\n=== RESULTADO FINAL ===");
        System.out.println("Total de leituras: " + totalLeituras);
        System.out.println("Total de escritas: " + totalEscritas);
        System.out.println("Tempo total: " + String.format("%.2f", timeSeconds) + " segundos");
        System.out.println("Estado final do banco: " + database.size() + " entradas");
        
        System.out.println("\n=== ANÁLISE ===\n");
        analisarEscalabilidade();
    }
    
    private static void analisarEscalabilidade() {
        System.out.println("POR QUE LEITORES–ESCRITORES ESCALA MELHOR QUE LOCK ÚNICO:");
        System.out.println();
        System.out.println("1. LOCK ÚNICO (synchronized ou ReentrantLock):");
        System.out.println("   ✗ SERIALIZA TUDO - apenas 1 thread por vez");
        System.out.println("   ✗ Leitores competem entre si desnecessariamente");
        System.out.println("   ✗ Leituras são seguras concorrentemente, mas impedidas");
        System.out.println("   ✗ Baixo throughput com muitos leitores");
        System.out.println();
        System.out.println("2. READWRITELOCK:");
        System.out.println("   ✓ LEITURAS CONCORRENTES - múltiplos leitores simultâneos");
        System.out.println("   ✓ Escritas exclusivas - apenas 1 escritor por vez");
        System.out.println("   ✓ Escritor bloqueia todos (leitores + escritores)");
        System.out.println("   ✓ Alto throughput quando leituras dominam");
        System.out.println();
        System.out.println("3. REGRAS DE ACESSO:");
        System.out.println("   - Múltiplos leitores podem ler simultaneamente");
        System.out.println("   - Escritor tem acesso exclusivo (bloqueia todos)");
        System.out.println("   - Escritor aguarda todos os leitores saírem");
        System.out.println("   - Novos leitores aguardam escritor terminar");
        System.out.println();
        System.out.println("4. QUANDO É VANTAJOSO:");
        System.out.println("   ✓ Leituras >> Escritas (muito mais leituras)");
        System.out.println("   ✓ Leituras levam tempo significativo");
        System.out.println("   ✓ Estrutura grande e complexa");
        System.out.println("   ✓ Aplicações read-heavy (caches, configs, consultas)");
        System.out.println();
        System.out.println("5. GANHO DE ESCALABILIDADE:");
        System.out.println("   - Com lock único: tempo ∝ (leitores + escritores)");
        System.out.println("   - Com RW lock: tempo ∝ escritores (leitores em paralelo)");
        System.out.println("   - Exemplo: 10 leitores + 2 escritores");
        System.out.println("     * Lock único: ~12x serialização");
        System.out.println("     * RW lock: ~2x serialização (só escritores)");
        System.out.println("     * Speedup: ~6x mais rápido!");
        System.out.println();
        System.out.println("6. TRADE-OFFS:");
        System.out.println("   - ReadWriteLock tem overhead maior que lock simples");
        System.out.println("   - Só compensa se razão leituras/escritas for alta");
        System.out.println("   - Pode causar starvation de escritores");
        System.out.println();
        System.out.println("CASOS DE USO REAIS:");
        System.out.println("✓ Cache de configurações (muitas leituras, poucas atualizações)");
        System.out.println("✓ Índices de busca (muitas consultas, poucas inserções)");
        System.out.println("✓ Estatísticas (muitas visualizações, poucos updates)");
        System.out.println("✓ Bancos de dados (leituras > escritas)");
    }
}

/**
 * READWRITELOCK:
 * 
 * CONCEITO:
 * - Dois tipos de lock: read (shared) e write (exclusive)
 * - Múltiplas threads podem ter read lock simultaneamente
 * - Apenas UMA thread pode ter write lock
 * - Write lock bloqueia todos (leitores E escritores)
 * 
 * IMPLEMENTAÇÃO JAVA:
 * ReadWriteLock rwLock = new ReentrantReadWriteLock();
 * 
 * 
 * rwLock.readLock().lock();
 * try {
 *     
 * } finally {
 *     rwLock.readLock().unlock();
 * }
 * 
 * 
 * rwLock.writeLock().lock();
 * try {
 *     
 * } finally {
 *     rwLock.writeLock().unlock();
 * }
 * 
 * POLÍTICAS:
 * - Fair mode: ordem FIFO (evita starvation)
 * - Non-fair mode: permite "barging" (mais throughput)
 * 
 * OBSERVAÇÕES:
 * - Leitores não bloqueiam outros leitores
 * - Escritor bloqueia TODOS (exclusividade total)
 * - Ótimo para workloads read-heavy
 */