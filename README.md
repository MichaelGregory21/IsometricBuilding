# IsometricBuilding

A cozy isometric interior-design and building game, developed in Java.

## About

IsometricBuilding is a game project centered around designing, furnishing, and personalizing interior spaces in an isometric environment.

The goal is to create a relaxing, creativity-focused experience where players can build rooms, arrange furniture, customize their surroundings, and create spaces of their own.

The project is currently in active development, with a focus on establishing a flexible foundation for rendering, world representation, input handling, and user interface systems.

## Current Development

Development is currently focused on the game's underlying architecture and core systems.

### Rendering and World

- Isometric world-to-screen projection
- Building and floor representation
- Camera movement and navigation
- Rendering infrastructure for isometric environments

### User Interface

- Custom UI framework built on Java2D
- Container-based UI elements and reusable components
- Flexible sizing and layout management
- Interactive elements, including buttons and windows
- Window dragging and resizing
- Background rendering and nine-patch textures

### Input and Game Architecture

- Input event handling and dispatching
- Mouse and keyboard interaction
- Centralized game management
- Game loop and update management
- Support for interchangeable game states

Systems are being developed incrementally, with an emphasis on modularity, reusability, and maintainability.

## Technology

- **Language:** Java 25
- **Graphics:** Java2D
- **Windowing and UI:** Java Swing
- **Build system:** Apache Maven

## Screenshots and Demonstrations

### Window System

The project includes a custom window system built on its own UI framework. Windows support interactive dragging and resizing, with independently managed title bars, content panels, and borders.

![Window system demonstration](docs/images/Window%20Animation.gif)

*Demonstration of window movement, resizing, and content layout.*

## Getting Started

### Requirements

- Java Development Kit (JDK) 25 or later
- Apache Maven

### Building and Running

Clone the repository:

```bash
git clone https://github.com/MichaelGregory21/IsometricBuilding.git
cd IsometricBuilding
```

Build the project:

```bash
mvn clean package
```

Run the application using your preferred Java IDE, with `com.building.App` as the main class.

## Project Status

IsometricBuilding is a work in progress. The project is currently focused on developing its core technical foundation rather than delivering a complete gameplay experience.

Architecture and implementation details may change as development continues. Gameplay features and content will be introduced as the underlying systems mature.

## License

See the repository's license information for details.
