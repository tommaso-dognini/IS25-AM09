<p align="center"><img src="deliverables/readme/hero.jpg" alt="Galaxy Trucker — distributed multiplayer board game in Java"></p>

# Galaxy Trucker · IS25-AM09

**The Galaxy Trucker board game as a distributed Java application**, final project of *Software Engineering* (Ingegneria del Software) at Politecnico di Milano, 2024/25. **Graded 30 cum laude.**

- Full game rules, plus three advanced features: **test flight**, **multiple simultaneous games**, **resilience to disconnections**
- Distributed **MVC** with a command queue on the server and virtual views on the clients
- Two network stacks, **TCP sockets** (JSON) and **Java RMI**, and two interfaces, **JavaFX GUI** and **TUI**
- Design patterns: State, Command, Observer, Factory, Proxy · JUnit test suite

![Java](https://img.shields.io/badge/Java-23-ED8B00?logo=openjdk&logoColor=white) ![JavaFX](https://img.shields.io/badge/JavaFX-GUI-1f6feb) ![Maven](https://img.shields.io/badge/build-Maven-C71A36?logo=apachemaven&logoColor=white) [![License: MIT](https://img.shields.io/badge/license-MIT-green.svg)](LICENSE)

**Team:** Mattia D'Onghia · Tommaso Dognini · Riccardo Deangelis · Filippo Di Fiore — [download the release](https://github.com/tommaso-dognini/IS25-AM09/releases/latest) · [case study](https://tommasodognini.com/work/galaxy-trucker)

> Documentation below is in Italian.

---

## Documentazione del progetto
## IS25-AM09

**Gruppo:** AM09  
**Membri del Team:**
- Mattia D'Onghia
- Tommaso Dognini
- Riccardo Deangelis  
- Filippo Di Fiore

**Valutazione target:** 30L

---

## 📦 Installazione e Avvio

### Requisiti di Sistema
- **Java JDK 23** o superiore
- Sistema operativo: Windows, macOS, Linux

### Download
Scarica i JAR precompilati dalla [sezione Releases](https://github.com/tommaso-dognini/IS25-AM09/releases/latest):

### Opzione 1: Server Remoto (Raccomandato)
È disponibile un server remoto già attivo. Basta avviare il client e configurare l'IP `100.107.237.99`.

<details>
<summary><strong>Windows x86_64</strong></summary>

**Client:**
```bash
java -jar client_win_x86.jar
```
</details>

<details>
<summary><strong>macOS Intel (x86_64)</strong></summary>

**Client:**
```bash
java -jar client_mac_x86.jar
```
</details>

<details>
<summary><strong>macOS Apple Silicon (ARM64)</strong></summary>

**Client:**
```bash
java -jar client_mac_arm.jar
```
</details>

<details>
<summary><strong>Linux x86_64</strong></summary>

**Client:**
```bash
java -jar client_linux_x86.jar
```
</details>

### Opzione 2: Server Locale
Per avviare un server sulla propria macchina:

<details>
<summary><strong>Windows x86_64</strong></summary>

**Server (sostituire IP_TUA_MACCHINA con il tuo IP):**
```bash
java -Djava.rmi.server.hostname=IP_TUA_MACCHINA -Djava.net.preferIPv4Stack=true -jar server_win_x86.jar
```

**Client:**
```bash
java -jar client_win_x86.jar
```
</details>

<details>
<summary><strong>macOS Intel (x86_64)</strong></summary>

**Server (sostituire IP_TUA_MACCHINA con il tuo IP):**
```bash
java -Djava.rmi.server.hostname=IP_TUA_MACCHINA -Djava.net.preferIPv4Stack=true -jar server_mac_x86.jar
```

**Client:**
```bash
java -jar client_mac_x86.jar
```
</details>

<details>
<summary><strong>macOS Apple Silicon (ARM64)</strong></summary>

**Server (sostituire IP_TUA_MACCHINA con il tuo IP):**
```bash
java -Djava.rmi.server.hostname=IP_TUA_MACCHINA -Djava.net.preferIPv4Stack=true -jar server_mac_arm.jar
```

**Client:**
```bash
java -jar client_mac_arm.jar
```
</details>

<details>
<summary><strong>Linux x86_64</strong></summary>

**Server (sostituire IP_TUA_MACCHINA con il tuo IP):**
```bash
java -Djava.rmi.server.hostname=IP_TUA_MACCHINA -Djava.net.preferIPv4Stack=true -jar server_linux_x86.jar
```

**Client:**
```bash
java -jar client_linux_x86.jar
```
</details>

> **Note:**
> - Per Windows ARM64, utilizzare i JAR per macOS ARM64
> - I parametri JVM aggiuntivi garantiscono il corretto funzionamento di RMI anche con VPN attive

Il launcher del client ti guiderà attraverso:
1. **Configurazione server**: Scegli l'IP del server (default: 100.107.237.99 per server remoto)
2. **Tipo di connessione**: Socket TCP o RMI
3. **Interfaccia utente**: GUI o TUI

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
- **[JavaDoc Completa](deliverables/javadoc/it.polimi.ingsw.is25am09/module-summary.html)** - Documentazione completa delle API
- **[Architettura del Sistema](deliverables/extra_doc/architecture.md)** - Design patterns e struttura
- **[Comunicazione di Rete](deliverables/extra_doc/networking.md)** - Socket, RMI e protocolli
- **[Gestione Thread](deliverables/extra_doc/threading.md)** - Architettura multi-thread
- **[Automa a Stati](deliverables/extra_doc/state-machine.md)** - Stati del gioco e transizioni

## 🧪 Test Coverage

Il progetto include una suite completa di test con copertura significativa del codebase. I test verificano il corretto funzionamento di tutte le componenti critiche del sistema, dai singoli componenti delle astronavi fino alle complesse interazioni multi-giocatore.

![Test Coverage Report](deliverables/test-coverage-screenshot.png)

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

![Architettura Sistema](deliverables/extra_doc/architecture-overview.png)

*[Link al file UML](deliverables/uml/CLASS_DIAGRAM_high_level_server.pdf)*

Il sistema implementa un'architettura MVC distribuita con supporto per multiple connessioni simultanee.

---

## 📞 Contatti

Per segnalazioni, domande o contributi al progetto:

### GitHub
- **Issues**: [Segnala un bug o richiedi una feature](https://github.com/tommaso-dognini/IS25-AM09/issues)
- **Pull Requests**: [Contribuisci al progetto](https://github.com/tommaso-dognini/IS25-AM09/pulls)

### Email
- **Contatto diretto**: [tommaso.dognini@mail.polimi.it](mailto:tommaso.dognini@mail.polimi.it)

---

*Politecnico di Milano - Ingegneria del Software 2024/2025*
