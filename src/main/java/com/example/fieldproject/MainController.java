package com.example.fieldproject;

import com.example.fieldproject.PointLogic.CoordinateSystem;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

import java.util.ArrayList;
import java.util.List;

public class MainController {

    private enum TabMode {
        NONE,
        POINT_CONVERSIONS,
        POINT_OPERATIONS,
        SINGLE_VECTOR_OPS,
        DOUBLE_VECTOR_OPS,
        VECTOR_CONVERSION
    }

    private record PlottedItem(String label, double[] cartesianPos, boolean isVector, Color color) {}

    @FXML private BorderPane rootPane;
    @FXML private Button homeButton;
    @FXML private Label subtitleLabel;
    @FXML private HBox dimControlsBox;
    @FXML private ToggleButton btn2D;
    @FXML private ToggleButton btn3D;
    @FXML private Button themeToggleButton;

    @FXML private VBox leftRail;
    @FXML private Button railExpandButton;
    @FXML private Button railHomeBtn;
    @FXML private Button railTab1Btn;
    @FXML private Button railTab2Btn;
    @FXML private Button railTab3Btn;
    @FXML private Button railTab4Btn;
    @FXML private Button railTab5Btn;

    @FXML private StackPane centerStack;
    @FXML private ScrollPane homeView;
    @FXML private GridPane workspaceView;

    @FXML private Label tabTitleLabel;
    @FXML private Button sampleButton;
    @FXML private ComboBox<String> operationComboBox;
    @FXML private GridPane conversionSystemsBox;
    @FXML private ComboBox<String> fromSystemCombo;
    @FXML private ComboBox<String> toSystemCombo;

    @FXML private VBox inputABox;
    @FXML private Label inputALabel;
    @FXML private TextField a1Field;
    @FXML private TextField a2Field;
    @FXML private TextField a3Field;

    @FXML private VBox inputBBox;
    @FXML private Label inputBLabel;
    @FXML private TextField b1Field;
    @FXML private TextField b2Field;
    @FXML private TextField b3Field;

    @FXML private VBox inputCBox;
    @FXML private Label inputCLabel;
    @FXML private TextField c1Field;
    @FXML private TextField c2Field;
    @FXML private TextField c3Field;

    @FXML private VBox scalarBox;
    @FXML private TextField scalarField;

    @FXML private Button runOperationButton;
    @FXML private Button drawGridButton;
    @FXML private Button clearFieldsButton;
    @FXML private Button copyOutputButton;
    @FXML private Label outputLabel;

    @FXML private Label gridTitleLabel;
    @FXML private ToggleButton orbitModeButton;
    @FXML private ToggleButton panModeButton;
    @FXML private ToggleButton axesToggleButton;
    @FXML private ToggleButton gridLinesToggleButton;
    @FXML private ToggleButton labelsToggleButton;
    @FXML private StackPane canvasHolder;
    @FXML private Canvas gridCanvas;
    @FXML private Label gridInfoLabel;

    private TabMode currentTab = TabMode.NONE;
    private boolean railExpanded = false;
    private boolean darkTheme = false;
    private boolean is3DGrid = true;
    private boolean panMode = false;

    // Grid camera & display state
    private double scale = 38.0;
    private double panX = 0.0;
    private double panY = 0.0;
    private double yaw = Math.toRadians(35);
    private double pitch = Math.toRadians(28);
    private double lastMouseX;
    private double lastMouseY;
    private boolean dragging = false;

    private final List<PlottedItem> plottedItems = new ArrayList<>();

    @FXML
    public void initialize() {
        fromSystemCombo.getItems().setAll("Cartesian", "Cylindrical", "Spherical");
        toSystemCombo.getItems().setAll("Cartesian", "Cylindrical", "Spherical");
        fromSystemCombo.getSelectionModel().selectFirst();
        toSystemCombo.getSelectionModel().select(1);

        gridCanvas.widthProperty().bind(canvasHolder.widthProperty().subtract(2));
        gridCanvas.heightProperty().bind(canvasHolder.heightProperty().subtract(2));
        gridCanvas.widthProperty().addListener((obs, oldV, newV) -> renderGrid());
        gridCanvas.heightProperty().addListener((obs, oldV, newV) -> renderGrid());

        onGoHome();
        renderGrid();
    }

    @FXML
    private void onGoHome() {
        currentTab = TabMode.NONE;
        subtitleLabel.setText("Main Screen");
        homeView.setVisible(true);
        homeView.setManaged(true);
        workspaceView.setVisible(false);
        workspaceView.setManaged(false);
        leftRail.setVisible(false);
        leftRail.setManaged(false);
        dimControlsBox.setVisible(false);
        dimControlsBox.setManaged(false);
        updateActiveRailButton(null);
    }

