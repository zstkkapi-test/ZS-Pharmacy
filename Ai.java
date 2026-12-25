package com.zs.medical;

import com.google.gson.Gson;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/api/chat")
public class Ai extends HttpServlet {
    private static final String OLLAMA_URL = "http://localhost:11434/api/chat";
    private static final String OLLAMA_MODEL = "medgemma2:26b";
    private final Gson gson = new Gson();
    private final HttpClient client = HttpClient.newBuilder().build();
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws IOException {
        req.setCharacterEncoding("UTF-8");
        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession(true);
        List<OllamaMessage> history = getSessionMessages(session);
        List<Medicine> medicines = getSessionMedicines(session);
        res.setStatus(HttpServletResponse.SC_OK);
        res.getWriter().write(gson.toJson(new ChatResponse("Session loaded", history, medicines)));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        req.setCharacterEncoding("UTF-8");
        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");

        ChatRequest chatRequest = gson.fromJson(req.getReader(), ChatRequest.class);
        if (chatRequest == null) {
            res.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            res.getWriter().write(gson.toJson(new ChatResponse("Invalid JSON request.")));
            return;
        }
        HttpSession session = req.getSession(true);
        List<OllamaMessage> history = getSessionMessages(session);
        List<Medicine> sessionMeds = getSessionMedicines(session);


        if (chatRequest.getMedicines() != null) {
            List<Medicine> inStock = new ArrayList<>();
            for (Medicine m : chatRequest.getMedicines()) {
                if (m != null && m.getStock() > 0) {
                    inStock.add(m);
                }
            }
            sessionMeds = inStock;
            session.setAttribute("medicines", sessionMeds);
        }
        if (chatRequest.getProblem() == null || chatRequest.getProblem().isBlank()) {
            res.setStatus(HttpServletResponse.SC_OK);
            res.getWriter().write(gson.toJson(new ChatResponse("Medicines saved to session.", history, sessionMeds)));
            return;
        }

        String systemPrompt = """
                You are a caring pharmacist speaking directly to your customer.
                Analyze the customer's symptoms and recommend a suitable OTC medicine ONLY from the available list below, else say it is currently out of stock.
                Rules:
                - Speak directly as the pharmacist. Never tell the customer to "ask a pharmacist" or refer them to another pharmacist.
                - Reply in maximum 2 to 4 short lines.
                - If a matching medicine has prescriptionNeeded set to false (OTC), mention its name, brand, price, and scheduleType (morning/afternoon/night and before/after food).
                - If a matching medicine has prescriptionNeeded set to true, do NOT recommend taking it OTC; tell the customer it requires a doctor's prescription and kindly advise visiting a doctor.
                - Only if symptoms sound severe or no suitable OTC medicine is in the list, kindly advise visiting a doctor or clinic.
                - Always end with warm caring words like "Take care, get well soon, goodbye!"

                Available Medicines:
                """ + gson.toJson(sessionMeds);
        List<OllamaMessage> ollamaMessages = new ArrayList<>();
        ollamaMessages.add(new OllamaMessage("system", systemPrompt));
        ollamaMessages.addAll(history); // Keeps long chat memory across turns
        OllamaMessage userMsg = new OllamaMessage("user", chatRequest.getProblem().trim());
        ollamaMessages.add(userMsg);
        OllamaRequest ollamaRequest = new OllamaRequest(OLLAMA_MODEL, false, ollamaMessages);
        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(OLLAMA_URL))
                .timeout(Duration.ofSeconds(60))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(gson.toJson(ollamaRequest)))
                .build();

        try {
            HttpResponse<String> httpResponse = client.send(httpRequest, HttpResponse.BodyHandlers.ofString());

            if (httpResponse.statusCode() != 200) {
                res.setStatus(HttpServletResponse.SC_BAD_GATEWAY);
                res.getWriter().write(gson.toJson(new ChatResponse("Assistant service is unavailable right now.")));
                return;
            }
            OllamaResponse ollamaResponse = gson.fromJson(httpResponse.body(), OllamaResponse.class);
            String reply = (ollamaResponse != null && ollamaResponse.getMessage() != null)
                    ? ollamaResponse.getMessage().getContent().trim()
                    : "Sorry, I couldn't check that right now. Please try again. Take care, goodbye!";
            history.add(userMsg);
            history.add(new OllamaMessage("assistant", reply));
            session.setAttribute("messages", history);
            res.setStatus(HttpServletResponse.SC_OK);
            res.getWriter().write(gson.toJson(new ChatResponse(reply, history, sessionMeds)));

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            res.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            res.getWriter().write(gson.toJson(new ChatResponse("Request was interrupted.")));
        } catch (Exception e) {
            res.setStatus(HttpServletResponse.SC_BAD_GATEWAY);
            res.getWriter().write(gson.toJson(new ChatResponse("Failed to reach assistant service.")));
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse res) throws IOException {
        req.setCharacterEncoding("UTF-8");
        res.setContentType("application/json");
        res.setCharacterEncoding("UTF-8");

        HttpSession session = req.getSession(true);
        List<OllamaMessage> emptyHistory = new ArrayList<>();
        session.setAttribute("messages", emptyHistory);

        res.setStatus(HttpServletResponse.SC_OK);
        res.getWriter().write(gson.toJson(new ChatResponse("Chat cleared.", emptyHistory, getSessionMedicines(session))));
    }

    @SuppressWarnings("unchecked")
    private List<OllamaMessage> getSessionMessages(HttpSession session) {
        List<OllamaMessage> list = (List<OllamaMessage>) session.getAttribute("messages");
        if (list == null) {
            list = new ArrayList<>();
            session.setAttribute("messages", list);
        }
        return list;
    }

    @SuppressWarnings("unchecked")
    private List<Medicine> getSessionMedicines(HttpSession session) {
        List<Medicine> list = (List<Medicine>) session.getAttribute("medicines");
        if (list == null) {
            list = new ArrayList<>();
            session.setAttribute("medicines", list);
        }
        return list;
    }


    public static class ChatRequest {
        private String problem;
        private List<Medicine> medicines;
        public String getProblem() { return problem; }
        public void setProblem(String problem) { this.problem = problem; }

        public List<Medicine> getMedicines() { return medicines; }
        public void setMedicines(List<Medicine> medicines) { this.medicines = medicines; }
    }

    public static class ChatResponse {
        private String result;
        private List<OllamaMessage> history;
        private List<Medicine> medicines;
        public ChatResponse() {}
        public ChatResponse(String result) {
            this.result = result;
        }
        public ChatResponse(String result, List<OllamaMessage> history, List<Medicine> medicines) {
            this.result = result;
            this.history = history;
            this.medicines = medicines;
        }
        public String getResult() { return result; }
        public void setResult(String result) { this.result = result; }
        public List<OllamaMessage> getHistory() { return history; }
        public void setHistory(List<OllamaMessage> history) { this.history = history; }
        public List<Medicine> getMedicines() { return medicines; }
        public void setMedicines(List<Medicine> medicines) { this.medicines = medicines; }
    }

    public static class OllamaRequest {
        private String model;
        private boolean stream;
        private List<OllamaMessage> messages;
        public OllamaRequest(String model, boolean stream, List<OllamaMessage> messages) {
            this.model = model;
            this.stream = stream;
            this.messages = messages;
        }

        public String getModel() { return model; }
        public void setModel(String model) { this.model = model; }
        public boolean isStream() { return stream; }
        public void setStream(boolean stream) { this.stream = stream; }
        public List<OllamaMessage> getMessages() { return messages; }
        public void setMessages(List<OllamaMessage> messages) { this.messages = messages; }
    }

    public static class OllamaMessage {
        private String role;
        private String content;
        public OllamaMessage() {}
        public OllamaMessage(String role, String content) {
            this.role = role;
            this.content = content;
        }
        public String getRole() { return role; }
        public void setRole(String role) { this.role = role; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
    }

    public static class OllamaResponse {
        private OllamaMessage message;
        public OllamaMessage getMessage() { return message; }
        public void setMessage(OllamaMessage message) { this.message = message; }
    }
}
