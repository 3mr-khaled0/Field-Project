package com.example.fieldproject;

import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class MainController {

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

    private boolean railExpanded = false;
    private boolean darkTheme = false;

    @FXML
    public void initialize() {
        fromSystemCombo.getItems().setAll("Cartesian", "Cylindrical", "Spherical");
        toSystemCombo.getItems().setAll("Cartesian", "Cylindrical", "Spherical");
        fromSystemCombo.getSelectionModel().selectFirst();
        toSystemCombo.getSelectionModel().select(1);
        onGoHome();
    }

    @FXML
    private void onGoHome() {
        subtitleLabel.setText("Main Screen");
        homeView.setVisible(true);
        homeView.setManaged(true);
        workspaceView.setVisible(false);
        workspaceView.setManaged(false);
        leftRail.setVisible(false);
        leftRail.setManaged(false);
        dimControlsBox.setVisible(false);
        dimControlsBox.setManaged(false);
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

    private void openTab(String title, boolean showSystems, String... ops) {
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
        operationComboBox.getItems().setAll(ops);
        operationComboBox.getSelectionModel().selectFirst();
    }

    @FXML
    private void onTabPointConversions() {
        openTab("1. Point Conversions", true, "Convert Point Coordinates");
    }

    @FXML
    private void onTabPointOperations() {
        openTab("2. Point Operations", false,
                "Add Points", "Subtract Points", "Multiply Point by Scalar", "Distance Between Two Points");
    }

    @FXML
    private void onTabSingleVectorOps() {
        openTab("3. Op on Single Vectors", false,
                "Magnitude", "Unit Vector", "Position Vector", "Multiply Vector by Scalar", "Direction Cosines");
    }

    @FXML
    private void onTabDoubleVectorOps() {
        openTab("4. Op on Double Vectors", false,
                "Add Vectors", "Subtract Vectors", "Dot Product", "Cross Product",
                "Angle Between Vectors", "Check Parallel", "Check Perpendicular",
                "Scalar Projection", "Vector Projection", "Parallelogram Area",
                "Triangle Area", "Unit Normal", "Scalar Triple Product",
                "Vector Triple Product", "Volume", "Check Coplanar");
    }

    @FXML
    private void onTabVectorConversion() {
        openTab("5. Vector Conversion", true, "Convert Vector Coordinates");
    }

    @FXML private void onSelect2D() {}
    @FXML private void onSelect3D() {}
    @FXML private void onOperationSelect() {}
    @FXML private void onSystemSelect() {}
    @FXML private void onFillSample() {}
    @FXML private void onClearA() {}
    @FXML private void onClearB() {}
    @FXML private void onClearC() {}
    @FXML private void onSwapAB() {}
    @FXML private void onRunOperation() {}
    @FXML private void onPlotGrid() {}
    @FXML private void onClearFields() {}
    @FXML private void onCopyOutput() {}
    @FXML private void onSelectOrbitMode() {}
    @FXML private void onSelectPanMode() {}
    @FXML private void onToggleAxes() {}
    @FXML private void onToggleGridLines() {}
    @FXML private void onToggleLabels() {}
    @FXML private void onZoomIn() {}
    @FXML private void onZoomOut() {}
    @FXML private void onClearGrid() {}
    @FXML private void onResetGrid() {}
    @FXML private void onGridPress(MouseEvent event) {}
    @FXML private void onGridDrag(MouseEvent event) {}
    @FXML private void onGridRelease(MouseEvent event) {}
    @FXML private void onGridScroll(ScrollEvent event) {}
}