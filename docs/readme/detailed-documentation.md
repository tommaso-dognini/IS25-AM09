# Documentazione Tecnica Dettagliata

## Indice
1. [Introduzione](#introduzione)
2. [Diagrammi UML e Architettura](#diagrammi-uml-e-architettura)
3. [Architettura del Sistema](#architettura-del-sistema)
4. [Gestione Thread e Comunicazione](#gestione-thread-e-comunicazione)
5. [Pattern Utilizzati](#pattern-utilizzati)
6. [Struttura del Progetto](#struttura-del-progetto)
7. [Modalità di Connessione](#modalità-di-connessione)
8. [Protocollo di Comunicazione](#protocollo-di-comunicazione)
9. [Automa a Stati Finiti](#automa-a-stati-finiti)
10. [Installazione e Avvio](#installazione-e-avvio)

---

## Introduzione

Galaxy Trucker è un'implementazione Java completa del gioco da tavolo omonimo, sviluppata presso il Politecnico di Milano come parte del corso di Ingegneria del Software. 


### Caratteristiche Principali
- **Architettura MVC completa**: Separazione netta tra Model, View e Controller
- **Dual Network Support**: Socket TCP con serializzazione JSON e RMI
- **State Machine Game Engine**: Gestione delle fasi di gioco tramite automa a stati finiti
- **Command Pattern**: Sistema robusto di gestione comandi con factory
- **Observer Pattern**: Aggiornamenti real-time ai client
- **Heartbeat System**: Monitoraggio automatico delle connessioni e persistenza alle disconnessioni

---

## Diagrammi UML e Architettura

### Diagrammi UML Disponibili

Il progetto include diversi diagrammi UML che documentano l'architettura del sistema:

#### Diagrammi Strutturali
- **[UML_HighLevel_ModelController.puml](../UML_HighLevel_ModelController.puml)**: Architettura ad alto livello Model-Controller
- **[UML_Model_GalaxyTrucker.puml](../UML_Model_GalaxyTrucker.puml)**: Dettaglio del layer Model
- **[UML_Client_GalaxyTrucker.puml](../UML_Client_GalaxyTrucker.puml)**: Architettura del client
- **[UML_CommunicationProtocol_GalaxyTrucker.puml](../UML_CommunicationProtocol_GalaxyTrucker.puml)**: Protocolli di comunicazione

#### Diagrammi di Sequenza
- **[sequence_connection_lobby.puml](../sequence_connection_lobby.puml)**: Connessione client e gestione lobby
- **[sequence_card_placement.puml](../sequence_card_placement.puml)**: Sequenza di piazzamento carte
- **[sequence_game_state_transitions.puml](../sequence_game_state_transitions.puml)**: Transizioni di stato del gioco
- **[sequence_endgame_scoring.puml](../sequence_endgame_scoring.puml)**: Calcolo punteggi finali

---

*[Continua con tutto il resto del contenuto tecnico...]*