    @FXML
    private void onToggleTheme() {
        darkTheme = !darkTheme;
        if (darkTheme) {
            if (!rootPane.getStyleClass().contains("dark-theme")) {
                rootPane.getStyleClass().add("dark-theme");
            }
            themeToggleButton.setText("☀ Light");
        } else {
            rootPane.getStyleClass().remove("dark-theme");
            themeToggleButton.setText("☾ Dark");
        }
        renderGrid();
    }

    @FXML
    private void onToggleRail() {
        railExpanded = !railExpanded;
        railExpandButton.setText(railExpanded ? "«" : "»");
        if (railExpanded) {
            railHomeBtn.setText("⌂ Home");
            railTab1Btn.setText("1. Point Conversions");
            railTab2Btn.setText("2. Point Operations");
            railTab3Btn.setText("3. Single Vector Ops");
            railTab4Btn.setText("4. Double Vector Ops");
            railTab5Btn.setText("5. Vector Conversion");
        } else {
            railHomeBtn.setText("⌂");
            railTab1Btn.setText("1P");
            railTab2Btn.setText("2P");
            railTab3Btn.setText("1V");
            railTab4Btn.setText("2V");
            railTab5Btn.setText("VC");
        }
    }

    private void openTab(TabMode mode, Button activeRail, String title, boolean showSystems, String... ops) {
        currentTab = mode;
        subtitleLabel.setText(title);
        tabTitleLabel.setText(title);
        homeView.setVisible(false);
        homeView.setManaged(false);
        workspaceView.setVisible(true);
        workspaceView.setManaged(true);
        leftRail.setVisible(true);
        leftRail.setManaged(true);
        dimControlsBox.setVisible(true);
        dimControlsBox.setManaged(true);
        conversionSystemsBox.setVisible(showSystems);
        conversionSystemsBox.setManaged(showSystems);

        updateActiveRailButton(activeRail);

        operationComboBox.getItems().setAll(ops);
        operationComboBox.getSelectionModel().selectFirst();
        configureInputsForCurrentOperation();
        setStatusMessage("Ready — enter values or click Sample.", false);
    }

    private void updateActiveRailButton(Button active) {
        Button[] all = {railTab1Btn, railTab2Btn, railTab3Btn, railTab4Btn, railTab5Btn};
        for (Button btn : all) {
            btn.getStyleClass().remove("active-tab");
            if (btn == active && !btn.getStyleClass().contains("active-tab")) {
                btn.getStyleClass().add("active-tab");
            }
        }
    }

    @FXML
    private void onTabPointConversions() {
        openTab(TabMode.POINT_CONVERSIONS, railTab1Btn,
                "1. Point Conversions", true, "Convert Point Coordinates");
    }

    @FXML
    private void onTabPointOperations() {
        openTab(TabMode.POINT_OPERATIONS, railTab2Btn,
                "2. Point Operations", false,
                "Add Points", "Subtract Points", "Multiply Point by Scalar", "Distance Between Two Points");
    }

    @FXML
    private void onTabSingleVectorOps() {
        openTab(TabMode.SINGLE_VECTOR_OPS, railTab3Btn,
                "3. Op on Single Vectors", false,
                "Magnitude", "Unit Vector", "Position Vector", "Multiply Vector by Scalar", "Direction Cosines");
    }

    @FXML
    private void onTabDoubleVectorOps() {
        openTab(TabMode.DOUBLE_VECTOR_OPS, railTab4Btn,
                "4. Op on Double Vectors", false,
                "Add Vectors", "Subtract Vectors", "Dot Product", "Cross Product",
                "Angle Between Vectors", "Check Parallel", "Check Perpendicular",
                "Scalar Projection", "Vector Projection", "Parallelogram Area",
                "Triangle Area", "Unit Normal", "Scalar Triple Product",
                "Vector Triple Product", "Volume", "Check Coplanar");
    }

    @FXML
    private void onTabVectorConversion() {
        openTab(TabMode.VECTOR_CONVERSION, railTab5Btn,
                "5. Vector Conversion", true, "Convert Vector Coordinates");
    }

    @FXML
    private void onSelect2D() {
        is3DGrid = false;
        btn2D.setSelected(true);
        btn3D.setSelected(false);
        gridTitleLabel.setText("2D Grid Visualizer");
        updateGridInfoLabel();
        renderGrid();
    }

    @FXML
    private void onSelect3D() {
        is3DGrid = true;
        btn3D.setSelected(true);
        btn2D.setSelected(false);
        gridTitleLabel.setText("3D Grid Visualizer");
        updateGridInfoLabel();
        renderGrid();
    }

    @FXML
    private void onOperationSelect() {
        configureInputsForCurrentOperation();
    }

    @FXML
    private void onSystemSelect() {
        configureInputsForCurrentOperation();
    }

