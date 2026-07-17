package co.edu.unal.paralela;

import static edu.rice.pcdp.PCDP.forallChunked;
import static edu.rice.pcdp.PCDP.forseq2d;

/**
 * Clase envolvente pata implementar de forma eficiente la multiplicación dde matrices en paralelo.
 */
public final class MatrixMultiply {
    /**
     * Constructor por omisión.
     */
    private MatrixMultiply() {
    }

    /**
     * Realiza una multiplicación de matrices bidimensionales (A x B = C) de forma secuencial.
     *
     * @param A Una matriz de entrada con dimensiones NxN
     * @param B Una matriz de entrada con dimensiones NxN
     * @param C Matriz de salida
     * @param N Tamaño de las matrices de entrada
     */
    public static void seqMatrixMultiply(final double[][] A, final double[][] B,
            final double[][] C, final int N) {
        forseq2d(0, N - 1, 0, N - 1, (i, j) -> {
            C[i][j] = 0.0;
            for (int k = 0; k < N; k++) {
                C[i][j] += A[i][k] * B[k][j];
            }
        });
    }

    /**
     * Realiza una multiplicación de matrices bidimensionales (A x B = C) de forma paralela.
     *
     * @param A Una matriz de entrada con dimensiones NxN
     * @param B Una matriz de entrada con dimensiones NxN
     * @param C Matriz de salida
     * @param N amaño de las matrices de entrada
     */
    public static void parMatrixMultiply(final double[][] A, final double[][] B,
            final double[][] C, final int N) {
        // B se transpone primero para que el ciclo interno recorra ambos operandos de
        // forma contigua (evita el acceso con salto de tamaño N a B[k][j]).
        final double[][] bt = new double[N][N];
        for (int k = 0; k < N; k++) {
            for (int j = 0; j < N; j++) {
                bt[j][k] = B[k][j];
            }
        }

        forallChunked(0, N - 1, (i) -> {
            final double[] arow = A[i];
            for (int j = 0; j < N; j++) {
                final double[] btrow = bt[j];
                double sum = 0.0;
                for (int k = 0; k < N; k++) {
                    sum += arow[k] * btrow[k];
                }
                C[i][j] = sum;
            }
        });
    }
}
