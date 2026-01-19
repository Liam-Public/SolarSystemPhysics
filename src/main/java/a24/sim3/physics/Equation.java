package a24.sim3.physics;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Equation {
    private String nom;
    private Set<String> elementsRequis;
    private String expression;

    public Equation(String nom, String expression) {
        this.nom = nom;
        this.expression = expression;
        this.elementsRequis = new HashSet<>();

        //on valide l'Équation
        if(!validateNom(nom))throw new RuntimeException("Mauvais nom");

        //on extrait le variables requises
        this.elementsRequis.addAll(extraitElementsRequis(expression));
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getExpression() {
        return expression;
    }

    public void setExpression(String expression) {
        this.expression = expression;
    }


    public Set<String> getElementsRequis() {
        return elementsRequis;
    }


    private static Set<String> extraitElementsRequis(String expressionString) {
        Set<String> elementSet = new HashSet<>();

        Pattern patron = Pattern.compile("([a-zA-Z]+[0-9_]*)");
        Matcher matcher = patron.matcher(expressionString);
        while (matcher.find()) {
            elementSet.add(matcher.group());
        }

        return elementSet;
    }

    private boolean validateNom(String name) {
        return extraitElementsRequis(name).size() == 1;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Equation equation = (Equation) o;
        return Objects.equals(nom, equation.nom);
    }

    @Override
    public int hashCode() { //je l'ai ajouté
        return Objects.hashCode(nom);
    }

    @Override
    public String toString() {
        return nom + "=" + expression + " requiert: " + elementsRequis;
    }
}