    private void configureInputsForCurrentOperation() {
        String op = operationComboBox.getValue();
        if (op == null) {
            return;
        }

        boolean showB = false;
        boolean showC = false;
        boolean showScalar = false;

        switch (currentTab) {
            case POINT_CONVERSIONS -> {
                CoordinateSystem from = parseSystem(fromSystemCombo.getValue());
                inputALabel.setText("Point A (" + systemAxisHint(from) + ")");
                setPromptsFromArray(a1Field, a2Field, a3Field, axisPrompts(from));
            }
            case POINT_OPERATIONS -> {
                inputALabel.setText("Point A (x, y, z)");
                setPrompts(a1Field, a2Field, a3Field, "x", "y", "z");
                switch (op) {
                    case "Add Points", "Subtract Points", "Distance Between Two Points" -> {
                        showB = true;
                        inputBLabel.setText("Point B (x, y, z)");
                        setPrompts(b1Field, b2Field, b3Field, "x", "y", "z");
                    }
                    case "Multiply Point by Scalar" -> showScalar = true;
                }
            }
            case SINGLE_VECTOR_OPS -> {
                inputALabel.setText("Vector A (Ax, Ay, Az)");
                setPrompts(a1Field, a2Field, a3Field, "Ax", "Ay", "Az");
                switch (op) {
                    case "Position Vector" -> {
                        showB = true;
                        inputBLabel.setText("Target Point B (optional; blank = from origin)");
                        setPrompts(b1Field, b2Field, b3Field, "Bx", "By", "Bz");
                    }
                    case "Multiply Vector by Scalar" -> showScalar = true;
                }
            }
            case DOUBLE_VECTOR_OPS -> {
                showB = true;
                inputALabel.setText("Vector A (Ax, Ay, Az)");
                inputBLabel.setText("Vector B (Bx, By, Bz)");
                setPrompts(a1Field, a2Field, a3Field, "Ax", "Ay", "Az");
                setPrompts(b1Field, b2Field, b3Field, "Bx", "By", "Bz");
                if (op.equals("Scalar Triple Product") || op.equals("Vector Triple Product")
                        || op.equals("Volume") || op.equals("Check Coplanar")) {
                    showC = true;
                    inputCLabel.setText("Vector C (Cx, Cy, Cz)");
                    setPrompts(c1Field, c2Field, c3Field, "Cx", "Cy", "Cz");
                }
            }
            case VECTOR_CONVERSION -> {
                CoordinateSystem from = parseSystem(fromSystemCombo.getValue());
                inputALabel.setText("Vector A (" + vectorAxisHint(from) + ")");
                setPromptsFromArray(a1Field, a2Field, a3Field, vectorPrompts(from));
                showB = true;
                inputBLabel.setText("Point P (" + systemAxisHint(from) + ")");
                setPromptsFromArray(b1Field, b2Field, b3Field, axisPrompts(from));
            }
            default -> {
            }
        }

        setBoxVisible(inputBBox, showB);
        setBoxVisible(inputCBox, showC);
        setBoxVisible(scalarBox, showScalar);
    }

    @FXML
    private void onFillSample() {
        String op = operationComboBox.getValue();
        if (op == null) {
            return;
        }

        switch (currentTab) {
            case POINT_CONVERSIONS -> {
                CoordinateSystem from = parseSystem(fromSystemCombo.getValue());
                if (from == CoordinateSystem.CYLINDRICAL) {
                    setFields(a1Field, a2Field, a3Field, 4.0, 60.0, 3.0);
                } else if (from == CoordinateSystem.SPHERICAL) {
                    setFields(a1Field, a2Field, a3Field, 5.0, 45.0, 30.0);
                } else {
                    setFields(a1Field, a2Field, a3Field, 3.0, 4.0, 5.0);
                }
            }
            case POINT_OPERATIONS -> {
                setFields(a1Field, a2Field, a3Field, 1.0, 2.0, 3.0);
                setFields(b1Field, b2Field, b3Field, 4.0, 6.0, 3.0);
                scalarField.setText("2.5");
            }
            case SINGLE_VECTOR_OPS -> {
                setFields(a1Field, a2Field, a3Field, 3.0, -4.0, 12.0);
                setFields(b1Field, b2Field, b3Field, 6.0, 1.0, 15.0);
                scalarField.setText("2.0");
            }
            case DOUBLE_VECTOR_OPS -> {
                setFields(a1Field, a2Field, a3Field, 2.0, 3.0, 1.0);
                setFields(b1Field, b2Field, b3Field, 1.0, -2.0, 4.0);
                setFields(c1Field, c2Field, c3Field, 3.0, 1.0, 2.0);
            }
            case VECTOR_CONVERSION -> {
                CoordinateSystem from = parseSystem(fromSystemCombo.getValue());
                setFields(a1Field, a2Field, a3Field, 2.0, 3.0, 4.0);
                if (from == CoordinateSystem.CYLINDRICAL) {
                    setFields(b1Field, b2Field, b3Field, 3.0, 45.0, 2.0);
                } else if (from == CoordinateSystem.SPHERICAL) {
                    setFields(b1Field, b2Field, b3Field, 5.0, 60.0, 45.0);
                } else {
                    setFields(b1Field, b2Field, b3Field, 1.0, 1.0, 1.0);
                }
            }
            default -> {
            }
        }
        setStatusMessage("Sample values loaded.", false);
    }

