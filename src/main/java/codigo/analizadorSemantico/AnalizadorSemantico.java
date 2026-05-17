package codigo.analizadorSemantico;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import codigo.TablaSimbolos;

import java.io.File;
import java.util.*;

public class AnalizadorSemantico {

    public static List<Produccion> producciones = new ArrayList<>();
    // Instancia global que reemplaza la necesidad de heredar C.TS hacia N.TS
    public TablaSimbolos tablaGlobal = new TablaSimbolos();
    // Lista para mensajes
    public List<String> mensajes = new ArrayList<>();

    public AnalizadorSemantico() {
        try {
            ObjectMapper mapper = new ObjectMapper();
            Map<String, List<List<String>>> gramatica = mapper.readValue(
                    new File("src/main/java/codigo/analizadorSemantico/Gramatica.json"),
                    new TypeReference<LinkedHashMap<String, List<List<String>>>>() {
            });
//haciendo que si jalen los epsilos y se detecten, o que si se carguen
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
            System.out.println(i + ": " + producciones.get(i).getIzquierda() + " → " + producciones.get(i).getDerecha());
        }

    }

    // Método que reporta mensajes
    private void reportar(String msg) {
        mensajes.add(msg);
        System.out.println(msg);
    }

    public Produccion getProduccion(int numProduccion) {
        return producciones.get(numProduccion);
    }

    // ==========================================
    // Switch de acciones
    // ==========================================
    public Atributos ejecutarAccion(int num, Atributos[] hijos) {
        switch (num) {
            case 0: // S -> INICIO { A } FIN
                return evaluarS(hijos[2]);

            case 1: // A -> INCLUYE { I } C
                Atributos nodoA = new Atributos();
                nodoA.TS = tablaGlobal;
                return evaluarA_Incluye(nodoA, hijos[2], hijos[4]);

            case 2: // A -> C
                Atributos nodoA2 = new Atributos();
                nodoA2.TS = tablaGlobal;
                return evaluarA_C(nodoA2, hijos[0]);

            case 3: // I -> cad , I
                return evaluarI_CadComaI(hijos[0], hijos[2]);

            case 4: // I -> cad
                return evaluarI_Cad(hijos[0]);

            case 5: // C -> N C
                return evaluarC_NC(hijos[0], hijos[1]);

            case 6: // C -> ε
                return evaluarC_Vacio();

            case 7: // N -> V
                return evaluarN(hijos[0]);

            case 8: // N -> M
                return evaluarN(hijos[0]);

            case 9: // N -> Y
                return evaluarN(hijos[0]);

            case 10: // V -> K : E ;
                return evaluarV_Declaracion(hijos[0], hijos[2]);

            case 11: // E -> P
                return evaluarE_P(hijos[0]);

            case 12: // P -> P OR Q
                return evaluarP_OR(hijos[0], hijos[2]);

            case 13: // P -> Q
                return evaluarP_Q(hijos[0]);

            case 14: // Q -> Q AND B
                return evaluarQ_AND(hijos[0], hijos[2]);

            case 15: // Q -> B
                return evaluarQ_B(hijos[0]);

            case 16: // B -> NOT B
                return evaluarB_NOT(hijos[1]);

            case 17: // B -> R H
                return evaluarB_RH(hijos[0], hijos[1]);

            case 18: // B -> [ P ]
                return evaluarB_Parentesis(hijos[1]);

            case 19: // H -> G R
                return evaluarH_GR(hijos[0], hijos[1]);

            case 20: // H -> ε
                return evaluarH_Vacio();

            case 21:
                return evaluarG("<");
            case 22:
                return evaluarG(">");
            case 23:
                return evaluarG("<=");
            case 24:
                return evaluarG(">=");
            case 25:
                return evaluarG("=");

            case 26:
                return evaluarR_Suma(hijos[0], hijos[2]);
            case 27:
                return evaluarR_Resta(hijos[0], hijos[2]);
            case 28:
                return evaluarR_T(hijos[0]);

            case 29:
                return evaluarT_Mul(hijos[0], hijos[2]);
            case 30:
                return evaluarT_Div(hijos[0], hijos[2]);
            case 31:
                return evaluarT_F(hijos[0]);

            case 32:
                return evaluarF_KO(hijos[0], hijos[1]);
            case 33:
                return evaluarF_Num(hijos[0]);
            case 34:
                return evaluarF_Cad(hijos[0]);
            case 35:
                return evaluarF_Parentesis(hijos[1]);

            case 36:
                return evaluarO_Call(hijos[1]);
            case 37:
                return evaluarO_Vacio();

            case 38:
                return evaluarZ_E_W(hijos[0], hijos[1]);
            case 39:
                return evaluarZ_vacio();

            case 40:
                return evaluarW_lista(hijos[1], hijos[2]);
            case 41:
                return evaluarW_vacio();

            case 42: // Y -> K ( Z ) ;
                return evaluarY_llamada(hijos[0], hijos[2]);

            case 43: // M -> K ( Z ) { J D }
                return evaluarM_metodo(hijos[0], hijos[2], hijos[5], hijos[6]);

            case 44: // J -> N J
                return evaluarJ_rec(hijos[0], hijos[1]);

            case 45: // J -> ε
                return evaluarJ_vacio();

            case 46: // D -> DONDE [ P ] { J } U SINO { J }
                return evaluarD_condicional(hijos[2], hijos[5], hijos[7], hijos[10]);

            case 47: // U -> ENCASO [ P ] { J } U
                return evaluarU_encaso(hijos[2], hijos[5], hijos[7]);

            case 48: // U -> ε
                return evaluarU_vacio();

            case 49: // K -> id
                Atributos nodoK = new Atributos();
                nodoK.valor = hijos[0].valor;
                nodoK.linea = hijos[0].linea;
                nodoK.columna = hijos[0].columna;
                return nodoK;

            default:
                return new Atributos();
        }
    }

