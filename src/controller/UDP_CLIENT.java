package controller;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class UDP_CLIENT {

    private static DatagramSocket socket = null;
    private static InetAddress serverAddress = null;
    private static final int serverPort = 7842;

    // Método para conectar ao servidor
    public static void conectar() throws Exception {
        socket = new DatagramSocket();
        serverAddress = InetAddress.getByName("127.0.0.1");
        System.out.println("Conexão UDP inicializada.");
    }

    // Método para enviar mensagem ao servidor
    public static void enviarMensagem(String mensagem) throws Exception {
        if (socket == null || socket.isClosed()) {
            throw new Exception("Socket não está conectado. Use o método conectar() primeiro.");
        }
        byte[] buffer = mensagem.getBytes();
        DatagramPacket packet = new DatagramPacket(buffer, buffer.length, serverAddress, serverPort);
        socket.send(packet);
        System.out.println("Mensagem enviada: " + mensagem);
    }

    // Método para receber resposta do servidor
    public static String receberResposta() throws Exception {
        if (socket == null || socket.isClosed()) {
            throw new Exception("Socket não está conectado. Use o método conectar() primeiro.");
        }
        byte[] responseBuffer = new byte[1024];
        DatagramPacket responsePacket = new DatagramPacket(responseBuffer, responseBuffer.length);
        socket.receive(responsePacket); // Aguarda a resposta do servidor
        String resposta = new String(responsePacket.getData(), 0, responsePacket.getLength());
        System.out.println("Resposta recebida: " + resposta);
        return resposta;
    }

    // Método para desconectar do servidor
    public static void desconectar() {
        if (socket != null && !socket.isClosed()) {
            socket.close();
            System.out.println("Conexão UDP encerrada.");
        }
    }
}