    @FXML
    private void onClearA() {
        clearThreeFields(a1Field, a2Field, a3Field);
    }

    @FXML
    private void onClearB() {
        clearThreeFields(b1Field, b2Field, b3Field);
    }

    @FXML
    private void onClearC() {
        clearThreeFields(c1Field, c2Field, c3Field);
    }

    @FXML
    private void onSwapAB() {
        String t1 = a1Field.getText();
        String t2 = a2Field.getText();
        String t3 = a3Field.getText();
        a1Field.setText(b1Field.getText());
        a2Field.setText(b2Field.getText());
        a3Field.setText(b3Field.getText());
        b1Field.setText(t1);
        b2Field.setText(t2);
        b3Field.setText(t3);
    }

    @FXML
    private void onClearFields() {
        onClearA();
        onClearB();
        onClearC();
        scalarField.clear();
        setStatusMessage("Fields cleared.", false);
    }

    @FXML
    private void onCopyOutput() {
        String text = outputLabel.getText();
        if (text != null && !text.isBlank()) {
            ClipboardContent content = new ClipboardContent();
            content.putString(text);
            Clipboard.getSystemClipboard().setContent(content);
        }
    }

    @FXML
    private void onRunOperation() {
        String op = operationComboBox.getValue();
        if (op == null) {
            return;
        }

        try {
            switch (currentTab) {
                case POINT_CONVERSIONS -> {
                    CoordinateSystem from = parseSystem(fromSystemCombo.getValue());
                    CoordinateSystem to = parseSystem(toSystemCombo.getValue());
                    double[] a = readThree(a1Field, a2Field, a3Field, "Input A");
                    double[] cart = PointLogic.toCartesian(a, from);
                    double[] converted = PointLogic.fromCartesian(cart, to);
                    setStatusMessage(
                            "Converted Point: " + PointLogic.format(converted, to)
                                    + "\nCartesian: " + PointLogic.format(cart, CoordinateSystem.CARTESIAN),
                            false);
                }
                case POINT_OPERATIONS -> {
                    double[] a = readThree(a1Field, a2Field, a3Field, "Point A");
                    CoordinateSystem sys = CoordinateSystem.CARTESIAN;
                    switch (op) {
                        case "Add Points" -> {
                            double[] b = readThree(b1Field, b2Field, b3Field, "Point B");
                            double[] res = PointLogic.add(a, b, sys);
                            setStatusMessage("A + B = " + PointLogic.format(res, sys), false);
                        }
                        case "Subtract Points" -> {
                            double[] b = readThree(b1Field, b2Field, b3Field, "Point B");
                            double[] res = PointLogic.subtract(a, b, sys);
                            setStatusMessage("A - B = " + PointLogic.format(res, sys), false);
                        }
                        case "Multiply Point by Scalar" -> {
                            double k = readScalar(scalarField);
                            double[] res = PointLogic.multiplyByScalar(a, k, sys);
                            setStatusMessage("k · A = " + PointLogic.format(res, sys), false);
                        }
                        case "Distance Between Two Points" -> {
                            double[] b = readThree(b1Field, b2Field, b3Field, "Point B");
                            double dist = PointLogic.distance(a, b, sys);
                            setStatusMessage(String.format("Distance |AB| = %.4f", dist), false);
                        }
                    }
                }
                case SINGLE_VECTOR_OPS -> {
                    double[] a = readThree(a1Field, a2Field, a3Field, "Vector A");
                    switch (op) {
                        case "Magnitude" -> {
                            double mag = VectorLogic.Magnitude.calculate(a);
                            setStatusMessage(String.format("|A| = %.4f", mag), false);
                        }
                        case "Unit Vector" -> {
                            double[] u = VectorLogic.UnitVector.calculate(a);
                            setStatusMessage("û = " + formatVec(u), false);
                        }
                        case "Position Vector" -> {
                            double[] res = hasAnyInput(b1Field, b2Field, b3Field)
                                    ? VectorLogic.PositionVector.calculate(a, readThree(b1Field, b2Field, b3Field, "Point B"))
                                    : VectorLogic.PositionVector.calculate(a);
                            setStatusMessage("r = " + formatVec(res), false);
                        }
                        case "Multiply Vector by Scalar" -> {
                            double k = readScalar(scalarField);
                            double[] res = VectorLogic.Multiplication.calculate(a, k);
                            setStatusMessage("k · A = " + formatVec(res), false);
                        }
                        case "Direction Cosines" -> {
                            double[] cosines = VectorLogic.DirectionCosines.calculate(a);
                            double[] angles = VectorLogic.DirectionCosines.anglesInDegrees(a);
                            setStatusMessage(String.format(
                                    "Direction Cosines: %s\nAngles (α, β, γ): (%.4f°, %.4f°, %.4f°)",
                                    formatVec(cosines), angles[0], angles[1], angles[2]), false);
                        }
                    }
                }
                case DOUBLE_VECTOR_OPS -> {
                    double[] a = readThree(a1Field, a2Field, a3Field, "Vector A");
                    double[] b = readThree(b1Field, b2Field, b3Field, "Vector B");
                    switch (op) {
                        case "Add Vectors" -> setStatusMessage("A + B = " + formatVec(VectorLogic.Addition.calculate(a, b)), false);
                        case "Subtract Vectors" -> setStatusMessage("A - B = " + formatVec(VectorLogic.Subtraction.calculate(a, b)), false);
                        case "Dot Product" -> setStatusMessage(String.format("A · B = %.4f", VectorLogic.DotProduct.calculate(a, b)), false);
                        case "Cross Product" -> setStatusMessage("A × B = " + formatVec(VectorLogic.CrossProduct.calculate(a, b)), false);
                        case "Angle Between Vectors" -> setStatusMessage(String.format("Angle θ = %.4f°", VectorLogic.Angle.calculate(a, b)), false);
                        case "Check Parallel" -> setStatusMessage("Parallel: " + (VectorLogic.Parallel.check(a, b) ? "Yes" : "No"), false);
                        case "Check Perpendicular" -> setStatusMessage("Perpendicular: " + (VectorLogic.Perpendicular.check(a, b) ? "Yes" : "No"), false);
                        case "Scalar Projection" -> setStatusMessage(String.format("Scalar Proj of A on B = %.4f", VectorLogic.ScalarProjection.calculate(a, b)), false);
                        case "Vector Projection" -> setStatusMessage("Vector Proj of A on B = " + formatVec(VectorLogic.VectorProjection.calculate(a, b)), false);
                        case "Parallelogram Area" -> setStatusMessage(String.format("Parallelogram Area = %.4f", VectorLogic.Area.parallelogram(a, b)), false);
                        case "Triangle Area" -> setStatusMessage(String.format("Triangle Area = %.4f", VectorLogic.Area.triangle(a, b)), false);
                        case "Unit Normal" -> setStatusMessage("Unit Normal n̂ = " + formatVec(VectorLogic.UnitNormal.calculate(a, b)), false);
                        case "Scalar Triple Product" -> {
                            double[] c = readThree(c1Field, c2Field, c3Field, "Vector C");
                            setStatusMessage(String.format("A · (B × C) = %.4f", VectorLogic.ScalarTripleProduct.calculate(a, b, c)), false);
                        }
                        case "Vector Triple Product" -> {
                            double[] c = readThree(c1Field, c2Field, c3Field, "Vector C");
                            setStatusMessage("A × (B × C) = " + formatVec(VectorLogic.VectorTripleProduct.calculate(a, b, c)), false);
                        }
                        case "Volume" -> {
                            double[] c = readThree(c1Field, c2Field, c3Field, "Vector C");
                            setStatusMessage(String.format("Parallelepiped Volume = %.4f", VectorLogic.Volume.calculate(a, b, c)), false);
                        }
                        case "Check Coplanar" -> {
                            double[] c = readThree(c1Field, c2Field, c3Field, "Vector C");
                            setStatusMessage("Coplanar: " + (VectorLogic.Coplanar.check(a, b, c) ? "Yes" : "No"), false);
                        }
                    }
                }
                case VECTOR_CONVERSION -> {
                    CoordinateSystem from = parseSystem(fromSystemCombo.getValue());
                    CoordinateSystem to = parseSystem(toSystemCombo.getValue());
                    double[] vecA = readThree(a1Field, a2Field, a3Field, "Vector A");
                    double[] ptP = readThree(b1Field, b2Field, b3Field, "Point P");

                    double[] cartVec = toCartesianVector(vecA, ptP, from);
                    double[] cartPoint = PointLogic.toCartesian(ptP, from);
                    double[] outVec = fromCartesianVector(cartVec, cartPoint, to);

                    setStatusMessage(
                            "Converted Vector (" + to + "): " + formatVec(outVec)
                                    + "\nCartesian Vector: " + formatVec(cartVec),
                            false);
                }
                default -> {
                }
            }
        } catch (Exception ex) {
            setStatusMessage("Error: " + ex.getMessage(), true);
        }
    }

