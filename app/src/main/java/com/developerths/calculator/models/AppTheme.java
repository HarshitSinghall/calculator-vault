package com.developerths.calculator.models;

public class AppTheme {
    private String id;
    private String name;
    private int previewColor;
    private int accentColor;
    private int iconResource;
    private boolean isPremium;
    private boolean isSelected;

    public AppTheme(String id, String name, int previewColor, int accentColor, int iconResource, boolean isPremium) {
        this.id = id;
        this.name = name;
        this.previewColor = previewColor;
        this.accentColor = accentColor;
        this.iconResource = iconResource;
        this.isPremium = isPremium;
        this.isSelected = false;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getPreviewColor() {
        return previewColor;
    }

    public void setPreviewColor(int previewColor) {
        this.previewColor = previewColor;
    }

    public int getAccentColor() {
        return accentColor;
    }

    public void setAccentColor(int accentColor) {
        this.accentColor = accentColor;
    }

    public int getIconResource() {
        return iconResource;
    }

    public void setIconResource(int iconResource) {
        this.iconResource = iconResource;
    }

    public boolean isPremium() {
        return isPremium;
    }

    public void setPremium(boolean premium) {
        isPremium = premium;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }
}