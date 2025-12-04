package interface_GUI;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.io.IOException;
import java.net.*;

import controller.TCP_CLIENT;
import controller.UDP_CLIENT;

public class cliente_GUI {

    public static Socket socket;
    public static String btnEscolhido = "";

    public static void main(String[] args) {

        JFrame main = new JFrame("Servidor Local");
        main.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        main.setSize(700, 600); // Largura e altura da janela
        main.setLayout(new BorderLayout());

        JPanel painelLateral = new JPanel();
        painelLateral.setLayout(new BoxLayout(painelLateral, BoxLayout.Y_AXIS));
        painelLateral.setBackground(Color.LIGHT_GRAY);
        painelLateral.setPreferredSize(new Dimension(200, 400));

        JButton btnTCP = new JButton("TCP");
        JButton btnUDP = new JButton("UDP");
        btnTCP.setMinimumSize(new Dimension(100, 30)); // Largura e altura do botão
        btnTCP.setMaximumSize(new Dimension(100, 30));
        btnUDP.setMinimumSize(new Dimension(100, 30)); // Largura e altura do botão
        btnUDP.setMaximumSize(new Dimension(100, 30));
        btnTCP.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnUDP.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel rotulo1 = new JLabel();
        rotulo1.setText("Escolha um protocolo.");
        rotulo1.setAlignmentX(Component.CENTER_ALIGNMENT);

        painelLateral.add(rotulo1);
        painelLateral.add(Box.createRigidArea(new Dimension(0, 10)));
        painelLateral.add(btnTCP);
        painelLateral.add(Box.createRigidArea(new Dimension(0, 10)));
        painelLateral.add(btnUDP);

        main.add(painelLateral, BorderLayout.WEST);

        JPanel painelCentral = new JPanel();
        painelCentral.setLayout(new BoxLayout(painelCentral, BoxLayout.Y_AXIS));
        painelCentral.setBackground(Color.WHITE);

        JLabel rotulo = new JLabel();
        rotulo.setText("Informações");
        painelCentral.add(rotulo); // adicionando o label ao painel
        rotulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Área de texto para exibir as mensagens
        JTextArea messageArea = new JTextArea();
        messageArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(messageArea);
        main.add(scrollPane, BorderLayout.CENTER);

        // Painel inferior para entrada de texto e botão de envio
        JPanel inputPanel = new JPanel(new BorderLayout());
        JTextField inputField = new JTextField();
        JButton sendButton = new JButton("Enviar");
        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        main.add(inputPanel, BorderLayout.SOUTH);

        // Adicionando Funções aos botões
        btnTCP.addActionListener(e -> {
            btnEscolhido = "TCP";
            if (socket == null || socket.isClosed()) {
                try {
                    socket = TCP_CLIENT.conectar();
                } catch (IOException e1) {
                    e1.printStackTrace();
                }
                if (socket != null) {
                    messageArea.append("Opção selecionada: TCP \n");
                    messageArea.append("Conectando ao servidor no ip: " + socket.getInetAddress() + "\n");
                    messageArea.append("Use os comandos [count(),sum() e invert()]\n");
                } else {
                    messageArea.append("Erro ao conectar ao servidor.\n");
                }
            } else {
                messageArea.append("Já conectado ao servidor.\n");
            }
        });

        sendButton.addActionListener(event -> {
            if ("TCP".equals(btnEscolhido)) {
                if (socket != null && !socket.isClosed()) {
                    String comando = inputField.getText();
                    try {
                        TCP_CLIENT.enviarMensagem(socket, comando);
                        messageArea.append("Resposta: " + TCP_CLIENT.receberResposta(socket) + "\n");
                        inputField.setText("");
                    } catch (IOException e1) {
                        messageArea.append("Erro ao enviar mensagem: " + e1.getMessage() + "\n");
                    }
                } else {
                    messageArea.append("Conexão com o servidor não está aberta. Clique em TCP para conectar.\n");
                }
            } else {
                String comando = inputField.getText();
                try {
                    UDP_CLIENT.enviarMensagem(comando);
                    messageArea.append("Resposta: " + UDP_CLIENT.receberResposta() + "\n");
                    inputField.setText("");
                } catch (Exception e1) {
                    messageArea.append("Erro ao enviar mensagem: " + e1.getMessage() + "\n");
                }
            }

        });

        btnUDP.addActionListener(e -> {
            btnEscolhido = "UDP";
            try {
                UDP_CLIENT.conectar();
            } catch (IOException e1) {
                e1.printStackTrace();
            } catch (Exception e1) {
                e1.getMessage();
            }
            messageArea.append("Opção selecionada: UDP \n");
            messageArea.append("Conectando ao servidor\n");
            messageArea.append("Use os comandos [upper(),minor(),invert(),sum(), sub(), mul(), ping(), time()]\n");
        });

        main.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                TCP_CLIENT.desconectar();
                UDP_CLIENT.desconectar();
                System.exit(0);
                super.windowClosing(e);
            }
        });

        main.setVisible(true); // Tornar a janela visivel
    }
}
