package com.example.project2_algo;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

public class Data {

    private SimpleStringProperty c1;
    private SimpleIntegerProperty c3;
    private SimpleStringProperty c2;

    public Data(String c1, int c3, String c2) {
        this.c1 = new SimpleStringProperty(c1);
        this.c2 = new SimpleStringProperty(c2);
        this.c3 = new SimpleIntegerProperty(c3);
    }

    public String getC1() { return c1.get(); }
    public void setC1(String value) { c1.set(value); }
    public SimpleStringProperty c1Property() { return c1; }

    public int getC3() { return c3.get(); }
    public void setC3(int value) { c3.set(value); }
    public SimpleIntegerProperty c3Property() { return c3; }

    public String getC2() { return c2.get(); }
    public void setC2(String value) { c2.set(value); }
    public SimpleStringProperty c2Property() { return c2; }
}
