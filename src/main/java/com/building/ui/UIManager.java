package com.building.ui;

import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.util.ArrayList;
import java.util.List;

import com.building.input.InputDispatcher;
import com.building.input.InputListener;
import com.building.ui.container.UIContainer;
import com.building.ui.input.UIFocusable;
import com.building.ui.input.UIInteractable;
import com.building.input.InputEvent;

public class UIManager implements InputListener {
    private record HitResult(UIElement element, double absoluteX, double absoluteY){};
    
    @SuppressWarnings("unused")
    private final InputDispatcher inputDispatcher;

    private final List<UIElement> rootElements = new ArrayList<>();

    private UIFocusable focusedElement;

    private HitResult hoveredElement;
    private HitResult pressedElement;

    public UIManager(InputDispatcher inputDispatcher) {
        this.inputDispatcher = inputDispatcher;
        inputDispatcher.subscribe(this, InputEvent.Type.MOUSE_MOVED, this::handleMouseMoved);
        inputDispatcher.subscribe(this, InputEvent.Type.MOUSE_1_PRESSED, this::handleMouseOnePressed);
        inputDispatcher.subscribe(this, InputEvent.Type.MOUSE_1_RELEASED, this::handleMouseOneReleased);
        inputDispatcher.subscribe(this, InputEvent.Type.MOUSE_2_PRESSED, this::handleMouseTwoPressed);
        inputDispatcher.subscribe(this, InputEvent.Type.MOUSE_2_RELEASED, this::handleMouseTwoReleased);
        inputDispatcher.subscribe(this, InputEvent.Type.MOUSE_3_PRESSED, this::handleMouseThreePressed);
        inputDispatcher.subscribe(this, InputEvent.Type.MOUSE_3_RELEASED, this::handleMouseThreeReleased);
        inputDispatcher.subscribe(this, InputEvent.Type.KEY_PRESSED, this::handleKeyPressed);
        inputDispatcher.subscribe(this, InputEvent.Type.KEY_RELEASED, this::handleKeyReleased);
        inputDispatcher.subscribe(this, InputEvent.Type.KEY_TYPED, this::handleKeyTyped);
    }

    public void add(UIElement element) {
        rootElements.add(element);
    }

    public void remove(UIElement element) {
        rootElements.remove(element);

        if (hoveredElement != null && hoveredElement.element() == element) {
            hoveredElement = null;
        }

        if (pressedElement != null && pressedElement.element() == element) {
            pressedElement = null;
        }
    }

    public void bringToFront(UIElement element) {
        if (rootElements.remove(element)) {
            rootElements.add(element);
        }
    }

    public List<UIElement> getRootElements() {
        return rootElements;
    }

    public void update(double deltaTime) {
        for (UIElement element : rootElements) {
            updateElement(element, deltaTime);
        }
    }

    private void updateElement(UIElement element, double deltaTime) {
        if (!element.isEnabled()) {
            return;
        }
        element.update(deltaTime);
        if (element instanceof UIContainer container) {
            for (UIElement child : container.getChildren()) {
                updateElement(child, deltaTime);
            }
            container.arrange();
        }
    }

    private void handleMouseMoved(InputEvent event) {
        Point2D position = getEventPosition(event);
        HitResult hit = findElementAt(position);

        updateHoveredElement(hit, position);

        if (pressedElement != null &&
            pressedElement.element() instanceof UIInteractable interactable) {

            HitResult currentPosition = findElementPosition(pressedElement.element());

            if (currentPosition != null) {
                interactable.onPointerMove(
                    toLocalPosition(position, currentPosition)
                );
            }
        }
    }

    private void handleMousePressed(InputEvent event, int button) {
        Point2D position = getEventPosition(event);
        HitResult hit = findElementAt(position);

        updateHoveredElement(hit, position);

        pressedElement = hit;

        if (hit != null && hit.element() instanceof UIInteractable interactable) {
            switch (button) {
                case 1 -> {interactable.onMouse1Pressed(toLocalPosition(position, pressedElement));}
                case 2 -> {interactable.onMouse2Pressed(toLocalPosition(position, pressedElement));}
                case 3 -> {interactable.onMouse3Pressed(toLocalPosition(position, pressedElement));}
            }
        } else {
            setFocusedElement(null);
        }
    }

    private void handleMouseReleased(InputEvent event, int button) {
        Point2D position = getEventPosition(event);
        HitResult hit = findElementAt(position);

        if (pressedElement != null && pressedElement.element() instanceof UIInteractable interactable) {
            Point2D localPosition = toLocalPosition(position, pressedElement);

            switch (button) {
                case 1 -> interactable.onMouse1Released(localPosition);
                case 2 -> interactable.onMouse2Released(localPosition);
                case 3 -> interactable.onMouse3Released(localPosition);
            }

            if (hit != null && hit.element() == pressedElement.element()) {
                switch (button) {
                    case 1 -> interactable.onMouse1Clicked(localPosition);
                    case 2 -> interactable.onMouse2Clicked(localPosition);
                    case 3 -> interactable.onMouse3Clicked(localPosition);
                }
            }
        }

        pressedElement = null;
        updateHoveredElement(hit, position);
    }

