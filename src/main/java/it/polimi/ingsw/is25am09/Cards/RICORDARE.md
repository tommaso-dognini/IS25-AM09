- nel game, ogni volta che vengono chiamati dei metodi con un player, questo deve
essere il current, altrimenti viene alzata un'eccezione

- Per ogni giocatore, ogni volta che devo calcolare la sua potenza di fuoco/motrice, devo prendere i metodi in card.
Dopo di ciò, prima di passare al player successivo, devo chiamare il metodo di reset.

- In tutte le carte che rimuovono membri della crew, devo iterare fino a che gli elementi da rimuovere non arrivano a 0
  (priceInCrew)

- In PiratesCard, il primo giocatore della lista degli sconfitti chiama la relativa funzione per salvare la direzione dei colpi, poi per ogni shot, per ogni giocatore, bisogna controllare se il colpo rientra nella matrice e se è valido (seguire commenti nel codice), per poi valutare se il colpo sia pesante o leggero e in base a quello chiamare la rimozione di un componente, attivazione dello scudo, o entrambi se uno scudo non viene attivato volutamente o non ce en sono di efficaci

- In SlaversCard, seguire i commenti nel codice, quindi aggiungere nel Game il codice commentato e da lì chiamare gli opportuni metodi (removeAnInhabitant).

- La carta smugglers va avanti fino a che remainingToRemove > 0

- Smugglers e WarZone scritta su foglio di Riccardo (mandato foto sul gruppo)