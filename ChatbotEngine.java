package com.synora.ai;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ChatbotEngine {

    private final NlpEngine nlp = new NlpEngine();
    private final List<String[]> faq = new ArrayList<>();

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    private static final String ML_API =
            "http://127.0.0.1:5000/predict";

    private final Map<String, String> answers = new HashMap<>();

    public ChatbotEngine() {
        loadFaq();
        loadAnswers();
    }

    // =====================================
    // LOAD FAQ
    // =====================================

    private void loadFaq() {
        try (InputStream in = getClass()
                .getResourceAsStream("/knowledge/faq.txt")) {

            if (in == null) {
                System.out.println("FAQ file not found!");
                return;
            }

            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(in, StandardCharsets.UTF_8))) {

                String line;

                while ((line = br.readLine()) != null) {

                    if (line.isBlank() || line.startsWith("#"))
                        continue;

                    String[] parts = line.split("\\|", 2);

                    if (parts.length == 2)
                        faq.add(parts);
                }
            }

            System.out.println("FAQ loaded: " + faq.size());

        } catch (IOException e) {
            System.out.println("FAQ loading error: " + e.getMessage());
        }
    }

    // =====================================
    // INTENT ANSWERS
    // =====================================

    private void loadAnswers() {

        answers.put("java",
                "Java is a high-level, object-oriented programming language. It is platform-independent and widely used for desktop, web and enterprise applications.");

        answers.put("python",
                "Python is a high-level, interpreted programming language known for its simple syntax. It is used in AI, machine learning, data science and web development.");

        answers.put("programming",
                "Programming is the process of writing instructions that tell a computer how to perform specific tasks.");

        answers.put("oop",
                "Object-Oriented Programming is based on classes and objects. Its four main principles are Encapsulation, Inheritance, Polymorphism and Abstraction.");

        answers.put("inheritance",
                "Inheritance allows one class to acquire the properties and methods of another class. It promotes code reuse in Java.");

        answers.put("polymorphism",
                "Polymorphism means one interface can have multiple forms of behaviour. Java supports compile-time and runtime polymorphism.");

        answers.put("encapsulation",
                "Encapsulation combines data and methods inside a class and protects data using access modifiers such as private and public.");

        answers.put("abstraction",
                "Abstraction hides implementation details and displays only essential features. Java supports abstraction through abstract classes and interfaces.");

        answers.put("class",
                "A class is a blueprint used to create objects. It defines fields, constructors and methods.");

        answers.put("object",
                "An object is an instance of a class. It has state, behaviour and identity.");

        answers.put("constructor",
                "A constructor is a special member of a Java class used to initialize objects. It has the same name as its class.");

        answers.put("method",
                "A method is a block of code that performs a particular task. Methods improve code reuse and organization.");

        answers.put("array",
                "An array stores multiple values of the same data type in a fixed-size structure.");

        answers.put("arraylist",
                "ArrayList is a resizable collection in Java. It allows elements to be added, removed and accessed dynamically.");

        answers.put("algorithm",
                "An algorithm is a finite sequence of well-defined steps used to solve a problem.");

        answers.put("machine_learning",
                "Machine Learning is a branch of Artificial Intelligence where computers learn patterns from data to make predictions or decisions.");

        answers.put("artificial_intelligence",
                "Artificial Intelligence enables machines to perform tasks that normally require human intelligence, such as learning and problem-solving.");

        answers.put("nlp",
                "Natural Language Processing is a branch of AI that helps computers understand, process and respond to human language.");

        answers.put("chatbot",
                "A chatbot is a software application that communicates with users through text or voice. SYNORA is an example of a Java-based chatbot.");

        answers.put("database",
                "A database is an organized collection of data that can be stored, managed and retrieved efficiently.");

        answers.put("sql",
                "SQL stands for Structured Query Language. It is used to create, read, update and delete data in relational databases.");

        answers.put("html",
                "HTML stands for HyperText Markup Language. It is used to structure content on web pages.");

        answers.put("css",
                "CSS stands for Cascading Style Sheets. It controls the appearance, layout and design of web pages.");

        answers.put("data_analytics",
                "Data Analytics is the process of examining data to discover patterns, generate insights and support decision-making. Common tools include Excel, SQL, Python and Power BI.");

        answers.put("data_structure",
                "A data structure is a way of organizing and storing data. Examples include arrays, linked lists, stacks, queues, trees and graphs.");

        answers.put("networking",
                "Computer networking connects computers and devices to exchange information. Common concepts include IP addresses, protocols, routers and switches.");

        answers.put("web_development",
                "Web development involves creating websites and web applications using technologies such as HTML, CSS, JavaScript and server-side languages.");

        answers.put("computer_basics",
                "A computer is an electronic device that accepts input, processes data, stores information and produces output.");

        answers.put("technology",
                "Technology is the application of scientific knowledge to develop tools, systems and solutions that solve practical problems.");

        answers.put("java_vs_python",
                "Java is a statically typed, compiled-to-bytecode language, while Python is dynamically typed and interpreted. Both are widely used in software development and AI.");

        answers.put("identity",
                "I am SYNORA, a Java-based AI-style chatbot developed using NLP techniques, a trained Python machine learning model and a graphical user interface.");

        answers.put("capabilities",
                "I can answer questions about Java, Python, programming, OOP, machine learning, NLP, databases, data analytics and computer science concepts.");

        answers.put("career",
                "A technology career can include software development, data analytics, machine learning, UI/UX design and web development. Building projects and practicing technical skills can help you prepare.");

        answers.put("help",
                "You can ask me about Java, Python, OOP, algorithms, machine learning, NLP, databases, networking and web development.");

        answers.put("synora_work",
                "SYNORA uses a Java Swing GUI, Java NLP preprocessing, a Python-trained TF-IDF and SVM intent classifier, and a FAQ-based response system.");

    }

    // =====================================
    // CALL PYTHON ML API
    // =====================================

    private String predictIntent(String question) {

        try {

            String json = "{\"question\":\""
                    + escapeJson(question) + "\"}";

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(ML_API))
                    .timeout(Duration.ofSeconds(4))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(json))
                    .build();

            HttpResponse<String> response = client.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );

            if (response.statusCode() != 200)
                return null;

            String body = response.body();

            boolean accepted = body.contains("\"accepted\": true")
                    || body.contains("\"accepted\":true");

            if (!accepted)
                return null;

            Matcher matcher = Pattern.compile(
                    "\"intent\"\\s*:\\s*\"([^\"]+)\""
            ).matcher(body);

            if (matcher.find())
                return matcher.group(1);

        } catch (Exception e) {
            System.out.println("ML API unavailable: " + e.getMessage());
        }

        return null;
    }

    // =====================================
    // JSON ESCAPING
    // =====================================

    private String escapeJson(String value) {

        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    // =====================================
    // FAQ FALLBACK
    // =====================================

    private String findFaqAnswer(String question) {

        double best = 0;
        String answer = null;

        for (String[] item : faq) {

            double score = nlp.similarity(
                    question,
                    item[0]
            );

            if (score > best) {
                best = score;
                answer = item[1];
            }
        }

        return best >= 0.20 ? answer : null;
    }

    // =====================================
    // MAIN CHATBOT RESPONSE
    // =====================================

    public String reply(String input) {

        String q = nlp.normalize(input);

        if (q.isBlank())
            return "Please type a message so I can help you.";

        if (q.matches(".*\\b(hello|hi|hey)\\b.*"))
            return "Hello! I am SYNORA. How can I help you today?";

        if (q.matches(".*\\b(thank|thanks)\\b.*"))
            return "You're welcome! Happy to help.";

        if (q.matches(".*\\b(bye|goodbye)\\b.*"))
            return "Goodbye! Have a wonderful day.";

        // First: Python ML prediction
        String intent = predictIntent(input);

        if (intent != null) {

            System.out.println("ML Intent: " + intent);

            String answer = answers.get(intent);

            if (answer != null)
                return answer;

        }

        // Second: Java NLP FAQ fallback
        String faqAnswer = findFaqAnswer(input);

        if (faqAnswer != null)
            return faqAnswer;

        // Final fallback
        return "I could not confidently understand your question yet. "
                + "Please try asking in another way. "
                + "You can ask me about Java, Python, NLP, "
                + "Machine Learning, OOP and programming.";
    }
}
