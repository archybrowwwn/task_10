package ru.university.chirkov.ui;

public class CellView {

    private final String text;
    private final String css;

    public CellView(String text, String css) {
        this.text = text;
        this.css = css;
    }

    public String text() {
        return text;
    }

    public String css() {
        return css;
    }
}
