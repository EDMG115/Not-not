package codigo.analizadorSemantico;

import codigo.TablaSimbolos;
import codigo.errores.CatalogoErrores;
import codigo.errores.GestorErrores;
import java.util.ArrayList;
import java.util.List;

public class AccionesSemanticas {

    private final TablaSimbolos tablaGlobal;
    // nota 25-05-26 de Lman: utilizar el metodo reportar para cualquier error
    // o exito
    private List<String> mensajes = new ArrayList<>();
    private GestorErrores gestor;
    private AnalizadorSemantico semantico; // ← AGREGAR

    public AccionesSemanticas(TablaSimbolos tablaGlobal) {
        this.tablaGlobal = tablaGlobal;
    }

    public void setGestor(GestorErrores gestor) {
        this.gestor = gestor;
    }

    private void reportarSem(codigo.errores.ErrorCompilacion err) {
        if (gestor != null) {
            gestor.reportar(err);
        }
    }

    private Atributos heredarPos(Atributos destino, Atributos... fuentes) {
        for (Atributos f : fuentes) {
            if (f != null && f.linea > 0) {
                destino.linea = f.linea;
                destino.columna = f.columna;
                return destino;
            }
        }
        return destino;
    }

    private boolean yaEsError(String... tipos) {
        for (String t : tipos) {
            if ("error".equals(t)) {
                return true;
            }
        }
        return false;
    }
     public void setSemantico(AnalizadorSemantico semantico) { // ← AGREGAR
        this.semantico = semantico;
    }
    // S -> INICIO { A } FIN
    public Atributos evaluarS(Atributos nodoA) {
        System.out.println("[DEBUG] evaluarS → nodoA.tipo=" + nodoA.tipo);
        Atributos nodoS = new Atributos();
        nodoA.TS = new TablaSimbolos();
        nodoS.tipo = nodoA.tipo;
        System.out.println("[DEBUG] evaluarS resultado → tipo=" + nodoS.tipo);
        return nodoS;
    }

    // A -> INCLUYE { I } C
    public Atributos evaluarA_Incluye(Atributos nodoA_heredado, Atributos nodoI, Atributos nodoC) {
        System.out.println("[DEBUG] evaluarA_Incluye → archivos=" + nodoI.lista + " | nodoC.tipo=" + nodoC.tipo);
        Atributos nodoA_sintetizado = new Atributos();
        nodoC.TS = nodoA_heredado.TS;
        cargarArchivosEnTabla(nodoC.TS, nodoI.lista);
        nodoA_sintetizado.tipo = nodoC.tipo;
        System.out.println("[DEBUG] evaluarA_Incluye resultado → tipo=" + nodoA_sintetizado.tipo);
        return nodoA_sintetizado;
    }

    // A -> C
    public Atributos evaluarA_C(Atributos nodoA_heredado, Atributos nodoC) {
        System.out.println("[DEBUG] evaluarA_C → nodoC.tipo=" + nodoC.tipo);
        Atributos nodoA_sintetizado = new Atributos();
        nodoC.TS = nodoA_heredado.TS;
        nodoA_sintetizado.tipo = nodoC.tipo;
        System.out.println("[DEBUG] evaluarA_C resultado → tipo=" + nodoA_sintetizado.tipo);
        return nodoA_sintetizado;
    }

    private void cargarArchivosEnTabla(TablaSimbolos ts, List<String> archivos) {
        if (archivos != null) {
            for (String archivo : archivos) {
                System.out.println("[DEBUG] cargarArchivosEnTabla → cargando: " + archivo);
            }
        }
    }

    // I -> cad , I
    public Atributos evaluarI_CadComaI(Atributos nodoCad, Atributos nodoI) {
        System.out.println("[DEBUG] evaluarI_CadComaI → cad=" + nodoCad.valor + " | lista previa=" + nodoI.lista);
        Atributos padre = new Atributos();
        padre.lista = new ArrayList<>();
        padre.lista.add(nodoCad.valor);
        if (nodoI.lista != null)
            padre.lista.addAll(nodoI.lista);
        System.out.println("[DEBUG] evaluarI_CadComaI resultado → lista=" + padre.lista);
        return padre;
    }

    // I -> cad
    public Atributos evaluarI_Cad(Atributos nodoCad) {
        System.out.println("[DEBUG] evaluarI_Cad → cad=" + nodoCad.valor);
        Atributos padre = new Atributos();
        padre.lista = new ArrayList<>();
        padre.lista.add(nodoCad.valor);
        System.out.println("[DEBUG] evaluarI_Cad resultado → lista=" + padre.lista);
        return padre;
    }

    // C -> N C
    public Atributos evaluarC_NC(Atributos nodoN, Atributos nodoC1) {
        System.out.println("[DEBUG] evaluarC_NC → nodoN.tipo=" + nodoN.tipo + " | nodoC1.tipo=" + nodoC1.tipo);
        Atributos padre = new Atributos();
        if ("error".equals(nodoN.tipo))
            padre.tipo = "error";
        else
            padre.tipo = nodoC1.tipo;
        System.out.println("[DEBUG] evaluarC_NC resultado → tipo=" + padre.tipo);
        return padre;
    }

    // C -> ε
    public Atributos evaluarC_Vacio() {
        Atributos padre = new Atributos();
        padre.tipo = "ok";
        return padre;
    }

    // N -> V | N -> M | N -> Y
    public Atributos evaluarN(Atributos hijo) {
        System.out.println("[DEBUG] evaluarN → hijo.tipo=" + hijo.tipo);
        Atributos padre = new Atributos();
        padre.TS = hijo.TS;
        padre.tipo = hijo.tipo;
        padre.valorEvaluado = hijo.valorEvaluado;
        System.out.println("[DEBUG] evaluarN resultado → tipo=" + padre.tipo);
        return padre;
    }

