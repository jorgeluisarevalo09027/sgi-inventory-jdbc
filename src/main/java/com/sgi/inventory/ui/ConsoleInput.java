package com.sgi.inventory.ui;

import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.util.Scanner;

/**
 * Reads values from the keyboard. Invalid numbers never stop the program: the
 * question is asked again.
 */
public class ConsoleInput {

    private final Scanner scanner;

    /**
     * Creates a reader on the standard input, using the console encoding.
     */
    public ConsoleInput() {
        Charset charset = Charset.forName(System.getProperty("stdin.encoding", Charset.defaultCharset().name()));
        this.scanner = new Scanner(System.in, charset);
    }

    /**
     * Reads a line of text, trimmed. It may be empty.
     *
     * @param prompt text shown to the user
     * @return the trimmed text
     */
    public String readText(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    /**
     * Reads a line of text. An empty answer keeps the current value and a single
     * dash clears it.
     *
     * @param prompt       text shown to the user
     * @param currentValue current value, may be {@code null}
     * @return the new value, the current one, or {@code null} when cleared
     */
    public String readTextKeepingCurrent(String prompt, String currentValue) {
        String shown = currentValue == null ? "" : currentValue;
        String answer = readText(prompt + " [" + shown + "] (Enter = conservar, - = vaciar): ");
        if (answer.isEmpty()) {
            return currentValue;
        }
        return "-".equals(answer) ? null : answer;
    }

    /**
     * Reads an integer, asking again while the text is not a valid integer.
     *
     * @param prompt text shown to the user
     * @return the integer entered
     */
    public int readInt(String prompt) {
        while (true) {
            String answer = readText(prompt);
            try {
                return Integer.parseInt(answer);
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido. Ingrese un número entero.");
            }
        }
    }

    /**
     * Reads an integer. An empty answer keeps the current value.
     *
     * @param prompt       text shown to the user
     * @param currentValue current value
     * @return the new value or the current one
     */
    public int readIntKeepingCurrent(String prompt, int currentValue) {
        while (true) {
            String answer = readText(prompt + " [" + currentValue + "] (Enter = conservar): ");
            if (answer.isEmpty()) {
                return currentValue;
            }
            try {
                return Integer.parseInt(answer);
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido. Ingrese un número entero.");
            }
        }
    }

    /**
     * Reads a decimal number. A comma is accepted as decimal separator.
     *
     * @param prompt text shown to the user
     * @return the number entered
     */
    public BigDecimal readDecimal(String prompt) {
        while (true) {
            BigDecimal value = parseDecimal(readText(prompt));
            if (value != null) {
                return value;
            }
            System.out.println("Valor inválido. Ingrese un número, por ejemplo 15000 o 15000.50.");
        }
    }

    /**
     * Reads a decimal number. An empty answer keeps the current value.
     *
     * @param prompt       text shown to the user
     * @param currentValue current value
     * @return the new value or the current one
     */
    public BigDecimal readDecimalKeepingCurrent(String prompt, BigDecimal currentValue) {
        while (true) {
            String answer = readText(prompt + " [" + currentValue.toPlainString() + "] (Enter = conservar): ");
            if (answer.isEmpty()) {
                return currentValue;
            }
            BigDecimal value = parseDecimal(answer);
            if (value != null) {
                return value;
            }
            System.out.println("Valor inválido. Ingrese un número, por ejemplo 15000 o 15000.50.");
        }
    }
    /**
     * Asks a yes or no question.
     *
     * @param prompt question shown to the user
     * @return {@code true} only when the answer is "s" or "si"
     */
    public boolean confirm(String prompt) {
        String answer = readText(prompt + " (s/n): ").toLowerCase();
        return "s".equals(answer) || "si".equals(answer) || "sí".equals(answer);
    }

    /**
     * Converts text to a decimal number, or returns {@code null} if the text is not a number.
     */
    private BigDecimal parseDecimal(String text) {
        try {
            return new BigDecimal(text.replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}