import javax.sound.sampled.*;
import java.io.*;
import java.util.Random;

public class NoiseGenerator {
    private static final String fileType = ".wav";
    private static final String whiteNoiseFilePath = "./white_noise_";
    private static final String pinkNoiseFilePath = "./pink_noise_";
    private static final String brownNoiseFilePath = "./brown_noise_";
    private static final String blueNoiseFilePath = "./blue_noise_";
    private static final int sampleRate = 44100;
    private static final double seconds = 1.0 * 60;
    private static final int numSamples = (int)(seconds * sampleRate);
    private static final int bitsPerSample = 16;
    private static final int channels = 2;
    private static final boolean signed = true;
    private static final boolean bigEndian = false;
    private static final int rmsTarget = 3000;

    public static void main(String[] args) {
        System.out.println("\n");
        System.out.println("Starting Noise Generator...\n\n");
        AudioFormat format = new AudioFormat((float) sampleRate, bitsPerSample, channels, signed, bigEndian);
        final double maxAmplitude = 32767.0;
        final int maxAmp = (int) maxAmplitude;

        for(int j = 0; j < 10; j++) {
            byte[] audData = new byte[numSamples * channels * 2];
            for (int i = 0; i < audData.length; i += 4) {
                double rightSampleValue = Math.random() * 2 - 1;
                double leftSampleValue = Math.random() * 2 - 1;

                int right = (int) (rightSampleValue * maxAmplitude);
                int left = (int) (leftSampleValue * maxAmplitude);

                audData[i] = (byte) left;
                audData[i + 1] = (byte) (left >>> 8);

                audData[i + 2] = (byte) right;
                audData[i + 3] = (byte) (right >>> 8);
            }
            normalizeRMS(audData, rmsTarget);
            writeToWAV(format, audData, whiteNoiseFilePath + j + fileType);
            System.out.println("White noise generated! " + (j + 1));
        }
        System.out.println();

        for(int j = 0; j < 10; j++) {
            byte[] audio = new byte[numSamples * channels * 2];
            Random random = new Random();

            double lB0 = 0, lB1 = 0, lB2 = 0, lB3 = 0, lB4 = 0, lB5 = 0, lB6 = 0;
            double rB0 = 0, rB1 = 0, rB2 = 0, rB3 = 0, rB4 = 0, rB5 = 0, rB6 = 0;

            for (int i = 0; i < audio.length; i += 4) {
                double lWhite = random.nextDouble() * 2.0 - 1.0;
                double rWhite = random.nextDouble() * 2.0 - 1.0;

                lB0 = 0.99886 * lB0 + lWhite * 0.0555179;
                lB1 = 0.99332 * lB1 + lWhite * 0.0750759;
                lB2 = 0.96900 * lB2 + lWhite * 0.1538520;
                lB3 = 0.86650 * lB3 + lWhite * 0.3104856;
                lB4 = 0.55000 * lB4 + lWhite * 0.5329522;
                lB5 = -0.7616 * lB5 - lWhite * 0.0168980;

                rB0 = 0.99886 * rB0 + rWhite * 0.0555179;
                rB1 = 0.99332 * rB1 + rWhite * 0.0750759;
                rB2 = 0.96900 * rB2 + rWhite * 0.1538520;
                rB3 = 0.86650 * rB3 + rWhite * 0.3104856;
                rB4 = 0.55000 * rB4 + rWhite * 0.5329522;
                rB5 = -0.7616 * rB5 - rWhite * 0.0168980;

                double lPink = lB0 + lB1 + lB2 + lB3 + lB4 + lB5 + lB6 + lWhite * 0.5362;
                lB6 = lWhite * 0.115926;
                double rPink = rB0 + rB1 + rB2 + rB3 + rB4 + rB5 + rB6 + rWhite * 0.5362;
                rB6 = rWhite * 0.115926;

                int left = (int) (lPink * 32767.0 * 0.06);
                int right = (int) (rPink * 32767.0 * 0.06);

                left = Math.max(-1 - maxAmp, Math.min(maxAmp, left));
                right = Math.max(-1 - maxAmp, Math.min(maxAmp, right));

                audio[i] = (byte) (left & 0xFF);
                audio[i + 1] = (byte) ((left >> 8) & 0xFF);

                audio[i + 2] = (byte) (right & 0xFF);
                audio[i + 3] = (byte) ((right >> 8) & 0xFF);
            }
            normalizeRMS(audio, rmsTarget);
            writeToWAV(format, audio, pinkNoiseFilePath + j + fileType);
            System.out.println("Pink noise generated! "  + (j + 1));
        }
        System.out.println();

        for(int j = 0; j < 10; j++) {
            double lLast = 0.0;
            double rLast = 0.0;
            byte[] brownAudio = new byte[numSamples * channels * 2];
            for (int i = 0; i < brownAudio.length; i += 4) {
                double lSampleValue = Math.random() * 2 - 1;
                double rSampleValue = Math.random() * 2 - 1;

                lLast += lSampleValue * 0.02;
                lLast = Math.tanh(lLast);

                rLast += rSampleValue * 0.02;
                rLast = Math.tanh(rLast);

                int left = (int) (lLast * maxAmplitude);
                int right = (int) (rLast * maxAmplitude);

                left = Math.max(-1 - maxAmp, Math.min(maxAmp, left));
                right = Math.max(-1 - maxAmp, Math.min(maxAmp, right));

                brownAudio[i] = (byte) left;
                brownAudio[i + 1] = (byte) (left >>> 8);

                brownAudio[i + 2] = (byte) (right);
                brownAudio[i + 3] = (byte) (right >>> 8);
            }
            normalizeRMS(brownAudio, rmsTarget);
            writeToWAV(format, brownAudio, brownNoiseFilePath + j + fileType);
            System.out.println("Brown noise generated! "   + (j + 1));
        }
        System.out.println();

        for(int j = 0; j < 10; j++) {
            byte[] blueAudio = new byte[numSamples * channels * 2];
            double lLastWhite = 0.0;
            double rLastWhite = 0.0;
            for (int i = 0; i < blueAudio.length; i += 4) {
                double lWhite = Math.random() * 2.0 - 1.0;
                double rWhite = Math.random() * 2.0 - 1.0;

                double lBlue = (lWhite - lLastWhite * 0.995) * 0.5;
                lLastWhite = lWhite;

                double rBlue = (rWhite - rLastWhite * 0.995) * 0.5;
                rLastWhite = rWhite;

                lBlue *= 0.5;
                rBlue *= 0.5;

                int left = (int) (lBlue * maxAmplitude);
                int right = (int) (rBlue * maxAmplitude);

                left = Math.max(-1 - maxAmp, Math.min(maxAmp, left));
                right = Math.max(-1 - maxAmp, Math.min(maxAmp, right));

                blueAudio[i] = (byte) (left & 0xFF);
                blueAudio[i + 1] = (byte) ((left >> 8) & 0xFF);

                blueAudio[i + 2] = (byte) (right & 0xFF);
                blueAudio[i + 3] = (byte) ((right >> 8) & 0xFF);
            }
            normalizeRMS(blueAudio, rmsTarget);
            writeToWAV(format, blueAudio, blueNoiseFilePath + j + fileType);
            System.out.println("Blue noise generated! " + (j + 1));
        }
        System.out.println();

    }

