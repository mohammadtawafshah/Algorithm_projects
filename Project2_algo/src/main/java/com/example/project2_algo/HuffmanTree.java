package com.example.project2_algo;

public class HuffmanTree implements Comparable<HuffmanTree> {

    char c;
    int freq;
    HuffmanTree left;
    HuffmanTree right;

    public HuffmanTree(char c, int freq, HuffmanTree left, HuffmanTree right) {

        this.c = c;
        this.freq = freq;
        this.left = left;
        this.right = right;

    }

    public HuffmanTree(char c, int freq) {

        this.c = c;
        this.freq = freq;

    }

    public HuffmanTree(char c) {

        this.c = c;

    }

    public boolean isLeaf() {
        return (left == null && right == null);
    }

    // compare the freqs of diff chars ;
    @Override
    public int compareTo(HuffmanTree x) {
        return (this.freq - x.freq);
    }

    public char getC() {
        return c;
    }

    public void setC(char c) {
        this.c = c;
    }

    public int getFreq() {
        return freq;
    }

    public void setFreq(int freq) {
        this.freq = freq;
    }

    public HuffmanTree getLeft() {
        return left;
    }

    public void setLeft(HuffmanTree left) {
        this.left = left;
    }

    public HuffmanTree getRight() {
        return right;
    }

    public void setRight(HuffmanTree right) {
        this.right = right;
    }

}