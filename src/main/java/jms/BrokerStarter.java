package jms;

/**
 * Point d'entrée alternatif conforme à l'Étape 5 de l'énoncé (BrokerStarter.java),
 * déléguant le démarrage au broker embarqué EmbededActiveMQ.
 */
public class BrokerStarter {
    public static void main(String[] args) {
        EmbededActiveMQ.main(args);
    }
}
