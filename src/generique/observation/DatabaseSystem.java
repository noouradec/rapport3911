package generique.observation;

import java.util.ArrayList;
import java.util.List;

/**
 * Sujet abstrait (patron Observateur).
 * La methode s'appelle notifyObservers() et non notify() : en Java,
 * Object.notify() est final et ne peut pas etre redefinie.
 */
public abstract class DatabaseSystem {

    private final List<Observer> observers = new ArrayList<>();

    public synchronized void attach(Observer o) {
        observers.add(o);
    }

    public synchronized void detach(Observer o) {
        observers.remove(o);
    }

    public void notifyObservers() {
        List<Observer> copie;
        synchronized (this) {
            copie = new ArrayList<>(observers);
        }
        for (Observer o : copie) {
            o.update();
        }
    }
}
