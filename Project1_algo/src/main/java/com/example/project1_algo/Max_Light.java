package com.example.project1_algo;
import java.util.Arrays;
public class Max_Light {
    private int n; //number of leds
    private int[] led; // Array storing the order of leds
    private int[] dp;
    private int[] tailIndex;
    private int[] prev;
    private int maxLength; // Maximum length of LIS found

    //Constructor no arg
    Max_Light() {
    }
    //Constructor with arg
    Max_Light(int n, int[] l) {
        this.n = n;
        this.led = l;
    }
    // Returns the Longest Increasing for leds
    public int[] get_sol() {
        get_Max_light();

        int[] ar = new int[maxLength];

        int index = tailIndex[maxLength - 1];

        for (int i = maxLength - 1; i >= 0; i--) { //traverse from end to start
            ar[i] = led[index];
            index = prev[index];
        }

        return ar;
    }
    //returns the max length by binary search
    public int get_Max_light() {
        dp = new int[n];
        tailIndex = new int[n];
        prev = new int[n];

        Arrays.fill(prev, -1);

        maxLength = 0;

        for (int i = 0; i < n; i++) {

            int pos = binarySearch(tailIndex, maxLength, led[i]);

            if (pos > 0) {
                prev[i] = tailIndex[pos - 1];
            }

            tailIndex[pos] = i;

            dp[i] = pos + 1;

            if (pos == maxLength) {
                maxLength++;
            }
        }

        return maxLength;
    }
    //using binary search tree to make time complexity lower
    private int binarySearch(int[] tailIndex, int length, int value) {
        int left = 0;
        int right = length - 1;
        int answer = length;

        while (left <= right) {
            int mid = (left + right) / 2;

            if (led[tailIndex[mid]] >= value) {
                answer = mid;
                right = mid - 1;
            } else {
                left = mid + 1;
            }
        }

        return answer;
    }

    public int[] Getdp() {
        return dp;
    }

}

