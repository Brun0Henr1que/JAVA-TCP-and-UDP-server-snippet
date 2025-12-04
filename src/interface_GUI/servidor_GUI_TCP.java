package interface_GUI;

import javax.swing.*;
import java.awt.*;
import java.net.*;
import controller.TCP_SERVER;

public class servidor_GUI_TCP {

    public static Socket socket;

    public static void main(String[] args) {

        JFrame main = new JFrame("Interface do servidor");
        main.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        main.setSize(700, 600); // Largura e altura da janela
        main.setLayout(new BorderLayout());

        JPanel painelLateral = new JPanel();
        painelLateral.setLayout(new BoxLayout(painelLateral, BoxLayout.Y_AXIS));
        painelLateral.setBackground(Color.LIGHT_GRAY);
        painelLateral.setPreferredSize(new Dimension(200, 400));

        JButton start = new JButton("Iniciar");
        JButton estatisticas = new JButton("Estats");
        start.setMinimumSize(new Dimension(100, 30)); // Largura e altura do botão
        start.setMaximumSize(new Dimension(100, 30));
        estatisticas.setMinimumSize(new Dimension(100, 30)); // Largura e altura do botão
        estatisticas.setMaximumSize(new Dimension(100, 30));
        start.setAlignmentX(Component.CENTER_ALIGNMENT);
        estatisticas.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel rotulo1 = new JLabel();
        rotulo1.setText("Escolha uma opção");
        rotulo1.setAlignmentX(Component.CENTER_ALIGNMENT);

        painelLateral.add(rotulo1);
        painelLateral.add(Box.createRigidArea(new Dimension(0, 10)));
        painelLateral.add(start);
        painelLateral.add(Box.createRigidArea(new Dimension(0, 10)));
        painelLateral.add(estatisticas);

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

        // Adicionando Funções aos botões
        start.addActionListener(e -> {
            Thread servidorThread = new Thread(() -> {
                try {
                    TCP_SERVER.main(args); // Inicia o servidor com outra thread (tive que fazer isso para não precisar refatorar o código)
                } catch (Exception ex) {
                    SwingUtilities.invokeLater(() -> {
                        JOptionPane.showMessageDialog(main, "Erro ao iniciar o servidor: " + ex.getMessage(),
                                "Erro", JOptionPane.ERROR_MESSAGE);
                    });
                }
            });
            servidorThread.start(); // Inicia a execução da thread
        });

        estatisticas.addActionListener(e -> {
            messageArea.setText(TCP_SERVER.exibirEstatisticas());
        });

        main.setVisible(true); // Tornar a janela visivel
    }
}
