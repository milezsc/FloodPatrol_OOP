package com.floodpatrol.ui;

import com.floodpatrol.game.GameController;
import com.floodpatrol.model.Inventory;
import com.floodpatrol.model.RescueEquipment;
import com.floodpatrol.model.Rescuer;
import com.floodpatrol.model.Resident;
import javafx.geometry.Insets;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.layout.VBox;

import java.util.function.Consumer;

public class EquipmentPanel extends ScrollPane {
    private final GameController controller;
    private final Consumer<String> onSelectEquipment;
    private final PixelArtRenderer previewRenderer;
    private final Label objectiveLabel;
    private final Label rescuerLabel;
    private final Canvas boatPreviewCanvas;
    private final Label boatDetailsLabel;
    private final VBox equipmentListBox;
    private final Label messageLogLabel;

    public EquipmentPanel(
            GameController controller,
            Consumer<String> onSelectEquipment
    ) {
        this.controller = controller;
        this.onSelectEquipment = onSelectEquipment;
        this.previewRenderer = new PixelArtRenderer();

        VBox content = new VBox(8);
        content.setPadding(new Insets(10));
        content.setStyle("-fx-background-color: #1A2B38;");

        setContent(content);
        setFitToWidth(true);
        setPrefWidth(310);
        setMinWidth(290);
        setHbarPolicy(ScrollBarPolicy.NEVER);
        setStyle("-fx-background: #1A2B38; -fx-background-color: #1A2B38; -fx-border-color: #2E4A62; -fx-border-width: 0 0 0 2;");

        Label objTitle = sectionTitle("MISSION OBJECTIVE");
        objectiveLabel = new Label();
        objectiveLabel.setWrapText(true);
        objectiveLabel.setStyle("-fx-text-fill: #E0FBFC; -fx-font-size: 11.5px;");

        Label rescuerTitle = sectionTitle("RESCUER STATUS");
        rescuerLabel = new Label();
        rescuerLabel.setWrapText(true);
        rescuerLabel.setStyle("-fx-text-fill: #FFD166; -fx-font-size: 11.5px;");

        Label boatTitle = sectionTitle("RESCUE BOAT STATUS");
        VBox boatCard = new VBox(6);
        boatCard.setPadding(new Insets(7));
        boatCard.setStyle(
                "-fx-background-color: #102230; -fx-background-radius: 7;"
                        + "-fx-border-color: #F77F00; -fx-border-width: 1.5; -fx-border-radius: 7;"
        );

        boatPreviewCanvas = new Canvas(270, 48);
        boatDetailsLabel = new Label();
        boatDetailsLabel.setWrapText(true);
        boatDetailsLabel.setStyle("-fx-text-fill: #E0FBFC; -fx-font-size: 11px;");

        boatCard.getChildren().addAll(boatPreviewCanvas, boatDetailsLabel);

        Label equipTitle = sectionTitle("RESCUE EQUIPMENT");
        equipmentListBox = new VBox(5);

        Label logTitle = sectionTitle("DISPATCH LOG");
        messageLogLabel = new Label();
        messageLogLabel.setWrapText(true);
        messageLogLabel.setStyle(
                "-fx-text-fill: #F8F9FA; -fx-font-size: 11.5px; -fx-background-color: #12202B;"
                        + "-fx-padding: 8; -fx-background-radius: 6;"
        );

        content.getChildren().addAll(
                objTitle, objectiveLabel,
                new Separator(),
                rescuerTitle, rescuerLabel,
                new Separator(),
                boatTitle, boatCard,
                new Separator(),
                equipTitle, equipmentListBox,
                new Separator(),
                logTitle, messageLogLabel
        );
        refresh(null);
    }

    private Label sectionTitle(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-text-fill: #8ECAE6; -fx-font-weight: bold; -fx-font-size: 11px;");
        return l;
    }

    public void refresh(String pendingToolId) {
        objectiveLabel.setText(controller.getCurrentLevel().getObjectiveDescription());

        Rescuer active = controller.getActiveRescuer();
        StringBuilder rInfo = new StringBuilder();
        rInfo.append(active.getId()).append(" - ").append(active.getName())
                .append("\nPos: ").append(active.getPosition())
                .append(" | ").append(active.isInBoat() ? "Piloting Rescue Boat (Cap 2)" : "On Foot (Cap 1)");
        if (active.getEscortedCount() > 0) {
            rInfo.append("\nAboard: ");
            for (Resident res : active.getEscortedResidents()) {
                rInfo.append(res.getName()).append(" ");
            }
        }
        rescuerLabel.setText(rInfo.toString());

        Inventory inv = controller.getInventory();
        previewRenderer.renderBoatPreview(boatPreviewCanvas.getGraphicsContext2D(), active, 0);

        if (active.isInBoat()) {
            StringBuilder passengers = new StringBuilder();
            if (active.getEscortedCount() == 0) {
                passengers.append("None (2 seats open)");
            } else {
                for (Resident res : active.getEscortedResidents()) {
                    if (!passengers.isEmpty()) {
                        passengers.append(", ");
                    }
                    passengers.append(res.getName());
                }
            }
            boatDetailsLabel.setText("Passengers: " + passengers + "\nStep into EVAC SAFE to dock and unload.");
        } else {
            boatDetailsLabel.setText("Step onto the moored Rescue Boat outside EVAC SAFE to board.");
        }

        equipmentListBox.getChildren().clear();
        for (RescueEquipment eq : inv.getAllEquipment().values()) {
            if ("BOAT".equals(eq.getId())) {
                continue;
            }
            int qty = inv.getQuantity(eq.getId());
            boolean permanent = eq.isPermanent();
            boolean selected = eq.getId().equals(pendingToolId);
            String label = permanent
                    ? eq.getDisplayName() + " (Reusable)"
                    : eq.getDisplayName() + " (" + qty + ") [" + eq.getMaterialCost() + "m]";
            Button btn = new Button(label);
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setDisable(!permanent && qty <= 0);
            btn.setStyle(
                    selected
                            ? "-fx-background-color: #06D6A0; -fx-text-fill: #102027; -fx-font-weight: bold; -fx-font-size: 11.5px; -fx-padding: 6;"
                            : "-fx-background-color: #263E52; -fx-text-fill: #FFFFFF; -fx-font-size: 11.5px; -fx-padding: 6;"
            );
            btn.setOnAction(e -> onSelectEquipment.accept(eq.getId()));
            equipmentListBox.getChildren().add(btn);
        }

        messageLogLabel.setText(controller.getStatusMessage());
    }
}
