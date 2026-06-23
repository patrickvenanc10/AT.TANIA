
import java.util.Scanner;

public class CalculadoraIEEE754 {

    // =========================================================
    // CONVERSAO: decimal (float) -> 32 bits IEEE 754
    // =========================================================
    public static int paraIEEE754(float valor) {

        if (valor == 0.0f) return 0;

        // 1. Bit de sinal: 0 = positivo, 1 = negativo
        int sinal = (valor < 0) ? 1 : 0;
        double absValor = Math.abs(valor);

        // 2. Normalizar: deslocar ate obter 1.xxxx * 2^expoente
        int expoente = 0;
        double temp = absValor;

        if (temp >= 2.0) {
            while (temp >= 2.0) { temp /= 2.0; expoente++; }
        } else if (temp < 1.0) {
            while (temp < 1.0)  { temp *= 2.0; expoente--; }
        }

        // 3. Expoente com vies 127
        int expoBias = expoente + 127;

        // 4. Extrair os 23 bits da mantissa (remove o "1." implicito)
        double fracao = temp - 1.0;
        int mantissa = 0;
        for (int i = 22; i >= 0; i--) {
            fracao *= 2.0;
            if (fracao >= 1.0) { mantissa |= (1 << i); fracao -= 1.0; }
        }

        // 5. Montar os 32 bits: [sinal(1)][expoente(8)][mantissa(23)]
        return (sinal << 31) | (expoBias << 23) | mantissa;
    }

    // =========================================================
    // CONVERSAO INVERSA: 32 bits IEEE 754 -> decimal (float)
    // =========================================================
    public static float deIEEE754(int bits) {
        int sinal    = (bits >>> 31) & 0x1;
        int expoBias = (bits >>> 23) & 0xFF;
        int mantissa = bits & 0x7FFFFF;

        if (expoBias == 0   && mantissa == 0) return 0.0f;
        if (expoBias == 255 && mantissa == 0)
            return (sinal == 0) ? Float.POSITIVE_INFINITY : Float.NEGATIVE_INFINITY;
        if (expoBias == 255) return Float.NaN;

        double valor = 1.0;
        for (int i = 22; i >= 0; i--) {
            if ((mantissa & (1 << i)) != 0) valor += Math.pow(2, i - 23);
        }
        valor *= Math.pow(2, expoBias - 127);
        if (sinal == 1) valor = -valor;
        return (float) valor;
    }

    // =========================================================
    // SOMA: dois numeros em IEEE 754 seguindo o padrao
    // Etapas: alinhar expoentes -> somar mantissas -> normalizar
    // =========================================================
    public static int somarIEEE754(int bitsA, int bitsB) {

        int sinalA = (bitsA >>> 31) & 0x1;
        int expoA  = (bitsA >>> 23) & 0xFF;
        long mA    = (bitsA & 0x7FFFFF) | (1L << 23); // repoe o "1." implicito

        int sinalB = (bitsB >>> 31) & 0x1;
        int expoB  = (bitsB >>> 23) & 0xFF;
        long mB    = (bitsB & 0x7FFFFF) | (1L << 23);

        // 1. Alinhar expoentes: deslocar mantissa do menor
        int expoDiff = expoA - expoB;
        int expoResult;
        if (expoDiff >= 0) { mB >>= expoDiff;   expoResult = expoA; }
        else               { mA >>= (-expoDiff); expoResult = expoB; }

        // 2. Somar com sinal
        long signedA = (sinalA == 0) ? mA : -mA;
        long signedB = (sinalB == 0) ? mB : -mB;
        long soma    = signedA + signedB;

        int  sinalResult = (soma < 0) ? 1 : 0;
        long mResult     = (soma < 0) ? -soma : soma;

        if (mResult == 0) return 0;

        // 3. Normalizar resultado
        while ((mResult & (1L << 24)) != 0) { mResult >>= 1; expoResult++; }
        while (mResult != 0 && (mResult & (1L << 23)) == 0) { mResult <<= 1; expoResult--; }

        // 4. Verificar overflow / underflow
        if (expoResult >= 255) return (sinalResult << 31) | (0xFF << 23);
        if (expoResult <= 0)   return 0;

        return (sinalResult << 31) | (expoResult << 23) | (int)(mResult & 0x7FFFFF);
    }

    // =========================================================
    // SUBTRACAO: inverte sinal de B e chama somarIEEE754
    // =========================================================
    public static int subtrairIEEE754(int bitsA, int bitsB) {
        int bitsB_negado = bitsB ^ (1 << 31); // inverte bit de sinal
        return somarIEEE754(bitsA, bitsB_negado);
    }

    // =========================================================
    // Formata 32 bits com separador visual: S EEEEEEEE MMMMM...
    // =========================================================
    public static String formatarBinario(int bits) {
        String bin = String.format("%32s", Integer.toBinaryString(bits)).replace(' ', '0');
        return bin.charAt(0) + " " + bin.substring(1, 9) + " " + bin.substring(9);
    }

    // =========================================================
    // Exibe sinal, expoente, mantissa e forma normalizada
    // =========================================================
    public static void exibirCampos(String nome, float valor, int bits) {
        int sinal    = (bits >>> 31) & 0x1;
        int expoBias = (bits >>> 23) & 0xFF;
        int mantissa = bits & 0x7FFFFF;
        int expoReal = expoBias - 127;

        System.out.println("  >> " + nome + " = " + valor);
        System.out.println("     Binario IEEE 754  : " + formatarBinario(bits));
        System.out.printf ("     Sinal             : %d  (%s)%n",
                sinal, sinal == 0 ? "positivo" : "negativo");
        System.out.printf ("     Expoente (bias)   : %d  =  %s  (real = %d - 127 = %d)%n",
                expoBias,
                String.format("%8s", Integer.toBinaryString(expoBias)).replace(' ','0'),
                expoBias, expoReal);
        System.out.printf ("     Mantissa (23 bits): %s%n",
                String.format("%23s", Integer.toBinaryString(mantissa)).replace(' ','0'));
        System.out.printf ("     Forma normalizada : (-1)^%d  x  1.mantissa  x  2^%d%n%n",
                sinal, expoReal);
    }

   