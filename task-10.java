/**
 * Atividade 10 - Estimativa de π (Monte Carlo)
 * Objetivo: Paralelizar um experimento estatístico
 * 
 * Método: Sortear pontos aleatórios no quadrado [0,1]x[0,1]
 * e contar quantos caem dentro do círculo de raio 0.5
 */

import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
class Task10 {
    
    static class MonteCarloWorker implements Runnable {
        private final long numPontos;
        private long dentroCirculo;
        
        public MonteCarloWorker(long numPontos) {
            this.numPontos = numPontos;
            this.dentroCirculo = 0;
        }
        
        @Override
        public void run() {
            
            Random rng = ThreadLocalRandom.current();
            
            for (long i = 0; i < numPontos; i++) {
                
                double x = rng.nextDouble();
                double y = rng.nextDouble();
                
                
                double dx = x - 0.5;
                double dy = y - 0.5;
                double distanciaCentro = Math.sqrt(dx * dx + dy * dy);
                
                if (distanciaCentro <= 0.5) {
                    dentroCirculo++;
                }
            }
        }
        
        public long getDentroCirculo() {
            return dentroCirculo;
        }
    }
    
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Atividade 10: Estimativa de π (Monte Carlo) ===\n");
        
        
        long[] tamanhos = {10_000_000L, 100_000_000L}; 
        int[] threadCounts = {1, 2, 4, 8};
        
        double piReal = Math.PI;
        
        for (long K : tamanhos) {
            System.out.println("\n=== Tamanho do trabalho: " + K + " pontos por thread ===");
            System.out.printf("%-10s | %-12s | %-15s | %-12s | %-15s%n", 
                             "Threads", "Tempo (s)", "π estimado", "Erro |π-est|", "Speedup");
            System.out.println("-".repeat(75));
            
            double tempoSequencial = 0;
            
            for (int T : threadCounts) {
                
                estimarPi(T, K);
                
                
                double[] tempos = new double[3];
                double[] estimativas = new double[3];
                
                for (int i = 0; i < 3; i++) {
                    long inicio = System.nanoTime();
                    double piEst = estimarPi(T, K);
                    long fim = System.nanoTime();
                    
                    tempos[i] = (fim - inicio) / 1_000_000_000.0;
                    estimativas[i] = piEst;
                }
                
                double tempoMedio = (tempos[0] + tempos[1] + tempos[2]) / 3.0;
                double piEstimado = (estimativas[0] + estimativas[1] + estimativas[2]) / 3.0;
                
                if (T == 1) {
                    tempoSequencial = tempoMedio;
                }
                
                double speedup = tempoSequencial / tempoMedio;
                double erro = Math.abs(piReal - piEstimado);
                
                System.out.printf("%-10d | %12.4f | %15.10f | %12.10f | %12.2f%n", 
                                 T, tempoMedio, piEstimado, erro, speedup);
            }
        }
        
        System.out.println("\n=== ANÁLISE ===\n");
        analisarResultados();
    }
    
    private static double estimarPi(int numThreads, long pontosPorThread) 
            throws InterruptedException {
        Thread[] threads = new Thread[numThreads];
        MonteCarloWorker[] workers = new MonteCarloWorker[numThreads];
        
        
        for (int i = 0; i < numThreads; i++) {
            workers[i] = new MonteCarloWorker(pontosPorThread);
            threads[i] = new Thread(workers[i]);
            threads[i].start();
        }
        
        
        for (int i = 0; i < numThreads; i++) {
            threads[i].join();
        }
        
        
        long totalDentro = 0;
        for (int i = 0; i < numThreads; i++) {
            totalDentro += workers[i].getDentroCirculo();
        }
        
        long totalPontos = numThreads * pontosPorThread;
        
        
        
        
        double piEstimado = 4.0 * totalDentro / totalPontos;
        
        return piEstimado;
    }
    
    private static void analisarResultados() {
        System.out.println("RELAÇÃO TAMANHO DO LOTE × PARALELISMO:");
        System.out.println();
        System.out.println("1. TRABALHO MAIOR = MELHOR PARALELIZAÇÃO:");
        System.out.println("   - Com mais pontos, overhead de thread diminui");
        System.out.println("   - Speedup se aproxima do ideal");
        System.out.println("   - Eficiência melhora");
        System.out.println();
        System.out.println("2. PRECISÃO vs TEMPO:");
        System.out.println("   - Mais pontos = estimativa mais precisa");
        System.out.println("   - Erro estatístico diminui com √N");
        System.out.println("   - Paralelismo não afeta precisão (RNGs independentes)");
        System.out.println();
        System.out.println("3. ESCALABILIDADE:");
        System.out.println("   - Monte Carlo é \"embaraçosamente paralelo\"");
        System.out.println("   - Não há dependências entre threads");
        System.out.println("   - Speedup quase linear com trabalho grande");
        System.out.println();
        System.out.println("4. THREADLOCALRANDOM:");
        System.out.println("   - Evita contenção em gerador de números aleatórios");
        System.out.println("   - Cada thread tem seu próprio RNG");
        System.out.println("   - Essencial para boa performance paralela");
        System.out.println();
        System.out.println("RESULTADOS ESPERADOS:");
        System.out.println();
        System.out.println("Com 10M pontos/thread:");
        System.out.println("- Speedup: moderado (~3-5x com 8 threads)");
        System.out.println("- Overhead de criação ainda é significativo");
        System.out.println();
        System.out.println("Com 100M pontos/thread:");
        System.out.println("- Speedup: próximo ao ideal (~6-7.5x com 8 threads)");
        System.out.println("- Overhead amortizado pelo trabalho grande");
        System.out.println("- Eficiência > 80%");
        System.out.println();
        System.out.println("ERRO TÍPICO:");
        System.out.println("- 10M pontos: erro ~0.0001-0.001");
        System.out.println("- 100M pontos: erro ~0.00001-0.0001");
    }
}

/**
 * MÉTODO DE MONTE CARLO PARA π:
 * 
 * PRINCÍPIO:
 * 1. Sortear pontos aleatórios no quadrado unitário [0,1]x[0,1]
 * 2. Contar quantos caem dentro do círculo de raio 0.5 centrado em (0.5, 0.5)
 * 3. Razão = (Área círculo) / (Área quadrado) = π/4
 * 4. π ≈ 4 × (pontos dentro) / (total de pontos)
 * 
 * MATEMÁTICA:
 * - Área do círculo: π × (0.5)² = π/4
 * - Área do quadrado: 1 × 1 = 1
 * - Probabilidade de cair no círculo: π/4
 * 
 * CONVERGÊNCIA:
 * - Erro diminui com O(1/√N)
 * - Para reduzir erro pela metade, precisa 4x mais pontos
 * - Lei dos grandes números garante convergência
 * 
 * PARALELIZAÇÃO:
 * - Problema "embaraçosamente paralelo"
 * - Não há comunicação entre threads
 * - Cada thread sorteia independentemente
 * - Agregação final é trivial (soma)
 * 
 * π REAL: 3.14159265358979323846...
 */