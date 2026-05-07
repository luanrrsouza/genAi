package acc.br.GenAi.runner;

import acc.br.GenAi.service.ChatService;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Dimension;

@Component
public class ChatRunner implements CommandLineRunner {

    private final ChatService chatService;

    public ChatRunner(ChatService chatService) {
        this.chatService = chatService;
    }

    @Override
    public void run(String @NonNull ... args) {
        String prompt = JOptionPane.showInputDialog(
                null,
                "O que você deseja hoje?",
                "AccenturIA",
                JOptionPane.QUESTION_MESSAGE
        );

        if (prompt == null || prompt.isBlank()) {
            JOptionPane.showMessageDialog(
                    null,
                    "Nenhum comando foi digitado.",
                    "Aviso",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        JDialog loadingDialog = createLoadingDialog();

        SwingWorker<String, Void> worker = new SwingWorker<>() {

            @Override
            protected String doInBackground() {
                return chatService.chat(prompt);
            }

            @Override
            protected void done() {
                loadingDialog.dispose();

                try {
                    String response = get();

                    JOptionPane.showMessageDialog(
                            null,
                            response,
                            "Resposta da AccenturIA",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                } catch (Exception error) {
                    String friendlyMessage = getFriendlyErrorMessage(error);

                    JOptionPane.showMessageDialog(
                            null,
                            friendlyMessage,
                            "Ops! Algo deu errado",
                            JOptionPane.WARNING_MESSAGE
                    );
                }
            }
        };

        worker.execute();
        loadingDialog.setVisible(true);
    }

    private JDialog createLoadingDialog() {
        JDialog dialog = new JDialog();
        dialog.setTitle("AccenturIA");
        dialog.setModal(true);
        dialog.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
        dialog.setSize(new Dimension(300, 120));
        dialog.setLocationRelativeTo(null);

        JLabel label = new JLabel("Pensando...", SwingConstants.CENTER);
        dialog.add(label, BorderLayout.CENTER);

        return dialog;
    }

    private String getFriendlyErrorMessage(Exception error) {
        Throwable rootCause = getRootCause(error);

        if (rootCause != null && rootCause.getMessage() != null) {
            String message = rootCause.getMessage();

            if (message.contains("429") || message.toLowerCase().contains("quota")) {
                return "No momento, o limite de uso da IA foi atingido.\n\n"
                        + "Tente novamente mais tarde ou verifique a chave da API.";
            }

            if (message.contains("503") || message.toLowerCase().contains("high demand")) {
                return "A AccenturIA está recebendo muitas solicitações no momento.\n\n"
                        + "Tente novamente em alguns instantes.";
            }

            if (message.toLowerCase().contains("api key")) {
                return "Não foi possível autenticar com a IA.\n\n"
                        + "Verifique se a chave da API está configurada corretamente.";
            }
        }

        return "Não foi possível gerar a resposta agora.\n\n"
                + "Tente novamente em alguns instantes.";
    }

    private Throwable getRootCause(Throwable error) {
        Throwable cause = error;

        while (cause.getCause() != null) {
            cause = cause.getCause();
        }

        return cause;
    }
}