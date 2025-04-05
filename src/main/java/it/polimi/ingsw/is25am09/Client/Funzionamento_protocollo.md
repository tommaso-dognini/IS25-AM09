# FUNZIONAMENTO PROTOCOLLO DI COMUNICAZIONE CON SOCKET

## LATO CLIENT:
- il client digita una funzione, se validata viene creata e mandata all'handler (socket o RMI; da definite in GameCLI).
- l'handler invia la funzione al server

## #LATO SERVER:
- il server riceve la funzione dal client, la deserializza (tramite deserialize) e la aggiunge in pila del controller.
- una volta eseguita la funzione, l'observer notifica tutti i client e aggiorna gli stati dei client.

# COME IMPLEMENTARE LE SOCKET:

## LATO CLIENT:
- definire l'handler in GameCLI come socket o RMI e definire come gestisce i messaggi/batch. (Deve essere aggiunta la serializzazione)

## LATO SERVER:
- nella socket del server, alla fine della funzione di recezione, chiamare la deserializzazione e l'aggiunta in pila della funzione ricevuta