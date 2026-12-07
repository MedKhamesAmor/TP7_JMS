package jms;

import org.apache.activemq.broker.BrokerService;

/**
 * Classe démarrant un Message Broker ActiveMQ embarqué.
 * Écoute sur toutes les interfaces réseau sur le port TCP 61616.
 */
public class EmbededActiveMQ {
    public static final String BROKER_URL = "tcp://0.0.0.0:61616";

    public static void main(String[] args) {
        System.out.println("=========================================================");
        System.out.println(" Démarrage du Broker ActiveMQ Embarqué (Port 61616)");
        System.out.println("=========================================================");

        try {
            // a. Créer un objet BrokerService pour représenter le broker ActiveMQ
            BrokerService broker = new BrokerService();
            broker.setPersistent(false);
            broker.setUseJmx(false);

            // b. Ajouter un connecteur TCP écoutant sur toutes les interfaces (0.0.0.0:61616)
            broker.addConnector(BROKER_URL);

            // c. Démarrer le broker
            broker.start();
            System.out.println("Broker ActiveMQ démarré avec succès sur : " + BROKER_URL);
            System.out.println("En attente des connexions Producteurs / Consommateurs...");

            // Maintenir le broker actif jusqu'à son arrêt
            broker.waitUntilStopped();
        } catch (Exception e) {
            System.err.println("Erreur lors du démarrage du Broker ActiveMQ : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
