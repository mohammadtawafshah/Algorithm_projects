package com.example.project2_algo;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

import java.util.ArrayList;
import java.util.PriorityQueue;
import java.util.Stack;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

public class SampleController {

    String inputName;
    String outputPathC;
    String outputPathD;

    File inFile;
    File outFile;
    int buffer;
    BufferedInputStream b1;
    BufferedInputStream b2;
    BufferedOutputStream a1;
    BufferedOutputStream a2;
    ArrayList<Boolean>[] aCoBool;
    String[] ar;
    int cc;

    int allChars = 256;
    int[] countArr;
    int numOfChars;

    String header;
    String statics;
    int n;
    String headerH;
    int uniqueChars;
    ArrayList<Boolean> outBitStreem;

    @FXML
    TextArea staticsArea;

    @FXML
    Label fileNameLabel;

    @FXML
    TableView<Data> tableview;
    @FXML
    TableColumn<Data, String> c1;
    @FXML
    TableColumn<Data, String> c2;
    @FXML
    TableColumn<Data, Number> c3;

    // -------------------------------------------------------
    // Select File
    // -------------------------------------------------------
    @FXML
    void readFile(ActionEvent event) {
        FileChooser file = new FileChooser();
        file.setTitle("Choose a file to Compress / Decompress");
        inFile = file.showOpenDialog(new Stage());

        if (inFile == null) {
            showAlert(AlertType.WARNING, "No file selected", "Please select a file first.");
        } else {
            inputName = inFile.getName();
            fileNameLabel.setText("Selected: " + inputName);
        }
    }

    // -------------------------------------------------------
    // COMPRESS
    // -------------------------------------------------------
    @FXML
    void compressF(ActionEvent event) throws IOException {

        if (inFile == null) {
            showAlert(AlertType.WARNING, "No File", "Please select a file before compressing.");
            return;
        }

        String ext = inputName.substring(inputName.indexOf(".") + 1);

        if (ext.equals("huff")) {
            showAlert(AlertType.ERROR, "Invalid File", "Cannot compress a .huff file.");
            return;
        }

        // Reset state for a fresh compression
        buffer = 0;
        n = 0;
        cc = 0;
        uniqueChars = 0;
        countArr = new int[allChars];
        numOfChars = 0;

        outputPathC = inFile.getPath().substring(0, inFile.getPath().lastIndexOf('.')) + ".huff";

        b1 = new BufferedInputStream(new FileInputStream(inFile));
        a1 = new BufferedOutputStream(new FileOutputStream(outputPathC));

        // Count frequency of each byte
        while (b1.available() != 0) {
            byte[] tmp = new byte[1];
            b1.read(tmp);
            countArr[tmp[0] & 0xFF]++;
            numOfChars++;
            if (countArr[tmp[0] & 0xFF] == 1) {
                uniqueChars++;
            }
        }
        b1.close();

        HuffmanTree root = makeTree(countArr);

        // Write header: [ext length (1 byte)] [ext string] [uniqueChars int] [numOfChars int] [tree bits]
        a1.write((byte) ext.length());
        writeString(ext);
        writeInt(uniqueChars);
        writeInt(numOfChars);

        String x = printInorder(root);

        for (int k = 0; k < x.length(); k++) {
            if (x.charAt(k) == '1') {
                writeBit(true);
                cc++;
                k++;
                char q = x.charAt(k);
                cc += 8;
                String aaa = String.format("%8s", Integer.toBinaryString((byte) q & 0xFF)).replace(' ', '0');
                for (int y = 0; y < aaa.length(); y++) {
                    writeBit(aaa.charAt(y) == '1');
                }
            } else {
                writeBit(false);
                cc++;
            }
        }

        boolean c1Pad = checkBit(cc);

        // Build Huffman codes array
        ar = new String[allChars];
        makeHuffCodes(root, ar, "");

        aCoBool = new ArrayList[allChars];
        stToBool(ar, aCoBool);

        header = "File Extension: " + ext + "\n";
        header += "Unique chars in file: " + uniqueChars + "\n";
        header += "Total chars: " + numOfChars + "\n";
        header += "Header key (preorder): " + x + "\n";

        int extHeaderBytes = 1 + ext.length(); // 1 byte for length + ext bytes
        int headLength;
        if (c1Pad) {
            headLength = ((cc + (8 - cc % 8)) / 8) + 8 + extHeaderBytes;
        } else {
            headLength = (cc / 8) + 8 + extHeaderBytes;
        }

        // Write encoded file content
        outBitStreem = new ArrayList<>();
        b1 = new BufferedInputStream(new FileInputStream(inFile));
        while (b1.available() != 0) {
            byte[] nxt = new byte[1];
            b1.read(nxt);
            int idx = nxt[0] & 0xFF;
            for (int i = 0; i < aCoBool[idx].size(); i++) {
                outBitStreem.add(aCoBool[idx].get(i));
            }
        }
        b1.close();

        for (Boolean bit : outBitStreem) {
            writeBit(bit);
        }

        boolean vPad = checkBit(outBitStreem.size());
        int outDataSize;
        double ra;
        if (vPad) {
            outDataSize = (outBitStreem.size() + (8 - outBitStreem.size() % 8)) / 8;
        } else {
            outDataSize = outBitStreem.size() / 8;
        }
        ra = (double)(headLength + outDataSize) * 100.0 / numOfChars;
        statics  = "Header size:      " + headLength + " bytes\n";
        statics += "Compressed data:  " + outDataSize + " bytes\n";
        statics += "Total output:     " + (headLength + outDataSize) + " bytes\n";
        statics += "Original size:    " + numOfChars + " bytes\n";
        statics += "Compression ratio: " + String.format("%.2f", ra) + "%\n";

        a1.flush();
        a1.close();

        showAlert(AlertType.INFORMATION, "Done", "File compressed successfully!\nSaved to: " + outputPathC);
    }

