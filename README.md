# 🎤 Voice RAG Customer Care Assistant

A voice-enabled customer care assistant built with **Java Spring Boot** that uses **Retrieval-Augmented Generation (RAG)** to answer customer questions from a knowledge base.

## ✨ Features

- 🎙️ **Voice Input/Output**: Speech-to-Text (STT) and Text-to-Speech (TTS) using Web Speech API
- 🔄 **Barge-in Support**: Users can interrupt the bot while it's speaking
- 🧠 **RAG Pipeline**: Vector-based semantic search with OpenAI embeddings
- 📚 **Knowledge Base**: 15+ FAQ documents across multiple categories
- 🎯 **Intent Detection**: Automatically detects Returns, Order Status, Billing, and general FAQ intents
- 📦 **Mock Order Tracking**: Simulated order status API
- 📊 **Performance Metrics**: Real-time latency tracking and source citations
- 🌐 **Beautiful UI**: Modern, responsive web interface

## 🏗️ Architecture

```
┌─────────────┐      ┌──────────────┐      ┌─────────────┐
│   Browser   │─────▶│  Spring Boot │─────▶│   OpenAI    │
│ (Web Speech)│      │   REST API   │      │ GPT + Embed │
└─────────────┘      └──────────────┘      └─────────────┘
                             │
                             ▼
                     ┌──────────────┐
                     │ Vector Store │
                     │   (FAISS)    │
                     └──────────────┘
```

## 🚀 Quick Start

### Prerequisites

- **Java 17** or higher
- **Maven 3.6+**
- **OpenAI API Key** ([Get one here](https://platform.openai.com/api-keys))

### Installation (< 15 minutes)

1. **Clone the repository**
   ```bash
   git clone <your-repo-url>
   cd voice-rag-assistant
   ```

2. **Configure environment variables**
   
   Create a `.env` file in the project root (or set environment variables):
   ```bash
   export OPENAI_API_KEY=your-openai-api-key-here
   ```

   Or on Windows:
   ```cmd
   set OPENAI_API_KEY=your-openai-api-key-here
   ```

3. **Build the project**
   ```bash
   mvn clean install
   ```

4. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

5. **Open the demo**
   
   Navigate to: `http://localhost:8762`

## 📋 Usage

### Voice Interaction
1. Click the microphone button
2. Speak your question (e.g., "What is your return policy?" or "Where is my order #12345?")
3. Listen to the AI assistant's response
4. Click the microphone again to interrupt or ask another question

### Text Interaction
- Type your question in the text box and press Enter or click Send

### Sample Questions
- "What is your return policy?"
- "How do I track my order?"
- "What payment methods do you accept?"
- "Where is my order #12345?"
- "Can I exchange an item?"

## 🎯 Supported Intents

1. **Returns** - Questions about returns, refunds, and exchanges
2. **Order Status** - Track orders and delivery information
3. **Billing** - Payment methods, invoices, and billing issues
4. **General FAQ** - Product info, account management, shipping, etc.

## 📁 Project Structure

```
voice-rag-assistant/
├── src/
│   ├── main/
│   │   ├── java/com/customercare/
│   │   │   ├── config/          # Configuration classes
│   │   │   ├── controller/      # REST API controllers
│   │   │   ├── model/           # Data models
│   │   │   ├── service/         # Business logic
│   │   │   └── VoiceRagAssistantApplication.java
│   │   └── resources/
│   │       ├── static/          # Frontend files (HTML, CSS, JS)
│   │       ├── data/faq/        # Knowledge base documents
│   │       └── application.properties
│   └── test/                    # Unit tests
├── pom.xml                      # Maven dependencies
├── README.md
└── .env.example                 # Environment variables template
```

## 🔧 Configuration

Edit `src/main/resources/application.properties`:

```properties
# Server
server.port=8762

# OpenAI
openai.api.key=${OPENAI_API_KEY}
openai.model=gpt-3.5-turbo
openai.embedding.model=text-embedding-ada-002

# RAG Settings
rag.chunk.size=500
rag.chunk.overlap=50
rag.top.k=3
```

## 📊 API Endpoints

### Query Endpoint
```http
POST /api/query
Content-Type: application/json

{
  "query": "What is your return policy?"
}
```

**Response:**
```json
{
  "answer": "We offer a 30-day return policy...",
  "citation": "(from Returns Policy)",
  "intent": "RETURNS",
  "sources": ["Returns Policy"],
  "latencyMs": 1250
}
```

### Health Check
```http
GET /api/health
```

### Admin Endpoints
```http
POST /api/admin/reingest  # Reingest documents
GET /api/admin/stats      # Get system stats
```

## 🗄️ Knowledge Base Management

### Adding New Documents

1. **JSON Format** (for FAQ):
   ```json
   [
     {
       "question": "Your question here?",
       "answer": "Your answer here.",
       "category": "Category Name"
     }
   ]
   ```
   Place in: `src/main/resources/data/faq/`

2. **Markdown/Text Format**:
   Place `.md` or `.txt` files in: `src/main/resources/data/faq/`

3. **Reingest documents**:
   ```bash
   curl -X POST http://localhost:8762/api/admin/reingest
   ```

## 🚢 Deployment

### Option 1: Heroku

```bash
# Install Heroku CLI
heroku login
heroku create your-app-name

# Set environment variables
heroku config:set OPENAI_API_KEY=your-key-here

# Deploy
git push heroku main
heroku open
```

### Option 2: Render

1. Create a new Web Service on [Render](https://render.com)
2. Connect your GitHub repository
3. Set build command: `mvn clean install`
4. Set start command: `java -jar target/voice-rag-assistant-1.0.0.jar`
5. Add environment variable: `OPENAI_API_KEY`

### Option 3: Docker

```dockerfile
FROM openjdk:17-slim
COPY target/voice-rag-assistant-1.0.0.jar app.jar
EXPOSE 8762
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

```bash
docker build -t voice-rag-assistant .
docker run -p 8762:8762 -e OPENAI_API_KEY=your-key voice-rag-assistant
```

## 📹 Demo Video

[Link to your demo video]

## 🧪 Testing

```bash
# Run all tests
mvn test

# Run specific test
mvn test -Dtest=RAGServiceTest
```

## 📈 Performance Metrics

- Average query latency: ~1-2 seconds
- Vector search: < 100ms
- LLM response: ~1 second
- TTS latency: Browser-dependent

## 🔒 Security Notes

- Never commit `.env` or `application.properties` with real API keys
- Use environment variables for all sensitive data
- HTTPS recommended for production deployment
- Implement rate limiting for production use

## 🛠️ Troubleshooting

### Browser doesn't support voice
- Use Google Chrome or Microsoft Edge
- Enable microphone permissions

### OpenAI API errors
- Check your API key is valid
- Verify you have API credits
- Check rate limits

### Documents not loading
- Verify files are in `src/main/resources/data/faq/`
- Check file format (JSON/MD/TXT)
- Trigger reingest: `POST /api/admin/reingest`

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## 📄 License

This project is licensed under the MIT License.

## 👨‍💻 Author

Built with ❤️ using Java Spring Boot, OpenAI, and Web Speech API

## 🙏 Acknowledgments

- OpenAI for GPT and embedding models
- Spring Boot framework
- Web Speech API
- LangChain4j for RAG utilities

---

**Live Demo**: [Your hosted demo URL]

**Questions?** Open an issue or contact support.

