package org.example;

import java.math.BigInteger;
import java.util.Random;

public class AlgoritmosPrueba {


    private static final Random rnd = new Random();

    // 1. Miller-Rabin
    public static boolean millerRabin(BigInteger n, int iterations) {
        if (n.compareTo(BigInteger.TWO) < 0) return false;
        if (n.equals(BigInteger.TWO) || n.equals(BigInteger.valueOf(3))) return true;
        if (n.mod(BigInteger.TWO).equals(BigInteger.ZERO)) return false;

        BigInteger d = n.subtract(BigInteger.ONE);
        int s = 0;
        while (d.mod(BigInteger.TWO).equals(BigInteger.ZERO)) {
            d = d.divide(BigInteger.TWO);
            s++;
        }

        for (int i = 0; i < iterations; i++) {
            BigInteger a;
            do {
                a = new BigInteger(n.bitLength(), rnd);
            } while (a.compareTo(BigInteger.TWO) < 0 || a.compareTo(n.subtract(BigInteger.TWO)) > 0);

            BigInteger x = a.modPow(d, n);
            if (x.equals(BigInteger.ONE) || x.equals(n.subtract(BigInteger.ONE))) continue;

            boolean composite = true;
            for (int r = 1; r < s; r++) {
                x = x.modPow(BigInteger.TWO, n);
                if (x.equals(n.subtract(BigInteger.ONE))) {
                    composite = false;
                    break;
                }
            }
            if (composite) return false;
        }
        return true;
    }

    // 2. Fermat
    public static boolean fermat(BigInteger n, int iterations) {
        if (n.compareTo(BigInteger.TWO) < 0) return false;
        if (n.equals(BigInteger.TWO)) return true;
        for (int i = 0; i < iterations; i++) {
            BigInteger a;
            do {
                a = new BigInteger(n.bitLength(), rnd);
            } while (a.compareTo(BigInteger.TWO) < 0 || a.compareTo(n.subtract(BigInteger.TWO)) > 0);
            if (!a.modPow(n.subtract(BigInteger.ONE), n).equals(BigInteger.ONE)) {
                return false;
            }
        }
        return true;
    }

    // 3. Solovay-Strassen
    public static boolean solovayStrassen(BigInteger n, int iterations) {
        if (n.compareTo(BigInteger.TWO) < 0) return false;
        if (n.equals(BigInteger.TWO)) return true;
        if (n.mod(BigInteger.TWO).equals(BigInteger.ZERO)) return false;

        for (int i = 0; i < iterations; i++) {
            BigInteger a;
            do {
                a = new BigInteger(n.bitLength(), rnd);
            } while (a.compareTo(BigInteger.TWO) < 0 || a.compareTo(n.subtract(BigInteger.TWO)) > 0);

            BigInteger jac = jacobi(a, n);
            if (jac.equals(BigInteger.ZERO)) return false;
            BigInteger modpow = a.modPow(n.subtract(BigInteger.ONE).divide(BigInteger.TWO), n);
            if (!modpow.equals(jac.mod(n))) return false;
        }
        return true;
    }

    // Jacobi symbol (returns 1, 0 or -1)
    private static BigInteger jacobi(BigInteger a, BigInteger n) {
        if (n.mod(BigInteger.TWO).equals(BigInteger.ZERO)) throw new IllegalArgumentException("n must be odd.");
        BigInteger result = BigInteger.ONE;
        a = a.mod(n);
        while (!a.equals(BigInteger.ZERO)) {
            while (a.mod(BigInteger.TWO).equals(BigInteger.ZERO)) {
                a = a.divide(BigInteger.TWO);
                BigInteger nMod8 = n.mod(BigInteger.valueOf(8));
                if (nMod8.equals(BigInteger.valueOf(3)) || nMod8.equals(BigInteger.valueOf(5))) {
                    result = result.negate();
                }
            }
            BigInteger temp = a;
            a = n;
            n = temp;
            if (a.mod(BigInteger.valueOf(4)).equals(BigInteger.valueOf(3)) &&
                    n.mod(BigInteger.valueOf(4)).equals(BigInteger.valueOf(3))) {
                result = result.negate();
            }
            a = a.mod(n);
        }
        return n.equals(BigInteger.ONE) ? result : BigInteger.ZERO;
    }

    // 4. Baillie-PSW (simplificado: MR + Lucas probable prime)
    public static boolean bailliePSW(BigInteger n) {
        if (n.compareTo(BigInteger.TWO) < 0) return false;
        // una comprobación MR rápida con pocas iteraciones
        if (!millerRabin(n, 3)) return false;
        return lucasPrimalityTest(n);
    }

