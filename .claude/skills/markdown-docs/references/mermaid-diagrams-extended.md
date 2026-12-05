# Extended Mermaid Diagrams

Extended diagram types from the [official Mermaid docs](https://mermaid.js.org/intro/), one minimal example each.

## Quadrant chart

**When:** prioritization, impact/effort matrix.

```mermaid
accTitle: Feature prioritization
accDescr: Impact versus effort for backlog items

quadrantChart
    title Feature matrix
    x-axis Low effort --> High effort
    y-axis Low impact --> High impact
    quadrant-1 Do soon
    quadrant-2 Strategic
    quadrant-3 Check
    quadrant-4 Avoid
    Carousel style: [0.3, 0.8]
    Dark mode: [0.7, 0.4]
```

## XY chart

**When:** time series, numeric comparisons.

```mermaid
accTitle: Downloads per month
accDescr: Monthly downloads as XY chart

xychart-beta
    title "Downloads 2026"
    x-axis [Jan, Feb, Mar, Apr, May]
    y-axis "Count" 0 --> 500
    bar [120, 180, 240, 310, 290]
```

## Requirement diagram

**When:** requirements, risks, verification.

```mermaid
accTitle: Coverage requirement
accDescr: Quality requirement with risk and test

requirementDiagram
    requirement coverageReq {
        id: 1
        text: Library line coverage of 80 percent
        risk: medium
        verifymethod: test
    }
    element library {
        type: module
    }
    coverageReq - satisfies -> library
```

## GitGraph

**When:** branch strategy, merge flow.

```mermaid
accTitle: Git branching
accDescr: Feature branch is merged into develop

gitGraph
    commit
    branch develop
    branch feature/overlay
    checkout feature/overlay
    commit id: "Overlay slot"
    checkout develop
    merge feature/overlay
```

## C4 diagram

**When:** software architecture (context, container).

```mermaid
accTitle: System context
accDescr: Developer, library and distribution service

C4Context
    title System context
    Person(dev, "Developer", "Builds apps")
    System(lib, "CardStackView", "Compose library")
    System_Ext(jitpack, "JitPack", "Distribution")
    Rel(dev, lib, "uses")
    Rel(lib, jitpack, "published through")
```

## Mindmap

**When:** idea structure, feature breakdown.

```mermaid
accTitle: Feature areas
accDescr: Breakdown of the library features

mindmap
  root((CardStack))
    Gestures
      Swipe
      Cancel
    Layout
      Stack
      Carousel
    Control
      Rewind
```

## Timeline

**When:** chronological milestones.

```mermaid
accTitle: Product timeline
accDescr: Major releases

timeline
    title Releases
    3.x : RecyclerView
    4.0 : Jetpack Compose
```

## ZenUML (sequence alternative)

**When:** compact sequence diagrams.

```mermaid
accTitle: Swipe call
accDescr: Short notation for a programmatic swipe

zenuml
    title Programmatic swipe
    App->State: swipe(Right)
    State->Listener: onCardSwiped
    State-->App: true
```

## Sankey

**When:** flow quantities, funnels.

```mermaid
accTitle: Gesture funnel
accDescr: Flow from drag to swipe or cancel

sankey-beta
    Drag,Swipe,70
    Drag,Cancel,30
```

## Block diagram

**When:** block architecture, components.

```mermaid
accTitle: Library blocks
accDescr: Layers of the library

block-beta
    columns 3
    api["Public API"]:3
    compose["Compose layer"]:3
    logic["Pure logic"]:3
```

## Packet diagram

**When:** network packets, protocol layers.

```mermaid
accTitle: Request packet
accDescr: Simplified packet structure

packet-beta
    0-15: "Header"
    16-31: "Token"
    32-63: "Body" 
```

## Kanban

**When:** task boards, workflow columns.

```mermaid
accTitle: Release board
accDescr: Kanban columns for a release

kanban
    Todo
        [Accessibility]
    In Progress
        [Docs]
    Done
        [Compose rewrite]
```

## Architecture diagram

**When:** high-level architecture with groups.

```mermaid
accTitle: Build pipeline
accDescr: Repository, CI and distribution

architecture-beta
    group ci(cloud)[CI]
        service build[Build] in ci
    service repo[Repository]
    service dist[JitPack]
    repo:R --> L:build
    build:R --> L:dist
```

## Radar chart

**When:** multi-dimensional rating.

```mermaid
accTitle: Module rating
accDescr: Radar of module maturity

radar-beta
    title Module maturity
    axis Library, Sample, Tests, Docs
    curve A[80, 60, 85, 70]
```

## Event modeling (experimental)

**When:** event sourcing, domain events.

```mermaid
accTitle: Card events
accDescr: Events during a swipe

eventModeling
    title Swipe events
    event DragStarted
    event CardSwiped
    event CardAppeared
    DragStarted --> CardSwiped
    CardSwiped --> CardAppeared
```

## Treemap

**When:** hierarchical size comparison.

```mermaid
accTitle: Codebase shares
accDescr: Relative size of the modules

treemap-beta
    "CardStackView"
        "Library": 60
        "Sample": 15
        "Tests": 25
```

## Venn diagram

**When:** overlaps and intersections.

```mermaid
accTitle: Input overlap
accDescr: Overlap of gesture and code control

venn
    title Control paths
    A "Gesture"
    B "Code"
    AB "Both" 
```

## Ishikawa (fishbone)

**When:** root cause analysis.

```mermaid
accTitle: Swipe failure analysis
accDescr: Ishikawa for swipes that do not complete

ishikawa
    title Swipe fails
    category Config
        item Threshold too high
        item Direction blocked
    category State
        item Animation running
```

## Wardley map

**When:** strategic landscape, evolution.

```mermaid
accTitle: Component map
accDescr: Wardley map of UI building blocks

wardley
    title UI landscape
    anchor User[0.1, 0.9]
    component CardStack[0.4, 0.6]
    component Compose[0.7, 0.4]
    User --> CardStack
    CardStack --> Compose
```

## TreeView

**When:** hierarchical trees, file structures.

```mermaid
accTitle: Module tree
accDescr: Repository folders as a tree

treeview
    title Modules
    root((repo))
        cardstackview
            main
            test
        sample
```

## Notes

- Some types are **experimental** (`erDiagram`, `eventModeling`); say so in docs
- For rendering problems, test in the [Mermaid Live Editor](https://mermaid.live/)
- Syntax updates: [changelog](https://github.com/mermaid-js/mermaid/releases)
