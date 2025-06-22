# Galaxy Trucker - Documentazione del Progetto
## IS25-AM09

**Gruppo:** AM09  
**Membri del Team:**
- Mattia D'Onghia
- Tommaso Dognini
- Riccardo De Angelis  
- Filippo Di Fiore

**Valutazione target:** 30 (con possibilità di 30L)

---

## 📦 Installazione e Avvio

### Requisiti di Sistema
- **Java JDK 23** o superiore
- Sistema operativo: Windows, macOS, Linux

### Download
Scarica i JAR precompilati dalla [sezione Releases](https://github.com/tommaso-dognini/IS25-AM09/releases/latest):
- **galaxy-trucker-server.jar** - Server di gioco
- **galaxy-trucker-client.jar** - Client con interfaccia grafica

### Avvio del Server
```bash
java -jar galaxy-trucker-server.jar
```

### Avvio del Client
```bash
java -jar galaxy-trucker-client.jar
```

Il launcher del client ti guiderà attraverso:
1. **Configurazione server**: Scegli l'IP del server (default: 100.107.237.99 per server remoto)
2. **Tipo di connessione**: Socket TCP o RMI
3. **Interfaccia utente**: GUI (raccomandato) o TUI

---

## 📋 Tabella di Valutazione

In base ai requisiti di progetto, la tabella seguente riporta i punteggi massimi ottenibili:

| Requisiti Soddisfatti | Voto Massimo |
|----------------------|--------------|
| Regole Semplificate + TUI + RMI o Socket | 18 |
| Regole Complete + TUI + RMI o Socket | 20 |
| Regole Complete + TUI + RMI o Socket + 1 FA | 22 |
| Regole Complete + TUI + GUI + RMI o Socket + 1 FA | 24 |
| Regole Complete + TUI + GUI + RMI + Socket + 1 FA | 27 |
| Regole Complete + TUI + GUI + RMI + Socket + 2 FA | 30 |
| **Regole Complete + TUI + GUI + RMI + Socket + 3 FA** | **30L** |

*FA = Funzionalità Avanzata*

### 🎯 Stato Implementazione (Target: 30L)

#### Requisiti Base
| Funzionalità | Stato | Note |
|--------------|-------|------|
| **Regole Complete** | ✅ | Implementazione completa del regolamento Galaxy Trucker |
| **TUI** | ✅ | Interfaccia testuale per terminale con input handler |
| **GUI** | ✅ | Interfaccia grafica JavaFX moderna e intuitiva |
| **Socket TCP** | ✅ | Comunicazione client-server con JSON serialization |
| **RMI** | ✅ | Sistema distribuito con heartbeat monitoring |

#### Funzionalità Avanzate (3/4 implementate)
| Funzionalità Avanzata | Stato | Descrizione |
|----------------------|-------|-------------|
| **Volo di Prova** | ✅ | Scelta tra partita standard e volo di prova con plance differenziate |
| **Partite Multiple** | ✅ | Server gestisce più partite simultanee con lobby di selezione |
| **Resilienza Disconnessioni** | ✅ | Riconnessione giocatori, skip turni, sospensione partite |
| **Persistenza** | ❌ | Salvataggio stato su disco non implementato |

**Punteggio target raggiunto: 30L** (Regole Complete + TUI + GUI + RMI + Socket + 3 FA)

### 📊 Criteri di Valutazione
La valutazione si basa su:
- **Progettazione**: Uso appropriato di design patterns, interfacce, ereditarietà
- **Correttezza**: Implementazione conforme alle specifiche
- **Leggibilità**: Codice ben strutturato con commenti in inglese
- **Documentazione**: JavaDoc, protocollo di comunicazione, UML
- **Testing**: Copertura efficace dei casi di test
- **Strumenti**: Utilizzo di IntelliJ, Git, Maven, GitHub Actions
- **Collaborazione**: Autonomia, impegno e comunicazione nel team

---

# 📚 Documentazione Tecnica

## 📖 Documentazione Completa
- **[JavaDoc Completa](docs/javadoc.pdf)** - Documentazione completa delle API
- **[Architettura del Sistema](docs/readme/architecture.md)** - Design patterns e struttura
- **[Diagrammi UML](docs/readme/uml.md)** - Diagrammi strutturali e di sequenza
- **[Comunicazione di Rete](docs/readme/networking.md)** - Socket, RMI e protocolli
- **[Gestione Thread](docs/readme/threading.md)** - Architettura multi-thread
- **[Automa a Stati](docs/readme/state-machine.md)** - Stati del gioco e transizioni

## 🧪 Test Coverage

Il progetto include una suite completa di test con copertura significativa del codebase. I test verificano il corretto funzionamento di tutte le componenti critiche del sistema, dai singoli componenti delle astronavi fino alle complesse interazioni multi-giocatore.

![Test Coverage Report](docs/test-coverage-screenshot.png)

*Screenshot da IntelliJ IDEA che mostra la copertura dei test - aggiungere immagine nella cartella docs/*

## 🛠️ Strumenti di Sviluppo

### Ambiente di Sviluppo
- **[IntelliJ IDEA](https://www.jetbrains.com/idea/)** - IDE principale per sviluppo Java
- **[Git](https://git-scm.com/)** - Sistema di controllo versione con workflow collaborativo
- **[Maven](https://maven.apache.org/)** - Build automation e gestione dipendenze

### Testing e Distribuzione 
- **[Tailscale](https://tailscale.com/)** - VPN mesh per test distribuiti del server remoto
- **[GitHub Actions](https://github.com/features/actions)** - CI/CD per build automatizzato e release

### Documentazione e Design
- **[PlantUML](https://plantuml.com/)** - Generazione diagrammi UML da codice
- **JavaDoc** - Documentazione API integrata nel codice

## 📝 Changelog
### Timeline di Sviluppo
- **Febbraio-Marzo 2025**: Design UML e implementazione Model
- **Aprile 2025**: Controller e comunicazione di rete
- **Maggio 2025**: GUI JavaFX e funzionalità avanzate
- **Giugno 2025**: Testing, documentazione e release finale

## 🏗️ Architettura ad Alto Livello

![Architettura Sistema](docs/architecture-overview.png)

*[Link al file UML](docs/UML_HighLevel_ModelController.puml)*

Il sistema implementa un'architettura MVC distribuita con supporto per multiple connessioni simultanee.

---

*Politecnico di Milano - Ingegneria del Software 2024/2025*