    @FXML
    private void onPlotGrid() {
        try {
            switch (currentTab) {
                case POINT_CONVERSIONS -> {
                    CoordinateSystem from = parseSystem(fromSystemCombo.getValue());
                    double[] a = readThree(a1Field, a2Field, a3Field, "Input A");
                    double[] cartA = PointLogic.toCartesian(a, from);
                    plottedItems.add(new PlottedItem("P", cartA, false, Color.CYAN));
                }
                case POINT_OPERATIONS -> {
                    double[] a = readThree(a1Field, a2Field, a3Field, "Point A");
                    plottedItems.add(new PlottedItem("A", a, false, Color.VIOLET));
                    if (hasAnyInput(b1Field, b2Field, b3Field)) {
                        double[] b = readThree(b1Field, b2Field, b3Field, "Point B");
                        plottedItems.add(new PlottedItem("B", b, false, Color.DODGERBLUE));
                    }
                }
                case SINGLE_VECTOR_OPS -> {
                    double[] a = readThree(a1Field, a2Field, a3Field, "Vector A");
                    plottedItems.add(new PlottedItem("A", a, true, Color.MEDIUMSEAGREEN));
                }
                case DOUBLE_VECTOR_OPS -> {
                    double[] a = readThree(a1Field, a2Field, a3Field, "Vector A");
                    plottedItems.add(new PlottedItem("A", a, true, Color.ORANGE));
                    if (hasAnyInput(b1Field, b2Field, b3Field)) {
                        double[] b = readThree(b1Field, b2Field, b3Field, "Vector B");
                        plottedItems.add(new PlottedItem("B", b, true, Color.CORNFLOWERBLUE));
                    }
                    if (hasAnyInput(c1Field, c2Field, c3Field)) {
                        double[] c = readThree(c1Field, c2Field, c3Field, "Vector C");
                        plottedItems.add(new PlottedItem("C", c, true, Color.MEDIUMPURPLE));
                    }
                }
                case VECTOR_CONVERSION -> {
                    CoordinateSystem from = parseSystem(fromSystemCombo.getValue());
                    double[] vecA = readThree(a1Field, a2Field, a3Field, "Vector A");
                    double[] ptP = readThree(b1Field, b2Field, b3Field, "Point P");
                    double[] cartVec = toCartesianVector(vecA, ptP, from);
                    double[] cartPt = PointLogic.toCartesian(ptP, from);
                    plottedItems.add(new PlottedItem("P", cartPt, false, Color.CRIMSON));
                    plottedItems.add(new PlottedItem("A", cartVec, true, Color.HOTPINK));
                }
                default -> {
                }
            }
            renderGrid();
        } catch (Exception ex) {
            setStatusMessage("Plot error: " + ex.getMessage(), true);
        }
    }

