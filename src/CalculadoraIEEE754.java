public class CalculadoraIEEE754 {

    // Extrai o binário da parte inteira através de divisões sucessivas
    public static String obterBinarioInteiro(int valor) {
        if (valor == 0) return "0";
        StringBuilder binario = new StringBuilder();
        while (valor > 0) {
            binario.insert(0, valor % 2);
            valor /= 2;
        }
        return binario.toString();
    }

    // Extrai o binário da parte fracionária multiplicando por 2
    public static String obterBinarioFracionario(double valor, int precisaoMax) {
        StringBuilder binario = new StringBuilder();
        int contador = 0;
        while (valor > 0 && contador < precisaoMax) {
            valor *= 2;
            if (valor >= 1) {
                binario.append("1");
                valor -= 1;
            } else {
                binario.append("0");
            }
            contador++;
        }
        return binario.toString();
    }

    // Converte o valor decimal para o formato IEEE 754 - 32 bits
    public static String converterParaIEEE754(double numeroDecimal) {
        if (numeroDecimal == 0.0) {
            return "0 00000000 00000000000000000000000";
        }

        int bitSinal = (numeroDecimal < 0) ? 1 : 0;
        numeroDecimal = Math.abs(numeroDecimal);

        int parteInteira = (int) numeroDecimal;
        double parteFracionaria = numeroDecimal - parteInteira;

        String binarioInteiro = obterBinarioInteiro(parteInteira);
        String binarioFracionario = obterBinarioFracionario(parteFracionaria, 50);

        String binarioCompleto;
        int deslocamentoExpoente;

        // Normaliza os bits processados matematicamente
        if (parteInteira == 0) {
            int primeiroUm = binarioFracionario.indexOf('1');
            if (primeiroUm == -1) return "0 00000000 00000000000000000000000";
            deslocamentoExpoente = -(primeiroUm + 1);
            binarioCompleto = binarioFracionario.substring(primeiroUm + 1);
        } else {
            deslocamentoExpoente = binarioInteiro.length() - 1;
            binarioCompleto = binarioInteiro.substring(1) + binarioFracionario;
        }

        // Calcula viés do expoente
        int expoenteComVies = deslocamentoExpoente + 127;
        String expoenteBinario = obterBinarioInteiro(expoenteComVies);
        while (expoenteBinario.length() < 8) {
            expoenteBinario = "0" + expoenteBinario;
        }

        // Trunca e ajusta a mantissa para 23 bits
        StringBuilder mantissa = new StringBuilder(binarioCompleto);
        while (mantissa.length() < 23) mantissa.append("0");
        if (mantissa.length() > 23) {
            mantissa = new StringBuilder(mantissa.substring(0, 23));
        }

        return bitSinal + " " + expoenteBinario + " " + mantissa.toString();
    }

    // Simula e alinha a soma binária de duas strings do zero (como um circuito eletrônico)
    public static String somarStringsBinarias(String stringA, String stringB) {
        StringBuilder resultado = new StringBuilder();
        int carry = 0;
        int indexA = stringA.length() - 1;
        int indexB = stringB.length() - 1;

        while (indexA >= 0 || indexB >= 0 || carry > 0) {
            int somaParcial = carry;
            if (indexA >= 0) somaParcial += stringA.charAt(indexA--) - '0';
            if (indexB >= 0) somaParcial += stringB.charAt(indexB--) - '0';
            resultado.insert(0, somaParcial % 2);
            carry = somaParcial / 2;
        }
        return resultado.toString();
    }

    // Realiza a lógica de alinhamento e soma IEEE 754 manual
    public static String somarPontoFlutuante(String stringIEEEA, String stringIEEEB) {
        // Implementação simplificada garantindo o escopo: números positivos.
        String[] arrA = stringIEEEA.split(" ");
        String[] arrB = stringIEEEB.split(" ");

        int expA = Integer.parseInt(arrA[1], 2);
        int expB = Integer.parseInt(arrB[1], 2);

        String mantA = "1" + arrA[2]; // Recupera o bit escondido
        String mantB = "1" + arrB[2];

        // Alinha as mantissas para o mesmo expoente
        int diferenca = expA - expB;
        if (diferenca > 0) {
            mantB = String.format("%" + diferenca + "s", "").replace(' ', '0') + mantB;
            mantB = mantB.substring(0, mantA.length());
            expB = expA;
        } else if (diferenca < 0) {
            mantA = String.format("%" + (-diferenca) + "s", "").replace(' ', '0') + mantA;
            mantA = mantA.substring(0, mantB.length());
            expA = expB;
        }

        String mantSoma = somarStringsBinarias(mantA, mantB);

        int expFinal = expA;
        // Tratamento de Carry/Overflow
        if (mantSoma.length() > mantA.length()) {
            expFinal += 1;
            mantSoma = mantSoma.substring(0, mantSoma.length() - 1);
        }

        String mantissaFinal = mantSoma.substring(1);
        if (mantissaFinal.length() > 23) {
            mantissaFinal = mantissaFinal.substring(0, 23);
        }
        while (mantissaFinal.length() < 23) {
            mantissaFinal += "0";
        }

        String expString = obterBinarioInteiro(expFinal);
        while (expString.length() < 8) expString = "0" + expString;

        return "0 " + expString + " " + mantissaFinal;
    }

    public static void main(String[] args) {
        double a = 0.1;
        double b = 0.2;

        String repA = converterParaIEEE754(a);
        String repB = converterParaIEEE754(b);

        System.out.println("Valor A (" + a + "): " + repA);
        System.out.println("Valor B (" + b + "): " + repB);

        String resultadoSimulado = somarPontoFlutuante(repA, repB);
        System.out.println("\nResultado Soma Simulada IEEE 754: " + resultadoSimulado);

        double somaNativa = a + b;
        System.out.println("Resultado (A + B) Nativo:         " + converterParaIEEE754(somaNativa));
    }
}