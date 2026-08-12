package org.develnext.jphp.ext.javafx.support.control.tabpane.skin;

import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.skin.TabPaneSkin;
import javafx.scene.input.DataFormat;
import org.develnext.jphp.ext.javafx.support.control.tabpane.DndTabPaneFactory;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Modern compatibility skin for the historical draggable tab pane.
 *
 * JavaFX no longer exposes tab-header nodes or tab animation properties as
 * public API. Normal tab rendering therefore delegates to the supported
 * {@link TabPaneSkin}; the legacy drag setup contract remains source/binary
 * compatible without reflecting into private JavaFX state. Header reordering
 * is intentionally unavailable on modern JavaFX until it can be implemented
 * by a separate public-API controller.
 */
public class DnDTabPaneSkin extends TabPaneSkin implements DndTabPaneFactory.DragSetup {
    public static final DataFormat TAB_MOVE = new DataFormat("DnDTabPane:tabMove");

    private Function<Tab, Boolean> startFunction;
    private Consumer<Tab> dragFinishedConsumer;
    private Consumer<DndTabPaneFactory.FeedbackData> feedbackConsumer;
    private Consumer<DndTabPaneFactory.DroppedData> dropConsumer;
    private Function<Tab, String> clipboardDataFunction;

    public DnDTabPaneSkin(TabPane tabPane) {
        super(tabPane);
    }

    @Override
    public void setClipboardDataFunction(Function<Tab, String> clipboardDataFunction) {
        this.clipboardDataFunction = clipboardDataFunction;
    }

    @Override
    public void setStartFunction(Function<Tab, Boolean> startFunction) {
        this.startFunction = startFunction;
    }

    @Override
    public void setDragFinishedConsumer(Consumer<Tab> dragFinishedConsumer) {
        this.dragFinishedConsumer = dragFinishedConsumer;
    }

    @Override
    public void setFeedbackConsumer(Consumer<DndTabPaneFactory.FeedbackData> feedbackConsumer) {
        this.feedbackConsumer = feedbackConsumer;
    }

    @Override
    public void setDropConsumer(Consumer<DndTabPaneFactory.DroppedData> dropConsumer) {
        this.dropConsumer = dropConsumer;
    }
}