    private static void writeToWAV(AudioFormat format, byte[] audData, String filePath) {
        try(ByteArrayInputStream bais = new ByteArrayInputStream(audData)) {
            AudioInputStream ais = new AudioInputStream(bais, format, numSamples);

            File file = new File(filePath);

            AudioSystem.write(ais, AudioFileFormat.Type.WAVE, file);
        } catch(IOException e){
            System.err.println(e.getMessage());
        }
    }

    private static double computeRMS(byte[] audio) {
        long sumSquares = 0;
        int sampleCount = audio.length / 2;

        for (int i = 0; i < audio.length; i += 2) {
            int sample = (audio[i] & 0xFF) | (audio[i + 1] << 8);
            if (sample > 32767) sample -= 65536; // signed

            sumSquares += (long) sample * sample;
        }

        return Math.sqrt(sumSquares / (double) sampleCount);
    }

    private static void normalizeRMS(byte[] audio, double targetRMS) {
        double rms = computeRMS(audio);
        double gain = targetRMS / rms;

        for (int i = 0; i < audio.length; i += 2) {
            final int maxAmplitude = 32767;
            int sample = (audio[i] & 0xFF) | (audio[i + 1] << 8);
            if (sample > maxAmplitude) sample -= 65536;

            int scaled = (int) Math.round(sample * gain);

            if (scaled > maxAmplitude) scaled = maxAmplitude;
            if (scaled < -maxAmplitude-1) scaled = -maxAmplitude-1;

            audio[i] = (byte) (scaled & 0xFF);
            audio[i + 1] = (byte) ((scaled >> 8) & 0xFF);
        }
    }
}
