import java.awt.BorderLayout;
import java.awt.Font;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class SmartAIChatbot extends JFrame {

    private static final String API_KEY = "YOUR_OPENAI_API_KEY";
    private final JTextArea chatArea;
    private final JTextField inputField;
    private final JButton sendButton;

    private final HttpClient client = HttpClient.newHttpClient();
    public SmartAIChatbot() {

        setTitle("AI Chatbot - Priyanshu");
        setSize(650, 500);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        chatArea = new JTextArea();
        chatArea.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(chatArea);

        inputField = new JTextField();
        inputField.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        sendButton = new JButton("Send");

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(inputField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);

        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        sendButton.addActionListener(e -> sendMessage());
        inputField.addActionListener(e -> sendMessage());
    }

    private void sendMessage() {

        String userText = inputField.getText().trim();
        if (userText.isEmpty()) return;

        appendMessage("You", userText);
        inputField.setText("");

        showTyping();

        new Thread(() -> {

            try {

                String response = getGPTResponse(userText);

                SwingUtilities.invokeLater(() -> {

                    removeTyping();
                    appendMessage("AI", response);

                });

            } catch (Exception e) {

                SwingUtilities.invokeLater(() -> {

                    removeTyping();
                    appendMessage("AI", "Error: " + e.getMessage());

                });

            }

        }).start();
    }

    private void appendMessage(String sender, String message) {

        chatArea.append(sender + ": " + message + "\n\n");

        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }

    private void showTyping() {
        chatArea.append("ChatBot is typing...\n\n");
    }

    private void removeTyping() {

        String text = chatArea.getText();
        chatArea.setText(text.replace("ChatBot is typing...\n\n", ""));
    }

    private String getGPTResponse(String prompt) throws Exception {

        String requestBody = "{"
                + "\"model\":\"gpt-4.1-mini\","
                + "\"input\":\"" + escape(prompt) + "\""
                + "}";

        HttpRequest request = HttpRequest.newBuilder()

                .uri(URI.create("https://api.openai.com/v1/responses"))

                .header("Content-Type", "application/json")

                .header("Authorization", "Bearer " + API_KEY)

                .POST(HttpRequest.BodyPublishers.ofString(requestBody, StandardCharsets.UTF_8))

                .build();

        HttpResponse<String> response =
                client.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            return "API Error: " + response.body();
        }

        return parseResponse(response.body());
    }

    private String escape(String text) {

        return text.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n");
    }

    private String parseResponse(String json) {

        String key = "\"text\":\"";

        int index = json.indexOf(key);

        if (index == -1) return "No response";

        int start = index + key.length();

        int end = json.indexOf("\"", start);

        return json.substring(start, end)
                .replace("\\n", "\n")
                .replace("\\\"", "\"")
                .trim();
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            new SmartAIChatbot().setVisible(true);

        });
    }
}