    @FXML
    private void onSelectOrbitMode() {
        panMode = false;
        orbitModeButton.setSelected(true);
        panModeButton.setSelected(false);
        updateGridInfoLabel();
    }

    @FXML
    private void onSelectPanMode() {
        panMode = true;
        panModeButton.setSelected(true);
        orbitModeButton.setSelected(false);
        updateGridInfoLabel();
    }

    @FXML
    private void onToggleAxes() {
        renderGrid();
    }

    @FXML
    private void onToggleGridLines() {
        renderGrid();
    }

    @FXML
    private void onToggleLabels() {
        renderGrid();
    }

    @FXML
    private void onZoomIn() {
        scale = Math.min(160.0, scale * 1.2);
        renderGrid();
    }

    @FXML
    private void onZoomOut() {
        scale = Math.max(12.0, scale / 1.2);
        renderGrid();
    }

    @FXML
    private void onClearGrid() {
        plottedItems.clear();
        renderGrid();
    }

    @FXML
    private void onResetGrid() {
        scale = 38.0;
        panX = 0.0;
        panY = 0.0;
        yaw = Math.toRadians(35);
        pitch = Math.toRadians(28);
        renderGrid();
    }

    @FXML
    private void onGridPress(MouseEvent event) {
        dragging = true;
        lastMouseX = event.getX();
        lastMouseY = event.getY();
    }

    @FXML
    private void onGridDrag(MouseEvent event) {
        if (!dragging) {
            return;
        }
        double dx = event.getX() - lastMouseX;
        double dy = event.getY() - lastMouseY;
        lastMouseX = event.getX();
        lastMouseY = event.getY();

        if (panMode || !is3DGrid) {
            panX += dx;
            panY += dy;
        } else {
            yaw += dx * 0.01;
            pitch = Math.max(-Math.PI / 2 + 0.1, Math.min(Math.PI / 2 - 0.1, pitch + dy * 0.01));
        }
        renderGrid();
    }

    @FXML
    private void onGridRelease(MouseEvent event) {
        dragging = false;
    }

