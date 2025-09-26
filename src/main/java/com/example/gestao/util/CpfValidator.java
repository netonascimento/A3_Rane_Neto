package com.example.gestao.util;

public final class CpfValidator {
    private CpfValidator() {
    }

    public static boolean isValid(String cpf) {
        if (cpf == null) {
            return false;
        }
        String digits = cpf.replaceAll("\\D", "");
        if (digits.length() != 11) {
            return false;
        }
        if (digits.chars().distinct().count() == 1) {
            return false;
        }
        return checkDigit(digits, 9) == Character.getNumericValue(digits.charAt(9))
                && checkDigit(digits, 10) == Character.getNumericValue(digits.charAt(10));
    }

    private static int checkDigit(String digits, int position) {
        int sum = 0;
        int weight = position + 1;
        for (int i = 0; i < position; i++) {
            sum += Character.getNumericValue(digits.charAt(i)) * (weight--);
        }
        int mod = sum % 11;
        return (mod < 2) ? 0 : 11 - mod;
    }
}
