package org.develnext.jphp.ext.javafx.support;

import javafx.scene.control.TextField;

public class BugFix8Utils {
    static public void disableContextMenu(TextField textField) {
        textField.setOnContextMenuRequested(event -> event.consume());
    }
}
