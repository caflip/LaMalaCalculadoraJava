package com.example.badcalc;

import java.io.FileWriter;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.Random;
import java.util.Scanner;
import java.util.logging.Logger;
import java.util.logging.Level;

public class Main {
	
	private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    public static final GlobalsVariables globals = new GlobalsVariables();
    private static final Random RANDOM = new Random();

    private static final DecimalFormat RESULT_FORMAT;

    static {
        DecimalFormatSymbols symbols = DecimalFormatSymbols.getInstance(Locale.ROOT);
        RESULT_FORMAT = new DecimalFormat("0.###############", symbols);
    }

    public static void main(String[] args) {
        runCalculator();
    }

    private static void runCalculator() {
        boolean exitRequested = false;

        try (Scanner scanner = new Scanner(System.in)) {
            while (!exitRequested) {
                showMenu();
                String option = scanner.nextLine();

                switch (option) {
                    case "1":
                        processBinaryOperation(scanner, "+", (x, y) -> x + y);
                        break;
                    case "2":
                        processBinaryOperation(scanner, "-", (x, y) -> x - y);
                        break;
                    case "3":
                        processBinaryOperation(scanner, "*", (x, y) -> x * y);
                        break;
                    case "4":
                        processDivision(scanner);
                        break;
                    case "5":
                        processBinaryOperation(scanner, "^", Math::pow);
                        break;
                    case "6":
                        processBinaryOperation(scanner, "%", (x, y) -> x % y);
                        break;
                    case "7":
                        processSqrt(scanner);
                        break;
                    case "8":
                        showHistory();
                        break;
                    case "0":
                        exitRequested = true;
                        break;
                    default:
                        LOGGER.info("Invalid option. Please try again.");
                        break;
                }
            }
        }
    }

    private static void showMenu() {
        LOGGER.info("Calculadora arreglada");
        LOGGER.info("1) add  2) sub  3) mul  4) div  5) pow  6) mod  7) sqrt  8) hist  0) exit");
        LOGGER.info("opt: ");
    }

    // Estructura auxiliar para devolver a, b, x, y (equivalente a 'out' de C#)
    private static class Operands {
        String a;
        String b;
        double x;
        double y;
    }

    private static Operands tryReadTwoOperands(Scanner scanner) {
        Operands operands = new Operands();

        operands.a = getNumericInput(scanner, "a: ");
        operands.b = getNumericInput(scanner, "b: ");

        try {
            operands.x = Double.parseDouble(operands.a.trim());
            operands.y = Double.parseDouble(operands.b.trim());
        } catch (NumberFormatException e) {
            LOGGER.info("Invalid numeric input.");
            operands.y = 0;
            return null;
        }

        return operands;
    }

    @FunctionalInterface
    private interface DoubleBinaryOp {
        double apply(double x, double y);
    }

    private static void processBinaryOperation(Scanner scanner, String op, DoubleBinaryOp operation) {
        Operands operands = tryReadTwoOperands(scanner);
        if (operands == null) {
            return;
        }

        double result = operation.apply(operands.x, operands.y);
        saveAndPrint(operands.a, operands.b, op, result);
    }

    private static void processDivision(Scanner scanner) {
        Operands operands = tryReadTwoOperands(scanner);
        if (operands == null) {
            return;
        }

        if (Math.abs(operands.y) < 1e-8) {
            LOGGER.info("Error: Division by zero.");
            return;
        }

        double result = operands.x / operands.y;
        saveAndPrint(operands.a, operands.b, "/", result);
    }

    private static void processSqrt(Scanner scanner) {
        String a = getNumericInput(scanner, "a: ");

        double x;
        try {
            x = Double.parseDouble(a.trim());
        } catch (NumberFormatException e) {
            LOGGER.info("Invalid numeric input.");
            return;
        }

        if (x < 0) {
            LOGGER.info("Error: Cannot compute square root of negative number.");
            return;
        }

        double result = Math.sqrt(x);
        saveAndPrint(a, "0", "sqrt", result);
    }

    private static void showHistory() {
        for (String item : globals.getHistorial()) {
            LOGGER.info(item);
        }

        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOGGER.info("Thread interrupted while showing history: " + e.getMessage());
        }
    }

    private static void saveAndPrint(String a, String b, String op, double res) {
        saveOperation(a, b, op, res);
        LOGGER.log(Level.INFO, "= {0}", RESULT_FORMAT.format(res));
        globals.incrementCounter();

        try {
            Thread.sleep(RANDOM.nextInt(2));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOGGER.info("Thread interrupted after operation: " + e.getMessage());
        }
    }

    private static String getNumericInput(Scanner scanner, String prompt) {
        LOGGER.info(prompt);
        return scanner.nextLine();
    }

    private static void saveOperation(String a, String b, String op, double res) {
        try {
            String formattedResult = RESULT_FORMAT.format(res);
            String line = a + "|" + b + "|" + op + "|" + formattedResult;
            globals.getHistorial().add(line);
            globals.setMisc(line);

            try (FileWriter fw = new FileWriter("history.txt", true)) {
                fw.write(line + System.lineSeparator());
            }
        } catch (IOException e) {
            LOGGER.info("Could not write history.txt: " + e.getMessage());
        }
    }
}
