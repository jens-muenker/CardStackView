# Core Mermaid Diagrams

Core diagram types with minimal examples.

## Flowchart

**When:** architecture, decision trees, data flow.

```mermaid
accTitle: Swipe decision
accDescr: From drag to swipe or snap back

flowchart TD
    startNode[Drag ends] --> checkRatio{Above threshold?}
    checkRatio -->|yes| swipe[Swipe away]
    checkRatio -->|no| back[Snap back]
```

## Sequence diagram

**When:** calls between components, request and response.

```mermaid
accTitle: Programmatic swipe
accDescr: App, state and listener during a swipe

sequenceDiagram
    participant App
    participant State
    participant Listener
    App->>State: swipe(Right)
    State->>Listener: onCardSwiped(Right)
    State-->>App: true
```

## Class diagram

**When:** domain model, type relations.

```mermaid
accTitle: Library types
accDescr: State, config and listener with associations

classDiagram
    class CardStackState {
        +int currentIndex
        +swipe()
        +rewind()
    }
    class CardStackConfig
    class CardStackListener
    CardStackState --> CardStackConfig
    CardStackState --> CardStackListener
```

## State diagram

**When:** state machines, status transitions.

```mermaid
accTitle: Stack status
accDescr: States of a card stack

stateDiagram-v2
    [*] --> Idle
    Idle --> Dragging: drag
    Dragging --> Swiping: release
    Swiping --> Idle
    Idle --> Rewinding: rewind
    Rewinding --> Idle
```

## Entity relationship diagram (experimental)

**When:** database schema, table relations.

```mermaid
accTitle: Example schema
accDescr: Tables users and items with a foreign key

erDiagram
    USER ||--o{ ITEM : owns
    USER {
        uuid id PK
        string email
    }
    ITEM {
        uuid id PK
        uuid user_id FK
    }
```

## Gantt

**When:** schedules, milestones, releases.

```mermaid
accTitle: Release plan
accDescr: Milestones for library and docs

gantt
    title Release plan
    dateFormat YYYY-MM-DD
    section Library
    Rewrite     :a1, 2026-11-01, 30d
    section Docs
    Guides      :b1, after a1, 14d
```

## Pie chart

**When:** shares and distributions (few segments).

```mermaid
accTitle: Test distribution
accDescr: Share of unit and UI tests

pie title Tests
    "Unit" : 70
    "UI" : 30
```

## Reference

Full syntax: [Mermaid diagram types](https://mermaid.js.org/intro/#diagram-types)
