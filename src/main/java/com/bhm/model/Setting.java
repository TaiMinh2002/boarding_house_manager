package com.bhm.model;

public class Setting {
    private String key;
    private String value;
    private String description;

    public Setting() {}
    public Setting(String key, String value, String description) {
        this.key = key; this.value = value; this.description = description;
    }

    public String getKey()         { return key; }
    public void   setKey(String k) { this.key = k; }
    public String getValue()       { return value; }
    public void   setValue(String v) { this.value = v; }
    public String getDescription() { return description; }
    public void   setDescription(String d) { this.description = d; }
}
