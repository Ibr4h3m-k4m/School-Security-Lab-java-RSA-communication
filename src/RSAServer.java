import java.io.*;
import java.math.BigInteger;
import java.net.*;
import java.security.SecureRandom;

public class RSAServer {
    public static void main(String[] args) {
        try {
            ServerSocket serverSocket = new ServerSocket(7777);
            System.out.println("Server is running...");

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("New client connected: " + clientSocket);

                // Handle client communication in a separate thread
                new Thread(new RSAServerThread(clientSocket)).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

class RSAServerThread implements Runnable {
    private Socket clientSocket;

    public RSAServerThread(Socket clientSocket) {
        this.clientSocket = clientSocket;
    }

    public void run() {
        try {
            // Generate RSA key pair
            RSAEncryption rsa = new RSAEncryption();
            rsa.generateKeyPair();

            System.out.println("public key " + rsa.getPublicKey());

            // Send public key to client
            ObjectOutputStream outputStream = new ObjectOutputStream(clientSocket.getOutputStream());
            outputStream.writeObject(rsa.getPublicKey());
            outputStream.writeObject(rsa.getModulus());

            // Receive encrypted session key from client
            ObjectInputStream inputStream = new ObjectInputStream(clientSocket.getInputStream());
            BigInteger encryptedSessionKey = (BigInteger) inputStream.readObject();

            // Decrypt the session key
            BigInteger sessionKey = rsa.decrypt(encryptedSessionKey);
            System.out.println("---------------------------");
            System.out.println("The Decrypted sessionKey is:" + sessionKey);


            // Initialize RC4 with the session key
            RC4 rc4 = new RC4(sessionKey.toByteArray());

            // Receive encrypted message from client
            byte[] encryptedMessage = (byte[]) inputStream.readObject();
            System.out.println("---------------------------");
            System.out.println("encryptedMessage " + encryptedMessage);

            String receivedMessage = new String(encryptedMessage, "UTF-8");

            System.out.println("Received Message: " + receivedMessage);
            // Decrypt and print the message
            byte[] decryptedMessage = rc4.decrypt(encryptedMessage);
            System.out.println("Decrypted Message: " + new String(decryptedMessage));

            clientSocket.close();
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
}