    @FXML
    private void onGridScroll(ScrollEvent event) {
        if (event.getDeltaY() > 0) {
            onZoomIn();
        } else if (event.getDeltaY() < 0) {
            onZoomOut();
        }
    }

    // ------------------------------------------------------------------
    // Canvas Rendering
    // ------------------------------------------------------------------

    private void renderGrid() {
        double w = gridCanvas.getWidth();
        double h = gridCanvas.getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }

        GraphicsContext gc = gridCanvas.getGraphicsContext2D();
        Color bg = darkTheme ? Color.web("#090e1a") : Color.web("#f8fafc");
        Color gridColor = darkTheme ? Color.web("#1e293b") : Color.web("#e2e8f0");
        Color textColor = darkTheme ? Color.web("#cbd5e1") : Color.web("#334155");

        gc.setFill(bg);
        gc.fillRect(0, 0, w, h);

        double cx = w / 2.0 + panX;
        double cy = h / 2.0 + panY;

        if (gridLinesToggleButton.isSelected()) {
            gc.setStroke(gridColor);
            gc.setLineWidth(1.0);
            int range = 10;
            for (int i = -range; i <= range; i++) {
                double[] p1 = project(i, -range, 0, cx, cy);
                double[] p2 = project(i, range, 0, cx, cy);
                gc.strokeLine(p1[0], p1[1], p2[0], p2[1]);

                double[] q1 = project(-range, i, 0, cx, cy);
                double[] q2 = project(range, i, 0, cx, cy);
                gc.strokeLine(q1[0], q1[1], q2[0], q2[1]);
            }
        }

        if (axesToggleButton.isSelected()) {
            gc.setLineWidth(2.0);
            drawAxis(gc, 0, 0, 0, 8, 0, 0, cx, cy, Color.RED, labelsToggleButton.isSelected() ? "X" : null);
            drawAxis(gc, 0, 0, 0, 0, 8, 0, cx, cy, Color.GREEN, labelsToggleButton.isSelected() ? "Y" : null);
            if (is3DGrid) {
                drawAxis(gc, 0, 0, 0, 0, 0, 8, cx, cy, Color.DODGERBLUE, labelsToggleButton.isSelected() ? "Z" : null);
            }
        }

