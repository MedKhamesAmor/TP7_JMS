# TP 7 : Système distribué asynchrone : JMS
## Activité : Implémentation JMS avec ActiveMQ

**Université de Sfax - Faculté des Sciences de Sfax (FSS)**  
**Département d'Informatique et des Communications**  
**Filière :** Auditoire LSI 3 — Année Universitaire 2026 – 2027  
**Matière :** Développement d'applications réparties  
**Enseignantes :** Amal ABID (Responsable de cours) / Zeineb DAOUD (Enseignante des TPs)  

---

## 1. Objectifs de l'activité
- Comprendre les concepts des **MOM** (*Message-Oriented Middleware*) et de l'API **JMS** (*Java Message Service*).
- Mettre en œuvre une communication asynchrone client/serveur basée sur le modèle **Publish / Subscribe** via un **Topic** JMS.
- Configurer un projet Maven avec les dépendances **Apache ActiveMQ (`5.19.1`)** et **SLF4J (`2.0.9`)**.
- Démarrer un **Broker ActiveMQ embarqué** (`BrokerService`) en Java écoutant sur toutes les interfaces sur le port TCP `61616`.
- Implémenter un **Producteur JMS** (`JMSProducer`) en session transactionnelle et un **Consommateur JMS asynchrone** (`JMSConsumer`) utilisant un `MessageListener`.

---

## 2. Architecture & Structure du Projet

```
TP7_JMS/
├── .gitignore
├── .idea/
│   └── runConfigurations/        # Configurations de lancement IntelliJ IDEA
├── pom.xml                       # Dépendances Maven (activemq-client, activemq-broker, slf4j-simple)
├── README.md
└── src/
    └── main/
        └── java/
            └── jms/
                ├── EmbededActiveMQ.java  # Broker ActiveMQ embarqué (tcp://0.0.0.0:61616)
                ├── BrokerStarter.java    # Lanceur du broker (Étape 5)
                ├── JMSProducer.java      # Producteur JMS (Session transactionnelle, Topic, NON_PERSISTENT)
                └── JMSConsumer.java      # Consommateur JMS asynchrone (MessageListener)
```

### Schéma de Communication Publish / Subscribe (Topic)
```mermaid
sequenceDiagram
    autonumber
    participant Brk as Broker ActiveMQ (Port 61616)
    participant Cons as JMSConsumer (Abonné)
    participant Prod as JMSProducer (Éditeur)

    Note over Brk: EmbededActiveMQ / BrokerStarter
    Brk->>Brk: broker.addConnector("tcp://0.0.0.0:61616") & start()

    Cons->>Brk: Connexion & abonnement au Topic "TP7_Topic"
    Cons->>Cons: consumer.setMessageListener(...) + connection.start()

    Prod->>Brk: Connexion (Session transactionnelle, AUTO_ACKNOWLEDGE)
    Prod->>Brk: producer.send("Hello World! From: MedKhamesAmor")
    Prod->>Brk: session.commit()
    Brk-->>Cons: Diffusion asynchrone vers onMessage(message)
    Prod->>Brk: session.close() & connection.close()
```

---

## 3. Configuration Maven (`pom.xml`)

Conformément aux consignes du TP, le projet utilise Maven avec :
- `org.apache.activemq:activemq-client:5.19.1`
- `org.apache.activemq:activemq-broker:5.19.1`
- `org.slf4j:slf4j-simple:2.0.9`

---

## 4. Instructions d'Exécution (Ordre obligatoire)

> En mode **Topic (Publish/Subscribe)** avec livraison non persistante, le consommateur doit être abonné **avant** que le producteur ne publie le message pour pouvoir le recevoir.

### Dans IntelliJ IDEA
1. Ouvrir le dossier `TP7_JMS` (**File > Open...** et sélectionner `pom.xml` ou le répertoire `TP7_JMS`).
2. Laisser Maven télécharger/résoudre les dépendances.
3. Exécuter les classes dans l'ordre suivant :
   1. **`BrokerStarter`** (ou **`EmbededActiveMQ`**) — démarre le Broker sur `tcp://0.0.0.0:61616`.
   2. **`JMSConsumer`** — s'abonne au Topic `TP7_Topic` et attend les messages via `MessageListener`.
   3. **`JMSProducer`** — envoie `"Hello World! From: MedKhamesAmor"` et valide la transaction (`session.commit()`).

### En Ligne de Commande (Maven)
```bash
mvn compile
mvn dependency:build-classpath -Dmdep.outputFile=target/cp.txt
```
Puis dans trois terminaux distincts :
```bash
# Terminal 1 : Broker
java -cp "target/classes;$(cat target/cp.txt)" jms.BrokerStarter

# Terminal 2 : Consommateur
java -cp "target/classes;$(cat target/cp.txt)" jms.JMSConsumer

# Terminal 3 : Producteur
java -cp "target/classes;$(cat target/cp.txt)" jms.JMSProducer "MedKhamesAmor"
```

---

## 5. Traces d'Exécution Réelles

### 1. Console Broker (`jms.BrokerStarter` / `jms.EmbededActiveMQ`)
```text
=========================================================
 Démarrage du Broker ActiveMQ Embarqué (Port 61616)
=========================================================
Broker ActiveMQ démarré avec succès sur : tcp://0.0.0.0:61616
En attente des connexions Producteurs / Consommateurs...
```

### 2. Console Consommateur (`jms.JMSConsumer`)
```text
=========================================================
 Consommateur JMS Asynchrone (ActiveMQ)
=========================================================
Consommateur abonné au Topic 'TP7_Topic' sur tcp://localhost:61616
En attente de messages asynchrones... (Ctrl+C ou Stop pour arrêter)

[Consommateur] Nouveau message reçu sur 'TP7_Topic' :
 -> Contenu : "Hello World! From: MedKhamesAmor"
```

### 3. Console Producteur (`jms.JMSProducer`)
```text
=========================================================
 Producteur JMS (ActiveMQ)
=========================================================
Connexion établie avec le broker : tcp://localhost:61616
[Producteur] Message envoyé et validé sur le Topic 'TP7_Topic' :
 -> "Hello World! From: MedKhamesAmor"
Session et connexion Producteur fermées.
```

---

## 6. Synthèse
- **Découplage spatial et temporel :** Grâce au Broker ActiveMQ intermédiaire, le producteur et le consommateur n'ont pas besoin de se connaître directement (contrairement aux sockets TCP directs) : ils communiquent uniquement via le nom logique du `Topic`.
- **Session transactionnelle côté Producteur :** L'utilisation de `connection.createSession(true, Session.AUTO_ACKNOWLEDGE)` nécessite un appel explicite à `session.commit()` afin que le broker publie effectivement les messages accumulés dans la transaction.
- **Réception réactive asynchrone :** L'implémentation de `MessageListener` (`onMessage`) permet au consommateur de traiter les messages dès leur arrivée sans bloquer le thread appelant dans une boucle de scrutation (`receive()`).
