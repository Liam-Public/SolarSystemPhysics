package a24.sim3.physics;

import org.mariuszgromada.math.mxparser.*;

import java.util.*;
import java.util.regex.Pattern;

/**
 * S'occupe de gérer les équations, les variables et les calculs.
 */
public class MoteurCalcul {
    Set<Equation> equations = new HashSet<>();
    Map<String, Constant> constantes = new HashMap<>();
    Map<String, Set<String>> loopDetector = new HashMap();

    /**
     * Ajoute une variable à la liste des variables si elle est requise par une équation.
     * @param variable Le nom de la nouvelle variable à ajouter
     * @param valeur La valeur numérique de la variable
     */
    private void ajouteVariable(String variable, double valeur) {
        if (getVariablesRequises().contains(variable)) {
            Constant constant = new Constant(variable, valeur);
            constantes.put(constant.getConstantName(), constant);
            if (equations.contains(new Equation(variable, "")))
                effaceEquation(variable);
        }
    }

    /**
     * Ajoute une variable permanente à la liste des variables
     * @param nomVariable Le nom de la nouvelle variable à ajouter
     * @param valeur La valeur numérique de la variable
     */
    public void ajouteVariablePermanente(String nomVariable, double valeur) {
        ajouteEquation(nomVariable + "007 = " + nomVariable);
        setValeurVariable(nomVariable, valeur);
    }

    /**
     * Ajouter un nombre indéterminé d'équations.
     * @param nouvellesEquations les équations à ajouter.
     */
    public void ajouteEquations(String... nouvellesEquations) {
        for (String equation : nouvellesEquations) {
            ajouteEquation(equation);
        }
    }

    /**
     * Ajouter une équation au moteur calcul
     * @param nouvelleEquation L'équation à ajouter
     * @throws AssertionError
     */
    public void ajouteEquation(String nouvelleEquation) throws AssertionError {
        String[] equationSeparee = nouvelleEquation.split("=");
        if (equationSeparee.length != 2) throw new AssertionError("Équation non valide");

        Equation equation = new Equation(equationSeparee[0].strip(), equationSeparee[1].strip());
        if (equation.getElementsRequis().contains(equation.getNom())) throw new AssertionError("Équation récursive");
        getVariablesName().remove(equation.getNom());

        if (equation.getElementsRequis().isEmpty())
            ajouteVariable(equation.getNom(), calcule(equation.getExpression()));
        else {
            for (String element : equation.getElementsRequis()) {
                if (!constantes.containsKey(element) && !equations.contains(new Equation(element, "")))
                    constantes.put(element, new Constant(element, Double.NaN));
            }
            equations.remove(equation);
            equations.add(equation);
        }
    }

    /**
     * Efface une équation du moteur de calcul.
     * @param nomEquation Le nom de l'équation.
     */
    public void effaceEquation(String nomEquation) {

        if (!nomEquation.isEmpty())
            equations.remove(new Equation(nomEquation, ""));

        for (Equation equation : equations) {
            if (equation.getElementsRequis().contains(nomEquation))
                constantes.put(nomEquation, new Constant(nomEquation));
        }

        boolean contenu;
        ArrayList<String> consts = new ArrayList<>();
        for (Map.Entry<String, Constant> constant : constantes.entrySet()) {
            contenu = false;
            for (Equation equation : equations) {
                if (equation.getElementsRequis().contains(constant.getKey()))
                    contenu = true;
            }
            if (!contenu)
                consts.add(constant.getKey());
        }
        for (String c : consts)
            constantes.remove(c);
    }

    /**
     * Calcule le String d'une équation
     * @param nomEquation L'équation sous la forme d'un String
     * @return Le résultat du calcul.
     */
    public double calcule(String nomEquation) {
        try {
            for (Equation equation : equations) {
                if (equation.equals(new Equation(nomEquation, "")))
                    return calcule(equation);
            }
        } catch (Throwable ignored) {}

        for (Map.Entry<String, Constant> cons : constantes.entrySet()) {
            if (nomEquation.equals(cons.getKey()))
                return cons.getValue().getConstantValue();
        }
        Pattern pattern = Pattern.compile("[a-z]", Pattern.CASE_INSENSITIVE);
        if (pattern.matcher(nomEquation).find())
            return calcule(new Equation("standBy0", nomEquation));
        return new Expression(nomEquation).calculate();
    }

