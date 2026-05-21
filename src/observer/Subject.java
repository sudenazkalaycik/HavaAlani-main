package observer;

public interface Subject {
    void attach(Observer gozlemci);
    void detach(Observer gozlemci);
    void notifyObservers();
}