    // V -> K : E ; 
    public Atributos evaluarV_Declaracion(Atributos nodoK, Atributos nodoE) {
        System.out.println(
                "[DEBUG] evaluarV_Declaracion → " + nodoK.valor + " : (" + nodoE.valor + ") tipo=" + nodoE.tipo);
        Atributos padre = new Atributos();
            if (semantico != null && !semantico.ramaActiva()) {
        padre.tipo = nodoE.tipo != null ? nodoE.tipo : "ok";
        padre.valorEvaluado = nodoE.valorEvaluado;
        System.out.println("[DEBUG] evaluarV_Declaracion → RAMA INACTIVA, ignorando '" + nodoK.valor + "'");
        return padre;
    }
    System.out.println("[DEBUG] ramaActiva=" + (semantico != null ? semantico.ramaActiva() : "semantico null"));
        TablaSimbolos ts = (nodoK.TS != null) ? nodoK.TS : tablaGlobal;
        nodoK.TS = ts;
        nodoE.TS = ts;

        String id = nodoK.valor;

        TablaSimbolos.Simbolo enActual = ts.buscarEnAmbitoActual(id);

        if (enActual != null) {
            // Ya existe en ESTE bloque: es reasignación
            if (!compatibleAsignacion(enActual.tipo, nodoE.tipo)) {
                reportarSem(CatalogoErrores.tipoIncompatibleReasignacion(
                        id, String.valueOf(enActual.tipo), String.valueOf(nodoE.tipo),
                        nodoK.linea, nodoK.columna));
                padre.tipo = "error";
                return padre;
            }
            enActual.valor = nodoE.valorEvaluado;
            enActual.inicializada = true;
            padre.tipo = enActual.tipo;
            padre.valor = String.valueOf(nodoE.valorEvaluado);
            padre.valorEvaluado = nodoE.valorEvaluado;
            System.out
                    .println("[DEBUG] evaluarV_Declaracion resultado → '" + id + "' reasignada con tipo=" + padre.tipo);
            return padre;
        }

        // No existe en el ámbito actual: nueva declaración 
        boolean insertado = ts.insertar(id, nodoE.tipo, "variable", nodoK.linea, nodoK.columna);
        ts.actualizarValor(id, nodoE.valorEvaluado);
        if (!insertado) {
            reportarSem(CatalogoErrores.variableRedeclarada(id, nodoK.linea, nodoK.columna));
            padre.tipo = "error";
            return padre;
        }

        // Propagar tipo y valor real
        padre.tipo = nodoE.tipo;
        padre.valor = String.valueOf(nodoE.valorEvaluado);
        padre.valorEvaluado = nodoE.valorEvaluado;
        System.out.println(
                "[DEBUG] evaluarV_Declaracion resultado → '" + id + "' declarada = (" + padre.valorEvaluado + ") : "
                        + padre.tipo);
        return padre;
    }

    private boolean compatibleAsignacion(String tipoVar, String tipoNuevo) {
        if (tipoVar == null || tipoNuevo == null)
            return true;
        if ("error".equals(tipoVar) || "error".equals(tipoNuevo))
            return true;
        if ("null".equals(tipoNuevo))
            return true;
        return tipoVar.equals(tipoNuevo);
    }

    // E -> P
    public Atributos evaluarE_P(Atributos nodoP) {
        Atributos padre = new Atributos();
        padre.TS = nodoP.TS;
        padre.tipo = nodoP.tipo;
        padre.valor = nodoP.valor;
        padre.valorEvaluado = nodoP.valorEvaluado;
        return heredarPos(padre, nodoP);
    }

    // P -> P OR Q
    public Atributos evaluarP_OR(Atributos nodoP1, Atributos nodoQ) {
        System.out.println("[DEBUG] evaluarP_OR → (" + nodoP1.valor + ") OR (" + nodoQ.valor + ")  tipos: "
                + nodoP1.tipo + " OR " + nodoQ.tipo);
        Atributos padre = new Atributos();
        TablaSimbolos ts = (nodoP1.TS != null) ? nodoP1.TS : tablaGlobal;
        heredarPos(padre, nodoP1, nodoQ);

        if ("bool".equals(nodoP1.tipo) && "bool".equals(nodoQ.tipo)) {
            padre.tipo = "bool";
            padre.valor = "(" + nodoP1.valor + " OR " + nodoQ.valor + ")";
            if (nodoP1.valorEvaluado != null && nodoQ.valorEvaluado != null) {
                padre.valorEvaluado = (Boolean) nodoP1.valorEvaluado || (Boolean) nodoQ.valorEvaluado;
            }
        } else {
            if (!yaEsError(nodoP1.tipo, nodoQ.tipo)) {
                String malo = !"bool".equals(nodoP1.tipo) ? nodoP1.tipo : nodoQ.tipo;
                reportarSem(CatalogoErrores.operandoNoBooleano("OR", String.valueOf(malo),
                        padre.linea, padre.columna));
            }
            padre.tipo = "error";
            padre.valor = "error";
        }
        padre.TS = ts;
        System.out.println("[DEBUG] evaluarP_OR resultado → (" + padre.valor + ") : " + padre.tipo);
        return padre;
    }

    // P -> Q
    public Atributos evaluarP_Q(Atributos nodoQ) {
        Atributos padre = new Atributos();
        padre.TS = nodoQ.TS;
        padre.tipo = nodoQ.tipo;
        padre.valor = nodoQ.valor;
        padre.valorEvaluado = nodoQ.valorEvaluado;
        return heredarPos(padre, nodoQ);
    }

    // Q -> Q AND B
    public Atributos evaluarQ_AND(Atributos nodoQ1, Atributos nodoB) {
        System.out.println("[DEBUG] evaluarQ_AND → (" + nodoQ1.valor + ") AND (" + nodoB.valor + ")  tipos: "
                + nodoQ1.tipo + " AND " + nodoB.tipo);
        Atributos padre = new Atributos();
        TablaSimbolos ts = (nodoQ1.TS != null) ? nodoQ1.TS : tablaGlobal;
        heredarPos(padre, nodoQ1, nodoB);

        if ("bool".equals(nodoQ1.tipo) && "bool".equals(nodoB.tipo)) {
            padre.tipo = "bool";
            padre.valor = "(" + nodoQ1.valor + " AND " + nodoB.valor + ")";
            if (nodoQ1.valorEvaluado != null && nodoB.valorEvaluado != null) {
                padre.valorEvaluado = (Boolean) nodoQ1.valorEvaluado && (Boolean) nodoB.valorEvaluado;
            }
        } else {
            if (!yaEsError(nodoQ1.tipo, nodoB.tipo)) {
                String malo = !"bool".equals(nodoQ1.tipo) ? nodoQ1.tipo : nodoB.tipo;
                reportarSem(CatalogoErrores.operandoNoBooleano("AND", String.valueOf(malo),
                        padre.linea, padre.columna));
            }
            padre.tipo = "error";
            padre.valor = "error";
        }
        padre.TS = ts;
        System.out.println("[DEBUG] evaluarQ_AND resultado → (" + padre.valor + ") : " + padre.tipo);
        return padre;
    }

