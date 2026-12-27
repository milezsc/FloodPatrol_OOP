package com.floodpatrol.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class HowToPlayView extends StackPane {
    public HowToPlayView(SoundManager soundManager, Runnable onBack) {
        setStyle("-fx-background-color: #101C26;");
        setPadding(new Insets(24));

        VBox card = new VBox(16);
        card.setMaxWidth(820);
        card.setMaxHeight(660);
        card.setPadding(new Insets(26));
        card.setStyle(
                "-fx-background-color: #1A2B38;"
                        + "-fx-background-radius: 14;"
                        + "-fx-border-color: #FFD166;"
                        + "-fx-border-width: 2;"
                        + "-fx-border-radius: 14;"
        );

        HBox headerRow = new HBox(12);
        headerRow.setAlignment(Pos.CENTER_LEFT);
        Label badge = new Label("FIELD MANUAL");
        badge.setStyle(
                "-fx-background-color: #FFD166; -fx-text-fill: #101C26; -fx-font-weight: bold;"
                        + "-fx-font-size: 11px; -fx-padding: 4 10 4 10; -fx-background-radius: 6;"
        );
        Label title = new Label("HOW TO PLAY - FLOODPATROL");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #FFD166;");
        headerRow.getChildren().addAll(badge, title);

        Label subtitle = new Label("Master turn-based rescue routing across flooded barangay streets and river channels.");
        subtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #A8DADC;");

        VBox bodyContent = new VBox(14);
        bodyContent.setPadding(new Insets(4, 6, 4, 2));

        bodyContent.getChildren().addAll(
                buildStepSection(),
                buildEquipmentAndControlsRow(),
                buildDangerAndScoringCard()
        );

        ScrollPane scrollPane = new ScrollPane(bodyContent);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-border-color: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        HBox footer = new HBox(12);
        footer.setAlignment(Pos.CENTER_RIGHT);

        Label tipNote = new Label("Tip: Pair 2 nearby rooftop victims per boat run to minimize round-trip turns.");
        tipNote.setStyle("-fx-font-size: 12px; -fx-text-fill: #8ECAE6; -fx-font-style: italic;");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button backBtn = new Button("Got It - Back to Menu");
        backBtn.setStyle(
                "-fx-background-color: #06D6A0; -fx-text-fill: #101C26; -fx-font-size: 14px;"
                        + "-fx-font-weight: bold; -fx-padding: 10 22 10 22; -fx-background-radius: 8;"
        );
        backBtn.setOnAction(e -> {
            soundManager.playButtonClick();
            onBack.run();
        });

        footer.getChildren().addAll(tipNote, spacer, backBtn);
        card.getChildren().addAll(headerRow, subtitle, scrollPane, footer);
        getChildren().add(card);
    }

    private VBox buildStepSection() {
        VBox box = new VBox(8);
        box.setPadding(new Insets(14));
        box.setStyle(
                "-fx-background-color: #12202B; -fx-background-radius: 10;"
                        + "-fx-border-color: #2E4A62; -fx-border-width: 1; -fx-border-radius: 10;"
        );

        Label heading = new Label("MISSION WORKFLOW (4 CORE STEPS)");
        heading.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #4CC9F0;");
        box.getChildren().add(heading);

        String[][] steps = {
                {"1", "#FFD166", "Board the Moored Rescue Boat",
                        "Officer Cruz (R1) starts inside dry EVAC SAFE. Step onto the Rescue Boat moored right outside to take the helm (capacity: 2 victims)."},
                {"2", "#4CC9F0", "Navigate Flooded Streets & Rivers",
                        "Click any highlighted adjacent tile or use WASD / Arrow Keys. Stay on cobblestone streets, riverbanks, and water channels—grass yards are impassable."},
                {"3", "#06D6A0", "Extract Rooftop Victims with the Ladder",
                        "Pull alongside any house tile marked ROOF! and click the victim directly (or press L) to bring them aboard your boat (costs 1 turn)."},
                {"4", "#F77F00", "Dock at EVAC SAFE to Unload",
                        "Once you have 1 or 2 victims aboard, steer back into any EVAC SAFE tile to moor the boat, unload all passengers, and score rescue points."}
        };

        for (String[] step : steps) {
            HBox row = new HBox(12);
            row.setAlignment(Pos.TOP_LEFT);

            Label numBadge = new Label(step[0]);
            numBadge.setMinSize(26, 26);
            numBadge.setMaxSize(26, 26);
            numBadge.setAlignment(Pos.CENTER);
            numBadge.setStyle(
                    "-fx-background-color: " + step[1] + "; -fx-text-fill: #101C26;"
                            + "-fx-font-weight: bold; -fx-font-size: 13px; -fx-background-radius: 13;"
            );

            VBox textCol = new VBox(2);
            Label stepTitle = new Label(step[2]);
            stepTitle.setStyle("-fx-font-size: 13.5px; -fx-font-weight: bold; -fx-text-fill: #F1FAEE;");
            Label stepDesc = new Label(step[3]);
            stepDesc.setWrapText(true);
            stepDesc.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #CBD5E1;");

            textCol.getChildren().addAll(stepTitle, stepDesc);
            row.getChildren().addAll(numBadge, textCol);
            box.getChildren().add(row);
        }
        return box;
    }

    private HBox buildEquipmentAndControlsRow() {
        HBox row = new HBox(12);

        VBox gearCard = new VBox(8);
        gearCard.setPadding(new Insets(14));
        gearCard.setStyle(
                "-fx-background-color: #12202B; -fx-background-radius: 10;"
                        + "-fx-border-color: #2E4A62; -fx-border-width: 1; -fx-border-radius: 10;"
        );
        HBox.setHgrow(gearCard, Priority.ALWAYS);

        Label gearTitle = new Label("FIELD EQUIPMENT");
        gearTitle.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #06D6A0;");
        gearCard.getChildren().addAll(
                gearTitle,
                bulletItem("Rescue Ladder (Reusable):", "Extracts a stranded victim from an adjacent house roof."),
                bulletItem("Clearing Tools:", "Removes fallen trees and rubble blocking narrow streets."),
                bulletItem("Rescue Rope:", "Secures damaged river bridges so you can cross.")
        );

        VBox controlsCard = new VBox(8);
        controlsCard.setPadding(new Insets(14));
        controlsCard.setMinWidth(275);
        controlsCard.setStyle(
                "-fx-background-color: #12202B; -fx-background-radius: 10;"
                        + "-fx-border-color: #2E4A62; -fx-border-width: 1; -fx-border-radius: 10;"
        );

        Label ctrlTitle = new Label("CONTROLS & SHORTCUTS");
        ctrlTitle.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #FFD166;");
        controlsCard.getChildren().addAll(
                ctrlTitle,
                keyRow("W A S D / Arrows", "Move / Pilot Boat"),
                keyRow("Click Victim / L", "Use Rescue Ladder"),
                keyRow("ESC", "Cancel Active Tool"),
                keyRow("SPACE", "Wait / End Turn")
        );

        row.getChildren().addAll(gearCard, controlsCard);
        return row;
    }

    private VBox buildDangerAndScoringCard() {
        VBox box = new VBox(6);
        box.setPadding(new Insets(14));
        box.setStyle(
                "-fx-background-color: #12202B; -fx-background-radius: 10;"
                        + "-fx-border-color: #2E4A62; -fx-border-width: 1; -fx-border-radius: 10;"
        );

        Label heading = new Label("WIN / LOSS CONDITIONS & SCORING");
        heading.setStyle("-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #F77F00;");

        Label rules = new Label(
                "• Victory: Evacuate every rooftop resident to EVAC SAFE before the Turn Limit expires or Danger reaches 100%.\n"
                        + "• Flash Surges: Orange warning highlights indicate streets about to surge with deeper runoff.\n"
                        + "• Score Bonus: Earn rescue points per resident, +50 pts for clearing key obstacles, and +10 pts per unused supply unit."
        );
        rules.setWrapText(true);
        rules.setStyle("-fx-font-size: 12.5px; -fx-text-fill: #E0FBFC;");

        box.getChildren().addAll(heading, rules);
        return box;
    }

    private VBox bulletItem(String title, String desc) {
        VBox item = new VBox(1);
        Label t = new Label("• " + title);
        t.setStyle("-fx-font-size: 12.5px; -fx-font-weight: bold; -fx-text-fill: #F1FAEE;");
        Label d = new Label("  " + desc);
        d.setWrapText(true);
        d.setStyle("-fx-font-size: 12px; -fx-text-fill: #CBD5E1;");
        item.getChildren().addAll(t, d);
        return item;
    }

    private HBox keyRow(String keyText, String actionText) {
        HBox row = new HBox(8);
        row.setAlignment(Pos.CENTER_LEFT);

        Label k = new Label(keyText);
        k.setStyle(
                "-fx-background-color: #264653; -fx-text-fill: #FFD166; -fx-font-family: Monospace;"
                        + "-fx-font-weight: bold; -fx-font-size: 11px; -fx-padding: 3 7 3 7; -fx-background-radius: 4;"
        );

        Label a = new Label(actionText);
        a.setStyle("-fx-font-size: 12px; -fx-text-fill: #E0FBFC;");

        row.getChildren().addAll(k, a);
        return row;
    }
}
