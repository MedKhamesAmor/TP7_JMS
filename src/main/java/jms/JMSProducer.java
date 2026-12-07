package jms;

import org.apache.activemq.ActiveMQConnectionFactory;

import javax.jms.Connection;
import javax.jms.ConnectionFactory;
import javax.jms.DeliveryMode;
import javax.jms.MessageProducer;
import javax.jms.Session;
import javax.jms.TextMessage;
import javax.jms.Topic;

/**
 * Producteur JMS (Étape 3) :
 * Se connecte au broker ActiveMQ (tcp://localhost:61616), crée une session transactionnelle,
 * et publie un TextMessage non persistant sur un Topic.
 */
public class JMSProducer {
    public static final String BROKER_URL = "tcp://localhost:61616";
    public static final String TOPIC_NAME = "TP7_Topic";

    public static void main(String[] args) {
        String senderName = (args.length >= 1) ? args[0] : "MedKhamesAmor";
        String brokerUrl = (args.length >= 2) ? args[1] : BROKER_URL;

        System.out.println("=========================================================");
        System.out.println(" Producteur JMS (ActiveMQ)");
        System.out.println("=========================================================");

        Connection connection = null;
        Session session = null;

        try {
            // 2-4. Création et configuration de la ConnectionFactory avec l'URL TCP du broker
            ConnectionFactory connectionFactory = new ActiveMQConnectionFactory(brokerUrl);

            // 5. Création de la Connection et démarrage
            connection = connectionFactory.createConnection();
            connection.start();
            System.out.println("Connexion établie avec le broker : " + brokerUrl);

            // 6. Création d'une session transactionnelle (true) avec accusé AUTO_ACKNOWLEDGE
            session = connection.createSession(true, Session.AUTO_ACKNOWLEDGE);

            // 7. Création de la destination de type Topic
            Topic topic = session.createTopic(TOPIC_NAME);

            // 8. Création du MessageProducer et configuration en mode NON_PERSISTENT
            MessageProducer producer = session.createProducer(topic);
            producer.setDeliveryMode(DeliveryMode.NON_PERSISTENT);

            // 9. Création et envoi du TextMessage
            String payload = "Hello World! From: " + senderName;
            TextMessage message = session.createTextMessage(payload);
            producer.send(message);

            // Validation obligatoire de la transaction pour que le broker distribue le message
            session.commit();
            System.out.println("[Producteur] Message envoyé et validé sur le Topic '" + TOPIC_NAME + "' :");
            System.out.println(" -> \"" + payload + "\"");

        } catch (Exception e) {
            System.err.println("Erreur Producteur JMS : " + e.getMessage());
            e.printStackTrace();
        } finally {
            // 10-11. Fermeture propre de la session et de la connexion
            try {
                if (session != null) session.close();
                if (connection != null) connection.close();
                System.out.println("Session et connexion Producteur fermées.");
            } catch (Exception e) {
                System.err.println("Erreur lors de la fermeture : " + e.getMessage());
            }
        }
    }
}
