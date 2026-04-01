package calculadoraexpresiones;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class Postfijo {

    private static String expresionInfijo;
    private static String expresionPostfijo;
    private static String mensajeError;
    
    public static String getMensajeError() {
        return mensajeError;
    }
    
    public static void setExpresionInfijo(String expresionInfijo) {
        Postfijo.expresionInfijo = expresionInfijo;
    }

    public static String getExpresionPostfijo() {
        expresionInfijo = expresionInfijo.replace(" ", "");
        Stack pila = new Stack();
        expresionPostfijo = "";
        boolean error = false;
        mensajeError = "";

        int noOperador = 0;  // 0: no es operador, 1: es parentesis (, 2: es parentesis ), 3: es operando
        int parentesis = 0;

        int i = 0;
        while (i < expresionInfijo.length() && !error) {
            String caracter = expresionInfijo.substring(i, i + 1);

            if (caracter.equals("(")) {
                noOperador = 1;
                pila.push(caracter);
                parentesis++;
            } else if (caracter.equals(")")) {
                noOperador = 2;
                if (parentesis == 0) {
                    error = true;
                    mensajeError = "Hace falta paréntesis izquierdo";
                } else {
                    parentesis--;
                    caracter = (String) pila.peek();
                    while (!pila.empty() && !caracter.equals("(")) {
                        expresionPostfijo = expresionPostfijo + " " + pila.pop();
                        caracter = (String) pila.peek();
                    }
                    pila.pop();
                }
            } else if (esOperador(caracter)) {
                if (noOperador < 2) {
                    error = true;
                    mensajeError = "Hace falta operando antes de " + caracter;
                } else {
                    noOperador = 0;
                    expresionPostfijo = expresionPostfijo + " ";
                    while (!pila.empty() && esPredecesor((String) pila.peek(), caracter)) {
                        expresionPostfijo = expresionPostfijo + (String) pila.pop();
                    }
                    pila.push(caracter);
                }
            } else if (esLetra(caracter) || esDigito(caracter)) {
                noOperador = 3;
                expresionPostfijo = expresionPostfijo + caracter;
            } else {
                error = true;
                mensajeError = "el caracter '" + caracter + "' no válido";
            }
            i++;
        }

        //verificar errores después del recorrido
        if (parentesis > 0) {
            mensajeError = "Error convirtiendo: Hace falta parentesis derecho";
            expresionPostfijo = "";
        } else if (error && !mensajeError.equals("")) {
            mensajeError = "Error convirtiendo:" + mensajeError;
            expresionPostfijo = "";
        } else if (i == 0 || noOperador == 0) {
            mensajeError = "Error convirtiendo: No hay expresión o falta operando";
            expresionPostfijo = "";
        } else {
            //Terminar de construir la expresión POSTFIJO
            expresionPostfijo = expresionPostfijo + " ";
            while (!pila.empty()) {
                expresionPostfijo = expresionPostfijo + (String) pila.pop();
            }
        }
        return expresionPostfijo;
    }

    public static List<String> getVariables() {
        List<String> variables = new ArrayList<>();
        mensajeError = "";

        boolean error = false;
        int tipoOperando = 0; //0: no es operando, 1: es variable, 2: es constante numerica
        int i = 0;
        String texto = "";

        //Recorrer cada uno de los caracteres
        while (i < expresionPostfijo.length() && !error) {
            String caracter = expresionPostfijo.substring(i, i + 1);

            if (esLetra(caracter) && tipoOperando == 2) {
                error = true;
                mensajeError = "Las constantes numericas solo puede contener digitos";
            } else if ((esLetra(caracter) && tipoOperando < 2)
                    || (esDigito(caracter) && tipoOperando == 1)) {
                tipoOperando = 1;
                texto += caracter;
            } else if (esDigito(caracter) && tipoOperando != 1) {
                tipoOperando = 2;
                texto += caracter;
            } else if (caracter.equals(" ") && tipoOperando == 1) {
                //no permitir variables repetidas
                if (!variables.contains(texto)) {
                    variables.add(texto);
                }
                texto = "";
                tipoOperando = 0;
            } else if (caracter.equals(" ") && tipoOperando == 2) {
                texto = "";
                tipoOperando = 0;
            }
            i++;
        }
        if (!error) {
            return variables;
        } else {
            mensajeError = "Error obteniendo variables:" + mensajeError;
            return null;
        }
    }

    public static void mostrarVariables(JTable tbl) {
        List<String> variables = Postfijo.getVariables();
        String[][] datos = null;

        if (variables != null) {
            datos = new String[variables.size()][encabezados.length];
            for (int i = 0; i < variables.size(); i++) {
                datos[i][0] = variables.get(i);
            }
        }

        DefaultTableModel dtm = new DefaultTableModel(datos, Postfijo.encabezados);
        tbl.setModel(dtm);
    }

    public static ArbolBinario getArbol() {
        Stack pila=new Stack();
        int i = 0;
        String texto = "";
        boolean error = false;
        TipoOperando tipo=TipoOperando.NINGUNO;

        //Recorrer cada uno de los caracteres
        while (i < expresionPostfijo.length() && !error) {
            String caracter = expresionPostfijo.substring(i, i + 1);
            if(esLetra(caracter) && tipo==TipoOperando.CONSTANTE){
                error=true;
                mensajeError="Una constante numérica no puede contener letras";
            }
            else if((esLetra(caracter) && tipo!=TipoOperando.CONSTANTE)||
                    (esDigito(caracter) && tipo==TipoOperando.VARIABLE)){
                tipo=TipoOperando.VARIABLE;
                texto+=caracter;
            }
            else if(esDigito(caracter)&& tipo!=TipoOperando.VARIABLE){
                tipo=TipoOperando.CONSTANTE;
                texto+=caracter;
            }
            else if(caracter.equals(" ") && tipo!=TipoOperando.NINGUNO){
                Nodo nOperando=new Nodo(texto, tipo);
                pila.push(nOperando);
                texto="";
                tipo = TipoOperando.NINGUNO;
            }
            else {
                caracter = expresionPostfijo.substring(i, i + 1);
                if (esOperador(caracter)){
                    Nodo nOperador = new Nodo(caracter, TipoOperando.NINGUNO);
                    Nodo nDerecho = (Nodo) pila.pop();
                    Nodo nIzquierdo = (Nodo) pila.pop();
                    nOperador.izquierdo = nIzquierdo;
                    nOperador.derecho = nDerecho;
                    pila.push(nOperador);
                }
            }
            i++;
        }

        return !error ? new ArbolBinario((Nodo)pila.pop()) : null;
    }

    public static String[] encabezados = new String[]{"Variable", "Valor"};

    public static boolean esLetra(String caracter) {
        return (caracter.compareTo("A") >= 0 && caracter.compareTo("Z") <= 0)
                || (caracter.compareTo("a") >= 0 && caracter.compareTo("z") <= 0);
    }

    public static boolean esDigito(String caracter) {
        return caracter.compareTo("0") >= 0 && caracter.compareTo("9") <= 0;
    }

    public static boolean esOperador(String caracter) {
        String caracteres = "+-*/%^";
        return caracteres.contains(caracter);
    }

    public static boolean esPredecesor(String operador1, String operador2) {
        boolean p = false;
        if (operador1.equals("^")) {
            p = true;
        } else if (operador1.equals("%")) {
            if (!operador2.equals("^")) {
                p = true;
            }
        } else if (operador1.equals("/") || operador1.equals("*")) {
            if (!operador2.equals("^") && !operador1.equals("%")) {
                p = true;
            }
        } else if (operador1.equals("-") || operador1.equals("+")) {
            if (operador2.equals("-") || operador2.equals("+")) {
                p = true;
            }
        }
        return p;
    }
}
