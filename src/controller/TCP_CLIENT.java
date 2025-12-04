package controller;

import java.net.*;
import java.io.*;

public class TCP_CLIENT {
    private static Socket socket = null;
    private static DataOutputStream out = null;
    private static DataInputStream in = null;
    private static final String serverAddress = "127.0.0.1";
    private static final int serverPort = 7896;

    // Método para conectar ao servidor
    public static Socket conectar() throws IOException {
        Socket socket = new Socket(serverAddress, serverPort);
        socket.setKeepAlive(true);
        // socket.setSoTimeout(5000);

        // Inicializando as streams uma vez
        out = new DataOutputStream(socket.getOutputStream());
        in = new DataInputStream(socket.getInputStream());

        System.out.println("Conexão estabelecida com sucesso!");
        return socket;
    }

    public static void enviarMensagem(Socket socket, String texto) throws IOException {
        if (socket != null && !socket.isClosed()) {
            // Verifica se a saída está pronta para escrever
            if (out == null) {
                out = new DataOutputStream(socket.getOutputStream());
            }

            out.writeUTF(texto); // Envia a mensagem para o servidor
            out.flush(); // Garante que os dados sejam realmente enviados
            System.out.println("Mensagem enviada: " + texto);
        } else {
            throw new IOException("Socket fechado ou desconectado.");
        }
    }

    public static String receberResposta(Socket socket) throws IOException {
        String resposta = "";
        if (socket != null && !socket.isClosed()) {
            try {
                resposta = in.readUTF(); // Aguarda até que o servidor envie uma resposta
                System.out.println("Resposta recebida: " + resposta);
            } catch (EOFException e) {
                System.out.println("Conexão encerrada pelo servidor.");
            } catch (IOException e) {
                System.out.println("Erro de leitura do servidor: " + e.getMessage());
            }
        } else {
            throw new IOException("Socket fechado ou desconectado.");
        }
        return resposta;
    }

    // Método para desconectar do servidor
    public static void desconectar() {
        try {
            if (in != null)
                in.close();
            if (out != null)
                out.close();
            if (socket != null && !socket.isClosed())
                socket.close();
            System.out.println("Conexão encerrada com o servidor.");
        } catch (IOException e) {
            System.out.println("Erro ao fechar conexão: " + e.getMessage());
        }
    }
}
