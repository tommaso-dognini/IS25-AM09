

MOLTI PARAMETRI DELLE CARTE SONO INUTILI PER LA GUI, MA SERVONO PER LA CLI. QUELLI UTILI PER LA 
GUI (da reinderizzare a schermo) SONO CONTRASSEGNATI DA ASTERISCHI!! QUELLI CON SCRITTO TRA PARENTESI "SOLO CLI!!" SIGNIFICA CHE PER
LA GUI HANNO UN PARAMETRO DIVERSO DA PRENDERE IN CONSIDERAZIONE, PROBABILEMNTE IN FONDO ALLA LISTA CON 
GLI ASTERISCHI.

- localModel.put("flightboard_positions", new HashMap<>());       posizioni nella flightboard
- localModel.put("hourglass_position", 0);                        posizione clessidra
- localModel.put("reward_for_winners", new ArrayList<>());        reward per il vincitore
- localModel.put("reward_for_best_ship", 0);                      reward per la miglior nave
- localModel.put("reward_for_resources", new HashMap<>());        reward per chi ha più risorse
- localModel.put("assembling_board", new HashMap<>());            assembling board
- localModel.put("your_ship_board", new HashMap<>());             shipboard del giocatore
- localModel.put("other_ship_boards", new HashMap<>());           shipboard degli altri giocatori
- localModel.put("day_to_use", 0);                                giorno di costo della carta 
- localModel.put("price_in_crew", 0);                             prezzo della carta in equipaggio 
- localModel.put("num_cosmic_credits", 0);                        numero di crediti cosmici che da la carta 
- localModel.put("crew_number_needed", 0);                        numero di equipaggio necessario per giocare la carta
- localModel.put("resources", new HashMap<>());                   risorse della carta (solo CLI!!)
- localModel.put("firePower", 0);                                 potenza di fuoco della carta 
- localModel.put("meteorList", new HashMap<>());                  lista di meteore della carta
- localModel.put("planetsMap", new HashMap<>());                  lista dei pianeti (solo CLI!!)
- localModel.put("crew_number_to_remove", 0);                     numero di equipaggio da rimuovere
- localModel.put("penalty_points", 0);                            numero di punti penalità della carta
- localModel.put("reward", new HashMap<>());                      reward della carta (solo CLI!!)
- localModel.put("rarest", "");                                   *risorse più rara da rimuovere* (String)
- localModel.put("war_zone_lines", new ArrayList<>());            numero di linee della war zone
- localModel.put("penalty_lines", new ArrayList<>());             numero di linee della penalty zone
- localModel.put("penalty_values", new ArrayList<>());            valori delle linee della penalty zone
- localModel.put("shots_list", new HashMap<>());                  lista dei colpi della carta
- localModel.put("price_in_resources", 0);                        prezzo della carta in risorse
- localModel.put("shots_direction", new ArrayList<>());           direzione dei colpi della carta
- localModel.put("shot_index", 0);                                indice del colpo
- localModel.put("penalty_line", 0);                              penalty line della carta
- localModel.put("your_cosmic_credits", 0);                       crediti cosmici del giocatore
- localModel.put("players", new ArrayList<>());                   lista di giocatori attivi
- localModel.put("your_booked_components", new ArrayList<>());    componenti prenotate del giocatore
- localModel.put("your_handled_component", new HashMap<>());      componente gestita dal giocatore
- localModel.put("all_players", new ArrayList<>());               lista di giocatori che hanno perso e attivi
- localModel.put("cabin_inhabitants", new HashMap<>());           *mappa di cabine con i rispettivi abitanti* (Map<int[], List<String>>) -> <coordinata, lista di abitanti>
- localModel.put("hold_resources", new HashMap<>());              *mappa di hold con risorse* (Map<int[], Map<String, Integer>>) -> <coordinata, <colore risorsa, quantità>>
- localModel.put("rarest_holder", new ArrayList<>());             *lista di hold che contengono la risorsa più rara* (List<int[]>)
- localModel.put("battery_holder", new ArrayList<>());            *lista di magazzini batteria* (List<int[]>)
- localModel.put("double_engines", new ArrayList<>());            *lista di motori doppi* (List<int[]>)
- localModel.put("double_cannons", new ArrayList<>());            *lista di cannoni doppi* (List<int[]>)
- localModel.put("card_resources", new HashMap<>());              *risorse della carta* (Map<String, Integer>) -> <colore risorsa, quantità>
- localModel.put("planets_list", new HashMap<>());                *lista dei pianeti* (Map<String, String>) -> <indice pianeta, nome player che lo occupa (free se libero)>