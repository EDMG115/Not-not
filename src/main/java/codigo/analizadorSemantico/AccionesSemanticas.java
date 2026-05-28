package codigo.analizadorSemantico;

import codigo.TablaSimbolos;
import codigo.errores.CatalogoErrores;
import codigo.errores.GestorErrores;
import java.util.ArrayList;
import java.util.List;

public class AccionesSemanticas {

    private final TablaSimbolos tablaGlobal;
    private List<String> mensajes = new ArrayList<>();
    private GestorErrores gestor;

    public AccionesSemanticas(TablaSimbolos tablaGlobal) {
        this.tablaGlobal = tablaGlobal;
    }

    public void setGestor(GestorErrores gestor) {
        this.gestor = gestor;
    }

    private void reportarSem(codigo.errores.ErrorCompilacion err) {
        if (gestor != null) gestor.reportar(err);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Helpers numéricos
    // ─────────────────────────────────────────────────────────────────────────

    /**
     * Devuelve true si el tipo es "int" o "real".
     */
    private boolean esNumerico(String tipo) {
        return "int".equals(tipo) || "real".equals(tipo);
    }

    /**
     * Regla de promoción aritmética:
     *   int  op int  → int
     *   real op int  → real
     *   int  op real → real
     *   real op real → real
     * Devuelve null si alguno de los dos no es numérico.
     */
    private String tipoResultanteAritmetico(String t1, String t2) {
        if (esNumerico(t1) && esNumerico(t2)) {
            return ("real".equals(t1) || "real".equals(t2)) ? "real" : "int";
        }
        return null; // tipos incompatibles
    }

    // ─────────────────────────────────────────────────────────────────────────

    private Atributos heredarPos(Atributos destino, Atributos... fuentes) {
        for (Atributos f : fuentes) {
            if (f != null && f.linea > 0) {
                destino.linea   = f.linea;
                destino.columna = f.columna;
                return destino;
            }
        }
        return destino;
    }

    private boolean yaEsError(String... tipos) {
        for (String t : tipos) {
            if ("error".equals(t)) return true;
        }
        return false;
    }

    // =========================================================================
    // Acciones semánticas (sin cambios de lógica excepto donde se usaba "num")
    // =========================================================================

    // S -> INICIO { A } FIN
    public Atributos evaluarS(Atributos nodoA) {
        Atributos nodoS = new Atributos();
        nodoA.TS  = new TablaSimbolos();
        nodoS.tipo = nodoA.tipo;
        return nodoS;
    }

    // A -> INCLUYE { I } C
    public Atributos evaluarA_Incluye(Atributos nodoA_heredado, Atributos nodoI, Atributos nodoC) {
        Atributos nodoA = new Atributos();
        nodoC.TS = nodoA_heredado.TS;
        cargarArchivosEnTabla(nodoC.TS, nodoI.lista);
        nodoA.tipo = nodoC.tipo;
        return nodoA;
    }

    // A -> C
    public Atributos evaluarA_C(Atributos nodoA_heredado, Atributos nodoC) {
        Atributos nodoA = new Atributos();
        nodoC.TS   = nodoA_heredado.TS;
        nodoA.tipo = nodoC.tipo;
        return nodoA;
    }

    private void cargarArchivosEnTabla(TablaSimbolos ts, List<String> archivos) {
        if (archivos != null) {
            for (String a : archivos)
                System.out.println("Cargando símbolos de: " + a);
        }
    }

    // I -> cad , I
    public Atributos evaluarI_CadComaI(Atributos nodoCad, Atributos nodoI) {
        Atributos padre = new Atributos();
        padre.lista = new ArrayList<>();
        padre.lista.add(nodoCad.valor);
        if (nodoI.lista != null) padre.lista.addAll(nodoI.lista);
        return padre;
    }

    // I -> cad
    public Atributos evaluarI_Cad(Atributos nodoCad) {
        Atributos padre = new Atributos();
        padre.lista = new ArrayList<>();
        padre.lista.add(nodoCad.valor);
        return padre;
    }

    // C -> N C
    public Atributos evaluarC_NC(Atributos nodoN, Atributos nodoC1) {
        Atributos padre = new Atributos();
        padre.tipo = "error".equals(nodoN.tipo) ? "error" : nodoC1.tipo;
        return padre;
    }

    // C -> ε
    public Atributos evaluarC_Vacio() {
        Atributos padre = new Atributos();
        padre.tipo = "ok";
        return padre;
    }

    // N -> V | M | Y
    public Atributos evaluarN(Atributos hijo) {
        Atributos padre = new Atributos();
        padre.TS   = hijo.TS;
        padre.tipo = hijo.tipo;
        return padre;
    }

    // -------------------------------------------------------------------------
    // V -> K : E ;
    // -------------------------------------------------------------------------
    public Atributos evaluarV_Declaracion(Atributos nodoK, Atributos nodoE) {
        Atributos padre = new Atributos();
        TablaSimbolos ts = (nodoK.TS != null) ? nodoK.TS : tablaGlobal;
        nodoK.TS = ts;
        nodoE.TS = ts;

        String id = nodoK.valor;
        TablaSimbolos.Simbolo existente = ts.buscar(id);

        if (existente != null) {
            // Reasignación
            if (!compatibleAsignacion(existente.tipo, nodoE.tipo)) {
                reportarSem(CatalogoErrores.tipoIncompatibleReasignacion(
                        id, String.valueOf(existente.tipo), String.valueOf(nodoE.tipo),
                        nodoK.linea, nodoK.columna));
                padre.tipo = "error";
                return padre;
            }
            // Si la variable era int y se le asigna real, promovemos su tipo
            if ("int".equals(existente.tipo) && "real".equals(nodoE.tipo)) {
                existente.tipo = "real";
            }
            existente.inicializada = true;
            padre.tipo = existente.tipo;
            return padre;
        }

        // Primera declaración
        boolean insertado = ts.insertar(id, nodoE.tipo, "variable", nodoK.linea, nodoK.columna);
        if (!insertado) {
            reportarSem(CatalogoErrores.variableRedeclarada(id, nodoK.linea, nodoK.columna));
            padre.tipo = "error";
            return padre;
        }

        padre.tipo = nodoE.tipo;
        return padre;
    }

    /**
     * Compatibilidad de asignación con promoción int → real:
     *   - null  se puede asignar a cualquier tipo
     *   - int   se puede asignar donde se espera real (promoción implícita)
     *   - real  NO se puede asignar donde se espera int (pérdida de precisión)
     *   - igual tipo siempre es compatible
     */
    private boolean compatibleAsignacion(String tipoVar, String tipoNuevo) {
        if (tipoVar == null || tipoNuevo == null)           return true;
        if ("error".equals(tipoVar)  || "error".equals(tipoNuevo)) return true;
        if ("null".equals(tipoNuevo))                       return true;
        // Promoción implícita int → real
        if ("real".equals(tipoVar)   && "int".equals(tipoNuevo))   return true;
        return tipoVar.equals(tipoNuevo);
    }

    // E -> P
    public Atributos evaluarE_P(Atributos nodoP) {
        Atributos padre = new Atributos();
        padre.TS   = nodoP.TS;
        padre.tipo = nodoP.tipo;
        return heredarPos(padre, nodoP);
    }

    // P -> P OR Q
    public Atributos evaluarP_OR(Atributos nodoP1, Atributos nodoQ) {
        Atributos padre = new Atributos();
        TablaSimbolos ts = (nodoP1.TS != null) ? nodoP1.TS : tablaGlobal;
        heredarPos(padre, nodoP1, nodoQ);

        if ("bool".equals(nodoP1.tipo) && "bool".equals(nodoQ.tipo)) {
            padre.tipo = "bool";
        } else {
            if (!yaEsError(nodoP1.tipo, nodoQ.tipo)) {
                String malo = !"bool".equals(nodoP1.tipo) ? nodoP1.tipo : nodoQ.tipo;
                reportarSem(CatalogoErrores.operandoNoBooleano("OR",
                        String.valueOf(malo), padre.linea, padre.columna));
            }
            padre.tipo = "error";
        }
        padre.TS = ts;
        return padre;
    }

    // P -> Q
    public Atributos evaluarP_Q(Atributos nodoQ) {
        Atributos padre = new Atributos();
        padre.TS   = nodoQ.TS;
        padre.tipo = nodoQ.tipo;
        return heredarPos(padre, nodoQ);
    }

    // Q -> Q AND B
    public Atributos evaluarQ_AND(Atributos nodoQ1, Atributos nodoB) {
        Atributos padre = new Atributos();
        TablaSimbolos ts = (nodoQ1.TS != null) ? nodoQ1.TS : tablaGlobal;
        heredarPos(padre, nodoQ1, nodoB);

        if ("bool".equals(nodoQ1.tipo) && "bool".equals(nodoB.tipo)) {
            padre.tipo = "bool";
        } else {
            if (!yaEsError(nodoQ1.tipo, nodoB.tipo)) {
                String malo = !"bool".equals(nodoQ1.tipo) ? nodoQ1.tipo : nodoB.tipo;
                reportarSem(CatalogoErrores.operandoNoBooleano("AND",
                        String.valueOf(malo), padre.linea, padre.columna));
            }
            padre.tipo = "error";
        }
        padre.TS = ts;
        return padre;
    }

    // Q -> B
    public Atributos evaluarQ_B(Atributos nodoB) {
        Atributos padre = new Atributos();
        padre.TS   = nodoB.TS;
        padre.tipo = nodoB.tipo;
        return heredarPos(padre, nodoB);
    }

    // B -> NOT B
    public Atributos evaluarB_NOT(Atributos nodoB1) {
        Atributos padre = new Atributos();
        TablaSimbolos ts = (nodoB1.TS != null) ? nodoB1.TS : tablaGlobal;
        heredarPos(padre, nodoB1);

        if ("bool".equals(nodoB1.tipo)) {
            padre.tipo = "bool";
        } else {
            if (!yaEsError(nodoB1.tipo)) {
                reportarSem(CatalogoErrores.operandoNoBooleano("NOT",
                        String.valueOf(nodoB1.tipo), padre.linea, padre.columna));
            }
            padre.tipo = "error";
        }
        padre.TS = ts;
        return padre;
    }

    // B -> R H
    public Atributos evaluarB_RH(Atributos nodoR, Atributos nodoH) {
        Atributos padre = new Atributos();
        TablaSimbolos ts = (nodoR.TS != null) ? nodoR.TS : tablaGlobal;

        nodoH.tipo_izq = nodoR.tipo;
        heredarPos(nodoH, nodoR);
        nodoH = reevaluarH(nodoH);

        padre.tipo = (nodoH.tipo == null || "ε".equals(nodoH.tipo))
                ? nodoR.tipo
                : nodoH.tipo;

        padre.TS = ts;
        return heredarPos(padre, nodoR, nodoH);
    }

    // B -> [ P ]
    public Atributos evaluarB_Parentesis(Atributos nodoP) {
        Atributos padre = new Atributos();
        padre.tipo = nodoP.tipo;
        padre.TS   = (nodoP.TS != null) ? nodoP.TS : tablaGlobal;
        return heredarPos(padre, nodoP);
    }

    // H -> G R
    public Atributos evaluarH_GR(Atributos nodoG, Atributos nodoR) {
        Atributos padre = new Atributos();
        padre.TS     = (nodoR.TS != null) ? nodoR.TS : tablaGlobal;
        padre.op     = nodoG.op;
        padre.tipoDer = nodoR.tipo;
        return heredarPos(padre, nodoR, nodoG);
    }

    // H -> ε
    public Atributos evaluarH_Vacio() {
        Atributos padre = new Atributos();
        padre.tipo = "ε";
        return padre;
    }

    /**
     * Evalúa el operador relacional usando esNumerico() para aceptar tanto
     * "int" como "real" en comparaciones numéricas (<, >, <=, >=, =).
     * La igualdad (=) también permite cad = cad.
     */
    private Atributos reevaluarH(Atributos nodoH) {
        if (nodoH.op == null) return nodoH;   // H vacío

        String tipoIzq = nodoH.tipo_izq;
        String tipoDer = nodoH.tipoDer;
        String op      = nodoH.op;

        boolean ambosNumericos = esNumerico(tipoIzq) && esNumerico(tipoDer);
        boolean cadIgual       = "cad".equals(tipoIzq) && "cad".equals(tipoDer) && "=".equals(op);

        if (ambosNumericos || cadIgual) {
            nodoH.tipo = "bool";
        } else {
            if (!yaEsError(tipoIzq, tipoDer)) {
                reportarSem(CatalogoErrores.comparacionInvalida(
                        op, String.valueOf(tipoIzq), String.valueOf(tipoDer),
                        nodoH.linea, nodoH.columna));
            }
            nodoH.tipo = "error";
        }
        return nodoH;
    }

    // G -> < | > | <= | >= | =
    public Atributos evaluarG(String operador) {
        Atributos nodo = new Atributos();
        nodo.op = operador;
        return nodo;
    }

    // -------------------------------------------------------------------------
    // Operaciones aritméticas — ahora usan tipoResultanteAritmetico()
    // -------------------------------------------------------------------------

    // R -> R + T
    public Atributos evaluarR_Suma(Atributos nodoR1, Atributos nodoT) {
        Atributos padre = new Atributos();
        TablaSimbolos ts = (nodoR1.TS != null) ? nodoR1.TS : tablaGlobal;

        String resultado = tipoResultanteAritmetico(nodoR1.tipo, nodoT.tipo);

        if (resultado != null) {
            padre.tipo = resultado;
        } else if ("cad".equals(nodoR1.tipo) && "cad".equals(nodoT.tipo)) {
            // Concatenación de cadenas
            padre.tipo = "cad";
        } else {
            heredarPos(padre, nodoR1, nodoT);
            if (!yaEsError(nodoR1.tipo, nodoT.tipo)) {
                reportarSem(CatalogoErrores.tiposIncompatibles("+",
                        String.valueOf(nodoR1.tipo), String.valueOf(nodoT.tipo),
                        padre.linea, padre.columna));
            }
            padre.tipo = "error";
        }

        padre.TS = ts;
        return heredarPos(padre, nodoR1, nodoT);
    }

    // R -> R - T
    public Atributos evaluarR_Resta(Atributos nodoR1, Atributos nodoT) {
        Atributos padre = new Atributos();
        TablaSimbolos ts = (nodoR1.TS != null) ? nodoR1.TS : tablaGlobal;

        String resultado = tipoResultanteAritmetico(nodoR1.tipo, nodoT.tipo);

        if (resultado != null) {
            padre.tipo = resultado;
        } else {
            heredarPos(padre, nodoR1, nodoT);
            if (!yaEsError(nodoR1.tipo, nodoT.tipo)) {
                reportarSem(CatalogoErrores.tiposIncompatibles("-",
                        String.valueOf(nodoR1.tipo), String.valueOf(nodoT.tipo),
                        padre.linea, padre.columna));
            }
            padre.tipo = "error";
        }

        padre.TS = ts;
        return heredarPos(padre, nodoR1, nodoT);
    }

    // R -> T
    public Atributos evaluarR_T(Atributos nodoT) {
        Atributos padre = new Atributos();
        padre.tipo = nodoT.tipo;
        padre.TS   = (nodoT.TS != null) ? nodoT.TS : tablaGlobal;
        return heredarPos(padre, nodoT);
    }

    // T -> T * F
    public Atributos evaluarT_Mul(Atributos nodoT1, Atributos nodoF) {
        Atributos padre = new Atributos();
        TablaSimbolos ts = (nodoT1.TS != null) ? nodoT1.TS : tablaGlobal;

        String resultado = tipoResultanteAritmetico(nodoT1.tipo, nodoF.tipo);

        if (resultado != null) {
            padre.tipo = resultado;
        } else {
            heredarPos(padre, nodoT1, nodoF);
            if (!yaEsError(nodoT1.tipo, nodoF.tipo)) {
                reportarSem(CatalogoErrores.tiposIncompatibles("*",
                        String.valueOf(nodoT1.tipo), String.valueOf(nodoF.tipo),
                        padre.linea, padre.columna));
            }
            padre.tipo = "error";
        }

        padre.TS = ts;
        return heredarPos(padre, nodoT1, nodoF);
    }

    // T -> T / F
    public Atributos evaluarT_Div(Atributos nodoT1, Atributos nodoF) {
        Atributos padre = new Atributos();
        TablaSimbolos ts = (nodoT1.TS != null) ? nodoT1.TS : tablaGlobal;

        // La división siempre produce real si alguno de los operandos es real,
        // pero int / int también puede devolver real según la semántica elegida.
        // Aquí se respeta la regla de promoción estándar (int/int → int).
        String resultado = tipoResultanteAritmetico(nodoT1.tipo, nodoF.tipo);

        if (resultado != null) {
            padre.tipo = resultado;
        } else {
            heredarPos(padre, nodoT1, nodoF);
            if (!yaEsError(nodoT1.tipo, nodoF.tipo)) {
                reportarSem(CatalogoErrores.tiposIncompatibles("/",
                        String.valueOf(nodoT1.tipo), String.valueOf(nodoF.tipo),
                        padre.linea, padre.columna));
            }
            padre.tipo = "error";
        }

        padre.TS = ts;
        return heredarPos(padre, nodoT1, nodoF);
    }

    // T -> F
    public Atributos evaluarT_F(Atributos nodoF) {
        Atributos padre = new Atributos();
        padre.tipo = nodoF.tipo;
        padre.TS   = (nodoF.TS != null) ? nodoF.TS : tablaGlobal;
        return heredarPos(padre, nodoF);
    }

    // -------------------------------------------------------------------------

    // F -> K O
    public Atributos evaluarF_KO(Atributos nodoK, Atributos nodoO) {
        Atributos padre = new Atributos();
        TablaSimbolos ts = (nodoK.TS != null) ? nodoK.TS : tablaGlobal;

        String id = nodoK.valor;
        TablaSimbolos.Simbolo entry = ts.buscar(id);

        if (nodoO.tipo == null || "ε".equals(nodoO.tipo)) {
            // Acceso a variable
            if (entry != null) {
                padre.tipo = entry.tipo;
            } else {
                reportarSem(CatalogoErrores.identificadorNoDeclarado(id, nodoK.linea, nodoK.columna));
                padre.tipo = "error";
            }
        } else {
            // Llamada a función
            if (entry != null) {
                if (compatibles(entry.params, nodoO.lista)) {
                    padre.tipo = entry.ret_tipo != null ? entry.ret_tipo : "ok";
                } else {
                    reportarSem(CatalogoErrores.parametrosIncompatibles(id,
                            entry.params == null ? "" : String.join(",", entry.params),
                            nodoO.lista  == null ? "" : String.join(",", nodoO.lista),
                            nodoK.linea, nodoK.columna));
                    padre.tipo = "error";
                }
            } else {
                reportarSem(CatalogoErrores.identificadorNoDeclarado(id, nodoK.linea, nodoK.columna));
                padre.tipo = "error";
            }
        }

        padre.TS = ts;
        return heredarPos(padre, nodoK);
    }

    // F -> num  (int o real según el literal)
    public Atributos evaluarF_Num(Atributos nodoNum) {
        Atributos padre = new Atributos();
        // El tipo ya viene resuelto desde Atributos(Token): "int" o "real"
        padre.tipo = nodoNum.tipo;
        padre.TS   = nodoNum.TS != null ? nodoNum.TS : tablaGlobal;
        return heredarPos(padre, nodoNum);
    }

    // F -> cad
    public Atributos evaluarF_Cad(Atributos nodoCad) {
        Atributos padre = new Atributos();
        padre.tipo = "cad";
        padre.TS   = nodoCad.TS != null ? nodoCad.TS : tablaGlobal;
        return heredarPos(padre, nodoCad);
    }

    // F -> bool
    public Atributos evaluarF_Bool(Atributos nodoBool) {
        Atributos padre = new Atributos();
        padre.tipo = "bool";
        padre.TS   = nodoBool.TS != null ? nodoBool.TS : tablaGlobal;
        return heredarPos(padre, nodoBool);
    }

    // F -> null
    public Atributos evaluarF_Null(Atributos nodoNull) {
        Atributos padre = new Atributos();
        padre.tipo = "null";
        padre.TS   = nodoNull.TS != null ? nodoNull.TS : tablaGlobal;
        return heredarPos(padre, nodoNull);
    }

    // F -> ( E )
    public Atributos evaluarF_Parentesis(Atributos nodoE) {
        Atributos padre = new Atributos();
        padre.tipo = nodoE.tipo;
        padre.TS   = (nodoE.TS != null) ? nodoE.TS : tablaGlobal;
        return heredarPos(padre, nodoE);
    }

    // O -> ( Z )
    public Atributos evaluarO_Call(Atributos nodoZ) {
        Atributos padre = new Atributos();
        padre.tipo  = "call";
        padre.lista = nodoZ.lista;
        padre.TS    = (nodoZ.TS != null) ? nodoZ.TS : tablaGlobal;
        return padre;
    }

    // O -> ε
    public Atributos evaluarO_Vacio() {
        Atributos padre = new Atributos();
        padre.tipo  = "ε";
        padre.lista = new ArrayList<>();
        return padre;
    }

    // Z -> E W
    public Atributos evaluarZ_E_W(Atributos nodoE, Atributos nodoW) {
        Atributos nodoZ = new Atributos();
        nodoZ.lista = new ArrayList<>();
        nodoZ.lista.add(nodoE.tipo);
        if (nodoW.lista != null) nodoZ.lista.addAll(nodoW.lista);
        return nodoZ;
    }

    // Z -> ε
    public Atributos evaluarZ_Vacio() {
        Atributos nodoZ = new Atributos();
        nodoZ.lista = new ArrayList<>();
        return nodoZ;
    }

    // W -> , E W
    public Atributos evaluarW_Lista(Atributos nodoE, Atributos nodoW1) {
        Atributos nodoW = new Atributos();
        nodoW.lista = new ArrayList<>();
        nodoW.lista.add(nodoE.tipo);
        if (nodoW1.lista != null) nodoW.lista.addAll(nodoW1.lista);
        return nodoW;
    }

    // W -> ε
    public Atributos evaluarW_Vacio() {
        Atributos nodoW = new Atributos();
        nodoW.lista = new ArrayList<>();
        return nodoW;
    }

    // Y -> K ( Z ) ;
    public Atributos evaluarY_Llamada(Atributos nodoK, Atributos nodoZ) {
        Atributos nodoY = new Atributos();
        TablaSimbolos ts = (nodoK.TS != null) ? nodoK.TS : tablaGlobal;
        TablaSimbolos.Simbolo entry = ts.buscar(nodoK.valor);

        if (entry != null) {
            if (compatibles(entry.params, nodoZ.lista)) {
                nodoY.tipo = "ok";
            } else {
                reportarSem(CatalogoErrores.parametrosIncompatibles(nodoK.valor,
                        entry.params == null ? "" : String.join(",", entry.params),
                        nodoZ.lista  == null ? "" : String.join(",", nodoZ.lista),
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
        Atributos nodoM = new Atributos();
        TablaSimbolos TS_Padre = (nodoK.TS != null) ? nodoK.TS : tablaGlobal;

        boolean insertado = TS_Padre.insertarMetodo(nodoK.valor, nodoZ.lista, nodoX.tipo, nodoK.linea, nodoK.columna);
        if (!insertado) {
            reportarSem(CatalogoErrores.metodoRedefinido(nodoK.valor, nodoK.linea, nodoK.columna));
            nodoM.tipo = "error";
            return nodoM;
        }

        nodoM.tipo = ("error".equals(nodoJ.tipo) || "error".equals(nodoX.tipo)) ? "error" : "ok";
        return nodoM;
    }

    // J -> N J
    public Atributos evaluarJ_Rec_N(Atributos nodoN, Atributos nodoJ1) {
        Atributos nodoJ = new Atributos();
        nodoJ.tipo = "error".equals(nodoN.tipo) ? "error" : nodoJ1.tipo;
        return nodoJ;
    }

    // J -> D J
    public Atributos evaluarJ_Rec_D(Atributos nodoD, Atributos nodoJ1) {
        Atributos nodoJ = new Atributos();
        nodoJ.tipo = "error".equals(nodoD.tipo) ? "error" : nodoJ1.tipo;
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
        Atributos nodoD = new Atributos();
        if (!"bool".equals(nodoP.tipo)) {
            reportarSem(CatalogoErrores.condicionNoBooleana("DONDE",
                    String.valueOf(nodoP.tipo), nodoP.linea, nodoP.columna));
            nodoD.tipo = "error";
            return nodoD;
        }
        nodoD.tipo = ("ok".equals(nodoJ1.tipo) || "ok".equals(nodoU.tipo) || "ok".equals(nodoJ2.tipo))
                ? "ok" : "error";
        return nodoD;
    }

    // U -> ENCASO [ P ] { J } U
    public Atributos evaluarU_Encaso(Atributos nodoP, Atributos nodoJ, Atributos nodoU1) {
        Atributos nodoU = new Atributos();
        if (!"bool".equals(nodoP.tipo)) {
            reportarSem(CatalogoErrores.condicionNoBooleana("ENCASO",
                    String.valueOf(nodoP.tipo), nodoP.linea, nodoP.columna));
            nodoU.tipo = "error";
            return nodoU;
        }
        nodoU.tipo = ("ok".equals(nodoJ.tipo) || "ok".equals(nodoU1.tipo)) ? "ok" : "error";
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
        Atributos nodoX = new Atributos();
        nodoX.tipo = nodoE.tipo;
        nodoX.TS   = (nodoE.TS != null) ? nodoE.TS : tablaGlobal;
        return nodoX;
    }

    // K -> id
    public Atributos evaluarK(Atributos nodoId) {
        Atributos nodoK = new Atributos();
        nodoK.tipo    = nodoId.valor;
        nodoK.valor   = nodoId.valor;
        nodoK.linea   = nodoId.linea;
        nodoK.columna = nodoId.columna;
        return nodoK;
    }

    // -------------------------------------------------------------------------
    // Compatibilidad de parámetros
    // -------------------------------------------------------------------------

    /**
     * Compara listas de tipos posicionalmente.
     * Se usa esNumerico para permitir que int y real sean intercambiables
     * al pasar argumentos a funciones (promoción implícita).
     */
    public boolean compatibles(List<String> params, List<String> args) {
        if (params == null && args == null) return true;
        if (params == null || args == null) return false;
        if (params.size() != args.size())   return false;

        for (int i = 0; i < params.size(); i++) {
            String p = params.get(i);
            String a = args.get(i);
            // Compatibilidad numérica: int y real son intercambiables
            if (esNumerico(p) && esNumerico(a)) continue;
            if (!p.equals(a)) return false;
        }
        return true;
    }

    public List<String> getListaMensajes() {
        return mensajes;
    }

    private void reportar(String msg) {
        mensajes.add(msg);
        System.out.println(msg);
    }
}