package operacionesvector;


import java.util.ArrayList;
import java.util.List;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
public class VectorNumeros {

    List numeros = new ArrayList();
    
    public int getLongitud() {
        return numeros.size();
    }
    
    public void agregar(int numero) {
        numeros.add(numero);
    }

    public void mostrar(JTable tbl) {
        String[][] datos = new String[numeros.size()][1];
        for (int i = 0; i < numeros.size(); i++) {
            datos[i][0] = String.valueOf(numeros.get(i));
        }
        DefaultTableModel dtm = new DefaultTableModel(datos, VectorNumeros.encabezados);
        tbl.setModel(dtm);
    }

    public int sumarNoRecursivo() {
        int suma = 0;
        for (int i = 0; i < numeros.size(); i++) {
            suma += (int) numeros.get(i);
        }
        return suma;
    }

    public int sumarRecursivo(int n) {
        if (n == 0) {
            return (int) numeros.get(n);
        } else {
            return sumarRecursivo(n - 1) + (int) numeros.get(n);
        }
    }

    public static String[] encabezados = new String[]{"Número"};
}
