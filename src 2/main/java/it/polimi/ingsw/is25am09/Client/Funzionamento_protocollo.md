# FUNZIONAMENTO PROTOCOLLO DI COMUNICAZIONE CON SOCKET (CLIENT -> SERVER)

### LATO CLIENT:
- il client digita una funzione, se validata viene serializzata e mandata all'handler (socket o RMI; da definite in GameCLI).
- l'handler invia la funzione al server 

### LATO SERVER:
- il server riceve la funzione dal client, la deserializza (tramite deserialize) e la aggiunge in pila del controller.

## COME IMPLEMENTARE LE SOCKET: (CLIENT -> SERVER)

### LATO CLIENT:
- definire l'handler in GameCLI come socket o RMI e definire come gestisce i messaggi/batch. Cioè implementare sendMessage e sendBatchMessage.
- salvare socket del server quando mi connetto.

### LATO SERVER:
- nella socket del server, alla fine della funzione di recezione, chiamare la deserializzazione e l'aggiunta in pila della funzione ricevuta

# FUNZIONAMENTO PROTOCOLLO DI COMUNICAZIONE CON SOCKET (SERVER -> CLIENT)

### LATO SERVER:
- ogni funzione che, potenzialmente, fa cambiare stato, chiama l'update dell'observer, che utilizza l'interfaccia SocketConnection per mandare i messaggi ai vari client

### LATO ClIENT:
- la socket del client riceve il messaggio e lo deve deserializzare, poi chiama tutti i metodi per aggiornare lo stato attuale

## COME IMPLEMENTARE LE SOCKET: (SERVER -> CLIENT)

### LATO SERVER:
- definire il sendMessage in SocketConnection (deve solo inviare il messaggio serializzato).
- aggiungere le socket alla lista quando si connettono.

### LATO CLIENT:
- nella socket del client, appena arriva il messaggio lo deserializzo e faccio le chiamate ai vari metodi


<br><br>


-*Per recezione messaggio devo fare lo stesso sia in client che server: deserializzo e chiamo le funzioni (update o esecuzione). 
Per invio del messaggio (entrambi hanno tutto già creato e messaggio serializzato, serve solo l'invio) devo implementare sendMessage
in entrambe le socket. In quella del client devo implementare anche sendBatchMessage*



-*nella CLI devo eliminare l'hanlder fittizio una volta definite le socket/RMI*