    public Atributos evaluarS(Atributos nodoA) {
        Atributos nodoS = new Atributos();
        nodoA.TS = new TablaSimbolos();
        nodoS.tipo = nodoA.tipo;
        return nodoS;
    }

    public Atributos evaluarA_Incluye(Atributos nodoA_heredado, Atributos nodoI, Atributos nodoC) {
        Atributos nodoA_sintetizado = new Atributos();
        nodoC.TS = nodoA_heredado.TS;
        cargarArchivosEnTabla(nodoC.TS, nodoI.lista);
        nodoA_sintetizado.tipo = nodoC.tipo;
        return nodoA_sintetizado;
    }

    public Atributos evaluarA_C(Atributos nodoA_heredado, Atributos nodoC) {
        Atributos nodoA_sintetizado = new Atributos();
        nodoC.TS = nodoA_heredado.TS;
        nodoA_sintetizado.tipo = nodoC.tipo;
        return nodoA_sintetizado;
    }

    private void cargarArchivosEnTabla(TablaSimbolos ts, List<String> archivos) {
        if (archivos != null) {
            for (String archivo : archivos) {
                System.out.println("Cargando símbolos de la librería/archivo: " + archivo);
                // Aquí deberías analizar el archivo incluido y añadir sus variables/métodos a 'ts'.
            }
        }
    }

    public Atributos evaluarI_CadComaI(Atributos nodoCad, Atributos nodoI) {
        Atributos padre = new Atributos();
        padre.lista = new ArrayList<>();
        padre.lista.add(nodoCad.valor);
        if (nodoI.lista != null) {
            padre.lista.addAll(nodoI.lista);
        }
        return padre;
    }

    public Atributos evaluarI_Cad(Atributos nodoCad) {
        Atributos padre = new Atributos();
        padre.lista = new ArrayList<>();
        padre.lista.add(nodoCad.valor);
        return padre;
    }

    public Atributos evaluarC_NC(Atributos nodoN, Atributos nodoC1) {
        Atributos padre = new Atributos();
        if ("error".equals(nodoN.tipo)) {
            padre.tipo = "error";
        } else {
            padre.tipo = nodoC1.tipo;
        }
        return padre;
    }

    public Atributos evaluarC_Vacio() {
        Atributos padre = new Atributos();
        padre.tipo = "ok";
        return padre;
    }

    public Atributos evaluarN(Atributos hijo) {
        Atributos padre = new Atributos();
        padre.TS = hijo.TS;
        padre.tipo = hijo.tipo;
        return padre;
    }

