package calculadoraexpresiones;

import java.util.List;

public class ArbolBinario {

    Nodo raiz;

    public Nodo getRaiz() {
        return raiz;
    }

    public void setRaiz(Nodo raiz) {
        this.raiz = raiz;
    }

    public ArbolBinario() {
        raiz = null;
    }

    public ArbolBinario(Nodo n) {
        raiz = n;
    }

    public String mostarInorden(Nodo n) {
        if (n != null) {
            return mostarInorden(n.izquierdo) + " "
                    + n.getValor() + " "
                    + mostarInorden(n.derecho);
        }
        return "";
    }

    public String mostarPreorden(Nodo n) {
        if (n != null) {
            return n.getValor() + " "
                    + mostarPreorden(n.izquierdo) + " "
                    + mostarPreorden(n.derecho);
        }
        return "";
    }

    public String mostarPostorden(Nodo n) {
        if (n != null) {
            return mostarPostorden(n.izquierdo) + " "
                    + mostarPostorden(n.derecho) + " "
                    + n.getValor();
        }
        return "";
    }

    private List<String> variables;
    private List<Double> valores;

    public double ejecutar(List<String> variables, List<Double> valores) {
        this.variables = variables;
        this.valores = valores;
        return ejecutarNodo(raiz);
    }

    private double ejecutarNodo(Nodo n) {
        if (n.izquierdo == null && n.derecho == null) {
            return getValorNodo(n);
        } else {
            double operando1 = ejecutarNodo(n.izquierdo);
            double operando2 = ejecutarNodo(n.derecho);
            switch (n.getValor()) {
                case "+":
                    return operando1 + operando2;
                case "-":
                    return operando1 - operando2;
                case "*":
                    return operando1 * operando2;
                case "/":
                    return operando2 != 0 ? operando1 / operando2 : 0;
                case "%":
                    return operando2 != 0 ? operando1 % operando2 : 0;
                case "^":
                    return Math.pow(operando1, operando2);
            }
        }
        return 0;
    }

    private double getValorNodo(Nodo n) {
        return n.getTipo() == TipoOperando.CONSTANTE ? n.getValorNumerico() : getValorVariable(n.getValor());
    }

    private double getValorVariable(String variable) {
        double valor = 0;
        if (this.variables.size() > 0) {
            int p = this.variables.indexOf(variable);
            if (p >= 0 && p < valores.size()) {
                valor = this.valores.get(p);
            }
        }
        return valor;
    }
}
