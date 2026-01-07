package com.developerths.calculator.models;

public class Language {
    private String code;           // Language code (e.g., "en", "es", "hi")
    private String name;           // English name (e.g., "English", "Spanish")
    private String nativeName;     // Native name (e.g., "English", "Español")
    private String flagResource;      // Flag drawable resource ID
    private boolean isSelected;

    public Language(String code, String name, String nativeName, String flagResource) {
        this.code = code;
        this.name = name;
        this.nativeName = nativeName;
        this.flagResource = flagResource;
        this.isSelected = false;
    }

    // Getters and Setters
    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNativeName() {
        return nativeName;
    }

    public void setNativeName(String nativeName) {
        this.nativeName = nativeName;
    }

    public String getFlagResource() {
        return flagResource;
    }

    public void setFlagResource(String flagResource) {
        this.flagResource = flagResource;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean selected) {
        isSelected = selected;
    }
}