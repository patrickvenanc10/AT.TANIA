// =========================================================
    // MAIN
    // =========================================================
    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("=============================================================");
        System.out.println("      CALCULADORA IEEE 754 - Precisao Simples (32 bits)     ");
        System.out.println("=============================================================");

        // ----------------------------------------------------------
        // PONTO 1 - Solicitar dois numeros decimais como entrada
        // ----------------------------------------------------------
        System.out.print("\nDigite o primeiro numero decimal (A): ");
        float a = sc.nextFloat();

        System.out.print("Digite o segundo numero decimal (B): ");
        float b = sc.nextFloat();

        System.out.println();

        // ----------------------------------------------------------
        // PONTO 2 - Converter para IEEE 754 mostrando os 3 campos
        // ----------------------------------------------------------
        System.out.println("=============================================================");
        System.out.println("  PONTO 2 - Representacao IEEE 754 dos numeros de entrada");
        System.out.println("=============================================================\n");

        int bitsA = paraIEEE754(a);
        System.out.println("--- Numero A ---");
        exibirCampos("A", a, bitsA);

        int bitsB = paraIEEE754(b);
        System.out.println("--- Numero B ---");
        exibirCampos("B", b, bitsB);

        // ----------------------------------------------------------
        // PONTO 3 - Soma e subtracao em IEEE 754 e em decimal
        // ----------------------------------------------------------
        System.out.println("=============================================================");
        System.out.println("  PONTO 3 - Operacoes em IEEE 754 (implementacao manual)");
        System.out.println("=============================================================\n");

        int bitsSoma     = somarIEEE754(bitsA, bitsB);
        float resultSoma = deIEEE754(bitsSoma);
        System.out.println("  [ SOMA MANUAL ]");
        exibirCampos("A + B", resultSoma, bitsSoma);
        System.out.printf("  Resultado em decimal : %s + %s = %.10f%n%n", a, b, resultSoma);

        int bitsSub     = subtrairIEEE754(bitsA, bitsB);
        float resultSub = deIEEE754(bitsSub);
        System.out.println("  [ SUBTRACAO MANUAL ]");
        exibirCampos("A - B", resultSub, bitsSub);
        System.out.printf("  Resultado em decimal : %s - %s = %.10f%n%n", a, b, resultSub);

        // ----------------------------------------------------------
        // PONTO 4 - Comparar com operacao nativa da linguagem
        // ----------------------------------------------------------
        System.out.println("=============================================================");
        System.out.println("  PONTO 4 - Soma nativa da linguagem Java (operador +)");
        System.out.println("=============================================================\n");

        float somaNativa = a + b;
        int bitsNativo   = Float.floatToIntBits(somaNativa);
        exibirCampos("A + B (nativo)", somaNativa, bitsNativo);
        System.out.printf("  Resultado em decimal : %.10f%n%n", somaNativa);

        // ----------------------------------------------------------
        // PONTO 5 - Verificar diferenca entre os resultados
        // ----------------------------------------------------------
        System.out.println("=============================================================");
        System.out.println("  PONTO 5 - Verificacao da diferenca entre os resultados");
        System.out.println("=============================================================\n");

        System.out.printf("  Resultado manual  : %.10f%n", resultSoma);
        System.out.printf("  Resultado nativo  : %.10f%n", somaNativa);
        System.out.printf("  Valor exato (real): %.10f%n", (double)a + (double)b);
        System.out.printf("  Diferenca absoluta: %.2e%n%n", Math.abs(resultSoma - somaNativa));
        System.out.println("  Binario manual : " + formatarBinario(bitsSoma));
        System.out.println("  Binario nativo : " + formatarBinario(bitsNativo));

        // ----------------------------------------------------------
        // PONTO 6 - O resultado foi exatamente igual?
        // ----------------------------------------------------------
        System.out.println("\n=============================================================");
        System.out.println("  PONTO 6 - O resultado manual foi igual ao nativo (a + b)?");
        System.out.println("=============================================================\n");

        boolean igual = (bitsSoma == bitsNativo);
        if (igual) {
            System.out.println("  RESPOSTA: SIM - os resultados sao identicos.");
            System.out.println("  Isso ocorreu porque os numeros escolhidos possuem");
            System.out.println("  representacao binaria exata, sem necessidade de");
            System.out.println("  arredondamento durante a conversao.\n");
        } else {
            System.out.println("  RESPOSTA: NAO - ha diferenca entre os resultados.");
            System.out.println("  O processador aplica 'round-to-nearest-even' em hardware,");
            System.out.println("  enquanto a implementacao manual usa truncamento simples.");
            System.out.println("  Por isso os ultimos bits da mantissa diferem.\n");
        }

        // ----------------------------------------------------------
        // PONTO 7 - Houve diferenca no valor binario?
        // ----------------------------------------------------------
        System.out.println("=============================================================");
        System.out.println("  PONTO 7 - Houve diferenca no valor binario do resultado?");
        System.out.println("=============================================================\n");

        if (bitsSoma == bitsNativo) {
            System.out.println("  NAO - os 32 bits sao identicos em ambos os resultados.");
            System.out.println("  Sinal, expoente e mantissa coincidem completamente.\n");
        } else {
            System.out.println("  SIM - os bits diferem nos ultimos algarismos da mantissa:");
            System.out.println("  Manual : " + formatarBinario(bitsSoma));
            System.out.println("  Nativo : " + formatarBinario(bitsNativo));
            System.out.println("  A diferenca esta nos bits menos significativos da mantissa,");
            System.out.println("  causada pela estrategia de arredondamento do hardware.\n");
        }

        // ----------------------------------------------------------
        // PONTO 8 - Como arredondamento e limitacao de bits influenciam?
        // ----------------------------------------------------------
        System.out.println("=============================================================");
        System.out.println("  PONTO 8 - Arredondamento e limitacao de bits");
        System.out.println("=============================================================\n");
        System.out.println("  A mantissa de 23 bits suporta ~7 digitos decimais.");
        System.out.println("  Numeros que precisam de mais digitos sao arredondados.");
        System.out.println("  O erro por operacao e da ordem do epsilon da maquina");
        System.out.println("  (eps ~ 1.2 x 10^-7 para precisao simples).");
        System.out.println("  Em calculos longos, esses erros se acumulam e podem");
        System.out.println("  tornar o resultado final incorreto.");
        System.out.println();
        System.out.println("  Exemplo classico: (1 + 10^50) - 10^50 retorna 0 (errado!)");
        System.out.println("  O '1' e absorvido por 10^50 — a mantissa nao tem bits");
        System.out.println("  suficientes para representar ambos ao mesmo tempo.\n");

        // ----------------------------------------------------------
        // PONTO 9 - Por que 0.1 e 0.2 nao sao representados exatamente?
        // ----------------------------------------------------------
        System.out.println("=============================================================");
        System.out.println("  PONTO 9 - Por que 0.1 e 0.2 nao sao exatos no IEEE 754?");
        System.out.println("=============================================================\n");
        System.out.println("  O IEEE 754 so representa exatamente fracoes cujo denominador");
        System.out.println("  e potencia de 2 (1/2, 1/4, 1/8...).");
        System.out.println("  0.1 = 1/10  e  0.2 = 1/5 — denominadores nao sao potencia de 2,");
        System.out.println("  gerando dizimas periodicas binarias infinitas.");
        System.out.println();
        System.out.println("  0.1 em binario = 0.0001100110011001100110011... (infinito)");
        System.out.println("  0.2 em binario = 0.0011001100110011001100110... (infinito)");
        System.out.println();

        float f01 = 0.1f;
        float f02 = 0.2f;
        System.out.printf("  0.1f armazenado = %.20f%n", (double) f01);
        System.out.printf("  0.2f armazenado = %.20f%n", (double) f02);
        System.out.printf("  0.1f + 0.2f     = %.20f%n", (double)(f01 + f02));
        System.out.printf("  0.3f armazenado = %.20f%n", (double)(0.3f));
        System.out.println("  (0.1f + 0.2f) == 0.3f ?  " + ((f01 + f02) == 0.3f));
        System.out.println();

        // ----------------------------------------------------------
        // PONTO 10 - Tipo de erro numerico: relativo e catastrofico
        // ----------------------------------------------------------
        System.out.println("=============================================================");
        System.out.println("  PONTO 10 - Tipo de erro numerico");
        System.out.println("=============================================================\n");

        double valorExato = (double) a + (double) b;
        double erroAbs    = Math.abs(somaNativa - valorExato);
        double erroRel    = (valorExato != 0) ? erroAbs / Math.abs(valorExato) : 0;

        System.out.printf("  Erro absoluto  = |resultado - valor_exato| = %.6e%n", erroAbs);
        System.out.printf("  Erro relativo  = erro_abs / |valor_exato|  = %.6e  (%.8f%%)%n%n",
                erroRel, erroRel * 100);

        System.out.println("  ERRO DE ARREDONDAMENTO:");
        System.out.println("  Ocorre quando um numero real nao cabe exatamente nos");
        System.out.println("  23 bits da mantissa e e aproximado para o valor mais proximo.");
        System.out.println();
        System.out.println("  CANCELAMENTO CATASTROFICO:");
        System.out.println("  Ocorre ao subtrair dois numeros muito proximos entre si.");
        System.out.println("  Os digitos significativos se cancelam e o resultado fica");
        System.out.println("  dominado pelos erros de arredondamento de cada operando.");
        System.out.println("  Exemplo: x = 1.0000001  e  y = 1.0000000");
        System.out.println("           x - y deveria ser 0.0000001, mas se ambos ja");
        System.out.println("           tem erro na ultima casa, o resultado e irreal.\n");

        System.out.println("=============================================================");
        System.out.println("                    FIM DA CALCULADORA                      ");
        System.out.println("=============================================================");

        sc.close();
    }
}