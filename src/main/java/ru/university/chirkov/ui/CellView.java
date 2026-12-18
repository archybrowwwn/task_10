package ru.university.chirkov.ui;

public class CellView {

    private final String text;
    private final String css;
    private final String title;

    public CellView(String text, String css, String title) {
        this.text = text;
        this.css = css;
        this.title = title;
    }

    public String text() {
        return text;
    }

    public String css() {
        return css;
    }

    public String title() {
        return title;
    }
}