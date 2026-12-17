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
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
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
        TWO_VECTOR_OPS
    }

    private record PlottedItem(String label, double[] cartesianPos, double[] tail, boolean isVector, Color color) {}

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

    // each point has its own coordinate system, independent of the vector components
    @FXML private ComboBox<String> pSystemCombo;
    @FXML private ComboBox<String> qSystemCombo;
    @FXML private ComboBox<String> rSystemCombo;

    @FXML private VBox inputPBox;
    @FXML private Label inputPLabel;
    @FXML private TextField p1Field;
    @FXML private TextField p2Field;
    @FXML private TextField p3Field;

    // B and C can sit at their own points
    @FXML private VBox inputQBox;
    @FXML private Label inputQLabel;
    @FXML private TextField q1Field;
    @FXML private TextField q2Field;
    @FXML private TextField q3Field;

    @FXML private VBox inputRBox;
    @FXML private Label inputRLabel;
    @FXML private TextField r1Field;
    @FXML private TextField r2Field;
    @FXML private TextField r3Field;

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

    private static final double[] ORIGIN = {0, 0, 0};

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
    // what is currently typed, drawn on the grid before it is pinned with Plot
    private final List<PlottedItem> previewItems = new ArrayList<>();

    @FXML
    public void initialize() {
        fromSystemCombo.getItems().setAll("Cartesian", "Cylindrical", "Spherical");
        toSystemCombo.getItems().setAll("Cartesian", "Cylindrical", "Spherical");
        for (ComboBox<String> combo : List.of(pSystemCombo, qSystemCombo, rSystemCombo)) {
            combo.getItems().setAll("Cartesian", "Cylindrical", "Spherical");
            combo.getSelectionModel().selectFirst();
        }
        fromSystemCombo.getSelectionModel().selectFirst();
        toSystemCombo.getSelectionModel().select(1);

        if (axesToggleButton != null) axesToggleButton.setSelected(true);
        if (gridLinesToggleButton != null) gridLinesToggleButton.setSelected(true);
        if (labelsToggleButton != null) labelsToggleButton.setSelected(true);

        gridCanvas.widthProperty().bind(canvasHolder.widthProperty().subtract(2));
        gridCanvas.heightProperty().bind(canvasHolder.heightProperty().subtract(2));
        gridCanvas.widthProperty().addListener((obs, oldV, newV) -> renderGrid());
        gridCanvas.heightProperty().addListener((obs, oldV, newV) -> renderGrid());

        // the canvas follows its holder without pushing it wider
        gridCanvas.setManaged(false);
        gridCanvas.relocate(1, 1);

        // results and drawing update while typing
        for (TextField field : List.of(a1Field, a2Field, a3Field, b1Field, b2Field, b3Field,
                c1Field, c2Field, c3Field, p1Field, p2Field, p3Field, q1Field, q2Field, q3Field,
                r1Field, r2Field, r3Field, scalarField)) {
            field.textProperty().addListener((obs, oldV, newV) -> updateLive());
        }

        // Enter = run, Esc = clear
        rootPane.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (event.getTarget() instanceof TextField) {
                if (event.getCode() == KeyCode.ENTER) {
                    onRunOperation();
                    event.consume();
                } else if (event.getCode() == KeyCode.ESCAPE) {
                    onClearFields();
                    event.consume();
                }
            }
        });

        // a selected mode cannot be clicked off
        for (ToggleGroup group : List.of(btn2D.getToggleGroup(), orbitModeButton.getToggleGroup())) {
            group.selectedToggleProperty().addListener((obs, oldV, newV) -> {
                if (newV == null && oldV != null) oldV.setSelected(true);
            });
        }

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
            railTab3Btn.setText("3. Single Vector Operations");
            railTab4Btn.setText("4. Two Vector Operations");
        } else {
            railHomeBtn.setText("⌂");
            railTab1Btn.setText("1P");
            railTab2Btn.setText("2P");
            railTab3Btn.setText("1V");
            railTab4Btn.setText("2V");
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

        // the workspace takes the colour of its tab
        workspaceView.getStyleClass().removeAll("accent-cyan", "accent-violet", "accent-emerald", "accent-amber");
        workspaceView.getStyleClass().add("accent-" + switch (mode) {
            case POINT_OPERATIONS -> "violet";
            case SINGLE_VECTOR_OPS -> "emerald";
            case TWO_VECTOR_OPS -> "amber";
            default -> "cyan";
        });
        fromSystemCombo.getSelectionModel().select(0);
        toSystemCombo.getSelectionModel().select(mode == TabMode.POINT_CONVERSIONS ? 1 : 0);

        operationComboBox.getItems().setAll(ops);
        operationComboBox.getSelectionModel().selectFirst();
        configureInputsForCurrentOperation();
    }

    private void updateActiveRailButton(Button active) {
        Button[] all = {railTab1Btn, railTab2Btn, railTab3Btn, railTab4Btn};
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
                "3. Operations on Single Vectors", true,
                "Magnitude", "Unit Vector", "Position Vector", "Multiply Vector by Scalar", "Direction Cosines");
    }

    @FXML
    private void onTabDoubleVectorOps() {
        openTab(TabMode.TWO_VECTOR_OPS, railTab4Btn,
                "4. Operations on Two Vectors", true,
                "Add Vectors", "Subtract Vectors", "Dot Product", "Cross Product",
                "Angle Between Vectors", "Check Parallel", "Check Perpendicular",
                "Scalar Projection", "Vector Projection", "Parallelogram Area",
                "Triangle Area", "Unit Normal", "Scalar Triple Product",
                "Vector Triple Product", "Volume", "Check Coplanar");
    }

    @FXML
    private void onSelect2D() {
        is3DGrid = false;
        if (btn2D != null) btn2D.setSelected(true);
        if (btn3D != null) btn3D.setSelected(false);
        if (gridTitleLabel != null) gridTitleLabel.setText("2D Grid Visualizer");
        updateGridInfoLabel();
        renderGrid();
    }

    @FXML
    private void onSelect3D() {
        is3DGrid = true;
        if (btn3D != null) btn3D.setSelected(true);
        if (btn2D != null) btn2D.setSelected(false);
        if (gridTitleLabel != null) gridTitleLabel.setText("3D Grid Visualizer");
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
        boolean showP = false;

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
            case SINGLE_VECTOR_OPS, TWO_VECTOR_OPS -> {
                CoordinateSystem from = parseSystem(fromSystemCombo.getValue());
                boolean positionVector = op.equals("Position Vector");
                // Position Vector takes points; every other operation takes vector components
                String hint = positionVector ? systemAxisHint(from) : vectorAxisHint(from);
                String[] prompts = positionVector ? axisPrompts(from) : vectorPrompts(from);
                String noun = positionVector ? "Point " : "Vector ";

                inputALabel.setText(noun + "A (" + hint + ")");
                inputBLabel.setText(positionVector
                        ? "Target Point B (optional; blank = from origin)"
                        : "Vector B (" + hint + ")");
                inputCLabel.setText("Vector C (" + hint + ")");
                setPromptsFromArray(a1Field, a2Field, a3Field, prompts);
                setPromptsFromArray(b1Field, b2Field, b3Field, prompts);
                setPromptsFromArray(c1Field, c2Field, c3Field, prompts);

                showB = currentTab == TabMode.TWO_VECTOR_OPS || positionVector;
                showC = op.equals("Scalar Triple Product") || op.equals("Vector Triple Product")
                        || op.equals("Volume") || op.equals("Check Coplanar");
                showScalar = op.equals("Multiply Vector by Scalar");
                showP = !positionVector;

                String optional = needsPointP() ? "" : " (blank = origin)";
                inputPLabel.setText("A at Point P" + optional);
                inputQLabel.setText("B at Point Q" + optional);
                inputRLabel.setText("C at Point R" + optional);
                setPromptsFromArray(p1Field, p2Field, p3Field, axisPrompts(parseSystem(pSystemCombo.getValue())));
                setPromptsFromArray(q1Field, q2Field, q3Field, axisPrompts(parseSystem(qSystemCombo.getValue())));
                setPromptsFromArray(r1Field, r2Field, r3Field, axisPrompts(parseSystem(rSystemCombo.getValue())));
            }
            default -> {
            }
        }

        setBoxVisible(inputBBox, showB);
        setBoxVisible(inputCBox, showC);
        setBoxVisible(scalarBox, showScalar);
        setBoxVisible(inputPBox, showP);
        setBoxVisible(inputQBox, showP && currentTab == TabMode.TWO_VECTOR_OPS);
        setBoxVisible(inputRBox, showP && showC);
        updateLive();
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
                if (scalarField != null) scalarField.setText("2.5");
            }
            case SINGLE_VECTOR_OPS -> {
                setFields(a1Field, a2Field, a3Field, 3.0, -4.0, 12.0);
                setFields(b1Field, b2Field, b3Field, 6.0, 1.0, 15.0);
                if (scalarField != null) scalarField.setText("2.0");
            }
            case TWO_VECTOR_OPS -> {
                setFields(a1Field, a2Field, a3Field, 2.0, 3.0, 1.0);
                setFields(b1Field, b2Field, b3Field, 1.0, -2.0, 4.0);
                setFields(c1Field, c2Field, c3Field, 3.0, 1.0, 2.0);
            }
            default -> {
            }
        }
        samplePoint(p1Field, p2Field, p3Field, pSystemCombo,
                new double[]{1, 1, 1}, new double[]{3, 45, 2}, new double[]{5, 60, 45});
        samplePoint(q1Field, q2Field, q3Field, qSystemCombo,
                new double[]{-3, 2, 1}, new double[]{4, 120, 1}, new double[]{4, 90, 120});
        samplePoint(r1Field, r2Field, r3Field, rSystemCombo,
                new double[]{2, -3, 2}, new double[]{2, 200, 3}, new double[]{3, 30, 200});
    }

    private void samplePoint(TextField f1, TextField f2, TextField f3, ComboBox<String> system,
                             double[] cartesian, double[] cylindrical, double[] spherical) {
        double[] v = switch (parseSystem(system.getValue())) {
            case CYLINDRICAL -> cylindrical;
            case SPHERICAL -> spherical;
            default -> cartesian;
        };
        setFields(f1, f2, f3, v[0], v[1], v[2]);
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
    private void onClearP() {
        clearThreeFields(p1Field, p2Field, p3Field);
    }

    @FXML
    private void onClearQ() {
        clearThreeFields(q1Field, q2Field, q3Field);
    }

    @FXML
    private void onClearR() {
        clearThreeFields(r1Field, r2Field, r3Field);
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
        // each vector keeps its point
        if (currentTab == TabMode.TWO_VECTOR_OPS) {
            TextField[] first = {p1Field, p2Field, p3Field};
            TextField[] second = {q1Field, q2Field, q3Field};
            for (int i = 0; i < 3; i++) {
                String kept = first[i].getText();
                first[i].setText(second[i].getText());
                second[i].setText(kept);
            }
            String keptSystem = pSystemCombo.getValue();
            pSystemCombo.setValue(qSystemCombo.getValue());
            qSystemCombo.setValue(keptSystem);
        }
    }

    @FXML
    private void onClearFields() {
        onClearA();
        onClearB();
        onClearC();
        onClearP();
        onClearQ();
        onClearR();
        if (scalarField != null) scalarField.clear();
        setStatusMessage("Fields cleared.", false);
    }

    @FXML
    private void onCopyOutput() {
        if (outputLabel == null) return;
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
                    if (op.equals("Position Vector")) {
                        showPositionVector();
                        return;
                    }
                    double[] p = basisPoint();
                    double[] a = readVector(a1Field, a2Field, a3Field, p, "Vector A");
                    switch (op) {
                        case "Magnitude" -> {
                            double mag = VectorLogic.Magnitude.calculate(a);
                            setStatusMessage(String.format("|A| = %.4f", mag), false);
                        }
                        case "Unit Vector" -> setStatusMessage(
                                vectorText("û", VectorLogic.UnitVector.calculate(a), p), false);
                        case "Multiply Vector by Scalar" -> {
                            double k = readScalar(scalarField);
                            setStatusMessage(vectorText("k · A", VectorLogic.Multiplication.calculate(a, k), p), false);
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
                case TWO_VECTOR_OPS -> {
                    double[] p = basisPoint();
                    double[] a = readVector(a1Field, a2Field, a3Field, p, "Vector A");
                    double[] b = readVector(b1Field, b2Field, b3Field, pointQ(), "Vector B");
                    switch (op) {
                        case "Add Vectors" -> setStatusMessage(vectorText("A + B", VectorLogic.Addition.calculate(a, b), p), false);
                        case "Subtract Vectors" -> setStatusMessage(vectorText("A - B", VectorLogic.Subtraction.calculate(a, b), p), false);
                        case "Dot Product" -> setStatusMessage(String.format("A · B = %.4f", VectorLogic.DotProduct.calculate(a, b)), false);
                        case "Cross Product" -> setStatusMessage(vectorText("A × B", VectorLogic.CrossProduct.calculate(a, b), p), false);
                        case "Angle Between Vectors" -> setStatusMessage(String.format("Angle θ = %.4f°", VectorLogic.Angle.calculate(a, b)), false);
                        case "Check Parallel" -> setStatusMessage("Parallel: " + (VectorLogic.Parallel.check(a, b) ? "Yes" : "No"), false);
                        case "Check Perpendicular" -> setStatusMessage("Perpendicular: " + (VectorLogic.Perpendicular.check(a, b) ? "Yes" : "No"), false);
                        case "Scalar Projection" -> setStatusMessage(String.format("Scalar Proj of A on B = %.4f", VectorLogic.ScalarProjection.calculate(a, b)), false);
                        case "Vector Projection" -> setStatusMessage(vectorText("Vector Proj of A on B", VectorLogic.VectorProjection.calculate(a, b), p), false);
                        case "Parallelogram Area" -> setStatusMessage(String.format("Parallelogram Area = %.4f", VectorLogic.Area.parallelogram(a, b)), false);
                        case "Triangle Area" -> setStatusMessage(String.format("Triangle Area = %.4f", VectorLogic.Area.triangle(a, b)), false);
                        case "Unit Normal" -> setStatusMessage(vectorText("Unit Normal n̂", VectorLogic.UnitNormal.calculate(a, b), p), false);
                        case "Scalar Triple Product" -> {
                            double[] c = readVector(c1Field, c2Field, c3Field, pointR(), "Vector C");
                            setStatusMessage(String.format("A · (B × C) = %.4f", VectorLogic.ScalarTripleProduct.calculate(a, b, c)), false);
                        }
                        case "Vector Triple Product" -> {
                            double[] c = readVector(c1Field, c2Field, c3Field, pointR(), "Vector C");
                            setStatusMessage(vectorText("A × (B × C)", VectorLogic.VectorTripleProduct.calculate(a, b, c), p), false);
                        }
                        case "Volume" -> {
                            double[] c = readVector(c1Field, c2Field, c3Field, pointR(), "Vector C");
                            setStatusMessage(String.format("Parallelepiped Volume = %.4f", VectorLogic.Volume.calculate(a, b, c)), false);
                        }
                        case "Check Coplanar" -> {
                            double[] c = readVector(c1Field, c2Field, c3Field, pointR(), "Vector C");
                            setStatusMessage("Coplanar: " + (VectorLogic.Coplanar.check(a, b, c) ? "Yes" : "No"), false);
                        }
                    }
                }
                default -> {
                }
            }
            showConvertedVectors();
        } catch (Exception ex) {
            String message = String.valueOf(ex.getMessage());
            if (message.endsWith("is required.")) {
                setStatusMessage("Waiting for input: " + message, false);
            } else {
                setStatusMessage("Error: " + message, true);
            }
        }
    }

    @FXML
    private void onPlotGrid() {
        try {
            plottedItems.addAll(currentItems());
            renderGrid();
        } catch (Exception ex) {
            setStatusMessage("Plot error: " + ex.getMessage(), true);
        }
    }

    private List<PlottedItem> currentItems() {
        List<PlottedItem> items = new ArrayList<>();
        switch (currentTab) {
            case POINT_CONVERSIONS -> {
                CoordinateSystem from = parseSystem(fromSystemCombo.getValue());
                double[] a = readThree(a1Field, a2Field, a3Field, "Input A");
                double[] cartA = PointLogic.toCartesian(a, from);
                items.add(new PlottedItem("P", cartA, ORIGIN, false, Color.CYAN));
            }
            case POINT_OPERATIONS -> {
                double[] a = readThree(a1Field, a2Field, a3Field, "Point A");
                items.add(new PlottedItem("A", a, ORIGIN, false, Color.VIOLET));
                if (hasAnyInput(b1Field, b2Field, b3Field)) {
                    double[] b = readThree(b1Field, b2Field, b3Field, "Point B");
                    items.add(new PlottedItem("B", b, ORIGIN, false, Color.DODGERBLUE));
                }
            }
            case SINGLE_VECTOR_OPS, TWO_VECTOR_OPS -> {
                boolean two = currentTab == TabMode.TWO_VECTOR_OPS;
                if ("Position Vector".equals(operationComboBox.getValue())) {
                    CoordinateSystem from = parseSystem(fromSystemCombo.getValue());
                    items.add(new PlottedItem("A", PointLogic.toCartesian(
                            readThree(a1Field, a2Field, a3Field, "Point A"), from), ORIGIN, false, Color.MEDIUMSEAGREEN));
                    if (hasAnyInput(b1Field, b2Field, b3Field)) {
                        items.add(new PlottedItem("B", PointLogic.toCartesian(
                                readThree(b1Field, b2Field, b3Field, "Point B"), from), ORIGIN, false, Color.CORNFLOWERBLUE));
                    }
                } else {
                    double[] p = basisPoint();
                    if (needsPointP() || hasAnyInput(p1Field, p2Field, p3Field)) {
                        items.add(new PlottedItem("P", p, ORIGIN, false, Color.CRIMSON));
                    }
                    items.add(new PlottedItem("A", readVector(a1Field, a2Field, a3Field, p, "Vector A"), p,
                            true, two ? Color.ORANGE : Color.MEDIUMSEAGREEN));
                    if (two && hasAnyInput(b1Field, b2Field, b3Field)) {
                        if (needsPointP() || hasAnyInput(q1Field, q2Field, q3Field)) {
                            items.add(new PlottedItem("Q", pointQ(), ORIGIN, false, Color.CRIMSON));
                        }
                        items.add(new PlottedItem("B", readVector(b1Field, b2Field, b3Field, pointQ(), "Vector B"), pointQ(),
                                true, Color.CORNFLOWERBLUE));
                    }
                    if (inputCBox.isVisible() && hasAnyInput(c1Field, c2Field, c3Field)) {
                        if (needsPointP() || hasAnyInput(r1Field, r2Field, r3Field)) {
                            items.add(new PlottedItem("R", pointR(), ORIGIN, false, Color.CRIMSON));
                        }
                        items.add(new PlottedItem("C", readVector(c1Field, c2Field, c3Field, pointR(), "Vector C"), pointR(),
                                true, Color.MEDIUMPURPLE));
                    }
                }
            }
            default -> {
            }
        }
        return items;
    }

    private void updateLive() {
        previewItems.clear();
        if (currentTab != TabMode.NONE) {
            onRunOperation();
            try {
                previewItems.addAll(currentItems());
            } catch (IllegalArgumentException ignored) {
                // inputs are still incomplete; the output box already says what is missing
            }
        }
        renderGrid();
    }

    @FXML
    private void onSelectOrbitMode() {
        panMode = false;
        if (orbitModeButton != null) orbitModeButton.setSelected(true);
        if (panModeButton != null) panModeButton.setSelected(false);
        updateGridInfoLabel();
    }

    @FXML
    private void onSelectPanMode() {
        panMode = true;
        if (panModeButton != null) panModeButton.setSelected(true);
        if (orbitModeButton != null) orbitModeButton.setSelected(false);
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
        if (gridCanvas == null) {
            return;
        }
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

        boolean showGrid = gridLinesToggleButton == null || gridLinesToggleButton.isSelected();
        boolean showAxes = axesToggleButton == null || axesToggleButton.isSelected();
        boolean showLabels = labelsToggleButton == null || labelsToggleButton.isSelected();

        if (showGrid) {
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

        if (showAxes) {
            gc.setLineWidth(2.0);
            drawAxis(gc, 0, 0, 0, 8, 0, 0, cx, cy, Color.RED, showLabels ? "X" : null, textColor);
            drawAxis(gc, 0, 0, 0, 0, 8, 0, cx, cy, Color.GREEN, showLabels ? "Y" : null, textColor);
            if (is3DGrid) {
                drawAxis(gc, 0, 0, 0, 0, 0, 8, cx, cy, Color.ROYALBLUE, showLabels ? "Z" : null, textColor);
            }
        }

        // guides and components only for what is being typed, so pinned items stay clean
        CoordinateSystem shown = displaySystem();
        boolean vectorTab = currentTab == TabMode.SINGLE_VECTOR_OPS || currentTab == TabMode.TWO_VECTOR_OPS;
        List<String> axesDrawnAt = new ArrayList<>();
        for (PlottedItem item : previewItems) {
            if (item.isVector()) {
                String at = java.util.Arrays.toString(item.tail());
                if (shown != CoordinateSystem.CARTESIAN && !axesDrawnAt.contains(at)) {
                    drawLocalAxes(gc, item.tail(), shown, cx, cy, showLabels);
                    axesDrawnAt.add(at);
                }
                drawVectorComponents(gc, item, shown, cx, cy, showLabels);
            } else if (!(vectorTab && List.of("P", "Q", "R").contains(item.label()))) {
                drawPointComponents(gc, item, shown, cx, cy, showLabels);
            }
        }

        List<PlottedItem> visible = new ArrayList<>(plottedItems);
        visible.addAll(previewItems);
        for (PlottedItem item : visible) {
            double[] tail = item.tail();
            double[] head = item.isVector() ? move(tail, item.cartesianPos(), 1) : item.cartesianPos();

            double[] tailScreen = project(tail[0], tail[1], is3DGrid ? tail[2] : 0, cx, cy);
            double[] headScreen = project(head[0], head[1], is3DGrid ? head[2] : 0, cx, cy);

            gc.setStroke(item.color());
            gc.setFill(item.color());
            gc.setLineWidth(2.2);

            if (item.isVector()) {
                gc.strokeLine(tailScreen[0], tailScreen[1], headScreen[0], headScreen[1]);
                drawArrowHead(gc, tailScreen[0], tailScreen[1], headScreen[0], headScreen[1], item.color());
            }

            gc.fillOval(headScreen[0] - 4.5, headScreen[1] - 4.5, 9.0, 9.0);

            if (showLabels && item.label() != null) {
                gc.setFill(textColor);
                gc.fillText(item.label(), headScreen[0] + 7, headScreen[1] - 6);
            }
        }
    }

    // ------------------------------------------------------------------
    // Cylindrical / spherical guides and component lines
    // ------------------------------------------------------------------

    // the non-Cartesian system in use ("To" first), otherwise Cartesian
    private CoordinateSystem displaySystem() {
        if (currentTab == TabMode.NONE || currentTab == TabMode.POINT_OPERATIONS) {
            return CoordinateSystem.CARTESIAN;
        }
        CoordinateSystem to = parseSystem(toSystemCombo.getValue());
        return to != CoordinateSystem.CARTESIAN ? to : parseSystem(fromSystemCombo.getValue());
    }

    // the three unit vectors of a system at a given point
    private double[][] basisAt(double[] at, CoordinateSystem sys) {
        double phi = Math.atan2(at[1], at[0]);
        double theta = Math.atan2(Math.hypot(at[0], at[1]), at[2]);
        double c = Math.cos(phi), s = Math.sin(phi);
        return switch (sys) {
            case CYLINDRICAL -> new double[][]{{c, s, 0}, {-s, c, 0}, {0, 0, 1}};
            case SPHERICAL -> new double[][]{
                    {Math.sin(theta) * c, Math.sin(theta) * s, Math.cos(theta)},
                    {Math.cos(theta) * c, Math.cos(theta) * s, -Math.sin(theta)},
                    {-s, c, 0}};
            default -> new double[][]{{1, 0, 0}, {0, 1, 0}, {0, 0, 1}};
        };
    }

    private double[] move(double[] from, double[] direction, double amount) {
        return new double[]{from[0] + direction[0] * amount,
                from[1] + direction[1] * amount,
                from[2] + direction[2] * amount};
    }

    private void drawGuide(GraphicsContext gc, double[] from, double[] to, Color color,
                           String label, double cx, double cy) {
        double[] a = project(from[0], from[1], is3DGrid ? from[2] : 0, cx, cy);
        double[] b = project(to[0], to[1], is3DGrid ? to[2] : 0, cx, cy);
        gc.setStroke(color.deriveColor(0, 1, 1, 0.6));
        gc.setLineWidth(1.2);
        gc.setLineDashes(5, 4);
        gc.strokeLine(a[0], a[1], b[0], b[1]);
        gc.setLineDashes();
        if (label != null) {
            gc.setFill(color);
            gc.fillText(label, (a[0] + b[0]) / 2 + 4, (a[1] + b[1]) / 2 - 3);
        }
    }

    // faint unit axes (aρ aφ az) or (ar aθ aφ) at the point where the vector sits
    private void drawLocalAxes(GraphicsContext gc, double[] at, CoordinateSystem sys,
                               double cx, double cy, boolean showLabels) {
        String[] names = sys == CoordinateSystem.CYLINDRICAL
                ? new String[]{"aρ", "aφ", "az"} : new String[]{"ar", "aθ", "aφ"};
        double[][] basis = basisAt(at, sys);
        Color color = darkTheme ? Color.web("#94a3b8") : Color.web("#64748b");
        for (int i = 0; i < 3; i++) {
            double[] end = move(at, basis[i], 2.5);
            drawGuide(gc, at, end, color, null, cx, cy);
            if (showLabels) {
                double[] q = project(end[0], end[1], is3DGrid ? end[2] : 0, cx, cy);
                gc.setFill(color);
                gc.fillText(names[i], q[0] + 3, q[1] - 3);
            }
        }
    }

    // tail -> first component -> second -> third, ending at the head of the vector
    private void drawVectorComponents(GraphicsContext gc, PlottedItem item, CoordinateSystem sys,
                                      double cx, double cy, boolean showLabels) {
        String[] names = switch (sys) {
            case CYLINDRICAL -> new String[]{"ρ", "φ", "z"};
            case SPHERICAL -> new String[]{"r", "θ", "φ"};
            default -> new String[]{"x", "y", "z"};
        };
        double[][] basis = basisAt(item.tail(), sys);
        double[] v = item.cartesianPos();
        double[] current = item.tail();
        for (int i = 0; i < 3; i++) {
            double part = v[0] * basis[i][0] + v[1] * basis[i][1] + v[2] * basis[i][2];
            if (Math.abs(part) < 1e-6) continue;
            double[] next = move(current, basis[i], part);
            drawGuide(gc, current, next, item.color(),
                    showLabels ? item.label() + names[i] + " = " + shortNumber(part) : null, cx, cy);
            current = next;
        }
    }

    private void drawPointComponents(GraphicsContext gc, PlottedItem item, CoordinateSystem sys,
                                     double cx, double cy, boolean showLabels) {
        double[] p = item.cartesianPos();
        Color color = item.color();
        if (sys == CoordinateSystem.CARTESIAN) {
            double[] onX = {p[0], 0, 0};
            double[] onXY = {p[0], p[1], 0};
            drawGuide(gc, ORIGIN, onX, color, showLabels ? "x = " + shortNumber(p[0]) : null, cx, cy);
            drawGuide(gc, onX, onXY, color, showLabels ? "y = " + shortNumber(p[1]) : null, cx, cy);
            drawGuide(gc, onXY, p, color, showLabels ? "z = " + shortNumber(p[2]) : null, cx, cy);
            return;
        }
        double rho = Math.hypot(p[0], p[1]);
        double r = Math.hypot(rho, p[2]);
        double phi = Math.atan2(p[1], p[0]);
        double theta = Math.atan2(rho, p[2]);
        double[] foot = {p[0], p[1], 0};

        // φ: arc in the xy-plane, measured from +x
        double arc = Math.min(2.0, rho * 0.6);
        double[] previous = {arc, 0, 0};
        for (int i = 1; i <= 24; i++) {
            double angle = phi * i / 24;
            double[] next = {arc * Math.cos(angle), arc * Math.sin(angle), 0};
            drawGuide(gc, previous, next, color,
                    showLabels && i == 12 ? "φ = " + shortNumber(Math.toDegrees(phi)) + "°" : null, cx, cy);
            previous = next;
        }

        if (sys == CoordinateSystem.CYLINDRICAL) {
            drawGuide(gc, ORIGIN, foot, color, showLabels ? "ρ = " + shortNumber(rho) : null, cx, cy);
            drawGuide(gc, foot, p, color, showLabels ? "z = " + shortNumber(p[2]) : null, cx, cy);
            return;
        }

        // spherical: r, plus θ as an arc from +z
        drawGuide(gc, ORIGIN, p, color, showLabels ? "r = " + shortNumber(r) : null, cx, cy);
        drawGuide(gc, ORIGIN, foot, color, null, cx, cy);
        drawGuide(gc, foot, p, color, null, cx, cy);
        double radius = Math.min(2.0, r * 0.5);
        previous = new double[]{0, 0, radius};
        for (int i = 1; i <= 24; i++) {
            double angle = theta * i / 24;
            double[] next = {radius * Math.sin(angle) * Math.cos(phi),
                    radius * Math.sin(angle) * Math.sin(phi), radius * Math.cos(angle)};
            drawGuide(gc, previous, next, color,
                    showLabels && i == 12 ? "θ = " + shortNumber(Math.toDegrees(theta)) + "°" : null, cx, cy);
            previous = next;
        }
    }

    private String shortNumber(double value) {
        String text = String.format("%.2f", value);
        return text.endsWith(".00") ? text.substring(0, text.length() - 3) : text;
    }

    private void drawAxis(GraphicsContext gc, double x1, double y1, double z1,
                          double x2, double y2, double z2, double cx, double cy,
                          Color color, String label, Color labelColor) {
        double[] start = project(x1, y1, z1, cx, cy);
        double[] end = project(x2, y2, z2, cx, cy);
        gc.setStroke(color);
        gc.strokeLine(start[0], start[1], end[0], end[1]);
        drawArrowHead(gc, start[0], start[1], end[0], end[1], color);
        if (label != null) {
            gc.setFill(labelColor);
            gc.fillText(label, end[0] + 6, end[1] - 4);
        }
    }

    private void drawArrowHead(GraphicsContext gc, double x1, double y1, double x2, double y2, Color color) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double len = Math.hypot(dx, dy);
        if (len < 1e-6) return;
        double ux = dx / len;
        double uy = dy / len;
        double size = 8.0;
        double angle = Math.toRadians(25);
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);

        double lx = x2 - size * (ux * cos - uy * sin);
        double ly = y2 - size * (uy * cos + ux * sin);
        double rx = x2 - size * (ux * cos + uy * sin);
        double ry = y2 - size * (uy * cos - ux * sin);

        gc.setFill(color);
        gc.fillPolygon(new double[]{x2, lx, rx}, new double[]{y2, ly, ry}, 3);
    }

    private double[] project(double x, double y, double z, double cx, double cy) {
        if (!is3DGrid) {
            return new double[]{cx + x * scale, cy - y * scale};
        }
        double cosYaw = Math.cos(yaw);
        double sinYaw = Math.sin(yaw);
        double cosPitch = Math.cos(pitch);
        double sinPitch = Math.sin(pitch);

        double rx = x * cosYaw - y * sinYaw;
        double ry = x * sinYaw + y * cosYaw;
        double rz = z;

        double screenX = cx + rx * scale;
        double screenY = cy - (rz * cosPitch - ry * sinPitch) * scale;
        return new double[]{screenX, screenY};
    }

    private void updateGridInfoLabel() {
        if (gridInfoLabel == null) return;
        String mode = is3DGrid ? "3D" : "2D";
        String dragHint = (panMode || !is3DGrid) ? "Pan" : "Orbit";
        gridInfoLabel.setText(mode + " • Drag to " + dragHint + " • Scroll to Zoom");
    }

    // ------------------------------------------------------------------
    // Coordinate & Vector Conversion Helpers
    // ------------------------------------------------------------------

    private CoordinateSystem parseSystem(String name) {
        if (name == null) return CoordinateSystem.CARTESIAN;
        return switch (name.trim().toLowerCase()) {
            case "cylindrical" -> CoordinateSystem.CYLINDRICAL;
            case "spherical" -> CoordinateSystem.SPHERICAL;
            default -> CoordinateSystem.CARTESIAN;
        };
    }

    private String systemAxisHint(CoordinateSystem sys) {
        return switch (sys) {
            case CYLINDRICAL -> "ρ, φ°, z";
            case SPHERICAL -> "r, θ°, φ°";
            default -> "x, y, z";
        };
    }

    private String[] axisPrompts(CoordinateSystem sys) {
        return switch (sys) {
            case CYLINDRICAL -> new String[]{"ρ", "φ (deg)", "z"};
            case SPHERICAL -> new String[]{"r", "θ (deg)", "φ (deg)"};
            default -> new String[]{"x", "y", "z"};
        };
    }

    private String vectorAxisHint(CoordinateSystem sys) {
        return switch (sys) {
            case CYLINDRICAL -> "Aρ, Aφ, Az";
            case SPHERICAL -> "Ar, Aθ, Aφ";
            default -> "Ax, Ay, Az";
        };
    }

    private String[] vectorPrompts(CoordinateSystem sys) {
        return switch (sys) {
            case CYLINDRICAL -> new String[]{"Aρ", "Aφ", "Az"};
            case SPHERICAL -> new String[]{"Ar", "Aθ", "Aφ"};
            default -> new String[]{"Ax", "Ay", "Az"};
        };
    }

    private double[] toCartesianVector(double[] vec, double[] cartPoint, CoordinateSystem from) {
        return switch (from) {
            case CYLINDRICAL -> VectorLogic.CylindricalToCartesian.calculate(vec, cartPoint);
            case SPHERICAL -> VectorLogic.SphericalToCartesian.calculate(vec, cartPoint);
            default -> vec.clone();
        };
    }

    private double[] fromCartesianVector(double[] cartVec, double[] cartPoint, CoordinateSystem to) {
        return switch (to) {
            case CYLINDRICAL -> VectorLogic.CartesianToCylindrical.calculate(cartVec, cartPoint);
            case SPHERICAL -> VectorLogic.CartesianToSpherical.calculate(cartVec, cartPoint);
            default -> cartVec.clone();
        };
    }

    private boolean needsPointP() {
        return parseSystem(fromSystemCombo.getValue()) != CoordinateSystem.CARTESIAN
                || parseSystem(toSystemCombo.getValue()) != CoordinateSystem.CARTESIAN;
    }

    // Cartesian positions of the points where the vector components are defined
    private double[] basisPoint() {
        return pointAt(p1Field, p2Field, p3Field, pSystemCombo, "Point P");
    }

    private double[] pointQ() {
        return pointAt(q1Field, q2Field, q3Field, qSystemCombo, "Point Q");
    }

    private double[] pointR() {
        return pointAt(r1Field, r2Field, r3Field, rSystemCombo, "Point R");
    }

    private double[] pointAt(TextField f1, TextField f2, TextField f3, ComboBox<String> system, String label) {
        if (!needsPointP() && !hasAnyInput(f1, f2, f3)) return new double[]{0, 0, 0};
        return PointLogic.toCartesian(readThree(f1, f2, f3, label), parseSystem(system.getValue()));
    }

    private double[] readVector(TextField f1, TextField f2, TextField f3, double[] p, String label) {
        return toCartesianVector(readThree(f1, f2, f3, label), p, parseSystem(fromSystemCombo.getValue()));
    }

    private String vectorText(String name, double[] cartVec, double[] p) {
        CoordinateSystem to = parseSystem(toSystemCombo.getValue());
        if (to == CoordinateSystem.CARTESIAN) return name + " = " + formatVec(cartVec);
        return name + " (" + toSystemCombo.getValue()
                + (currentTab == TabMode.TWO_VECTOR_OPS ? " at P" : "") + ") = " + formatVec(fromCartesianVector(cartVec, p, to))
                + "\nCartesian: " + formatVec(cartVec);
    }

    // vectors written at P, re-expressed in the "To" system, above the operation result
    private void showConvertedVectors() {
        boolean vectorTab = currentTab == TabMode.SINGLE_VECTOR_OPS || currentTab == TabMode.TWO_VECTOR_OPS;
        if (!vectorTab || "Position Vector".equals(operationComboBox.getValue()) || !needsPointP()) return;

        double[] p = basisPoint();
        CoordinateSystem to = parseSystem(toSystemCombo.getValue());
        StringBuilder text = new StringBuilder();
        text.append("A at P (").append(toSystemCombo.getValue()).append(") = ")
                .append(formatVec(fromCartesianVector(readVector(a1Field, a2Field, a3Field, p, "Vector A"), p, to)))
                .append('\n');
        if (currentTab == TabMode.TWO_VECTOR_OPS) {
            text.append("B at Q = ")
                    .append(formatVec(fromCartesianVector(readVector(b1Field, b2Field, b3Field, pointQ(), "Vector B"), pointQ(), to)))
                    .append('\n');
            if (inputCBox.isVisible()) {
                text.append("C at R = ")
                        .append(formatVec(fromCartesianVector(readVector(c1Field, c2Field, c3Field, pointR(), "Vector C"), pointR(), to)))
                        .append('\n');
            }
        }
        outputLabel.setText(text + outputLabel.getText());
    }

    private void showPositionVector() {
        CoordinateSystem from = parseSystem(fromSystemCombo.getValue());
        double[] a = PointLogic.toCartesian(readThree(a1Field, a2Field, a3Field, "Point A"), from);
        double[] head = a;
        double[] r;
        if (hasAnyInput(b1Field, b2Field, b3Field)) {
            head = PointLogic.toCartesian(readThree(b1Field, b2Field, b3Field, "Point B"), from);
            r = VectorLogic.PositionVector.calculate(a, head);
        } else {
            r = VectorLogic.PositionVector.calculate(a);
        }
        setStatusMessage(vectorText("r", r, head), false);
    }

    // ------------------------------------------------------------------
    // UI Input & Formatting Helpers
    // ------------------------------------------------------------------

    private void setBoxVisible(VBox box, boolean visible) {
        if (box != null) {
            box.setVisible(visible);
            box.setManaged(visible);
        }
    }

    private void setPrompts(TextField f1, TextField f2, TextField f3, String p1, String p2, String p3) {
        if (f1 != null) f1.setPromptText(p1);
        if (f2 != null) f2.setPromptText(p2);
        if (f3 != null) f3.setPromptText(p3);
    }

    private void setPromptsFromArray(TextField f1, TextField f2, TextField f3, String[] prompts) {
        if (prompts != null && prompts.length >= 3) {
            setPrompts(f1, f2, f3, prompts[0], prompts[1], prompts[2]);
        }
    }

    private void setFields(TextField f1, TextField f2, TextField f3, double v1, double v2, double v3) {
        if (f1 != null) f1.setText(String.valueOf(v1));
        if (f2 != null) f2.setText(String.valueOf(v2));
        if (f3 != null) f3.setText(String.valueOf(v3));
    }

    private void clearThreeFields(TextField f1, TextField f2, TextField f3) {
        if (f1 != null) f1.clear();
        if (f2 != null) f2.clear();
        if (f3 != null) f3.clear();
    }

    private boolean hasAnyInput(TextField f1, TextField f2, TextField f3) {
        return (f1 != null && !f1.getText().trim().isEmpty())
                || (f2 != null && !f2.getText().trim().isEmpty())
                || (f3 != null && !f3.getText().trim().isEmpty());
    }

    private double[] readThree(TextField f1, TextField f2, TextField f3, String label) {
        double v1 = parseField(f1, label + " (1st component)");
        double v2 = parseField(f2, label + " (2nd component)");
        double v3 = parseField(f3, label + " (3rd component)");
        return new double[]{v1, v2, v3};
    }

    private double readScalar(TextField field) {
        return parseField(field, "Scalar k");
    }

    private double parseField(TextField field, String name) {
        if (field == null || field.getText() == null || field.getText().trim().isEmpty()) {
            throw new IllegalArgumentException(name + " is required.");
        }
        try {
            return Double.parseDouble(field.getText().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid number in " + name + ".");
        }
    }

    private String formatVec(double[] v) {
        if (v == null || v.length < 3) return "()";
        return String.format("(%.4f, %.4f, %.4f)", v[0], v[1], v[2]);
    }

    private void setStatusMessage(String msg, boolean isError) {
        if (outputLabel == null) return;
        outputLabel.setText(msg);
        outputLabel.getStyleClass().remove("error-text");
        if (isError && !outputLabel.getStyleClass().contains("error-text")) {
            outputLabel.getStyleClass().add("error-text");
        }
    }
}