    // Q -> B
    public Atributos evaluarQ_B(Atributos nodoB) {
        Atributos padre = new Atributos();
        padre.TS = nodoB.TS;
        padre.tipo = nodoB.tipo;
        padre.valor = nodoB.valor;
        padre.valorEvaluado = nodoB.valorEvaluado;
        return heredarPos(padre, nodoB);
    }

    // B -> NOT B
    public Atributos evaluarB_NOT(Atributos nodoB1) {
        System.out.println("[DEBUG] evaluarB_NOT → NOT (" + nodoB1.valor + ") : " + nodoB1.tipo);
        Atributos padre = new Atributos();
        TablaSimbolos ts = (nodoB1.TS != null) ? nodoB1.TS : tablaGlobal;
        heredarPos(padre, nodoB1);

        if ("bool".equals(nodoB1.tipo)) {
            padre.tipo = "bool";
            padre.valor = "(NOT " + nodoB1.valor + ")";
            if (nodoB1.valorEvaluado != null) {
                padre.valorEvaluado = !(Boolean) nodoB1.valorEvaluado;
            }
        } else {
            if (!yaEsError(nodoB1.tipo)) {
                reportarSem(CatalogoErrores.operandoNoBooleano("NOT", String.valueOf(nodoB1.tipo),
                        padre.linea, padre.columna));
            }
            padre.tipo = "error";
            padre.valor = "error";
        }
        padre.TS = ts;
        System.out.println("[DEBUG] evaluarB_NOT resultado → (" + padre.valor + ") : " + padre.tipo);
        return padre;
    }

    // B -> R H
    public Atributos evaluarB_RH(Atributos nodoR, Atributos nodoH) {

        System.out.println(
                "[DEBUG] evaluarB_RH → (" +
                        nodoR.valor +
                        ") op=(" +
                        nodoH.op +
                        ") tipoDer=" +
                        nodoH.tipoDer +
                        " | nodoR.tipo=" +
                        nodoR.tipo);

        Atributos padre = new Atributos();

        TablaSimbolos ts = (nodoR.TS != null)
                ? nodoR.TS
                : tablaGlobal;

        nodoH.tipo_izq = nodoR.tipo;
        nodoH.valorIzq = nodoR.valorEvaluado;

        heredarPos(nodoH, nodoR);

        nodoH = reevaluarH(nodoH);

        if (nodoH.tipo == null || nodoH.tipo.equals("ε")) {

            padre.tipo = nodoR.tipo;

            // Texto
            padre.valor = nodoR.valor;

            // VALOR REAL
            padre.valorEvaluado = nodoR.valorEvaluado;

        } else {

            padre.tipo = nodoH.tipo;

            padre.valor = "(" + nodoR.valor + " " + nodoH.op + " " +  nodoH.valor + ")";

            // Resultado lógico real
            padre.valorEvaluado = nodoH.valorEvaluado;
        }

        padre.TS = ts;

        System.out.println(
                "[DEBUG] evaluarB_RH resultado → (" +
                        padre.valor +
                        ") : " +
                        padre.tipo +
                        " | valorReal=" +
                        padre.valorEvaluado);

        return heredarPos(padre, nodoR, nodoH);
    }

    // B -> [ P ]
    public Atributos evaluarB_Parentesis(Atributos nodoP) {
        System.out.println("[DEBUG] evaluarB_Parentesis → [" + nodoP.valor + "] : " + nodoP.tipo);
        Atributos padre = new Atributos();
        TablaSimbolos ts = (nodoP.TS != null) ? nodoP.TS : tablaGlobal;
        padre.tipo = nodoP.tipo;
        padre.valor = "[" + nodoP.valor + "]";
        padre.valorEvaluado = nodoP.valorEvaluado;
        padre.TS = ts;
        System.out.println("[DEBUG] evaluarB_Parentesis resultado → (" + padre.valor + ") : " + padre.tipo);
        return heredarPos(padre, nodoP);
    }

    // H -> G R
    public Atributos evaluarH_GR(Atributos nodoG, Atributos nodoR) {
        System.out.println("[DEBUG] evaluarH_GR → op=" + nodoG.op + " | (" + nodoR.valor + ") : " + nodoR.tipo);
        Atributos padre = new Atributos();
        TablaSimbolos ts = (nodoR.TS != null) ? nodoR.TS : tablaGlobal;
        padre.TS = ts;
        padre.op = nodoG.op;
        padre.tipoDer = nodoR.tipo;
        padre.valorDer = nodoR.valorEvaluado;
        padre.valor = nodoR.valor;
        System.out.println("[DEBUG] evaluarH_GR resultado → op=" + padre.op + " | tipoDer=" + padre.tipoDer
                + " | valor=" + padre.valor);
        return heredarPos(padre, nodoR, nodoG);
    }

    // H -> ε
    public Atributos evaluarH_Vacio() {
        Atributos padre = new Atributos();
        padre.tipo = "ε";
        return padre;
    }

