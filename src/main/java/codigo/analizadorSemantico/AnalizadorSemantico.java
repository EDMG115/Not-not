package codigo.analizadorSemantico;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import codigo.TablaSimbolos;
import codigo.errores.GestorErrores;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

public class AnalizadorSemantico {

    public static List<Produccion> producciones = new ArrayList<>();

    public TablaSimbolos tablaGlobal = new TablaSimbolos();
    public AccionesSemanticas acciones = new AccionesSemanticas(tablaGlobal);

    public void setGestor(GestorErrores gestor) {
        acciones.setGestor(gestor);
    }

    // ── Ámbitos de métodos ────────────────────────────────────────────────────
    public void entrarAmbito() {
        tablaGlobal.entrarBloque();
    }

    public void salirAmbito() {
        tablaGlobal.salirBloque();
    }

    public boolean ramaActiva() {
    if (pilaCondicionRama.isEmpty()) return true; // fuera de condicional: siempre activa
    return pilaCondicionRama.peek();
}

    // ── Ámbitos de ramas condicionales ───────────────────────────────────────
    // Cada D (DONDE … SINO) tiene su propia entrada en la pila para saber si
    // alguna rama ya fue tomada (evita que ENCASO/SINO ejecuten cuando no tocan).
    private final Deque<Boolean> pilaAlgunaRamaActiva = new ArrayDeque<>();
    private final Deque<Boolean> pilaCondicionRama = new ArrayDeque<>();

    /** Llamado cuando el parser desplaza el token DONDE: inicia un nuevo D. */
    public void iniciarCondicional() {
        pilaAlgunaRamaActiva.push(false);
    }

    /** Llamado cuando { abre una rama DONDE/ENCASO con condición `cond`. */
    public void iniciarRamificacion(boolean cond) {
        boolean yaActiva = !pilaAlgunaRamaActiva.isEmpty() && pilaAlgunaRamaActiva.peek();
        boolean activa = !yaActiva && cond;
        pilaCondicionRama.push(activa);
        if (activa && !pilaAlgunaRamaActiva.isEmpty()) {
            pilaAlgunaRamaActiva.pop();
            pilaAlgunaRamaActiva.push(true);
        }
        tablaGlobal.entrarBloque();
    }

    /** Llamado cuando { abre la rama SINO. */
    public void iniciarRamificacionSino() {
        boolean yaActiva = !pilaAlgunaRamaActiva.isEmpty() && pilaAlgunaRamaActiva.peek();
        boolean activa = !yaActiva;
        pilaCondicionRama.push(activa);
        if (activa && !pilaAlgunaRamaActiva.isEmpty()) {
            pilaAlgunaRamaActiva.pop();
            pilaAlgunaRamaActiva.push(true);
        }
        tablaGlobal.entrarBloque();
    }

    /** Llamado cuando } cierra una rama condicional. */
    public void cerrarRamificacion() {
        boolean activa = !pilaCondicionRama.isEmpty() && pilaCondicionRama.pop();
        if (activa) {
            tablaGlobal.fusionarEnPadre(); // variables de la rama → scope padre
        } else {
            tablaGlobal.salirBloque(); // rama descartada
        }
    }

    /** Llamado cuando D queda completamente reducido. */
    public void finalizarCondicional() {
        if (!pilaAlgunaRamaActiva.isEmpty())
            pilaAlgunaRamaActiva.pop();
    }

