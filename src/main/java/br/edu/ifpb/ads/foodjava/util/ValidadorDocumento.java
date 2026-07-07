package br.edu.ifpb.ads.foodjava.util;

public class ValidadorDocumento {

    // --- VALIDAÇÃO MATEMÁTICA DE CPF ---
    public static boolean isCPF(String cpf) {
        // Limpa tudo o que não for número
        cpf = cpf.replaceAll("\\D", "");

        // Verifica tamanho e se é uma sequência repetida (ex: 11111111111)
        if (cpf.length() != 11 || cpf.matches("(\\d)\\1{10}")) return false;

        try {
            int soma = 0, peso = 10;
            for (int i = 0; i < 9; i++) {
                soma += (cpf.charAt(i) - '0') * peso--;
            }
            int digito1 = 11 - (soma % 11);
            if (digito1 > 9) digito1 = 0;

            soma = 0; peso = 11;
            for (int i = 0; i < 10; i++) {
                soma += (cpf.charAt(i) - '0') * peso--;
            }
            int digito2 = 11 - (soma % 11);
            if (digito2 > 9) digito2 = 0;

            return (digito1 == (cpf.charAt(9) - '0')) && (digito2 == (cpf.charAt(10) - '0'));
        } catch (Exception e) {
            return false;
        }
    }

    // --- VALIDAÇÃO MATEMÁTICA DE CNPJ ---
    public static boolean isCNPJ(String cnpj) {
        cnpj = cnpj.replaceAll("\\D", "");
        
        if (cnpj.length() != 14 || cnpj.matches("(\\d)\\1{13}")) return false;

        try {
            int soma = 0, peso = 2;
            for (int i = 11; i >= 0; i--) {
                soma += (cnpj.charAt(i) - '0') * peso++;
                if (peso == 10) peso = 2;
            }
            int digito1 = soma % 11 < 2 ? 0 : 11 - (soma % 11);

            soma = 0; peso = 2;
            for (int i = 12; i >= 0; i--) {
                soma += (cnpj.charAt(i) - '0') * peso++;
                if (peso == 10) peso = 2;
            }
            int digito2 = soma % 11 < 2 ? 0 : 11 - (soma % 11);

            return (digito1 == (cnpj.charAt(12) - '0')) && (digito2 == (cnpj.charAt(13) - '0'));
        } catch (Exception e) {
            return false;
        }
    }
}