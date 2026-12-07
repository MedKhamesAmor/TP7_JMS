package jms;

import org.apache.activemq.ActiveMQConnectionFactory;

import javax.jms.Connection;
import javax.jms.ConnectionFactory;
import javax.jms.JMSException;
import javax.jms.Message;
import javax.jms.MessageConsumer;
import javax.jms.MessageListener;
import javax.jms.Session;
import javax.jms.TextMessage;
import javax.jms.Topic;
import java.util.concurrent.CountDownLatch;

/**
 * Consommateur JMS (Étape 4) :
 * Se connecte au broker ActiveMQ (tcp://localhost:61616), s'abonne au Topic,
 * et reçoit les messages de façon asynchrone via un MessageListener.
 */
public class JMSConsumer {
    public static final String BROKER_URL = "tcp://localhost:61616";
    public static final String TOPIC_NAME = "TP7_Topic";

    public static void main(String[] args) {
        String brokerUrl = (args.length >= 1) ? args[0] : BROKER_URL;

        System.out.println("=========================================================");
        System.out.println(" Consommateur JMS Asynchrone (ActiveMQ)");
        System.out.println("=========================================================");

        try {
            // 4. Initialisation de la ConnectionFactory avec l'URL tcp://localhost:61616
            ConnectionFactory connectionFactory = new ActiveMQConnectionFactory(brokerUrl);

            // 5. Création de la connexion vers le serveur JMS
            Connection connection = connectionFactory.createConnection();

            // 6. Création d'une session non transactionnelle avec accusé automatique
            Session session = connection.createSession(false, Session.AUTO_ACKNOWLEDGE);

            // 7. Création de la destination (Topic)
            Topic topic = session.createTopic(TOPIC_NAME);

            // 8. Création du MessageConsumer associé au Topic
            MessageConsumer consumer = session.createConsumer(topic);

            // 10. Mise en place du JMS Listener pour la réception asynchrone
            consumer.setMessageListener(new MessageListener() {
                @Override
                public void onMessage(Message message) {
                    try {
                        if (message instanceof TextMessage) {
                            TextMessage textMessage = (TextMessage) message;
                            System.out.println("\n[Consommateur] Nouveau message reçu sur '" + TOPIC_NAME + "' :");
                            System.out.println(" -> Contenu : \"" + textMessage.getText() + "\"");
                        } else {
                            System.out.println("\n[Consommateur] Message non-textuel reçu : " + message);
                        }
                    } catch (JMSException e) {
                        System.err.println("Erreur de lecture du message : " + e.getMessage());
                    }
                }
            });

            // 9. Démarrage de la connexion pour commencer la réception
            connection.start();
            System.out.println("Consommateur abonné au Topic '" + TOPIC_NAME + "' sur " + brokerUrl);
            System.out.println("En attente de messages asynchrones... (Ctrl+C ou Stop pour arrêter)");

            // Fermeture propre lors de l'arrêt du processus
            CountDownLatch keepAliveLatch = new CountDownLatch(1);
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try {
                    consumer.close();
                    session.close();
                    connection.close();
                } catch (JMSException ignored) {
                } finally {
                    keepAliveLatch.countDown();
                }
            }));

            keepAliveLatch.await();

        } catch (Exception e) {
            System.err.println("Erreur Consommateur JMS : " + e.getMessage());
            e.printStackTrace();
        }
    }
}
