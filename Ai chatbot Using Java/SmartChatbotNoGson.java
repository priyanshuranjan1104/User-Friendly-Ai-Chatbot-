import java.awt.*;
import java.awt.event.ActionEvent;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import javax.swing.*;

public class SmartChatbotNoGson extends JFrame {

    private static final String OPENAI_API_KEY = "sk-uvwxijklmnop1234uvwxijklmnop1234uvwxijkl";

    private JTextArea chatArea;
    private JTextField inputField;
    private JButton sendButton;

    private final HttpClient httpClient = HttpClient.newHttpClient();

    public SmartChatbotNoGson() {
        setTitle("Smart ChatBot (No Gson)");
        setSize(600, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(chatArea);

        inputField = new JTextField();
        sendButton = new JButton("Send");

        JPanel inputPanel = new JPanel(new BorderLayout());
        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);

        add(scrollPane, BorderLayout.CENTER);
        add(inputPanel, BorderLayout.SOUTH);

        sendButton.addActionListener(this::sendMessage);
        inputField.addActionListener(this::sendMessage);
    }

    private void sendMessage(ActionEvent e) {
        String userInput = inputField.getText().trim();
        if (userInput.isEmpty()) return;

        appendChat("You: " + userInput);
        inputField.setText("");
        sendButton.setEnabled(false);

        new Thread(() -> {
            try {
                String botResponse = getGPTResponse(userInput);
                appendChat("ChatBot: " + botResponse);
            } catch (Exception ex) {
                appendChat("ChatBot: Sorry, something went wrong.");
                ex.printStackTrace();
            } finally {
                sendButton.setEnabled(true);
            }
        }).start();
    }

    private void appendChat(String message) {
        SwingUtilities.invokeLater(() -> {
            chatArea.append(message + "\n\n");
            chatArea.setCaretPosition(chatArea.getDocument().getLength());
        });
    }

    private String getGPTResponse(String prompt) throws Exception {
        // Build JSON request body manually
        String jsonRequest = "{"
                + "\"model\":\"gpt-3.5-turbo\","
                + "\"messages\":[{\"role\":\"user\",\"content\":\"" + escapeJson(prompt) + "\"}]"
                + "}";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://api.openai.com/v1/chat/completions"))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + OPENAI_API_KEY)
                .POST(HttpRequest.BodyPublishers.ofString(jsonRequest, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("API returned status code " + response.statusCode() + ": " + response.body());
        }

        return parseResponse(response.body());
    }

    // Simple JSON escape for quotes and backslashes
    private String escapeJson(String text) {
        return text.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    // Very basic JSON parsing to extract the "content" field of the first choice
    private String parseResponse(String json) {
        // Look for "content":"...response..."
        String searchKey = "\"content\":\"";
        int index = json.indexOf(searchKey);
        if (index == -1) return "Sorry, I couldn't parse the response.";

        int start = index + searchKey.length();
        int end = start;

        StringBuilder content = new StringBuilder();
        boolean escape = false;

        while (end < json.length()) {
            char c = json.charAt(end);
            if (escape) {
                // Handle escaped characters
                if (c == 'n') content.append('\n');
                else if (c == 't') content.append('\t');
                else if (c == 'r') content.append('\r');
                else content.append(c);
                escape = false;
            } else {
                if (c == '\\') {
                    escape = true;
                } else if (c == '"') {
                    break;
                } else {
                    content.append(c);
                }
            }
            end++;
        }

        return content.toString().trim();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SmartChatbotNoGson chatbot = new SmartChatbotNoGson();
            chatbot.setVisible(true);
        });
    }
}