    public Atributos evaluarV_Declaracion(Atributos nodoK, Atributos nodoE) {
        Atributos padre = new Atributos();
        TablaSimbolos ts = (nodoK.TS != null) ? nodoK.TS : tablaGlobal;

        String id = nodoK.valor;
        TablaSimbolos.Simbolo existente = ts.buscar(id);

        if (existente != null) {
            // Ya existe — es reasignación, verificar compatibilidad de tipos
            if (!existente.tipo.equals(nodoE.tipo)) {
                reportar("❌ Error línea " + nodoK.linea + ": Tipo incompatible en reasignación de '" + id + "'.");
                padre.tipo = "error";
                return padre;
            }
            ts.actualizarValor(id, nodoE.valor);
            reportar("✅ Reasignación línea " + nodoK.linea + ": " + id + " : " + nodoE.tipo + ";");
            padre.tipo = nodoE.tipo;
        } else {
            // No existe — es declaración nueva
            ts.insertar(id, nodoE.tipo, "variable", nodoK.linea, nodoK.columna);
            reportar("✅ Declaración línea " + nodoK.linea + ": " + id + " : " + nodoE.tipo + ";");
            padre.tipo = nodoE.tipo;
        }
        return padre;
    }

    public Atributos evaluarE_P(Atributos nodoP) {
        Atributos padre = new Atributos();
        padre.TS = nodoP.TS;
        padre.tipo = nodoP.tipo;
        return padre;
    }

    public Atributos evaluarP_OR(Atributos nodoP1, Atributos nodoQ) {
        Atributos padre = new Atributos();
        TablaSimbolos ts = (nodoP1.TS != null) ? nodoP1.TS : tablaGlobal;

        if ("bool".equals(nodoP1.tipo) && "bool".equals(nodoQ.tipo)) {
            padre.tipo = "bool";
        } else {
            // ERRORALBERTO
            padre.tipo = "error";
        }
        padre.TS = ts;
        return padre;
    }

    public Atributos evaluarP_Q(Atributos nodoQ) {
        Atributos padre = new Atributos();
        padre.linea = nodoQ.linea;
        padre.TS = nodoQ.TS;
        padre.tipo = nodoQ.tipo;
        return padre;
    }

    public Atributos evaluarQ_AND(Atributos nodoQ1, Atributos nodoB) {
        Atributos padre = new Atributos();
        TablaSimbolos ts = (nodoQ1.TS != null) ? nodoQ1.TS : tablaGlobal;

        if ("bool".equals(nodoQ1.tipo) && "bool".equals(nodoB.tipo)) {
            padre.tipo = "bool";
        } else {
            // ERRORALBERTO
            padre.tipo = "error";
        }
        padre.TS = ts;
        return padre;
    }

    public Atributos evaluarQ_B(Atributos nodoB) {
        Atributos padre = new Atributos();
        padre.linea = nodoB.linea;
        padre.TS = nodoB.TS;
        padre.tipo = nodoB.tipo;
        return padre;
    }

    public Atributos evaluarB_NOT(Atributos nodoB1) {
        Atributos padre = new Atributos();
        TablaSimbolos ts = (nodoB1.TS != null) ? nodoB1.TS : tablaGlobal;

        if ("bool".equals(nodoB1.tipo)) {
            padre.tipo = "bool";
        } else {
            // ERRORALBERTO
            padre.tipo = "error";
        }
        padre.TS = ts;
        return padre;
    }

    public Atributos evaluarB_Parentesis(Atributos nodoP) {
        Atributos padre = new Atributos();
        TablaSimbolos ts = (nodoP.TS != null) ? nodoP.TS : tablaGlobal;
        padre.tipo = nodoP.tipo;
        padre.TS = ts;
        return padre;
    }

    public Atributos evaluarB_RH(Atributos nodoR, Atributos nodoH) {
        Atributos padre = new Atributos();
        padre.linea = nodoR.linea;
        TablaSimbolos ts = (nodoR.TS != null) ? nodoR.TS : tablaGlobal;

        nodoH.tipo_izq = nodoR.tipo;
        nodoH.linea = nodoR.linea;
        nodoH = reevaluarH(nodoH);

        if (nodoH.tipo == null || nodoH.tipo.equals("ε")|| nodoH.tipo.isEmpty()) {
            padre.tipo = nodoR.tipo;
        } else {
            padre.tipo = nodoH.tipo;
        }

        padre.TS = ts;
        return padre;
    }

