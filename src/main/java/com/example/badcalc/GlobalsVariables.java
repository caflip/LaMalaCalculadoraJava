package com.example.badcalc;

import java.util.ArrayList;
import java.util.List;

public class GlobalsVariables {

    private final List<String> historial = new ArrayList<>();

    private int counter = 0;

    private String misc;

    public List<String> getHistorial() {
        return historial;
    }

    public int getCounter() {
        return counter;
    }

    public void incrementCounter() {
        counter++;
    }

    public String getMisc() {
        return misc;
    }

    public void setMisc(String misc) {
        this.misc = misc;
    }
}