    // -------------------------------------------------------
    // DECOMPRESS
    // -------------------------------------------------------
    @FXML
    void deComp(ActionEvent event) throws IOException {

        if (inFile == null) {
            showAlert(AlertType.WARNING, "No File", "Please select a .huff file before decompressing.");
            return;
        }

        String ext = inputName.substring(inputName.indexOf(".") + 1);
        if (!ext.equals("huff")) {
            showAlert(AlertType.ERROR, "Invalid File", "Cannot decompress a non-.huff file.");
            return;
        }

        b2 = new BufferedInputStream(new FileInputStream(inFile));

        outputPathD = inFile.getPath().substring(0, inFile.getPath().lastIndexOf('.')) + "_decoded.";

        // Read extension length, then extension string
        int extLen = b2.read();
        for (int i = 0; i < extLen; i++) {
            outputPathD += (char) b2.read();
        }

        a2 = new BufferedOutputStream(new FileOutputStream(outputPathD));

        // Read uniqueChars
        byte[] bytes = new byte[4];
        b2.read(bytes);
        int qq = readInt(bytes);

        // Calculate header bit length: 10*n - 1 for n unique chars
        int bitInH = qq * 10 - 1;

        boolean x = findClosestByte(bitInH);
        int bytoe = x ? (bitInH + (8 - bitInH % 8)) : bitInH;

        // Read numOfChars
        b2.read(bytes);
        int numberOfCharaters = readInt(bytes);

        // Read tree header bytes
        String hekoda = "";
        byte[] ae = new byte[1];
        for (int i = 0; i < bytoe / 8; i++) {
            b2.read(ae);
            hekoda += String.format("%8s", Integer.toBinaryString(ae[0] & 0xFF)).replace(' ', '0');
        }

        int numOfOriginalChar = hekoda.length() - bitInH;
        HuffmanTree ratoie = reBuildTree(hekoda, numOfOriginalChar);

        //decode content
        String kayto = "";
        String kayto2 = "";
        byte[] finalDD = new byte[1];

        while (b2.available() != 0) {
            b2.read(finalDD);
            kayto += String.format("%8s", Integer.toBinaryString(finalDD[0] & 0xFF)).replace(' ', '0');
            kayto2 = kayto;
            HuffmanTree cu = ratoie;

            for (int j = 0; j < kayto.length() && numberOfCharaters != 0; j++) {
                cu = (kayto.charAt(j) == '0') ? cu.getLeft() : cu.getRight();

                if (cu.left == null && cu.right == null) {
                    a2.write(cu.getC());
                    numberOfCharaters--;
                    if (j + 1 <= kayto.length()) {
                        kayto2 = kayto.substring(j + 1);
                    }
                    cu = ratoie;
                }
            }

            if (kayto2 != null) {
                kayto = kayto2;
            }
        }

        a2.flush();
        b2.close();
        a2.close();

        showAlert(AlertType.INFORMATION, "Done", "File decompressed successfully!\nSaved to: " + outputPathD);
    }

    // -------------------------------------------------------
    // Show Statistics & Table
    // -------------------------------------------------------
    @FXML
    void writeStatics(ActionEvent event) {
        try {
            staticsArea.appendText("=== File Statistics ===\n");
            staticsArea.appendText("File name: " + inputName + "\n");
            staticsArea.appendText("Original size: " + numOfChars + " bytes\n");
            staticsArea.appendText(statics);

            c1.setCellValueFactory(new PropertyValueFactory<>("c1"));
            c3.setCellValueFactory(new PropertyValueFactory<>("c3"));
            c2.setCellValueFactory(new PropertyValueFactory<>("c2"));
            ObservableList<Data> data = FXCollections.observableArrayList();

            for (int i = 0; i < allChars; i++) {
                if (countArr != null && countArr[i] != 0) {
                    data.add(new Data(Character.toString((char)(i & 0xFF)), countArr[i], ar[i]));
                }
            }
            tableview.setItems(data);
        } catch (Exception e) {
            staticsArea.appendText("Run compression first to see statistics.\n");
        }
    }

    // -------------------------------------------------------
    // Show Header
    // -------------------------------------------------------
    @FXML
    void writeHeader(ActionEvent event) {
        if (header == null || header.isEmpty()) {
            staticsArea.appendText("Run compression first to see the header.\n");
        } else {
            staticsArea.appendText(header);
        }
    }