    private Atributos reevaluarH(Atributos nodoH) {
        // H vacío (sin operador relacional): no hay comparación que evaluar.
        // Antes se usaba "tipo == null", pero H -> G R llega con tipo == null
        // (solo trae op/tipoDer), así que la comparación nunca se evaluaba.
        System.out.println("[DEBUG] reevaluarH → op=" + nodoH.op + " | tipo_izq=" + nodoH.tipo_izq + " | tipoDer="
                + nodoH.tipoDer);
        if (nodoH.op == null) {
            System.out.println("[DEBUG] reevaluarH → H vacío, sin comparación");
            return nodoH;
        }
        String tipoIzq = nodoH.tipo_izq;
        String tipoDer = nodoH.tipoDer;
        String op = nodoH.op;

        if ("num".equals(tipoIzq) && "num".equals(tipoDer)) {
            nodoH.tipo = "bool";
            if (nodoH.valorIzq != null && nodoH.valorDer != null) {
                double left = toDouble(nodoH.valorIzq);
                double right = toDouble(nodoH.valorDer);
                switch (op) {
                    case "<":
                        nodoH.valorEvaluado = left < right;
                        break;
                    case ">":
                        nodoH.valorEvaluado = left > right;
                        break;
                    case "<=":
                        nodoH.valorEvaluado = left <= right;
                        break;
                    case ">=":
                        nodoH.valorEvaluado = left >= right;
                        break;
                    case "=":
                        nodoH.valorEvaluado = left == right;
                        break;
                    default:
                        nodoH.valorEvaluado = false;
                }
            }
        } else if ("cad".equals(tipoIzq) && "cad".equals(tipoDer) && "=".equals(op)) {
            nodoH.tipo = "bool";
            if (nodoH.valorIzq != null && nodoH.valorDer != null) {
                nodoH.valorEvaluado = nodoH.valorIzq.toString().equals(nodoH.valorDer.toString());
            }
        } else {
            if (!yaEsError(tipoIzq, tipoDer)) {
                reportarSem(CatalogoErrores.comparacionInvalida(
                        op, String.valueOf(tipoIzq), String.valueOf(tipoDer),
                        nodoH.linea, nodoH.columna));
            }
            nodoH.tipo = "error";
        }
        System.out
                .println("[DEBUG] reevaluarH resultado → tipo=" + nodoH.tipo + " valorEvaluado=" + nodoH.valorEvaluado);
        return nodoH;
    }

    // G -> < | > | <= | >= | =
    public Atributos evaluarG(String operador) {
        System.out.println("[DEBUG] evaluarG → op=" + operador);
        Atributos nodo = new Atributos();
        nodo.op = operador;
        return nodo;
    }

    // R -> R + T
    public Atributos evaluarR_Suma(Atributos nodoR1, Atributos nodoT) {

        System.out.println(
                "[DEBUG] evaluarR_Suma → " +
                        nodoR1.valor +
                        " + " +
                        nodoT.valor +
                        " tipos: " +
                        nodoR1.tipo +
                        " + " +
                        nodoT.tipo);

        Atributos padre = new Atributos();

        TablaSimbolos ts = (nodoR1.TS != null)
                ? nodoR1.TS
                : tablaGlobal;

        if ("num".equals(nodoR1.tipo)
                && "num".equals(nodoT.tipo)) {

            padre.tipo = "num";

            // TEXTO
            padre.valor = nodoR1.valor +
                    " + " +
                    nodoT.valor;

            // VALORES REALES
            int v1 = Integer.parseInt(
                    nodoR1.valorEvaluado.toString());

            int v2 = Integer.parseInt(
                    nodoT.valorEvaluado.toString());

            int resultado = v1 + v2;

            padre.valorEvaluado = resultado;

            System.out.println(
                    "[DEBUG] OPERACION REAL: " +
                            v1 +
                            " + " +
                            v2 +
                            " = " +
                            resultado);

        } else if ("cad".equals(nodoR1.tipo)
                && "cad".equals(nodoT.tipo)) {

            padre.tipo = "cad";

            padre.valor = nodoR1.valor +
                    " + " +
                    nodoT.valor;

            padre.valorEvaluado = String.valueOf(nodoR1.valorEvaluado)
                    +
                    String.valueOf(nodoT.valorEvaluado);

        } else {

            heredarPos(padre, nodoR1, nodoT);

            if (!yaEsError(nodoR1.tipo, nodoT.tipo)) {

                reportarSem(
                        CatalogoErrores.tiposIncompatibles(
                                "+",
                                String.valueOf(nodoR1.tipo),
                                String.valueOf(nodoT.tipo),
                                padre.linea,
                                padre.columna));
            }

            padre.tipo = "error";
            padre.valor = "error";
        }

        padre.TS = ts;

        System.out.println(
                "[DEBUG] evaluarR_Suma resultado → " +
                        padre.valor +
                        " : " +
                        padre.tipo +
                        " = " +
                        padre.valorEvaluado);

        return heredarPos(padre, nodoR1, nodoT);
    }

    // R -> R - T
    public Atributos evaluarR_Resta(Atributos nodoR1, Atributos nodoT) {

        System.out.println(
                "[DEBUG] evaluarR_Resta → " +
                        nodoR1.valor +
                        " - " +
                        nodoT.valor +
                        "  tipos: " +
                        nodoR1.tipo +
                        " - " +
                        nodoT.tipo);

        Atributos padre = new Atributos();

        TablaSimbolos ts = (nodoR1.TS != null)
                ? nodoR1.TS
                : tablaGlobal;

        if ("num".equals(nodoR1.tipo)
                && "num".equals(nodoT.tipo)) {

            int v1 = Integer.parseInt(
                    nodoR1.valorEvaluado.toString());

            int v2 = Integer.parseInt(
                    nodoT.valorEvaluado.toString());

            int resultado = v1 - v2;

            padre.tipo = "num";

            // Expresión
            padre.valor = nodoR1.valor +
                    " - " +
                    nodoT.valor;

            // Valor real
            padre.valorEvaluado = resultado;

            System.out.println(
                    "[DEBUG] RESTA REAL → " +
                            v1 +
                            " - " +
                            v2 +
                            " = " +
                            resultado);

        } else {

            heredarPos(padre, nodoR1, nodoT);

            if (!yaEsError(nodoR1.tipo, nodoT.tipo)) {

                reportarSem(
                        CatalogoErrores.tiposIncompatibles(
                                "-",
                                String.valueOf(nodoR1.tipo),
                                String.valueOf(nodoT.tipo),
                                padre.linea,
                                padre.columna));
            }

            padre.tipo = "error";
            padre.valor = "error";
        }

        padre.TS = ts;

        System.out.println(
                "[DEBUG] evaluarR_Resta resultado → " +
                        padre.valor +
                        " : " +
                        padre.tipo +
                        " = " +
                        padre.valorEvaluado);

        return heredarPos(padre, nodoR1, nodoT);
    }

