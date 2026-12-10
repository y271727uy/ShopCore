package com.y271727uy.shopcore.graph.editor.ui;

import com.lowdragmc.lowdraglib.gui.widget.codeeditor.CodeEditorWidget;
import com.lowdragmc.lowdraglib.gui.widget.codeeditor.language.LanguageDefinition;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/** LDLib's code editor made read-only: it shows generated scripts, highlighted by {@link ScriptLanguages}. */
public class ReadOnlyCodeView extends CodeEditorWidget {
    public ReadOnlyCodeView(int x, int y, int width, int height) {
        super(x, y, width, height);
        ScriptLanguages.applyColors(codeEditor.getStyleManager());
        codeEditor.setLanguageDefinition(ScriptLanguages.KUBEJS);
    }

    /** Highlights the text as {@code language} from now on, restyling what is shown. */
    public void setLanguage(LanguageDefinition language) {
        codeEditor.setLanguageDefinition(language);
        setLines(new ArrayList<>(getLines()));
    }

    /** Replaces the shown text when it changed (keeps the scroll position otherwise). */
    public void show(String text) {
        List<String> lines = List.of(text.split("\n", -1));
        if (!lines.equals(getLines())) setLines(lines);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        boolean control = (modifiers & GLFW.GLFW_MOD_CONTROL) != 0;
        boolean editing = keyCode == GLFW.GLFW_KEY_BACKSPACE || keyCode == GLFW.GLFW_KEY_DELETE
                || keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER || keyCode == GLFW.GLFW_KEY_TAB
                || control && (keyCode == GLFW.GLFW_KEY_V || keyCode == GLFW.GLFW_KEY_X
                || keyCode == GLFW.GLFW_KEY_Z || keyCode == GLFW.GLFW_KEY_Y);
        return editing || super.keyPressed(keyCode, scanCode, modifiers);
    }
}
