# Galaxy Trucker - Java Implementation

This project is a Java-based implementation of the board game GALAXY TRUCKER developed at Politecnico di Milano as part of the Software Engineering course.

**Group code:** IS25AM09

## Team Members

- Mattia D'Onghia
- Tommaso Dognini
- Riccardo De Angelis
- Filippo Di Fiore

## Architecture Overview

The implementation follows the Model-View-Controller (MVC) architectural pattern:

### Model

The core game logic is implemented through a state machine where different game states handle specific phases of the game:

- **Game States**:
    - `WaitingState`: Players join and the game setup occurs
    - `AssemblingState`: Players build their spaceships by selecting components
    - `ShipCheckingState`: Ships are validated for structural integrity
    - `InhabitantsPlacingState`: Players place crew members on their ships
    - `DrawingState`: Cards are drawn to determine events
    - `ActivateState`: Players activate components like engines and cannons
    - `TurnState`: Players take actions during their turn
    - `CheckTurnState`: Game checks whose turn is next
    - `RewardState`: Final scoring and determining the winner

### Controller

The controller follows the Command pattern:

- `CommandFactory`: Creates appropriate command objects based on client messages
- `Command`: Abstract class for all game commands
- `CommandHistory`: Manages a queue of pending commands
- `GameController`: Coordinates command execution and game flow

### Communication

The game implements a client-server architecture using:

- **Socket-based communication**: Allows players to connect remotely
- **JSON messages**: Serialized game commands and updates
- `ObserverManager`: Manages observer pattern for game state changes
- `GameUpdateMessage` and `StateUpdateMessage`: Structures for sending updates to clients

## Implemented Features

- **Complete Game Rules**: Implements all core mechanics of GALAXY TRUCKER
- **Multiplayer Support**: Allows multiple players to join and play together
- **Modular Design**: Well-structured code with clear separation of concerns
- **Robust Error Handling**: Validates player actions and provides feedback
- **Game Persistence**: Saves game states for recovery (implemented via `GamePersistenceManager`)


## Installation and Setup

### Prerequisites
- Java Development Kit (JDK) 21 or higher
- Network connection for multiplayer functionality

## Game Flow

1. **Lobby Phase**: Players join the game server
2. **Ship Assembly**: Players build their ships by placing components
3. **Ship Validation**: Game checks if ships are structurally sound
4. **Flight Phase**: Players navigate through space encountering various events
5. **Final Scoring**: Game calculates final scores based on multiple factors

## Game States in Detail

### WaitingState
In this initial state, players can join the game. Once enough players have joined, the game can be started, transitioning to the AssemblingState.

### AssemblingState
Players build their ships by selecting components from the common area and placing them on their individual ship boards. Players can:
- Pick components
- Rotate components
- Place components
- Book components for later use

The state includes timer functionality (hourglass) to limit the assembly phase, after which the game automatically moves to the next state.

### ShipCheckingState
The game validates each player's ship for structural integrity. Invalid constructions are identified, and players must remove problematic components. This ensures all ships follow the game's building rules before proceeding.

### InhabitantsPlacingState
Players place crew members (normal humans and aliens) on their ship cabins. Special rules apply for alien placement, requiring appropriate life support systems.

### DrawingState
Cards are drawn that determine the events players will encounter. Based on the card type, the game transitions to different states to handle specific card effects.

### ActivateState
Players activate engines and cannons based on their ship's capabilities and the challenges presented by the current card.

### TurnState
The main action phase where players respond to events, manage resources, and make strategic decisions based on the current card in play.

### CheckTurnState
After each player's actions, this state determines whose turn is next and handles transition to the appropriate state based on game progress.

### RewardState
The final state where scores are calculated and the winner is determined based on:
- Ship integrity
- Collected resources
- Cosmic credits
- Player voting for "Best Ship"


## License

This project is distributed under the MIT License, which permits unrestricted use, distribution, and reproduction in any medium, provided the original work is properly cited.

```
MIT License

Copyright (c) 2024 Mattia D'Onghia, Tommaso Dognini, Riccardo De Angelis, Filippo Di Fiore

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
SOFTWARE.
```

## Contact

For any questions or contributions, please contact **tommaso.dognini@mail.polimi.it** or open an issue in the repository.