    // R -> T
    public Atributos evaluarR_T(Atributos nodoT) {
        Atributos padre = new Atributos();

        padre.tipo = nodoT.tipo;
        padre.valor = nodoT.valor;

        // IMPORTANTE
        padre.valorEvaluado = nodoT.valorEvaluado;

        padre.TS = nodoT.TS != null
                ? nodoT.TS
                : tablaGlobal;

        return heredarPos(padre, nodoT);
    }

    public Atributos evaluarT_Mul(Atributos nodoT1, Atributos nodoF) {

        System.out.println(
                "[DEBUG] evaluarT_Mul → " +
                        nodoT1.valor +
                        " * " +
                        nodoF.valor +
                        "  tipos: " +
                        nodoT1.tipo +
                        " * " +
                        nodoF.tipo);

        Atributos padre = new Atributos();

        TablaSimbolos ts = (nodoT1.TS != null)
                ? nodoT1.TS
                : tablaGlobal;

        if ("num".equals(nodoT1.tipo)
                && "num".equals(nodoF.tipo)) {

            int v1 = Integer.parseInt(
                    nodoT1.valorEvaluado.toString());

            int v2 = Integer.parseInt(
                    nodoF.valorEvaluado.toString());

            int resultado = v1 * v2;

            padre.tipo = "num";

            padre.valor = "(" +
                    nodoT1.valor +
                    " * " +
                    nodoF.valor +
                    ")";

            padre.valorEvaluado = resultado;

            System.out.println(
                    "[DEBUG] MULT REAL → " +
                            v1 +
                            " * " +
                            v2 +
                            " = " +
                            resultado);

        } else {

            heredarPos(padre, nodoT1, nodoF);

            if (!yaEsError(nodoT1.tipo, nodoF.tipo)) {

                reportarSem(
                        CatalogoErrores.tiposIncompatibles(
                                "*",
                                String.valueOf(nodoT1.tipo),
                                String.valueOf(nodoF.tipo),
                                padre.linea,
                                padre.columna));
            }

            padre.tipo = "error";
            padre.valor = "error";
        }

        padre.TS = ts;

        System.out.println(
                "[DEBUG] evaluarT_Mul resultado → " +
                        padre.valor +
                        " : " +
                        padre.tipo +
                        " = " +
                        padre.valorEvaluado);

        return heredarPos(padre, nodoT1, nodoF);
    }

    // T -> T / F
    public Atributos evaluarT_Div(Atributos nodoT1, Atributos nodoF) {

        System.out.println(
                "[DEBUG] evaluarT_Div → " +
                        nodoT1.valor +
                        " / " +
                        nodoF.valor +
                        "  tipos: " +
                        nodoT1.tipo +
                        " / " +
                        nodoF.tipo);

        Atributos padre = new Atributos();

        TablaSimbolos ts = (nodoT1.TS != null)
                ? nodoT1.TS
                : tablaGlobal;

        if ("num".equals(nodoT1.tipo)
                && "num".equals(nodoF.tipo)) {

            int v1 = Integer.parseInt(
                    nodoT1.valorEvaluado.toString());

            int v2 = Integer.parseInt(
                    nodoF.valorEvaluado.toString());

            if (v2 == 0) {

                reportarSem(
                        CatalogoErrores.divisionEntreCero(
                                nodoF.linea,
                                nodoF.columna));

                padre.tipo = "error";
                padre.valor = "error";

                return padre;
            }

            int resultado = v1 / v2;

            padre.tipo = "num";

            padre.valor = "" +
                    nodoT1.valor +
                    " / " +
                    nodoF.valor;

            padre.valorEvaluado = resultado;

            System.out.println(
                    "[DEBUG] DIV REAL → " +
                            v1 +
                            " / " +
                            v2 +
                            " = " +
                            resultado);

        } else {

            heredarPos(padre, nodoT1, nodoF);

            if (!yaEsError(nodoT1.tipo, nodoF.tipo)) {

                reportarSem(
                        CatalogoErrores.tiposIncompatibles(
                                "/",
                                String.valueOf(nodoT1.tipo),
                                String.valueOf(nodoF.tipo),
                                padre.linea,
                                padre.columna));
            }

            padre.tipo = "error";
            padre.valor = "error";
        }

        padre.TS = ts;

        System.out.println(
                "[DEBUG] evaluarT_Div resultado → (" +
                        padre.valor +
                        ") : " +
                        padre.tipo +
                        " = " +
                        padre.valorEvaluado);

        return heredarPos(padre, nodoT1, nodoF);
    }

    // T -> F
    public Atributos evaluarT_F(Atributos nodoF) {
        Atributos padre = new Atributos();

        padre.tipo = nodoF.tipo;
        padre.valor = nodoF.valor;

        // IMPORTANTE
        padre.valorEvaluado = nodoF.valorEvaluado;

        padre.TS = nodoF.TS != null
                ? nodoF.TS
                : tablaGlobal;

        return heredarPos(padre, nodoF);
    }

