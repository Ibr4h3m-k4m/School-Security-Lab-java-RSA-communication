import java.io.*;
import java.math.BigInteger;
import java.net.*;
import java.security.SecureRandom;
import java.util.Scanner;

public class RSAClient {
    public static void main(String[] args) {
        try {
            Socket socket = new Socket("localhost", 7777);

            // Receive public key from server
            ObjectInputStream inputStream = new ObjectInputStream(socket.getInputStream());
            BigInteger publicKey = (BigInteger) inputStream.readObject();
            BigInteger modulus = (BigInteger) inputStream.readObject();

            // Generate random session key
            BigInteger sessionKey = new BigInteger(256, new SecureRandom());

            // Encrypt the session key with the server's public key
            RSAEncryption rsa = new RSAEncryption();
            rsa.publicKey = publicKey;
            rsa.modulus = modulus;// il faut meme modulus 
            BigInteger encryptedSessionKey = rsa.encrypt(sessionKey);

            // Send the encrypted session key to the server
            ObjectOutputStream outputStream = new ObjectOutputStream(socket.getOutputStream());
            outputStream.writeObject(encryptedSessionKey);

            // Get user input for the message
            Scanner scanner = new Scanner(System.in);
            System.out.print("Enter your message: ");
            String message = scanner.nextLine();

            // Encrypt and print the message using RC4
            RC4 rc4 = new RC4(sessionKey.toByteArray());
            // System.out.println("rc4 : " + rc4);

            // Print the original message to the console
            System.out.println("Original Message: " + message);

            // Encrypt the message using RC4
            byte[] encryptedMessage = rc4.encrypt(message.getBytes());

            // Print the encrypted message (optional)
            System.out.println("RC4 Encrypted Message: " + new String(encryptedMessage, "UTF-8"));

            // Send the encrypted message to the server
            outputStream.writeObject(encryptedMessage);

            socket.close();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
}
