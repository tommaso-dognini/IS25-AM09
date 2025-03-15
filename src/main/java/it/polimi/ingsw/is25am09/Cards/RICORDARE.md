IMPORTANTE!!! 

- nel game, ogni volta che vengono chiamati dei metodi con un player, questo deve
essere il current, altrimenti viene alzata un'eccezione

- Per ogni giocatore, ogni volta che devo calcolare la sua potenza di fuoco/motrice, devo prendere i metodi in card.
Dopo di ciò, prima di passare al player successivo, devo chiamare il metodo di reset.

- In tutte le carte che rimuovono membri della crew, devo iterare fino a che gli elementi da rimuovere non arrivano a 0
  (priceInCrew)

- In WarZoneCard devo iterare nel main su ogni giocatore per fargli ottenere la rispettiva potenza
motrice / di fuoco. Poi aggiungo questo valore alla mappa con il relativo metodo. Dopo di ciò chiamo 
il resto dei metodi per gestire l'effetto:
1) controllo la prima penalità: se è riguardo potenza motrice o di fuoco riempio la mappa come scritt sopra.
Se riguarda l'equipaggio posso saltare questo passaggio.
2) chiamo applyPenaltyCard(int idx), con indice la linea di penalità che ho appena analizzato: in
automatico troverà il giocatore che dovrà subire la penalità e la applicherà (nel caso in cui il giocatore
dev scegliere, devo gestre tale scelta nel game, come descritto nel secondo punto. Così come al secondo punto, anche la rimozione delle
risorse viene iterata fino a che priceInResources non raggiunge 0).
3) passo alla carta successiva (torno al punto 1)
4) N.B: per la penalità shot si segue la stessa logica di Pirates


- In PiratesCard, il primo giocatore della lista degli sconfitti chiama la relativa funzione per salvare la direzione dei colpi, poi per ogni shot, per ogni giocatore, bisogna controllare se il colpo rientra nella matrice e se è valido (seguire commenti nel codice), per poi valutare se il colpo sia pesante o leggero e in base a quello chiamare la rimozione di un componente, attivazione dello scudo, o entrambi se uno scudo non viene attivato volutamente o non ce en sono di efficaci

- In SlaversCard, seguire i commenti nel codice, quindi aggiungere nel Game il codice commentato e da lì chiamare gli opportuni metodi (removeAnInhabitant).





- La carta smugglers va avanti fino a che remainingToRemove > 0. Per quando vince gestione classica, per quando perde:
1) chiamo loseResources, che mi restituisce la lista di magazzini da cui posso rimuovere la merce più preziosa. Dopo di che chiamo
removeRare. Se il giocatore non ha più risorse, non passo i magazzini ma chiamo la funzione removeBattery.

- Macchina stati dentro ogni carta, con internal_state   

- Smugglers commenti su funzione removeBatteries

SI PUO' OTTIMIZZARE IL CODICE NELLE CARTE UTILIZZANDO "game" PASSATO PER PARAMETRO INVECE DI FARE "player.getGame()" OGNI VOLTA
-

COORDINARSI SE UTILIZZARE GET E SET DI ATTRIBUTI ALL'INTERNO DI UNA STESSA CLASSE OPPURE MODIFICARLI DIRETTAMENTE 
-

DECIDERE COME GESTIRE LE ECCEZIONI: QUELLE CRITICHE CHE BLOCANNO IL GIOCO O VANNO GESTITE IN MODO PARTICOLARE, CON UNO SWITCH CASE, QUELLE A CUI BASTA STAMPARE UN MESSAGGIO SENZA BLOCCARE IL GIOCO, CON "catch (Exception e) {System.out.printl(e);}"
-