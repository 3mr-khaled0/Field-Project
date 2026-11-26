# Vector Calculator

A Java-based desktop application for performing mathematical operations on vectors and points, as well as converting between different coordinate systems. The application provides an interactive graphical interface built using JavaFX.

## Features

### Vector Operations
- Calculate vector magnitude (norm).
- Calculate unit vectors.
- Obtain position vectors.
- Add and subtract vectors.
- Calculate dot product and cross product.
- Multiply vectors by scalars.
- Calculate the angle between two vectors.
- Check whether two vectors are parallel or perpendicular.

### Coordinate System Conversion
- Convert vector coordinates between different coordinate systems.
- Convert point coordinates between different coordinate systems.

### Point Operations
- Add and subtract points.
- Multiply points by scalars.
- Calculate the distance between two points.

## Technologies Used

- **Java** – Application logic.
- **JavaFX** – Graphical user interface.
- **FXML** – UI layout structure.
- **Scene Builder** – Visual UI design.
- **Maven** – Project management and dependencies.

## Project Structure

```text
Field Project/
├── pom.xml
└── src/
    └── main/
        ├── java/
        │   └── com/example/fieldproject/
        │       ├── Main.java
        │       ├── MainController.java
        │       ├── VectorLogic.java
        │       ├── PointLogic.java
        │       └── ConversionLogic.java
        └── resources/
            ├── main-view.fxml
            └── style.css
```

## Getting Started

### Prerequisites

- Java JDK
- Maven
- IntelliJ IDEA (recommended)

### Installation

1. Clone the repository:

   ```bash
   git clone https://github.com/3mr-khaled0/Field-Project
   ```

2. Open the project in IntelliJ IDEA.

3. Make sure Maven dependencies are loaded.

4. Run `Main.java` to launch the application.

## Team

Developed as a collaborative university project.

## License

This project was developed for educational purposes.