    private void handleMouseOnePressed(InputEvent event) {
        handleMousePressed(event, 1);
    }

    private void handleMouseTwoPressed(InputEvent event) {
        handleMousePressed(event, 2);
    }

    private void handleMouseThreePressed(InputEvent event) {
        handleMousePressed(event, 3);
    }

    private void handleMouseOneReleased(InputEvent event) {
        handleMouseReleased(event, 1);
    }

    private void handleMouseTwoReleased(InputEvent event) {
        handleMouseReleased(event, 2);
    }

    private void handleMouseThreeReleased(InputEvent event) {
        handleMouseReleased(event, 3);
    }

    private void handleKeyPressed(InputEvent event) {
        if (focusedElement != null) {
            focusedElement.onKeyPressed(event);
        }
    }

    private void handleKeyReleased(InputEvent event) {
        if (focusedElement != null) {
            focusedElement.onKeyReleased(event);
        }
    }

    private void handleKeyTyped(InputEvent event) {
        if (focusedElement != null) {
            focusedElement.onKeyTyped((char) event.getData());
        }
    }

    private void updateHoveredElement(HitResult hit, Point2D position) {
        if (hoveredElement != null &&
            (hit == null || hoveredElement.element() != hit.element())) {

            if (hoveredElement.element() instanceof UIInteractable interactable) {
                interactable.onPointerExit(toLocalPosition(position, hoveredElement));
            }
        }

        if (hit != null &&
            (hoveredElement == null || hoveredElement.element() != hit.element())) {

            if (hit.element() instanceof UIInteractable interactable) {
                interactable.onPointerEnter(toLocalPosition(position, hit));
            }
        }

        hoveredElement = hit;
    }

    private void setFocusedElement(UIFocusable element) {
        if (focusedElement == element) {
            return;
        }

        if (focusedElement != null) {
            focusedElement.onFocusLost();
        }
        
        focusedElement = element;

        if (focusedElement != null) {
            focusedElement.onFocusGained();
        }
    }

    private HitResult findElementAt(Point2D position) {
        for (int i = rootElements.size() - 1; i >= 0; i--) {
            HitResult hit = hitTest(rootElements.get(i), 0, 0, position);
            if (hit != null) {
                return hit;
            }
        }
        return null;
    }

    private HitResult hitTest(UIElement element, double parentX, double parentY, Point2D position) {
        if (!element.isVisible() || !element.isEnabled()) {
            return null;
        }

        Rectangle2D bounds = element.getBounds();

        double absoluteX = parentX + bounds.getX();
        double absoluteY = parentY + bounds.getY();

        Rectangle2D absoluteBounds = new Rectangle2D.Double(absoluteX, absoluteY, bounds.getWidth(), bounds.getHeight());

        if (!absoluteBounds.contains(position)) {
            return null;
        }

        if (element instanceof UIContainer container) {
            List<UIElement> children = container.getChildren();

            for (int i = children.size() - 1; i >= 0; i--) {
                HitResult hit = hitTest(children.get(i), absoluteX, absoluteY, position);

                if (hit != null) {
                    return hit;
                }
            }
        }

        if (element instanceof UIInteractable || element instanceof UIFocusable) {
            return new HitResult(element, absoluteX, absoluteY);
        }

        return null;
    }

    private Point2D toLocalPosition(Point2D position, HitResult hit) {
        return new Point2D.Double(position.getX() - hit.absoluteX(), position.getY() - hit.absoluteY());
    }

    private Point2D getEventPosition(InputEvent event) {
        return (Point2D) event.getData();
    }    

    private HitResult findElementPosition(UIElement target) {
        for (UIElement root : rootElements) {
            HitResult result = findElementPosition(target, root, 0, 0);

            if (result != null) {
                return result;
            }
        }

        return null;
    }

    private HitResult findElementPosition(
            UIElement target,
            UIElement element,
            double parentX,
            double parentY) {

        Rectangle2D bounds = element.getBounds();

        double absoluteX = parentX + bounds.getX();
        double absoluteY = parentY + bounds.getY();

        if (element == target) {
            return new HitResult(element, absoluteX, absoluteY);
        }

        if (element instanceof UIContainer container) {
            for (UIElement child : container.getChildren()) {
                HitResult result = findElementPosition(
                    target, child, absoluteX, absoluteY
                );

                if (result != null) {
                    return result;
                }
            }
        }

        return null;
    }
}
