package servidor;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDateTime;

public class Guardador {

    public static void guardarCalc(double a, String op, double b, double r) {
        try (PrintWriter pw = new PrintWriter(new FileWriter("calc.txt", true))) {
            pw.println(LocalDateTime.now() + " -> " + a + " " + op + " " + b + " = " + r);
        } catch (Exception e) {}
    }

    public static void guardarQuiz(String data) {
        try (PrintWriter pw = new PrintWriter(new FileWriter("quiz.txt", true))) {
            pw.println(LocalDateTime.now() + " -> " + data);
        } catch (Exception e) {}
    }
}