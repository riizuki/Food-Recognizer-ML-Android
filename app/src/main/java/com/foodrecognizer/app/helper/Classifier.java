package com.foodrecognizer.app.helper;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.graphics.Bitmap;

import com.foodrecognizer.app.model.ClassificationResult;

import org.tensorflow.lite.Interpreter;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.List;

/**
 * TensorFlow Lite Classifier - loads and runs the food classification model.
 * Demonstrates Machine Learning integration in Android.
 */
public class Classifier {

    private static final String MODEL_FILE = "food_classification_v1.tflite";
    private static final String LABEL_FILE = "food_label.txt";
    private static final int INPUT_SIZE = 192;

    private Interpreter interpreter;
    private List<String> labels;
    private boolean isInitialized = false;

    /**
     * Initialize the classifier by loading model and labels from assets.
     */
    public void initialize(Context context) throws IOException {
        // Load TFLite model
        MappedByteBuffer modelBuffer = loadModelFile(context);
        Interpreter.Options options = new Interpreter.Options();
        options.setNumThreads(4);
        interpreter = new Interpreter(modelBuffer, options);

        // Load labels
        labels = loadLabels(context);
        isInitialized = true;
    }

    /**
     * Run inference on a bitmap image.
     * @param bitmap The input image (will be resized to 224x224)
     * @return ClassificationResult with label and confidence score
     */
    public ClassificationResult classify(Bitmap bitmap) {
        if (!isInitialized) {
            throw new IllegalStateException("Classifier not initialized. Call initialize() first.");
        }

        // Resize image to 224x224
        Bitmap resizedBitmap = Bitmap.createScaledBitmap(bitmap, INPUT_SIZE, INPUT_SIZE, true);

        // Convert bitmap to ByteBuffer (uint8 format for quantized model)
        ByteBuffer inputBuffer = convertBitmapToByteBuffer(resizedBitmap);

        // Output array - byte values (0-255) for quantized model (UINT8)
        byte[][] output = new byte[1][labels.size()];

        // Run inference
        interpreter.run(inputBuffer, output);

        // Find the class with highest score
        int maxIndex = -1;
        double maxScore = -1;
        for (int i = 0; i < output[0].length; i++) {
            // Convert signed byte to unsigned int (0-255)
            int value = output[0][i] & 0xFF;
            double score = value / 255.0; // Convert to 0.0-1.0 range
            if (score > maxScore) {
                maxScore = score;
                maxIndex = i;
            }
        }

        String label = (maxIndex >= 0 && maxIndex < labels.size()) ? labels.get(maxIndex) : "Unknown";
        if (maxScore < 0.50) {
            label = "Bukan Makanan / Tidak Dikenali";
        }
        return new ClassificationResult(label, maxScore);
    }

    /**
     * Load the TFLite model file from assets.
     */
    private MappedByteBuffer loadModelFile(Context context) throws IOException {
        AssetFileDescriptor fileDescriptor = context.getAssets().openFd(MODEL_FILE);
        FileInputStream inputStream = new FileInputStream(fileDescriptor.getFileDescriptor());
        FileChannel fileChannel = inputStream.getChannel();
        long startOffset = fileDescriptor.getStartOffset();
        long declaredLength = fileDescriptor.getDeclaredLength();
        MappedByteBuffer buffer = fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
        inputStream.close();
        return buffer;
    }

    /**
     * Load food labels from assets text file.
     */
    private List<String> loadLabels(Context context) throws IOException {
        List<String> labelList = new ArrayList<>();
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(context.getAssets().open(LABEL_FILE)));
        String line;
        while ((line = reader.readLine()) != null) {
            if (!line.trim().isEmpty()) {
                labelList.add(line.trim());
            }
        }
        reader.close();
        return labelList;
    }

    /**
     * Convert bitmap to ByteBuffer for model input.
     * Uses uint8 format (0-255) for quantized model.
     */
    private ByteBuffer convertBitmapToByteBuffer(Bitmap bitmap) {
        ByteBuffer byteBuffer = ByteBuffer.allocateDirect(1 * INPUT_SIZE * INPUT_SIZE * 3);
        byteBuffer.order(ByteOrder.nativeOrder());

        int[] pixels = new int[INPUT_SIZE * INPUT_SIZE];
        bitmap.getPixels(pixels, 0, INPUT_SIZE, 0, 0, INPUT_SIZE, INPUT_SIZE);

        for (int pixel : pixels) {
            // Extract RGB values (0-255) directly
            byteBuffer.put((byte) ((pixel >> 16) & 0xFF)); // Red
            byteBuffer.put((byte) ((pixel >> 8) & 0xFF));  // Green
            byteBuffer.put((byte) (pixel & 0xFF));          // Blue
        }

        return byteBuffer;
    }

    /**
     * Release resources when done.
     */
    public void close() {
        if (interpreter != null) {
            interpreter.close();
            interpreter = null;
        }
        isInitialized = false;
    }

    public boolean isInitialized() {
        return isInitialized;
    }
}