        double[] origin = project(0, 0, 0, cx, cy);
        for (PlottedItem item : plottedItems) {
            double[] tip = project(item.cartesianPos[0], item.cartesianPos[1], item.cartesianPos[2], cx, cy);
            gc.setStroke(item.color);
            gc.setFill(item.color);
            gc.setLineWidth(2.2);

            if (item.isVector) {
                gc.strokeLine(origin[0], origin[1], tip[0], tip[1]);
                gc.fillOval(tip[0] - 4.5, tip[1] - 4.5, 9, 9);
            } else {
                gc.fillOval(tip[0] - 5, tip[1] - 5, 10, 10);
            }

            if (labelsToggleButton.isSelected()) {
                gc.setFill(textColor);
                gc.fillText(String.format("%s (%.1f, %.1f, %.1f)",
                                item.label, item.cartesianPos[0], item.cartesianPos[1], item.cartesianPos[2]),
                        tip[0] + 7, tip[1] - 5);
            }
        }
    }

    private void drawAxis(GraphicsContext gc, double x1, double y1, double z1,
                          double x2, double y2, double z2,
                          double cx, double cy, Color color, String label) {
        double[] a = project(x1, y1, z1, cx, cy);
        double[] b = project(x2, y2, z2, cx, cy);
        gc.setStroke(color);
        gc.strokeLine(a[0], a[1], b[0], b[1]);
        if (label != null) {
            gc.setFill(color);
            gc.fillText(label, b[0] + 5, b[1] - 4);
        }
    }

    private double[] project(double x, double y, double z, double cx, double cy) {
        if (!is3DGrid) {
            return new double[]{cx + x * scale, cy - y * scale};
        }
        double cosY = Math.cos(yaw);
        double sinY = Math.sin(yaw);
        double cosP = Math.cos(pitch);
        double sinP = Math.sin(pitch);

        double rx = x * cosY - y * sinY;
        double ry = x * sinY + y * cosY;
        double rz = z;

        double screenX = cx + rx * scale;
        double screenY = cy - (ry * sinP + rz * cosP) * scale;
        return new double[]{screenX, screenY};
    }

    private void updateGridInfoLabel() {
        String dim = is3DGrid ? "3D Orthographic" : "2D Cartesian";
        String dragMode = (panMode || !is3DGrid) ? "Pan: Drag" : "Orbit: Drag";
        gridInfoLabel.setText(dim + " · " + dragMode + " · Zoom: Scroll");
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    private CoordinateSystem parseSystem(String name) {
        if ("Cylindrical".equalsIgnoreCase(name)) {
            return CoordinateSystem.CYLINDRICAL;
        }
        if ("Spherical".equalsIgnoreCase(name)) {
            return CoordinateSystem.SPHERICAL;
        }
        return CoordinateSystem.CARTESIAN;
    }

    private double[] toCartesianVector(double[] vec, double[] pt, CoordinateSystem sys) {
        return switch (sys) {
            case CYLINDRICAL -> VectorLogic.CylindricalToCartesian.calculateAtPoint(
                    vec, pt[0], Math.toRadians(pt[1]), pt[2]);
            case SPHERICAL -> VectorLogic.SphericalToCartesian.calculateAtPoint(
                    vec, pt[0], Math.toRadians(pt[1]), Math.toRadians(pt[2]));
            case CARTESIAN -> vec.clone();
        };
    }

    private double[] fromCartesianVector(double[] cartVec, double[] cartPt, CoordinateSystem targetSys) {
        return switch (targetSys) {
            case CYLINDRICAL -> VectorLogic.CartesianToCylindrical.calculate(cartVec, cartPt);
            case SPHERICAL -> VectorLogic.CartesianToSpherical.calculate(cartVec, cartPt);
            case CARTESIAN -> cartVec.clone();
        };
    }

    private String systemAxisHint(CoordinateSystem sys) {
        return switch (sys) {
            case CYLINDRICAL -> "ρ, φ in deg, z";
            case SPHERICAL -> "r, θ in deg, φ in deg";
            case CARTESIAN -> "x, y, z";
        };
    }

    private String vectorAxisHint(CoordinateSystem sys) {
        return switch (sys) {
            case CYLINDRICAL -> "Aρ, Aφ, Az";
            case SPHERICAL -> "Ar, Aθ, Aφ";
            case CARTESIAN -> "Ax, Ay, Az";
        };
    }

    private String[] axisPrompts(CoordinateSystem sys) {
        return switch (sys) {
            case CYLINDRICAL -> new String[]{"ρ", "φ (deg)", "z"};
            case SPHERICAL -> new String[]{"r", "θ (deg)", "φ (deg)"};
            case CARTESIAN -> new String[]{"x", "y", "z"};
        };
    }

    private String[] vectorPrompts(CoordinateSystem sys) {
        return switch (sys) {
            case CYLINDRICAL -> new String[]{"Aρ", "Aφ", "Az"};
            case SPHERICAL -> new String[]{"Ar", "Aθ", "Aφ"};
            case CARTESIAN -> new String[]{"Ax", "Ay", "Az"};
        };
    }

    private void setPrompts(TextField f1, TextField f2, TextField f3, String p1, String p2, String p3) {
        f1.setPromptText(p1);
        f2.setPromptText(p2);
        f3.setPromptText(p3);
    }

    private void setPromptsFromArray(TextField f1, TextField f2, TextField f3, String[] prompts) {
        if (prompts == null || prompts.length < 3) {
            return;
        }
        setPrompts(f1, f2, f3, prompts[0], prompts[1], prompts[2]);
    }

    private void setFields(TextField f1, TextField f2, TextField f3, double v1, double v2, double v3) {
        f1.setText(Double.toString(v1));
        f2.setText(Double.toString(v2));
        f3.setText(Double.toString(v3));
    }

    private void clearThreeFields(TextField f1, TextField f2, TextField f3) {
        f1.clear();
        f2.clear();
        f3.clear();
    }

    private boolean hasAnyInput(TextField f1, TextField f2, TextField f3) {
        return !f1.getText().isBlank() || !f2.getText().isBlank() || !f3.getText().isBlank();
    }

    private double[] readThree(TextField f1, TextField f2, TextField f3, String name) {
        return new double[]{
                parseDoubleField(f1, name + " 1st"),
                parseDoubleField(f2, name + " 2nd"),
                parseDoubleField(f3, name + " 3rd")
        };
    }

    private double readScalar(TextField field) {
        return parseDoubleField(field, "Scalar (k)");
    }

    private double parseDoubleField(TextField field, String label) {
        String raw = field.getText();
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException(label + " is required.");
        }
        try {
            return Double.parseDouble(raw.trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(label + " must be a valid number.");
        }
    }

    private String formatVec(double[] v) {
        return String.format("(%.4f, %.4f, %.4f)", v[0], v[1], v[2]);
    }

    private void setBoxVisible(VBox box, boolean visible) {
        box.setVisible(visible);
        box.setManaged(visible);
    }

    private void setStatusMessage(String msg, boolean isError) {
        outputLabel.setText(msg);
        outputLabel.getStyleClass().remove("error-text");
        if (isError && !outputLabel.getStyleClass().contains("error-text")) {
            outputLabel.getStyleClass().add("error-text");
        }
    }
}