    public Atributos evaluarH_GR(Atributos nodoG, Atributos nodoR) {
        Atributos padre = new Atributos();
        TablaSimbolos ts = (nodoR.TS != null) ? nodoR.TS : tablaGlobal;
        padre.TS = ts;
        padre.op = nodoG.op;
        padre.tipoDer = nodoR.tipo;
        return padre;
    }

    public Atributos evaluarH_Vacio() {
        Atributos padre = new Atributos();
        padre.tipo = "ε";
        return padre;
    }

    public Atributos evaluarG(String operador) {
        Atributos nodo = new Atributos();
        nodo.op = operador;
        return nodo;
    }

    private Atributos reevaluarH(Atributos nodoH) {

        // DEBUG
        System.out.println("reevaluarH: tipo=" + nodoH.tipo + " tipo_izq=" + nodoH.tipo_izq + " tipoDer=" + nodoH.tipoDer + " op=" + nodoH.op);
        if ("ε".equals(nodoH.tipo) || "?".equals(nodoH.tipo)) {
            return nodoH;
        }
        String tipoIzq = nodoH.tipo_izq;
        String tipoDer = nodoH.tipoDer;
        String op = nodoH.op;

        if ("num".equals(tipoIzq) && "num".equals(tipoDer)) {
            nodoH.tipo = "bool";
        } else if ("cad".equals(tipoIzq) && "cad".equals(tipoDer) && "=".equals(op)) {
            nodoH.tipo = "bool";
        } else {
            // ERRORALBERTO
            nodoH.tipo = "error";
        }
        return nodoH;
    }

    public Atributos evaluarR_Suma(Atributos nodoR1, Atributos nodoT) {
        Atributos padre = new Atributos();
        TablaSimbolos ts = (nodoR1.TS != null) ? nodoR1.TS : tablaGlobal;

        if ("num".equals(nodoR1.tipo) && "num".equals(nodoT.tipo)) {
            padre.tipo = "num";
        } else if ("cad".equals(nodoR1.tipo) && "cad".equals(nodoT.tipo)) {
            padre.tipo = "cad";
        } else {
            reportar("Error línea " + nodoR1.linea + ": Tipos incompatibles en suma :(");
            padre.tipo = "error";
        }
        padre.TS = ts;
        return padre;
    }

    public Atributos evaluarR_Resta(Atributos nodoR1, Atributos nodoT) {
        Atributos padre = new Atributos();
        TablaSimbolos ts = (nodoR1.TS != null) ? nodoR1.TS : tablaGlobal;

        if ("num".equals(nodoR1.tipo) && "num".equals(nodoT.tipo)) {
            padre.tipo = "num";
        } else {
            // ERRORALBERTO
            padre.tipo = "error";
        }
        padre.TS = ts;
        return padre;
    }

    public Atributos evaluarR_T(Atributos nodoT) {
        Atributos padre = new Atributos();
        padre.linea = nodoT.linea;
        TablaSimbolos ts = (nodoT.TS != null) ? nodoT.TS : tablaGlobal;
        padre.tipo = nodoT.tipo;
        padre.TS = ts;
        return padre;
    }

    public Atributos evaluarT_Mul(Atributos nodoT1, Atributos nodoF) {
        Atributos padre = new Atributos();
        TablaSimbolos ts = (nodoT1.TS != null) ? nodoT1.TS : tablaGlobal;

        if ("num".equals(nodoT1.tipo) && "num".equals(nodoF.tipo)) {
            padre.tipo = "num";
        } else {
            // ERRORALBERTO
            padre.tipo = "error";
        }
        padre.TS = ts;
        return padre;
    }

    public Atributos evaluarT_Div(Atributos nodoT1, Atributos nodoF) {
        Atributos padre = new Atributos();
        TablaSimbolos ts = (nodoT1.TS != null) ? nodoT1.TS : tablaGlobal;

        if ("num".equals(nodoT1.tipo) && "num".equals(nodoF.tipo)) {
            padre.tipo = "num";
        } else {
            // ERRORALBERTO
            padre.tipo = "error";
        }
        padre.TS = ts;
        return padre;
    }

