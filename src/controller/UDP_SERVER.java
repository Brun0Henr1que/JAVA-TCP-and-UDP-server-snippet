package controller;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class UDP_SERVER {
    private static int totalClientesConectados = 0;
    private static int mensagensProcessadas = 0;
    private static long tempoInicioServidor;

    public static void main(String[] args) {
        tempoInicioServidor = System.currentTimeMillis();
        try {
            int porta = 7842;
            DatagramSocket serverSocket = new DatagramSocket(porta);
            System.out.println("Servidor UDP iniciado na porta: " + porta);

            while (true) {
                byte[] receiveBuffer = new byte[1024];
                DatagramPacket receivePacket = new DatagramPacket(receiveBuffer, receiveBuffer.length);
                serverSocket.receive(receivePacket);

                String clientMessage = new String(receivePacket.getData(), 0, receivePacket.getLength());
                InetAddress clientAddress = receivePacket.getAddress();
                int clientPort = receivePacket.getPort();

                incrementarMensagens();
                System.out.println("Mensagem recebida: " + clientMessage);
                System.out.println("Cliente: " + clientAddress + ":" + clientPort);

                // Processar a mensagem
                String responseMessage = processarMensagem(clientMessage);

                // Enviar resposta
                byte[] responseBuffer = responseMessage.getBytes();
                DatagramPacket responsePacket = new DatagramPacket(responseBuffer, responseBuffer.length, clientAddress, clientPort);
                serverSocket.send(responsePacket);

                System.out.println("Resposta enviada ao cliente.");
            }
        } catch (Exception e) {
            System.out.println("Erro no servidor UDP: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static String exibirEstatisticas() {
        String estatisticas = "===== Estatísticas do Servidor UDP =====\n" +
                "Número total de mensagens processadas: " + getMensagensProcessadas() + "\n" +
                "Tempo de atividade do servidor: " + tempoAtividadeServidor();
        return estatisticas;
    }

    private synchronized static void incrementarMensagens() {
        mensagensProcessadas++;
    }

    private static String tempoAtividadeServidor() {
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

    private static String processarMensagem(String mensagem) {
        if (mensagem.startsWith("upper(") && mensagem.endsWith(")")) {
            String conteudo = mensagem.substring(6, mensagem.length() - 1);
            return upp(conteudo);
        } else if (mensagem.startsWith("invert(") && mensagem.endsWith(")")) {
            String conteudo = mensagem.substring(7, mensagem.length() - 1);
            return inverterTexto(conteudo);
        } else if (mensagem.startsWith("sum(") && mensagem.endsWith(")")) {
            String conteudo = mensagem.substring(4, mensagem.length() - 1);
            return sum(conteudo);
        } else if (mensagem.startsWith("sub(") && mensagem.endsWith(")")) {
            String conteudo = mensagem.substring(4, mensagem.length() - 1);
            return subtract(conteudo);
        } else if (mensagem.startsWith("mul(") && mensagem.endsWith(")")) {
            String conteudo = mensagem.substring(4, mensagem.length() - 1);
            return multiplicacao(conteudo);
        } else if (mensagem.equals("time()")) {
            return tempoAtividadeServidor();
        } else if(mensagem.startsWith("minor(") && mensagem.endsWith(")")){
			String conteudo = mensagem.substring(6, mensagem.length() - 1);
			return min(conteudo);
		} else if(mensagem.equals("ping()")){
			return "pong";
		} else {
            return "Comando inválido.";
        }
    }

    public static String inverterTexto(String texto) {
        StringBuilder inverted = new StringBuilder(texto);
        return inverted.reverse().toString();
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

	public static String subtract(String texto) {
		String formatedText = texto.trim();
		String[] numeros = formatedText.split("-");
		
		try {
			float resultado = Float.parseFloat(numeros[0].trim());
			
			for (int i = 1; i < numeros.length; i++) {
				resultado -= Float.parseFloat(numeros[i].trim());
			}
			return String.valueOf(resultado);
		} catch (NumberFormatException e) {
			return "Erro: entrada inválida para subtração.";
		}
	}

	public static String multiplicacao(String texto) {
		String formatedText = texto.trim();
		String[] numeros = formatedText.split("\\*"); 
		
		try {
			float resultado = Float.parseFloat(numeros[0].trim());
			
			for (int i = 1; i < numeros.length; i++) {
				resultado *= Float.parseFloat(numeros[i].trim());
			}
			return String.valueOf(resultado);
		} catch (NumberFormatException e) {
			return "Erro: entrada inválida para multiplicação.";
		}
	}

	public static String upp(String texto){
		return texto.toUpperCase();
	}

	public static String min(String texto){
		return texto.toLowerCase();
	}
}