    // -------------------------------------------------------
    // Clear Output
    // -------------------------------------------------------
    @FXML
    void clearOutput(ActionEvent event) {
        staticsArea.clear();
        tableview.getItems().clear();
    }

    // -------------------------------------------------------
    // Huffman Tree Construction
    // -------------------------------------------------------
    private HuffmanTree makeTree(int[] countArr2) {
        PriorityQueue<HuffmanTree> pq = new PriorityQueue<>();
        for (char i = 0; i < allChars; i++) {
            if (countArr2[i] > 0)
                pq.offer(new HuffmanTree(i, countArr2[i]));
        }

        if (pq.size() == 1) {
            HuffmanTree right = pq.poll();
            HuffmanTree parent = new HuffmanTree('\0', right.getFreq(), new HuffmanTree('\0'), right);
            pq.offer(parent);
        }

        while (pq.size() > 1) {
            HuffmanTree left = pq.poll();
            HuffmanTree right = pq.poll();
            pq.offer(new HuffmanTree('\0', left.getFreq() + right.getFreq(), left, right));
        }

        return pq.poll();
    }

    // Preorder traversal to serialize tree
    String printInorder(HuffmanTree node) {
        Stack<HuffmanTree> stk = new Stack<>();
        stk.push(node);
        headerH = "";

        while (!stk.isEmpty()) {
            HuffmanTree temp = stk.pop();
            if (temp.isLeaf()) {
                headerH += "1";
                headerH += temp.getC();
            } else {
                headerH += "0";
            }
            if (temp.getRight() != null) stk.push(temp.getRight());
            if (temp.getLeft() != null)  stk.push(temp.getLeft());
        }

        return headerH;
    }

    // Build Huffman codes recursively
    private void makeHuffCodes(HuffmanTree root, String[] ar, String s) {
        if (!root.isLeaf()) {
            if (root.left != null)
                makeHuffCodes(root.left, ar, s + '0');
            if (root.right != null)
                makeHuffCodes(root.right, ar, s + '1');
        } else {
            ar[root.getC()] = s;
        }
    }

    // Rebuild tree from serialized header string
    private HuffmanTree reBuildTree(String hekoda, int x) {
        HuffmanTree root = new HuffmanTree('\0');
        String hekoda2 = "";

        for (int i = 0; i < hekoda.length() - x;) {
            if (hekoda.charAt(i) == '0') {
                hekoda2 += "0";
                i++;
            } else {
                hekoda2 += "1";
                i++;
                if (i + 8 <= hekoda.length() - x) {
                    int cc = Integer.parseInt(hekoda.substring(i, i + 8), 2);
                    hekoda2 += (char)(cc & 0xFF);
                    i += 8;
                }
            }
        }

        Stack<HuffmanTree> stack = new Stack<>();
        stack.push(root);

        for (int i = 0; i < hekoda2.length(); i++) {
            HuffmanTree curr = new HuffmanTree('\0');
            if (!stack.isEmpty()) curr = stack.pop();

            if (hekoda2.charAt(i) == '0') {
                curr.setRight(new HuffmanTree('\0'));
                curr.setLeft(new HuffmanTree('\0'));
                stack.push(curr.getRight());
                stack.push(curr.getLeft());
            } else {
                if (i + 1 <= hekoda2.length())
                    curr.setC(hekoda2.charAt(i + 1));
                i++;
            }
        }

        return root;
    }


    private boolean checkBit(int cc2) throws IOException {
        if (cc2 % 8 == 0) return false;
        int j = 8 - (cc2 % 8);
        for (int k = j; k > 0; k--) writeBit(false);
        return true;
    }

    public void writeBit(boolean bit) throws IOException {
        buffer <<= 1;
        if (bit) buffer |= 1;
        n++;
        if (n == 8) {
            a1.write((byte) buffer);
            buffer = 0;
            n = 0;
        }
    }

    public void writeString(String str) throws IOException {
        for (int i = 0; i < str.length(); i++)
            a1.write((byte) str.charAt(i));
    }

    public void writeInt(int ii) throws IOException {
        for (int i = 0; i < 4; i++) {
            a1.write((byte) ii);
            ii >>= 8;
        }
    }

    protected int readInt(byte[] bytes) {
        if (bytes == null) return 0;
        int value = 0;
        value += (bytes[3] & 0xFF) << 24;
        value += (bytes[2] & 0xFF) << 16;
        value += (bytes[1] & 0xFF) << 8;
        value += (bytes[0] & 0xFF);
        return value;
    }

    private boolean findClosestByte(int bitInH) {
        return bitInH % 8 != 0;
    }

    public static void stToBool(String[] coSt, ArrayList<Boolean>[] aCoBool) {
        for (int i = 0; i < coSt.length; i++) {
            if (coSt[i] != null) {
                aCoBool[i] = new ArrayList<>();
                for (char ch : coSt[i].toCharArray()) {
                    aCoBool[i].add(ch == '1');
                }
            }
        }
    }

    private void showAlert(AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
