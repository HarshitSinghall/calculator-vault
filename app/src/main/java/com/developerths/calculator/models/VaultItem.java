package com.developerths.calculator.models;

public class VaultItem {
    private String title;
    private int count;
    private int iconResId;
    private String category;

    public VaultItem(String title, int count, int iconResId) {
        this.title = title;
        this.count = count;
        this.iconResId = iconResId;
    }

    public VaultItem(String title, int count, int iconResId, String category) {
        this.title = title;
        this.count = count;
        this.iconResId = iconResId;
        this.category = category;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public int getIconResId() {
        return iconResId;
    }

    public void setIconResId(int iconResId) {
        this.iconResId = iconResId;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

}