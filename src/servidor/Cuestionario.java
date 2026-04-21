package servidor;

public class Cuestionario {

    private String pregunta;
    private String opA;
    private String opB;
    private String opC;
    private String opD;
    private char correcta;

    public Cuestionario(String pregunta, String opA, String opB, String opC, String opD, char correcta) {
        this.pregunta = pregunta;
        this.opA = opA;
        this.opB = opB;
        this.opC = opC;
        this.opD = opD;
        this.correcta = correcta;
    }

    public String getPregunta() {
        return pregunta;
    }

    public String getOpA() {
        return opA;
    }

    public String getOpB() {
        return opB;
    }

    public String getOpC() {
        return opC;
    }

    public String getOpD() {
        return opD;
    }

    public char getCorrecta() {
        return correcta;
    }
}