    // F -> K O
    public Atributos evaluarF_KO(Atributos nodoK, Atributos nodoO) {

        System.out.println("[DEBUG] evaluarF_KO → id=" + nodoK.valor + " | nodoO.tipo=" + nodoO.tipo);
        Atributos padre = new Atributos();

        TablaSimbolos ts = (nodoK.TS != null) ? nodoK.TS : tablaGlobal;

        String id = nodoK.valor;

        // SPIFF no puede usarse en una expresión (es sentencia de impresión)
        if ("SPIFF".equals(id) && (nodoO.tipo != null && !nodoO.tipo.equals("ε"))) {
            reportar("Error: SPIFF no puede usarse en una expresión.");
            padre.tipo = "error";
            return padre;
        }

        TablaSimbolos.Simbolo entry = ts.buscar(id);


        if (nodoO.tipo == null || nodoO.tipo.equals("ε")) {
            if (entry != null) {

                padre.tipo = entry.tipo;

                // Nombre de variable
                padre.valor = id;
                // Valor REAL
                padre.valorEvaluado = entry.valor;

                System.out.println("[DEBUG] evaluarF_KO → variable '" + id + "' = " + padre.valorEvaluado + " : " + padre.tipo);

            } else {
                reportarSem(CatalogoErrores.identificadorNoDeclarado(id, nodoK.linea, nodoK.columna));
                padre.tipo = "error";
                padre.valor = id;
            }

        }


        else {

            if (entry != null) {

                if (compatibles(entry.params, nodoO.lista)) {

                    padre.tipo = entry.ret_tipo != null ? entry.ret_tipo : "ok";
                    padre.valorEvaluado = entry.valorRetorno;
                    padre.valor = id + "(" + (nodoO.lista != null ? String.join(", ", nodoO.lista) : "") + ")";

                    System.out.println("[DEBUG] evaluarF_KO → llamada '" + padre.valor + "' ret_tipo=" + padre.tipo + " valorRetorno=" + padre.valorEvaluado);

                } else {
                    reportarSem(CatalogoErrores.parametrosIncompatibles(id, entry.params == null ? "" : String.join(",", entry.params), nodoO.lista == null ? ""  : String.join(",", nodoO.lista), nodoK.linea, nodoK.columna));
                    padre.tipo = "error";
                    padre.valor = id;
                }

            } else {
                reportarSem(CatalogoErrores.identificadorNoDeclarado( id, nodoK.linea, nodoK.columna));
                padre.tipo = "error";
                padre.valor = id;
            }
        }

        padre.TS = ts;

        return heredarPos(padre, nodoK);
    }

    // F -> num
    public Atributos evaluarF_Num(Atributos nodoNum) {
        System.out.println("[DEBUG] evaluarF_Num → valor=" + nodoNum.valor + " : num");
        Atributos padre = new Atributos();
        padre.tipo = "num";
        padre.valor = nodoNum.valor;
        padre.valorEvaluado = Integer.parseInt(nodoNum.valor);
        padre.TS = nodoNum.TS != null ? nodoNum.TS : tablaGlobal;
        return heredarPos(padre, nodoNum);
    }

    // F -> cad
    public Atributos evaluarF_Cad(Atributos nodoCad) {
        System.out.println("[DEBUG] evaluarF_Cad → valor=" + nodoCad.valor + " : cad");
        Atributos padre = new Atributos();
        padre.tipo = "cad";
        padre.valor = nodoCad.valor;
        padre.valorEvaluado = nodoCad.valor;
        padre.TS = nodoCad.TS != null ? nodoCad.TS : tablaGlobal;
        return heredarPos(padre, nodoCad);
    }

    // F -> bool
    public Atributos evaluarF_Bool(Atributos nodoBool) {
        System.out.println("[DEBUG] evaluarF_Bool → valor=" + nodoBool.valor + " : bool");
        Atributos padre = new Atributos();
        padre.tipo = "bool";
        padre.valor = nodoBool.valor;
        padre.valorEvaluado = Boolean.parseBoolean(nodoBool.valor);
        padre.TS = nodoBool.TS != null ? nodoBool.TS : tablaGlobal;
        return heredarPos(padre, nodoBool);
    }

    // F -> null
    public Atributos evaluarF_Null(Atributos nodoNull) {
        System.out.println("[DEBUG] evaluarF_Null → valor=null : null");
        Atributos padre = new Atributos();
        padre.tipo = "null";
        padre.valor = "null";
        padre.valorEvaluado = null;
        padre.TS = nodoNull.TS != null ? nodoNull.TS : tablaGlobal;
        return heredarPos(padre, nodoNull);
    }

    // F -> ( E )
    public Atributos evaluarF_Parentesis(Atributos nodoE) {
        System.out.println("[DEBUG] evaluarF_Parentesis → (" + nodoE.valor + ") : " + nodoE.tipo);
        Atributos padre = new Atributos();
        padre.tipo = nodoE.tipo;
        padre.valor = "(" + nodoE.valor + ")";
        padre.valorEvaluado = nodoE.valorEvaluado;
        padre.TS = nodoE.TS != null ? nodoE.TS : tablaGlobal;
        System.out.println(
                "[DEBUG] evaluarF_Parentesis resultado → ("
                        + padre.valor
                        + ") : "
                        + padre.tipo
                        + " = "
                        + padre.valorEvaluado);
        return heredarPos(padre, nodoE);
    }

    // O -> ( Z )
    public Atributos evaluarO_Call(Atributos nodoZ) {
        System.out.println("[DEBUG] evaluarO_Call → args=" + nodoZ.lista);
        Atributos padre = new Atributos();
        padre.tipo = "call";
        padre.lista = nodoZ.lista;
        padre.listaValores = nodoZ.listaValores;
        padre.TS = nodoZ.TS != null ? nodoZ.TS : tablaGlobal;
        return padre;
    }

    // O -> ε
    public Atributos evaluarO_Vacio() {
        Atributos padre = new Atributos();
        padre.tipo = "ε";
        padre.lista = new ArrayList<>();
        padre.listaValores = new ArrayList<>();
        return padre;
    }

    // Z -> E W
    public Atributos evaluarZ_E_W(Atributos nodoE, Atributos nodoW) {
        System.out.println(
                "[DEBUG] evaluarZ_E_W → primer arg=(" + nodoE.valor + ") : " + nodoE.tipo + " | resto=" + nodoW.lista);
        Atributos nodoZ = new Atributos();
        nodoZ.lista = new ArrayList<>();
        nodoZ.lista.add(nodoE.tipo);
        nodoZ.listaValores = new ArrayList<>();
        nodoZ.listaValores.add(nodoE.valorEvaluado);
        if (nodoW.lista != null)
            nodoZ.lista.addAll(nodoW.lista);
        if (nodoW.listaValores != null)
            nodoZ.listaValores.addAll(nodoW.listaValores);
        nodoZ.listaNombres = new ArrayList<>();
        nodoZ.listaNombres.add(nodoE.valor);
        if (nodoW.listaNombres != null)
            nodoZ.listaNombres.addAll(nodoW.listaNombres);
        System.out.println("[DEBUG] evaluarZ_E_W resultado → args=" + nodoZ.lista);
        return nodoZ;
    }

