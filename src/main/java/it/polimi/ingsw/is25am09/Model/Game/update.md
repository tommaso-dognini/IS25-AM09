FLIGHTBOARD:
    positions -> flightboard_positions [mappa con <nomi, posizioni>]
    hourGlassPosition -> hourglass_position [int]
    rewardForWinners -> reward_for_winners [List]
    rewardForBestShip -> reward_for_best_ship [int]
    rewardForResources -> reward_for_resources [Map]

ASSEMBLINGBOARD:
    assemblingBoard -> assembling_board (funzione a parte)

SHIPBOARD:  
    shipBoard -> your_ship_board (funzione a parte)
    bookedComponent -> your_booked_components [Map]
    otherShipBoards -> other_ship_boards [mappa con <playername, mappa di shipboard>]

CARD
    dayToUse -> day_to_use [int]
    priceInCrew -> price_in_crew [int]
    numCosmicCredits -> num_cosmic_credits [int]
    crewNumberNeeded -> crew_number_needed [int]
    resources -> resources [Map]
    firePower -> fire_power [int]
    meteorList -> meteor_list [mappa con <indice, dimensione e direzione>] 
    planetsMap -> planets_map [mappa con <indice, mappa di risorse>]
    crewNumberToRemove -> crew_number_to_remove [int]
    penaltyPoints -> penalty_points [int]
    reward -> reward [Map]
    rarest -> rarest [string]
    warZoneLines -> war_zone_lines [List]
    penaltyLines -> penalty_lines [List]
    penaltyValues -> penalty_values [List]
    shotsList -> shots_list [mappa con <indice, dimensione e direzione>]
    priceInResources -> price_in_resources [int]
    shotsDirection -> shots_direction [List]
    shotIndex -> shot_index [int]
    penaltyLine -> penalty_line [int]


PLAYER:
    handledComponent -> your_handled_component [lista]
    numCosmicCredits -> your_cosmic_credits [int]

GAME:
    players -> players [List]

TUTTI I COMPONENTI NON SONO ACCESSIBILI DIRETTAMENTE MA TRAMITE SHIPBOARD E ASSEMBLINGBOARD (GIA' IMPLEMENTATI A PARTE)