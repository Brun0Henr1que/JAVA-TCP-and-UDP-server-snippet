package controller;

import java.net.*;
import java.io.*;

public class TCP_SERVER {
	private static int totalClientesConectados = 0;
    private static int mensagensProcessadas = 0;
    private static long tempoInicioServidor;

	public static void main(String Args[]) {
		tempoInicioServidor = System.currentTimeMillis();
		try {
			int serverPort = 7896;
			ServerSocket listenSocket = new ServerSocket(serverPort);
			System.out.println("Servidor iniciado na porta: " + serverPort);
			System.out.println("Aguardando conexão de cliente...");
			
			while(true) {
				Socket clientSocket = listenSocket.accept();
				incrementarClientes();
				System.out.println("Cliente conectado: " + clientSocket.getInetAddress());
				new ClientConnection(clientSocket);	
			}
		} catch(IOException e) {
			System.out.println("Erro ao inicializar o servidor: " + e.getMessage());
		}
	}

	public static String exibirEstatisticas() {
		String estastisticas = "===== Estatísticas do Servidor =====\nNúmero total de clientes conectados: " + getTotalClientesConectados() + "\n" + "Número total de mensagens processadas: " + getMensagensProcessadas() + "\n" + "Tempo de atividade do servidor: " + tempoAtividadeServidor();
		return estastisticas;
	}

	private synchronized static void incrementarClientes() {
        totalClientesConectados++;
    }

    public synchronized static void incrementarMensagens() {
        mensagensProcessadas++;
    }

	public static String tempoAtividadeServidor() {
        long tempoAtual = System.currentTimeMillis();
        long tempoAtivo = tempoAtual - tempoInicioServidor;
        long segundos = (tempoAtivo / 1000) % 60;
        long minutos = (tempoAtivo / (1000 * 60)) % 60;
        long horas = (tempoAtivo / (1000 * 60 * 60)) % 24;
        return String.format("%02d:%02d:%02d", horas, minutos, segundos);
    }

    public static int getTotalClientesConectados() {
        return totalClientesConectados;
    }

    public static int getMensagensProcessadas() {
        return mensagensProcessadas;
    }

	public static String inverterTexto(String texto) {
		String text = new String(texto);
		String inverted_text = new String();
		
		for (int i = text.length() - 1; i >= 0; i--) { // percorrer a string de trás para frente
			inverted_text += text.charAt(i);
		}
		
		return inverted_text; // retornando o texto invertido
	}
	
	public static String count(String texto) {
		return String.valueOf(texto.length());
	}
	
	public static String sum(String texto){
		String formated_text = texto.trim();
		float soma = 0;
		for(int i=0; i<formated_text.length(); i++){
			if(formated_text.charAt(i) != '+'){
				if(Character.isDigit(formated_text.charAt(i)) || formated_text.charAt(i) == '.'){
					float numero = Float.parseFloat(String.valueOf(formated_text.charAt(i)));
					soma = soma + numero;
				}
			}
		}
		return String.valueOf(soma);
	}
}

class ClientConnection extends Thread {
	private DataInputStream in;
	private DataOutputStream out;
	private Socket clientSocket;
	
	public ClientConnection(Socket aClientSocket) {
		try {
			clientSocket = aClientSocket;
			in = new DataInputStream(clientSocket.getInputStream());
			out = new DataOutputStream(clientSocket.getOutputStream());
			this.start();
		} catch (IOException e) {
			System.out.println("Erro ao criar conexão: " + e.getMessage());
		}
	}
	
	@Override
	public void run() {
		while(true){
			try {
				System.out.println("Aguardando mensagem do cliente...");
				String data = in.readUTF();
				String response = "";
				System.out.println("Mensagem recebida: " + data);
				TCP_SERVER.incrementarMensagens();
				if(data.startsWith("count(") && data.endsWith(")")){
					String conteudo = data.substring(6, data.length()-1);
					response = TCP_SERVER.count(conteudo);
				}else if(data.startsWith("invert(") && data.endsWith(")")){
					String conteudo = data.substring(7, data.length()-1);
					response = TCP_SERVER.inverterTexto(conteudo);
				}else if(data.startsWith("sum(") && data.endsWith(")")){
					String conteudo = data.substring(4, data.length()-1);
					response = TCP_SERVER.sum(conteudo);
				}else{
					System.out.println("Erro");
				}
				
				out.writeUTF(response);
				out.flush();
				System.out.println("Resposta enviada ao cliente: " + response);
			} catch(EOFException e) {
				System.out.println("Conexão encerrada pelo cliente ");
				break;
			} catch (IOException e) {
				System.out.println("Erro de I/O " + e.getMessage());
				break;
			}
		}
	}
}
