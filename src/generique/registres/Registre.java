package generique.registres;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Registre générique : garde des éléments identifiés par une clé (leur code ou leur numéro). */
public abstract class Registre<T> {

    private final Map<String, T> elements = new LinkedHashMap<>();

    /** Clé qui identifie un élément dans le registre. */
    protected abstract String cle(T element);

    public T trouver(String id) {
        return id == null ? null : elements.get(id.trim().toUpperCase());
    }

    public void ajouter(T element) {
        String c = cle(element).trim().toUpperCase();
        if (elements.containsKey(c)) {
            throw new IllegalArgumentException("Le code " + c + " existe déjà.");
        }
        elements.put(c, element);
    }

    public void retirer(String id) {
        elements.remove(id.trim().toUpperCase());
    }

    public boolean contient(String id) {
        return trouver(id) != null;
    }

    public List<T> tous() {
        return new ArrayList<>(elements.values());
    }

    public List<T> selectionner(Specification<? super T> critere) {
        List<T> res = new ArrayList<>();
        for (T e : elements.values()) {
            if (critere.estSatisfaitePar(e)) res.add(e);
        }
        return res;
    }
}