    public Atributos evaluarT_F(Atributos nodoF) {
        Atributos padre = new Atributos();
        padre.linea = nodoF.linea;
        TablaSimbolos ts = (nodoF.TS != null) ? nodoF.TS : tablaGlobal;
        padre.tipo = nodoF.tipo;
        padre.TS = ts;
        return padre;
    }

    public Atributos evaluarF_KO(Atributos nodoK, Atributos nodoO) {
        Atributos padre = new Atributos();
        padre.linea = nodoK.linea;
        TablaSimbolos ts = (nodoK.TS != null) ? nodoK.TS : tablaGlobal;

        String id = nodoK.valor;
        TablaSimbolos.Simbolo entry = ts.buscar(id);

        if (nodoO.tipo == null || nodoO.tipo.equals("ε")) {
            // Acceso a variable
            if (entry != null) {
                padre.tipo = entry.tipo;
            } else {
                // ERRORALBERTO
                padre.tipo = "error";
            }
        } else {
            // Llamada a función
            if (entry != null) {
                if (compatibles(entry.params, nodoO.lista)) {
                    padre.tipo = entry.ret_tipo != null ? entry.ret_tipo : "ok";
                } else {
                    // ERRORALBERTO
                    padre.tipo = "error";
                }
            } else {
                // ERRORALBERTO
                padre.tipo = "error";
            }
        }

        padre.TS = ts;
        return padre;
    }

    public Atributos evaluarF_Num(Atributos nodoNum) {
        Atributos padre = new Atributos();
        padre.tipo = "num";
        padre.TS = nodoNum.TS != null ? nodoNum.TS : tablaGlobal;
        return padre;
    }

    public Atributos evaluarF_Cad(Atributos nodoCad) {
        Atributos padre = new Atributos();
        padre.tipo = "cad";
        padre.TS = nodoCad.TS != null ? nodoCad.TS : tablaGlobal;
        return padre;
    }

    public Atributos evaluarF_Parentesis(Atributos nodoE) {
        Atributos padre = new Atributos();
        TablaSimbolos ts = (nodoE.TS != null) ? nodoE.TS : tablaGlobal;
        padre.tipo = nodoE.tipo;
        padre.TS = ts;
        return padre;
    }

    public Atributos evaluarO_Call(Atributos nodoZ) {
        Atributos padre = new Atributos();
        TablaSimbolos ts = (nodoZ.TS != null) ? nodoZ.TS : tablaGlobal;
        padre.tipo = "call";
        padre.lista = nodoZ.lista;
        padre.TS = ts;
        return padre;
    }

    public Atributos evaluarO_Vacio() {
        Atributos padre = new Atributos();
        padre.tipo = "ε";
        padre.lista = new ArrayList<>();
        return padre;
    }

    private Atributos evaluarZ_E_W(Atributos nodoE, Atributos nodoW) {
        Atributos nodoZ = new Atributos();
        nodoZ.lista = new ArrayList<>();
        nodoZ.lista.add(nodoE.tipo);
        if (nodoW.lista != null) {
            nodoZ.lista.addAll(nodoW.lista);
        }
        return nodoZ;
    }

    private Atributos evaluarZ_vacio() {
        Atributos nodoZ = new Atributos();
        nodoZ.lista = new ArrayList<>();
        return nodoZ;
    }

    private Atributos evaluarW_lista(Atributos nodoE, Atributos nodoW1) {
        Atributos nodoW = new Atributos();
        nodoW.lista = new ArrayList<>();
        nodoW.lista.add(nodoE.tipo);
        if (nodoW1.lista != null) {
            nodoW.lista.addAll(nodoW1.lista);
        }
        return nodoW;
    }

    private Atributos evaluarW_vacio() {
        Atributos nodoW = new Atributos();
        nodoW.lista = new ArrayList<>();
        return nodoW;
    }

