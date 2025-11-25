
import java.io.*;
import java.util.*;

public class HuffCompression {
    private static Map<Byte, String> huffmap = new HashMap<>();

    static class ByteNode implements Comparable<ByteNode> {
        Byte data;
        int frequency;
        ByteNode left, right;

        ByteNode(Byte data, int frequency) {
            this.data = data;
            this.frequency = frequency;
        }

        public int compareTo(ByteNode o) {
            return this.frequency - o.frequency;
        }
    }

    public static void compress(String src, String dst) {
        try {
            FileInputStream inStream = new FileInputStream(src);
            byte[] inputBytes = inStream.readAllBytes();
            byte[] huffmanBytes = createZip(inputBytes);
            ObjectOutputStream objectOutStream = new ObjectOutputStream(new FileOutputStream(dst));
            objectOutStream.writeObject(huffmanBytes);
            objectOutStream.writeObject(huffmap);
            inStream.close();
            objectOutStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static byte[] createZip(byte[] bytes) {
        PriorityQueue<ByteNode> nodes = getByteNodes(bytes);
        ByteNode root = createHuffmanTree(nodes);
        Map<Byte, String> huffmanCodes = getHuffCodes(root);
        return zipBytesWithCodes(bytes, huffmanCodes);
    }

    private static PriorityQueue<ByteNode> getByteNodes(byte[] bytes) {
        Map<Byte, Integer> frequencyMap = new HashMap<>();
        for (byte b : bytes) {
            frequencyMap.put(b, frequencyMap.getOrDefault(b, 0) + 1);
        }
        PriorityQueue<ByteNode> queue = new PriorityQueue<>();
        for (Map.Entry<Byte, Integer> entry : frequencyMap.entrySet()) {
            queue.add(new ByteNode(entry.getKey(), entry.getValue()));
        }
        return queue;
    }

    private static ByteNode createHuffmanTree(PriorityQueue<ByteNode> queue) {
        while (queue.size() > 1) {
            ByteNode left = queue.poll();
            ByteNode right = queue.poll();
            ByteNode parent = new ByteNode(null, left.frequency + right.frequency);
            parent.left = left;
            parent.right = right;
            queue.add(parent);
        }
        return queue.poll();
    }

    private static Map<Byte, String> getHuffCodes(ByteNode root) {
        if (root == null) return null;
        generateHuffCodes(root, "", new StringBuilder());
        return huffmap;
    }

    private static void generateHuffCodes(ByteNode node, String code, StringBuilder prefix) {
        StringBuilder current = new StringBuilder(prefix).append(code);
        if (node != null) {
            if (node.data == null) {
                generateHuffCodes(node.left, "0", current);
                generateHuffCodes(node.right, "1", current);
            } else {
                huffmap.put(node.data, current.toString());
            }
        }
    }

    private static byte[] zipBytesWithCodes(byte[] bytes, Map<Byte, String> huffCodes) {
        StringBuilder encoded = new StringBuilder();
        for (byte b : bytes) {
            encoded.append(huffCodes.get(b));
        }

        int len = (encoded.length() + 7) / 8;
        byte[] result = new byte[len];
        int idx = 0;

        for (int i = 0; i < encoded.length(); i += 8) {
            String byteStr = (i + 8 > encoded.length()) ?
                    encoded.substring(i) : encoded.substring(i, i + 8);
            result[idx++] = (byte) Integer.parseInt(byteStr, 2);
        }

        return result;
    }

    public static void decompress(String src, String dst) {
        try {
            FileInputStream inStream = new FileInputStream(src);
            ObjectInputStream objectInStream = new ObjectInputStream(inStream);
    
            byte[] huffmanBytes = (byte[]) objectInStream.readObject();
            Map<Byte, String> huffmanCodes = (Map<Byte, String>) objectInStream.readObject();
    
            byte[] bytes = decomp(huffmanCodes, huffmanBytes);  // This is the decompressed data
    
            OutputStream outStream = new FileOutputStream(dst);
            outStream.write(bytes);
    
            // ✅ Add this AFTER writing
            System.out.println("Decompressed content written to: " + dst);
            System.out.println("Size: " + bytes.length + " bytes");
    
            inStream.close();
            objectInStream.close();
            outStream.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static byte[] decomp(Map<Byte, String> huffmanCodes, byte[] huffmanBytes) {
        StringBuilder sb1 = new StringBuilder();
        for (int i = 0; i < huffmanBytes.length; i++) {
            byte b = huffmanBytes[i];
            boolean flag = (i != huffmanBytes.length - 1);
            sb1.append(convertByteToBitString(flag, b));
        }
    
        Map<String, Byte> reverseMap = new HashMap<>();
        for (Map.Entry<Byte, String> entry : huffmanCodes.entrySet()) {
            reverseMap.put(entry.getValue(), entry.getKey());
        }
    
        List<Byte> result = new ArrayList<>();
        for (int i = 0; i < sb1.length();) {
            int count = 1;
            Byte b = null;
            while (true) {
                if (i + count > sb1.length()) break;
                String key = sb1.substring(i, i + count);
                if (reverseMap.containsKey(key)) {
                    b = reverseMap.get(key);
                    break;
                }
                count++;
            }
            if (b != null) {
                result.add(b);
                i += count;
            } else {
                break;
            }
        }
    
        byte[] output = new byte[result.size()];
        for (int i = 0; i < output.length; i++) {
            output[i] = result.get(i);
        }
    
        return output;
    }

    private static String convertByteToBitString(boolean padLeft, byte b) {
        int temp = b;
        if (padLeft) temp |= 256;
        String binaryString = Integer.toBinaryString(temp);
        if (padLeft || temp < 0)
            return binaryString.substring(binaryString.length() - 8);
        else
            return binaryString;
    }
    
    

    public static void main(String[] args) {
        String inputFile = "C:\\Users\\bhavy\\OneDrive\\Desktop\\sample.txt";
        String compressedFile = "C:\\Users\\bhavy\\OneDrive\\Desktop\\compressed.txt";
        String decompressedFile = "C:\\Users\\bhavy\\OneDrive\\Desktop\\decompressed.txt";
    
        // compress(inputFile, compressedFile);
        decompress(compressedFile, decompressedFile);
        System.out.println("Compression and decompression done.");
    }
    
    
}