    /**
     * Calcule une équation
     * @param equation L'équation
     * @return Le résultat du calcul.
     */
    public double calcule(Equation equation) {
        Set<String> setElementRequis =
                equation.getElementsRequis();
        StringBuilder equationFinale = new StringBuilder(equation.getExpression());

        if (!setElementRequis.isEmpty()) {
            for (String element : setElementRequis) {

                while (equationFinale.indexOf(element) != -1) {
                    int index = equationFinale.indexOf(element);
                    double remplacement;

                    if (constantes.containsKey(element))
                        remplacement = constantes.get(element).getConstantValue();
                    else {
                        if (!loopDetector.containsKey(element)) {
                            HashSet<String> set = new HashSet<>();
                            set.add(equation.getNom());
                            loopDetector.put(element, set);
                        } else {
                            if (loopDetector.get(element).contains(equation.getNom()))
                                return Double.NaN;
                            else
                                loopDetector.get(element).add(equation.getNom());
                        }
                        remplacement = calcule(element);
                    }
                    equationFinale.delete(index, index + element.length());
                    equationFinale.insert(index, remplacement);
                }
            }
        }
        loopDetector.clear();
        return new Expression(equationFinale.toString()).calculate();
    }



    //----------| SETTERS |----------//

    /**
     * Change la valeur d'une variable pour une nouvelle valeur
     * @param nomVariable Le nom de la variable à changer.
     * @param valeur La nouvelle valeur de la variable.
     */
    public void setValeurVariable(String nomVariable, double valeur) {
        constantes.get(nomVariable).setConstantValue(valeur);
        constantes.get(nomVariable).setConstantName(nomVariable);
    }



    //----------| GETTERS |----------//

    /** @return les variables requises pour toutes les équations */
    private Set<String> getVariablesRequises() {
        Set<String> toutesVariables = new HashSet<>();
        for (Equation equation : equations) {
            toutesVariables.addAll(equation.getElementsRequis());
        }
        return toutesVariables;
    }

    /** @return les noms des variables */
    public Collection<String> getVariablesName() {
        return constantes.keySet();
    }

    /**
     * @param variableName nom de la variable
     * @return la valeur de la variable donnée
     */
    public Double getVariableValue(String variableName) {
        return constantes.get(variableName).getConstantValue();
    }

    /** @return les équations */
    public Collection<Equation> getEquations() {
        return equations;
    }

    /** @return Un set de toutes les variables en String */
    public Collection<String> getVariablesString() {
        Set<String> set = new HashSet<>();
        for (Map.Entry<String, Constant> entry : constantes.entrySet()) {
            set.add(entry.getKey() + "=" + entry.getValue().getConstantValue());
        }
        return set;
    }

    /** @return Un set de toutes les équations en String */
    public Collection<String> getEquationsString() {
        Set<String> set = new HashSet<>();
        for (Equation equation : equations) {
            set.add(equation.toString());
        }
        return set;
    }

    /** @return une Map des variables avec comme Key un String de leur nom et comme Value, une Constant. Les deux sont castés en objets. */
    public Map<Object, Object> getVariableValueMap() {
        Map<Object, Object> mapObj = new HashMap<>();
        for (Map.Entry<String, Constant> entry : constantes.entrySet()) {
            mapObj.put(entry.getKey(), entry.getValue());
        }
        return mapObj;

    }

    /** @return une Map des équations avec comme Key un String de leur nom et comme Value, une Equation. Les deux sont castés en objets. */
    public Map<Object, Object> getEquationMap() {
        Map<Object, Object> mapObj = new HashMap<>();
        for (Equation equation : equations) {
            mapObj.put(equation.getNom(), equation);
        }
        return mapObj;
    }
}