    // Lucas probable prime test (simplificado: busca D con Jacobi(D,n) = -1, P=1, Q=(1-D)/4)
    private static boolean lucasPrimalityTest(BigInteger n) {
        if (n.mod(BigInteger.TWO).equals(BigInteger.ZERO)) return n.equals(BigInteger.TWO);

        // Buscar D: 5, -7, 9, -11, 13, ...
        BigInteger D = null;
        for (int i = 0; ; i++) {
            BigInteger cand = BigInteger.valueOf(5L + 2L * i);
            if ((i & 1) == 1) cand = cand.negate();
            BigInteger j = jacobi(cand, n);
            if (j.equals(BigInteger.valueOf(-1))) {
                D = cand;
                break;
            }
            if (j.equals(BigInteger.ZERO)) return false; // n tiene divisor en común
        }

        BigInteger P = BigInteger.ONE;
        BigInteger Q = (P.multiply(P).subtract(D)).divide(BigInteger.valueOf(4));
        BigInteger k = n.add(BigInteger.ONE);
        BigInteger U = lucasSequence(n, P, Q, k); // U_{n+1} mod n
        return U.equals(BigInteger.ZERO);
    }

    // Lucas sequence U_k (devuelve U_k mod n)
    private static BigInteger lucasSequence(BigInteger n, BigInteger P, BigInteger Q, BigInteger k) {
        // calcula D = P^2 - 4Q localmente (ya no depende de variable externa)
        BigInteger D = P.multiply(P).subtract(Q.shiftLeft(2));

        // inversa de 2 modulo n (n es impar aquí)
        BigInteger inv2 = BigInteger.TWO.modInverse(n);

        BigInteger U = BigInteger.ZERO;
        BigInteger V = BigInteger.TWO;
        BigInteger Qk = BigInteger.ONE;

        String binaryK = k.toString(2);
        for (int i = 0; i < binaryK.length(); i++) {
            // "doubling"
            U = U.multiply(V).mod(n);
            V = V.multiply(V).subtract(Qk.shiftLeft(1)).mod(n); // V^2 - 2*Qk
            Qk = Qk.multiply(Qk).mod(n);

            if (binaryK.charAt(i) == '1') {
                BigInteger newU = (P.multiply(U).add(V)).multiply(inv2).mod(n);
                BigInteger newV = (D.multiply(U).add(P.multiply(V))).multiply(inv2).mod(n);
                U = newU;
                V = newV;
                Qk = Qk.multiply(Q).mod(n);
            }
        }
        return U;
    }

    // 5. AKS (versión simplificada / placeholder)
    public static boolean aks(BigInteger n) {
        if (n.compareTo(BigInteger.TWO) < 0) return false;
        if (n.isProbablePrime(10)) return true; // simplificación práctica
        return false; // implementación completa es larga
    }

    // 6. Wilson (muy lento para números grandes)
    public static boolean wilson(BigInteger n) {
        if (n.compareTo(BigInteger.TWO) < 0) return false;
        BigInteger factorial = BigInteger.ONE;
        for (BigInteger i = BigInteger.TWO; i.compareTo(n) < 0; i = i.add(BigInteger.ONE)) {
            factorial = factorial.multiply(i).mod(n);
        }
        return factorial.add(BigInteger.ONE).mod(n).equals(BigInteger.ZERO);
    }

    // 7. Lucas-Lehmer (para p exponente de primos de Mersenne)
    public static boolean lucasLehmer(int p) {
        if (p == 2) return true;
        BigInteger s = BigInteger.valueOf(4);
        BigInteger M = BigInteger.valueOf(2).pow(p).subtract(BigInteger.ONE);
        for (int i = 0; i < p - 2; i++) {
            s = s.multiply(s).subtract(BigInteger.TWO).mod(M);
        }
        return s.equals(BigInteger.ZERO);
    }

    // 8. Lehmann
    public static boolean lehmann(BigInteger n, int iterations) {
        if (n.compareTo(BigInteger.TWO) < 0) return false;
        if (n.equals(BigInteger.TWO)) return true;
        for (int i = 0; i < iterations; i++) {
            BigInteger a;
            do {
                a = new BigInteger(n.bitLength(), rnd);
            } while (a.compareTo(BigInteger.TWO) < 0 || a.compareTo(n.subtract(BigInteger.TWO)) > 0);
            BigInteger r = a.modPow(n.subtract(BigInteger.ONE).divide(BigInteger.TWO), n);
            if (!(r.equals(BigInteger.ONE) || r.equals(n.subtract(BigInteger.ONE)))) return false;
        }
        return true;
    }

    public static void main(String[] args) {
        BigInteger n = new BigInteger("104729"); // ejemplo (primo)
        System.out.println("Miller-Rabin: " + millerRabin(n, 5));
        System.out.println("Fermat: " + fermat(n, 5));
        System.out.println("Solovay-Strassen: " + solovayStrassen(n, 5));
        System.out.println("Baillie-PSW (simplificado): " + bailliePSW(n));
        System.out.println("AKS (simplificado): " + aks(n));
        System.out.println("Wilson: " + wilson(n));
        System.out.println("Lucas-Lehmer (p=17): " + lucasLehmer(17));
        System.out.println("Lehmann: " + lehmann(n, 5));
    }
}
