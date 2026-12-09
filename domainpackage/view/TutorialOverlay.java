package domainpackage.view;

import javafx.application.Platform;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.geometry.Point2D;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Effect;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class TutorialOverlay extends Pane {
    public record Step(String title, String description, Supplier<Node> target,
                       Runnable beforeShow) { }

    private final Label pageLabel = new Label();
    private final Label titleLabel = new Label();
    private final Label descriptionLabel = new Label();
    private final Button previousButton = new Button("Previous");
    private final Button nextButton = new Button("Next");
    private final Button skipButton = new Button("Close");
    private final Line pointer = new Line();
    private final Polygon arrowHead = new Polygon();
    private final VBox card = new VBox(10);
    private List<Step> steps = List.of();
    private int currentStep;
    private Node highlightedTarget;
    private Effect originalTargetEffect;
    private Consumer<Boolean> visibilityAction = visible -> { };

    public TutorialOverlay() {
        setPickOnBounds(false);
        setVisible(false);
        setFocusTraversable(false);

        pageLabel.getStyleClass().add("tutorial-page");
        titleLabel.getStyleClass().add("tutorial-title");
        titleLabel.setWrapText(true);
        descriptionLabel.getStyleClass().add("tutorial-description");
        descriptionLabel.setWrapText(true);

        previousButton.getStyleClass().add("tutorial-action");
        nextButton.getStyleClass().add("tutorial-action");
        skipButton.getStyleClass().add("tutorial-action");
        previousButton.setOnAction(event -> showStep(currentStep - 1));
        nextButton.setOnAction(event -> {
            if (currentStep == steps.size() - 1) {
                dismiss();
            } else {
                showStep(currentStep + 1);
            }
        });
        skipButton.setOnAction(event -> dismiss());

        HBox actions = new HBox(8, previousButton, skipButton, nextButton);
        actions.setAlignment(Pos.CENTER_RIGHT);
        card.getStyleClass().add("tutorial-card");
        card.setMaxWidth(420);
        card.getChildren().addAll(pageLabel, titleLabel, descriptionLabel, actions);

        pointer.setStroke(Color.GOLD);
        pointer.setStrokeWidth(3);
        pointer.setMouseTransparent(true);
        arrowHead.setFill(Color.GOLD);
        arrowHead.setStroke(Color.rgb(38, 50, 56));
        arrowHead.setMouseTransparent(true);
        card.setMouseTransparent(false);
        getChildren().addAll(pointer, arrowHead, card);
    }

    public void setSteps(List<Step> steps) {
        this.steps = List.copyOf(steps);
    }

    public void setVisibilityAction(Consumer<Boolean> action) {
        visibilityAction = action == null ? visible -> { } : action;
    }

    public boolean isShowing() {
        return isVisible();
    }

    public void showTutorial() {
        if (steps.isEmpty()) {
            return;
        }
        restoreTarget();
        currentStep = 0;
        setTutorialVisible(true);
        showCurrentStep();
    }

    public void dismiss() {
        if (!isVisible()) {
            return;
        }
        restoreTarget();
        pointer.setVisible(false);
        arrowHead.setVisible(false);
        setTutorialVisible(false);
    }

    @Override
    protected void layoutChildren() {
        double width = Math.min(420, Math.max(280, getWidth() - 32));
        card.setPrefWidth(width);
        card.applyCss();
        card.autosize();
        double height = card.prefHeight(width);
        card.resize(width, height);
        card.relocate(Math.max(16, getWidth() - width - 24), 16);
        updatePointer();
    }

    private void showStep(int stepIndex) {
        if (stepIndex < 0 || stepIndex >= steps.size()) {
            return;
        }
        restoreTarget();
        currentStep = stepIndex;
        showCurrentStep();
    }

    private void showCurrentStep() {
        Step step = steps.get(currentStep);
        if (step.beforeShow() != null) {
            step.beforeShow().run();
        }
        pageLabel.setText("LESSON " + (currentStep + 1) + " OF " + steps.size());
        titleLabel.setText(step.title());
        descriptionLabel.setText(step.description());
        previousButton.setDisable(currentStep == 0);
        nextButton.setText(currentStep == steps.size() - 1 ? "Finish" : "Next");
        highlightedTarget = step.target() == null ? null : step.target().get();
        if (highlightedTarget != null) {
            originalTargetEffect = highlightedTarget.getEffect();
            DropShadow highlight = new DropShadow(26, Color.GOLD);
            highlight.setSpread(0.35);
            highlightedTarget.setEffect(highlight);
        }
        requestLayout();
        Platform.runLater(this::updatePointer);
    }

    private void setTutorialVisible(boolean visible) {
        if (isVisible() != visible) {
            setVisible(visible);
            visibilityAction.accept(visible);
        }
    }

    private void restoreTarget() {
        if (highlightedTarget != null) {
            highlightedTarget.setEffect(originalTargetEffect);
            highlightedTarget = null;
            originalTargetEffect = null;
        }
    }

    private void updatePointer() {
        if (!isVisible() || highlightedTarget == null || highlightedTarget.getScene() == null
                || !highlightedTarget.isVisible()) {
            pointer.setVisible(false);
            arrowHead.setVisible(false);
            return;
        }

        Bounds targetBounds = highlightedTarget.localToScene(highlightedTarget.getBoundsInLocal());
        Point2D targetPoint = sceneToLocal(targetBounds.getCenterX(), targetBounds.getCenterY());
        double targetX = targetPoint.getX();
        double targetY = targetPoint.getY();
        double cardX = card.getLayoutX();
        double cardY = card.getLayoutY();
        double endX = clamp(targetX, cardX, cardX + card.getWidth());
        double endY = clamp(targetY, cardY, cardY + card.getHeight());
        if (targetX >= cardX && targetX <= cardX + card.getWidth()
                && targetY >= cardY && targetY <= cardY + card.getHeight()) {
            endY = cardY + card.getHeight();
        }

        pointer.setStartX(targetX);
        pointer.setStartY(targetY);
        pointer.setEndX(endX);
        pointer.setEndY(endY);
        pointer.setVisible(true);

        double dx = endX - targetX;
        double dy = endY - targetY;
        double length = Math.hypot(dx, dy);
        if (length == 0) {
            arrowHead.setVisible(false);
            return;
        }
        double unitX = dx / length;
        double unitY = dy / length;
        double baseX = targetX + unitX * 14;
        double baseY = targetY + unitY * 14;
        double perpendicularX = -unitY * 6;
        double perpendicularY = unitX * 6;
        arrowHead.getPoints().setAll(targetX, targetY,
                baseX + perpendicularX, baseY + perpendicularY,
                baseX - perpendicularX, baseY - perpendicularY);
        arrowHead.setVisible(true);
    }

    private double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }
}