    // Z -> ε
    public Atributos evaluarZ_Vacio() {
        Atributos nodoZ = new Atributos();
        nodoZ.lista = new ArrayList<>();
        nodoZ.listaValores = new ArrayList<>();
        nodoZ.listaNombres = new ArrayList<>();
        return nodoZ;
    }

    // W -> , E W
    public Atributos evaluarW_Lista(Atributos nodoE, Atributos nodoW1) {
        System.out.println(
                "[DEBUG] evaluarW_Lista → arg=(" + nodoE.valor + ") : " + nodoE.tipo + " | resto=" + nodoW1.lista);
        Atributos nodoW = new Atributos();
        nodoW.lista = new ArrayList<>();
        nodoW.lista.add(nodoE.tipo);
        nodoW.listaValores = new ArrayList<>();
        nodoW.listaValores.add(nodoE.valorEvaluado);
        if (nodoW1.lista != null)
            nodoW.lista.addAll(nodoW1.lista);
        if (nodoW1.listaValores != null)
            nodoW.listaValores.addAll(nodoW1.listaValores);
        nodoW.listaNombres = new ArrayList<>();
        nodoW.listaNombres.add(nodoE.valor);
        if (nodoW1.listaNombres != null)
            nodoW.listaNombres.addAll(nodoW1.listaNombres);
        System.out.println("[DEBUG] evaluarW_Lista resultado → args=" + nodoW.lista);
        return nodoW;
    }

    // W -> ε
    public Atributos evaluarW_Vacio() {
        Atributos nodoW = new Atributos();
        nodoW.lista = new ArrayList<>();
        nodoW.listaValores = new ArrayList<>();
        nodoW.listaNombres = new ArrayList<>();
        return nodoW;
    }

    // Y -> K ( Z ) ;
   public Atributos evaluarY_Llamada(Atributos nodoK, Atributos nodoZ) {
    System.out.println("[DEBUG] evaluarY_Llamada → " + nodoK.valor + "(" + nodoZ.lista + ")");
    Atributos nodoY = new Atributos();
    TablaSimbolos ts = (nodoK.TS != null) ? nodoK.TS : tablaGlobal;

    // SPIFF: método especial de impresión en consola
    if ("SPIFF".equals(nodoK.valor)) {
        if (nodoZ.listaValores != null && !nodoZ.listaValores.isEmpty()) {
            for (Object val : nodoZ.listaValores) {
                String mensaje = String.valueOf(val);
                System.out.println(mensaje);
                reportar(mensaje);
            }
            nodoY.tipo = "ok";
        } else {
            reportar("SPIFF requiere al menos un argumento");
            nodoY.tipo = "error";
        }
        return nodoY;
    }

    TablaSimbolos.Simbolo entry = ts.buscar(nodoK.valor);

    if (entry != null) {
        if (compatibles(entry.params, nodoZ.lista)) {
            nodoY.tipo = entry.ret_tipo != null ? entry.ret_tipo : "ok";

            if (entry.paramNombres != null
                    && nodoZ.listaValores != null
                    && entry.paramNombres.size() == nodoZ.listaValores.size()) {

                // Scope temporal para no corromper variables globales
                TablaSimbolos scopeTemp = new TablaSimbolos(tablaGlobal);
                for (int i = 0; i < entry.paramNombres.size(); i++) {
                    scopeTemp.insertar(
                            entry.paramNombres.get(i),
                            nodoZ.lista.get(i), "variable", 0, 0);
                    scopeTemp.actualizarValor(
                            entry.paramNombres.get(i),
                            nodoZ.listaValores.get(i));
                }
            }

            nodoY.valorEvaluado = entry.valorRetorno;
            System.out.println("[DEBUG] evaluarY_Llamada resultado → '" + nodoK.valor
                    + "' OK valorRetorno=" + entry.valorRetorno);
        } else {
            reportarSem(CatalogoErrores.parametrosIncompatibles(nodoK.valor,
                    entry.params == null ? "" : String.join(",", entry.params),
                    nodoZ.lista == null ? "" : String.join(",", nodoZ.lista),
                    nodoK.linea, nodoK.columna));
            nodoY.tipo = "error";
        }
    } else {
        reportarSem(CatalogoErrores.identificadorNoDeclarado(nodoK.valor, nodoK.linea, nodoK.columna));
        nodoY.tipo = "error";
    }
    return nodoY;
}

    // M -> K ( Z ) { J SEND X }
    public Atributos evaluarM_Metodo(Atributos nodoK, Atributos nodoZ, Atributos nodoJ, Atributos nodoX) {
        System.out.println("[DEBUG] evaluarM_Metodo → " + nodoK.valor + "(" + nodoZ.lista + ") | cuerpo=" + nodoJ.tipo
                + " | retorno=(" + nodoX.valor + ") : " + nodoX.tipo);
        Atributos nodoM = new Atributos();
        TablaSimbolos TS_Padre = (nodoK.TS != null) ? nodoK.TS : tablaGlobal;

        List<String> paramNombres = nodoZ.listaNombres != null ? nodoZ.listaNombres : new ArrayList<>();
        boolean insertado = TS_Padre.insertarMetodo(nodoK.valor, nodoZ.lista, paramNombres, nodoX.tipo, nodoK.linea,
                nodoK.columna);
        if (!insertado) {
            reportarSem(CatalogoErrores.metodoRedefinido(nodoK.valor, nodoK.linea, nodoK.columna));
            nodoM.tipo = "error";
            return nodoM;
        }

        // Guardar el valor calculado por SEND para poder devolverlo en llamadas
        TablaSimbolos.Simbolo metodoSym = TS_Padre.buscar(nodoK.valor);
        if (metodoSym != null) {
            metodoSym.valorRetorno = nodoX.valorEvaluado;
             metodoSym.nodoRetorno = nodoX;        }

        if ("error".equals(nodoJ.tipo) || "error".equals(nodoX.tipo)) {
            nodoM.tipo = "error";
        } else {
            nodoM.tipo = "ok";
            System.out.println("[DEBUG] evaluarM_Metodo resultado → '" + nodoK.valor
                    + "' OK, ret_tipo=" + nodoX.tipo + " valorRetorno=" + nodoX.valorEvaluado);
        }
        return nodoM;
    }