    private Atributos evaluarY_llamada(Atributos nodoK, Atributos nodoZ) {
        Atributos nodoY = new Atributos();
        TablaSimbolos ts = (nodoK.TS != null) ? nodoK.TS : tablaGlobal;
        TablaSimbolos.Simbolo entry = ts.buscar(nodoK.valor); // buscar por nombre (valor)

        if (entry != null) {
            if (compatibles(entry.params, nodoZ.lista)) {
                nodoY.tipo = "ok";
                reportar("Llamada línea " + nodoK.linea + ": " + nodoK.valor + "(" + nodoZ.lista + ");");
            } else {
                // ERRORALBERTO
                nodoY.tipo = "error";
            }
        } else {
            reportar("Error línea " + nodoK.linea + ": Método '" + nodoK.valor + "' no declarado :(");
            nodoY.tipo = "error";
        }
        return nodoY;
    }

    private boolean compatibles(List<String> params, List<String> args) {
        if (params == null && args == null) {
            return true;
        }
        if (params == null || args == null) {
            return false;
        }
        if (params.size() != args.size()) {
            return false;
        }

        for (int i = 0; i < params.size(); i++) {
            if (!params.get(i).equals(args.get(i))) {
                return false;
            }
        }
        return true;
    }

    private Atributos evaluarM_metodo(Atributos nodoK, Atributos nodoZ, Atributos nodoJ, Atributos nodoD) {
        Atributos nodoM = new Atributos();
        TablaSimbolos TS_Padre = (nodoK.TS != null) ? nodoK.TS : tablaGlobal;
        TablaSimbolos TSlocal = new TablaSimbolos(TS_Padre);

        boolean insertado = TS_Padre.insertarMetodo(nodoK.valor, nodoZ.lista, "ok", nodoK.linea, nodoK.columna);
        if (!insertado) {
            reportar("Error línea " + nodoK.linea + ": Método '" + nodoK.valor + "' ya declarado :(");
        }

        boolean cuerpoOk = "ok".equals(nodoJ.tipo) && "ok".equals(nodoD.tipo);
        nodoM.tipo = cuerpoOk ? "ok" : "error";
        reportar("Método línea " + nodoK.linea + ": " + nodoK.valor + "(" + nodoZ.lista + ")");
        return nodoM;
    }

    private Atributos evaluarJ_rec(Atributos nodoN, Atributos nodoJ1) {
        Atributos nodoJ = new Atributos();
        if ("error".equals(nodoN.tipo)) {
            nodoJ.tipo = "error";
        } else {
            nodoJ.tipo = nodoJ1.tipo;
        }
        return nodoJ;
    }

    private Atributos evaluarJ_vacio() {
        Atributos nodoJ = new Atributos();
        nodoJ.tipo = "ok";
        return nodoJ;
    }

    private Atributos evaluarD_condicional(Atributos nodoP, Atributos nodoJ1, Atributos nodoU, Atributos nodoJ2) {
        Atributos nodoD = new Atributos();
        if (!"bool".equals(nodoP.tipo)) {
            reportar("Error línea " + nodoP.linea + ": La condición del DONDE no es booleana :(");
            nodoD.tipo = "error";
            return nodoD;
        }

        if ("ok".equals(nodoJ1.tipo) || "ok".equals(nodoU.tipo) || "ok".equals(nodoJ2.tipo)) {
            nodoD.tipo = "ok";
        } else {
            // ERRORALBERTO
            nodoD.tipo = "error";
        }
        return nodoD;
    }

    private Atributos evaluarU_encaso(Atributos nodoP, Atributos nodoJ, Atributos nodoU1) {
        Atributos nodoU = new Atributos();
        if (!"bool".equals(nodoP.tipo)) {
            // ERRORALBERTO
            nodoU.tipo = "error";
            return nodoU;
        }

        if ("ok".equals(nodoJ.tipo) || "ok".equals(nodoU1.tipo)) {
            nodoU.tipo = "ok";
        } else {
            nodoU.tipo = "error";
        }
        return nodoU;
    }

    private Atributos evaluarU_vacio() {
        Atributos nodoU = new Atributos();
        nodoU.tipo = "ok";
        return nodoU;
    }

    public class Produccion {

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
            return izquierda + " -> " + derecha + " { accion(" + accion + ")}";
        }
    }
}
