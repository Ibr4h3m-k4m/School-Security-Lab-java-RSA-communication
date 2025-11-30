public class RC4 {
    private byte[] S = new byte[256];
    private int i, j;

    public RC4(byte[] key) {
        for (i = 0; i < 256; i++) {
            S[i] = (byte) i;
        }

        j = 0;

        for (i = 0; i < 256; i++) {
            j = (j + S[i] + key[i % key.length]) & 0xFF;
            swap(S, i, j);
        }

        i = j = 0;
    }

    private void swap(byte[] arr, int i, int j) {
        byte temp = arr[i];
        arr[i] = arr[j];
        arr[j] = temp;
    }

    public byte[] encrypt(byte[] input) {
        byte[] output = new byte[input.length];
        for (int k = 0; k < input.length; k++) {
            i = (i + 1) & 0xFF;
            j = (j + S[i]) & 0xFF;
            swap(S, i, j);
            int t = (S[i] + S[j]) & 0xFF;
            output[k] = (byte) (input[k] ^ S[t]);
        }
        return output;
    }

    public byte[] decrypt(byte[] input) {
        return encrypt(input);
    }
}