    // J -> N J
    public Atributos evaluarJ_Rec_N(Atributos nodoN, Atributos nodoJ1) {
        System.out.println("[DEBUG] evaluarJ_Rec_N → nodoN.tipo=" + nodoN.tipo + " | nodoJ1.tipo=" + nodoJ1.tipo);
        Atributos nodoJ = new Atributos();
        if ("error".equals(nodoN.tipo))
            nodoJ.tipo = "error";
        else
            nodoJ.tipo = nodoJ1.tipo;
        System.out.println("[DEBUG] evaluarJ_Rec_N resultado → tipo=" + nodoJ.tipo);
        return nodoJ;
    }

    // J -> D J
    public Atributos evaluarJ_Rec_D(Atributos nodoD, Atributos nodoJ1) {
        System.out.println("[DEBUG] evaluarJ_Rec_D → nodoD.tipo=" + nodoD.tipo + " | nodoJ1.tipo=" + nodoJ1.tipo);
        Atributos nodoJ = new Atributos();
        if ("error".equals(nodoD.tipo))
            nodoJ.tipo = "error";
        else
            nodoJ.tipo = nodoJ1.tipo;
        System.out.println("[DEBUG] evaluarJ_Rec_D resultado → tipo=" + nodoJ.tipo);
        return nodoJ;
    }

    // J -> ε
    public Atributos evaluarJ_Vacio() {
        Atributos nodoJ = new Atributos();
        nodoJ.tipo = "ok";
        return nodoJ;
    }

    // D -> DONDE [ P ] { J } U SINO { J }
    public Atributos evaluarD_Condicional(Atributos nodoP, Atributos nodoJ1, Atributos nodoU, Atributos nodoJ2) {
        System.out.println("[DEBUG] evaluarD_Condicional → cond=(" + nodoP.valor + ") : " + nodoP.tipo + " | J1="
                + nodoJ1.tipo + " | U=" + nodoU.tipo + " | J2=" + nodoJ2.tipo);
        Atributos nodoD = new Atributos();
        if (!"bool".equals(nodoP.tipo)) {
            reportarSem(CatalogoErrores.condicionNoBooleana("DONDE",
                    String.valueOf(nodoP.tipo), nodoP.linea, nodoP.columna));
            nodoD.tipo = "error";
            return nodoD;
        }
        nodoD.tipo = ("ok".equals(nodoJ1.tipo) || "ok".equals(nodoU.tipo) || "ok".equals(nodoJ2.tipo)) ? "ok" : "error";
        System.out.println("[DEBUG] evaluarD_Condicional resultado → tipo=" + nodoD.tipo);
        return nodoD;
    }

    // U -> ENCASO [ P ] { J } U
    public Atributos evaluarU_Encaso(Atributos nodoP, Atributos nodoJ, Atributos nodoU1) {
        System.out.println("[DEBUG] evaluarU_Encaso → cond=(" + nodoP.valor + ") : " + nodoP.tipo + " | J=" + nodoJ.tipo
                + " | U1=" + nodoU1.tipo);
        Atributos nodoU = new Atributos();
        if (!"bool".equals(nodoP.tipo)) {
            reportarSem(CatalogoErrores.condicionNoBooleana("ENCASO",
                    String.valueOf(nodoP.tipo), nodoP.linea, nodoP.columna));
            nodoU.tipo = "error";
            return nodoU;
        }
        nodoU.tipo = ("ok".equals(nodoJ.tipo) || "ok".equals(nodoU1.tipo)) ? "ok" : "error";
        System.out.println("[DEBUG] evaluarU_Encaso resultado → tipo=" + nodoU.tipo);
        return nodoU;
    }

    // U -> ε
    public Atributos evaluarU_Vacio() {
        Atributos nodoU = new Atributos();
        nodoU.tipo = "ok";
        return nodoU;
    }

    // X -> E ;
    public Atributos evaluarX_Retorno(Atributos nodoE) {
        System.out.println("[DEBUG] evaluarX_Retorno → SEND (" + nodoE.valor + ") : " + nodoE.tipo);

            System.out.println("[DEBUG-SEND] nodoE.valor=" + nodoE.valor 
        + " | valorEvaluado=" + nodoE.valorEvaluado 
        + " | tipo=" + nodoE.tipo);
    
    // buscar manualmente en tabla para diagnóstico
    if (nodoE.valor != null) {
        TablaSimbolos.Simbolo sim = tablaGlobal.buscar(nodoE.valor);
        System.out.println("[DEBUG-SEND] buscar('" + nodoE.valor + "') en tabla = " 
            + (sim != null ? sim.valor : "NO ENCONTRADO"));
    }
        Atributos nodoX = new Atributos();
        nodoX.tipo = nodoE.tipo;
        nodoX.valor = nodoE.valor;
        nodoX.valorEvaluado = nodoE.valorEvaluado;
        nodoX.TS = nodoE.TS != null ? nodoE.TS : tablaGlobal;
        System.out.println("[DEBUG] evaluarX_Retorno resultado → ret=(" + nodoX.valor + ") : " + nodoX.tipo);
        return nodoX;
    }

    // K -> id
    public Atributos evaluarK(Atributos nodoId) {
        System.out.println("[DEBUG] evaluarK → id=" + nodoId.valor + " línea=" + nodoId.linea);
        Atributos nodoK = new Atributos();
        nodoK.tipo = nodoId.valor;
        nodoK.valor = nodoId.valor;
        nodoK.linea = nodoId.linea;
        nodoK.columna = nodoId.columna;
        return nodoK;
    }

    // Verifica compatibilidad posicional
    public boolean compatibles(List<String> params, List<String> args) {
        if (params == null && args == null)
            return true;
        if (params == null || args == null)
            return false;
        if (params.size() != args.size())
            return false;

        for (int i = 0; i < params.size(); i++) {
            if (!params.get(i).equals(args.get(i)))
                return false;
        }
        return true;

    }

    public List<String> getListaMensajes() {
        return mensajes;
    }

    private double toDouble(Object val) {
        if (val instanceof Number)
            return ((Number) val).doubleValue();
        try {
            return Double.parseDouble(val.toString());
        } catch (Exception e) {
            return 0;
        }
    }

    private void reportar(String msg) {
        mensajes.add(msg);
        System.out.println(msg);
    }
}