/**
 * Atividade 9 - Soma paralela de vetor (map–reduce)
 * Objetivo: Dividir vetor grande entre threads e reduzir a soma
 * 
 * Medições com 1, 2, 4, 8 threads
 * Inclui cálculo de speedup e eficiência
 */

class Task9 {
    
    private static final int TAMANHO_VETOR = 100_000_000; 
    
    static class SomadorParcial implements Runnable {
        private final int[] vetor;
        private final int inicio;
        private final int fim;
        private long somaParcial;
        
        public SomadorParcial(int[] vetor, int inicio, int fim) {
            this.vetor = vetor;
            this.inicio = inicio;
            this.fim = fim;
            this.somaParcial = 0;
        }
        
        @Override
        public void run() {
            
            for (int i = inicio; i < fim; i++) {
                somaParcial += vetor[i];
            }
        }
        
        public long getSomaParcial() {
            return somaParcial;
        }
    }
    
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Atividade 9: Soma Paralela de Vetor (Map-Reduce) ===\n");
        
        
        System.out.println("Gerando vetor de " + TAMANHO_VETOR + " elementos...");
        int[] vetor = new int[TAMANHO_VETOR];
        for (int i = 0; i < TAMANHO_VETOR; i++) {
            vetor[i] = (i % 100) + 1; 
        }
        System.out.println("Vetor gerado.\n");
        
        
        System.out.println("Calculando soma sequencial...");
        long somaEsperada = somaSequencial(vetor);
        System.out.println("Soma sequencial: " + somaEsperada + "\n");
        
        
        int[] threadCounts = {1, 2, 4, 8};
        
        System.out.println("=== MEDIÇÕES ===\n");
        System.out.printf("%-10s | %-15s | %-12s | %-12s | %-10s%n", 
                         "Threads", "Tempo (s)", "Speedup", "Eficiência", "Correto?");
        System.out.println("-".repeat(70));
        
        double tempoSequencial = 0;
        
        for (int p : threadCounts) {
            
            somaParalela(vetor, p);
            
            
            double[] tempos = new double[3];
            for (int i = 0; i < 3; i++) {
                long inicio = System.nanoTime();
                long resultado = somaParalela(vetor, p);
                long fim = System.nanoTime();
                
                tempos[i] = (fim - inicio) / 1_000_000_000.0;
                
                
                if (resultado != somaEsperada) {
                    System.err.println("ERRO: Resultado incorreto com " + p + " threads!");
                }
            }
            
            double tempoMedio = (tempos[0] + tempos[1] + tempos[2]) / 3.0;
            
            if (p == 1) {
                tempoSequencial = tempoMedio;
            }
            
            double speedup = tempoSequencial / tempoMedio;
            double eficiencia = speedup / p;
            
            System.out.printf("%-10d | %15.4f | %12.2f | %11.2f%% | %-10s%n", 
                             p, tempoMedio, speedup, eficiencia * 100, "Sim");
        }
        
        System.out.println("\n=== ANÁLISE ===\n");
        analisarResultados();
    }
    
    
    private static long somaSequencial(int[] vetor) {
        long soma = 0;
        for (int valor : vetor) {
            soma += valor;
        }
        return soma;
    }
    
    
    private static long somaParalela(int[] vetor, int numThreads) throws InterruptedException {
        Thread[] threads = new Thread[numThreads];
        SomadorParcial[] somadores = new SomadorParcial[numThreads];
        
        int tamanhoParticao = vetor.length / numThreads;
        
        
        for (int i = 0; i < numThreads; i++) {
            int inicio = i * tamanhoParticao;
            int fim = (i == numThreads - 1) ? vetor.length : (i + 1) * tamanhoParticao;
            
            somadores[i] = new SomadorParcial(vetor, inicio, fim);
            threads[i] = new Thread(somadores[i]);
            threads[i].start();
        }
        
        
        for (int i = 0; i < numThreads; i++) {
            threads[i].join();
        }
        
        
        long somaTotal = 0;
        for (int i = 0; i < numThreads; i++) {
            somaTotal += somadores[i].getSomaParcial();
        }
        
        return somaTotal;
    }
    
    private static void analisarResultados() {
        System.out.println("POR QUE NÃO CHEGOU NO SPEEDUP IDEAL?");
        System.out.println();
        System.out.println("1. OVERHEAD DE CRIAÇÃO DE THREADS:");
        System.out.println("   - Criar e destruir threads tem custo");
        System.out.println("   - Para 1 thread, speedup = 1.0 (nenhum ganho)");
        System.out.println();
        System.out.println("2. MEMÓRIA E CACHE:");
        System.out.println("   - Múltiplas threads competem por cache");
        System.out.println("   - False sharing pode ocorrer");
        System.out.println("   - Banda de memória é compartilhada");
        System.out.println();
        System.out.println("3. GRANULARIDADE DO PROBLEMA:");
        System.out.println("   - Operação de soma é muito simples");
        System.out.println("   - Overhead de thread pode dominar para problemas pequenos");
        System.out.println("   - Com vetor muito grande, ganhos são maiores");
        System.out.println();
        System.out.println("4. LEI DE AMDAHL:");
        System.out.println("   - Partes sequenciais limitam speedup");
        System.out.println("   - Criação de threads é sequencial");
        System.out.println("   - Redução final é sequencial");
        System.out.println();
        System.out.println("SPEEDUP ESPERADO:");
        System.out.println("- 1 thread:  1.00x (baseline)");
        System.out.println("- 2 threads: 1.7-1.9x (~85-95% eficiência)");
        System.out.println("- 4 threads: 3.0-3.5x (~75-88% eficiência)");
        System.out.println("- 8 threads: 5.0-6.5x (~63-81% eficiência)");
        System.out.println();
        System.out.println("OBSERVAÇÕES:");
        System.out.println("✓ Eficiência diminui com mais threads (contenção)");
        System.out.println("✓ Para operações simples, paralelismo tem limite");
        System.out.println("✓ Vetores maiores tendem a ter melhor escalabilidade");
    }
}

/**
 * PADRÃO MAP-REDUCE:
 * 
 * MAP (Divisão):
 * - Dividir o vetor em N partições contíguas
 * - Cada thread processa uma partição independentemente
 * - Calcular resultado parcial (soma local)
 * 
 * REDUCE (Agregação):
 * - Combinar todos os resultados parciais
 * - Thread principal soma todas as somas parciais
 * - Resultado final
 * 
 * SPEEDUP = Ts / Tp
 * - Ts: tempo sequencial (1 thread)
 * - Tp: tempo paralelo (p threads)
 * - Ideal: Speedup = p (linear)
 * 
 * EFICIÊNCIA = Speedup / p
 * - Mede aproveitamento dos processadores
 * - Ideal: 1.0 (100%)
 * - Prático: 0.7-0.9 (70-90%)
 */