    public AnalizadorSemantico() {

        try {
            ObjectMapper mapper = new ObjectMapper();
            Map<String, List<List<String>>> gramatica = mapper.readValue(
                    abrirGramatica(),
                    new TypeReference<LinkedHashMap<String, List<List<String>>>>() {
                    });

            int contadorAccion = 0;
            for (Map.Entry<String, List<List<String>>> entry : gramatica.entrySet()) {
                String izquierda = entry.getKey();
                for (List<String> produccionDerecha : entry.getValue()) {
                    List<String> derecha = new ArrayList<>(produccionDerecha);
                    // Limpiar épsilon
                    if (derecha.size() == 1 && (derecha.get(0).equals("Ɛ")
                            || derecha.get(0).equals("?")
                            || derecha.get(0).equals("\u0190")
                            || derecha.get(0).equals("ε"))) {
                        derecha.clear();
                    }
                    producciones.add(new Produccion(izquierda, derecha, contadorAccion++));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        for (int i = 0; i < producciones.size(); i++) {
            System.out
                    .println(i + ": " + producciones.get(i).getIzquierda() + " → " + producciones.get(i).getDerecha());
        }
        acciones.setSemantico(this);
    }

    private InputStream abrirGramatica() throws IOException {
        InputStream enClasspath = AnalizadorSemantico.class.getResourceAsStream("Gramatica.json");
        if (enClasspath != null) {
            return enClasspath;
        }
        File enProyecto = new File("src/main/java/codigo/analizadorSemantico/Gramatica.json");
        if (enProyecto.isFile()) {
            return new FileInputStream(enProyecto);
        }
        throw new IOException("No se encontró Gramatica.json");
    }

    public Produccion getProduccion(int numProduccion) {
        return producciones.get(numProduccion);
    }

    public Atributos ejecutarAccion(int num, Atributos[] hijos) {
        switch (num) {
            case 0: // S -> INICIO { A } FIN
                return acciones.evaluarS(hijos[2]);

            case 1: { // A -> INCLUYE { I } C
                Atributos nodoA = new Atributos();
                nodoA.TS = tablaGlobal;
                return acciones.evaluarA_Incluye(nodoA, hijos[2], hijos[4]);
            }

            case 2: { // A -> C
                Atributos nodoA2 = new Atributos();
                nodoA2.TS = tablaGlobal;
                return acciones.evaluarA_C(nodoA2, hijos[0]);
            }

            case 3: // I -> cad , I
                return acciones.evaluarI_CadComaI(hijos[0], hijos[2]);

            case 4: // I -> cad
                return acciones.evaluarI_Cad(hijos[0]);

            case 5: // C -> N C
                return acciones.evaluarC_NC(hijos[0], hijos[1]);

            case 6: // C -> ε
                return acciones.evaluarC_Vacio();

            case 7: // N -> V
                return acciones.evaluarN(hijos[0]);

            case 8: // N -> M
                return acciones.evaluarN(hijos[0]);

            case 9: // N -> Y
                return acciones.evaluarN(hijos[0]);

            case 10: // V -> K : E ;
                return acciones.evaluarV_Declaracion(hijos[0], hijos[2]);

            case 11: // E -> P
                return acciones.evaluarE_P(hijos[0]);

            case 12: // P -> P OR Q
                return acciones.evaluarP_OR(hijos[0], hijos[2]);

            case 13: // P -> Q
                return acciones.evaluarP_Q(hijos[0]);

            case 14: // Q -> Q AND B
                return acciones.evaluarQ_AND(hijos[0], hijos[2]);

            case 15: // Q -> B
                return acciones.evaluarQ_B(hijos[0]);

            case 16: // B -> NOT B
                return acciones.evaluarB_NOT(hijos[1]);

            case 17: // B -> R H
                return acciones.evaluarB_RH(hijos[0], hijos[1]);

            case 18: // B -> [ P ]
                return acciones.evaluarB_Parentesis(hijos[1]);

            case 19: // H -> G R
                return acciones.evaluarH_GR(hijos[0], hijos[1]);

            case 20: // H -> ε
                return acciones.evaluarH_Vacio();

            case 21:
                return acciones.evaluarG("<");
            case 22:
                return acciones.evaluarG(">");
            case 23:
                return acciones.evaluarG("<=");
            case 24:
                return acciones.evaluarG(">=");
            case 25:
                return acciones.evaluarG("=");

            case 26: // R -> R + T
                return acciones.evaluarR_Suma(hijos[0], hijos[2]);

            case 27: // R -> R - T
                return acciones.evaluarR_Resta(hijos[0], hijos[2]);

            case 28: // R -> T
                return acciones.evaluarR_T(hijos[0]);

            case 29: // T -> T * F
                return acciones.evaluarT_Mul(hijos[0], hijos[2]);

            case 30: // T -> T / F
                return acciones.evaluarT_Div(hijos[0], hijos[2]);

            case 31: // T -> F
                return acciones.evaluarT_F(hijos[0]);

            case 32: // F -> K O
                return acciones.evaluarF_KO(hijos[0], hijos[1]);

            case 33: // F -> num
                return acciones.evaluarF_Num(hijos[0]);

            case 34: // F -> cad
                return acciones.evaluarF_Cad(hijos[0]);

            case 35: // F -> bool ← NUEVA
                return acciones.evaluarF_Bool(hijos[0]);

            case 36: // F -> null ← NUEVA
                return acciones.evaluarF_Null(hijos[0]);

            case 37: // F -> ( E )
                return acciones.evaluarF_Parentesis(hijos[1]);

            case 38: // O -> ( Z )
                return acciones.evaluarO_Call(hijos[1]);

            case 39: // O -> ε
                return acciones.evaluarO_Vacio();

            case 40: // Z -> E W
                return acciones.evaluarZ_E_W(hijos[0], hijos[1]);

            case 41: // Z -> ε
                return acciones.evaluarZ_Vacio();

            case 42: // W -> , E W
                return acciones.evaluarW_Lista(hijos[1], hijos[2]);

            case 43: // W -> ε
                return acciones.evaluarW_Vacio();

            case 44: // Y -> K ( Z ) ;
                return acciones.evaluarY_Llamada(hijos[0], hijos[2]);

            case 45: // M -> K ( Z ) { J SEND X }
                // hijos[0]=K hijos[2]=Z hijos[5]=J hijos[7]=X
                return acciones.evaluarM_Metodo(hijos[0], hijos[2], hijos[5], hijos[7]);

            case 46: // J -> N J
                return acciones.evaluarJ_Rec_N(hijos[0], hijos[1]);

            case 47: // J -> D J ← NUEVA
                return acciones.evaluarJ_Rec_D(hijos[0], hijos[1]);

            case 48: // J -> ε
                return acciones.evaluarJ_Vacio();

            case 49: { // D -> DONDE [ P ] { J } U SINO { J }
                // hijos[2]=P hijos[5]=J1 hijos[7]=U hijos[10]=J2
                finalizarCondicional(); 
                return acciones.evaluarD_Condicional(hijos[2], hijos[5], hijos[7], hijos[10]);
            }

            case 50: // U -> ENCASO [ P ] { J } U
                // hijos[2]=P hijos[5]=J hijos[7]=U1
                return acciones.evaluarU_Encaso(hijos[2], hijos[5], hijos[7]);

            case 51: // U -> ε
                return acciones.evaluarU_Vacio();

            case 52: // K -> id
                return acciones.evaluarK(hijos[0]);

            case 53: // X -> E ; ← NUEVA
                return acciones.evaluarX_Retorno(hijos[0]);

            default:
                return new Atributos();
        }
    }

    public static class Produccion {
        String izquierda;
        List<String> derecha;
        int accion;

        public Produccion(String izquierda, List<String> derecha, int accion) {
            this.izquierda = izquierda;
            this.derecha = derecha;
            this.accion = accion;
        }

        public String getIzquierda() {
            return this.izquierda;
        }

        public List<String> getDerecha() {
            return this.derecha;
        }

        public int getAccion() {
            return this.accion;
        }

        @Override
        public String toString() {
            return izquierda + " -> " + derecha + " { accion(" + accion + ") }";
        }
    }
}
