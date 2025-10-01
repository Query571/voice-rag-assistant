# 🚀 Quick Start Guide (5 Minutes)

Get the Voice RAG Customer Care Assistant running locally in under 5 minutes!

## ⚡ Prerequisites

- Java 17+ installed ([Download](https://adoptium.net/))
- Maven 3.6+ installed ([Download](https://maven.apache.org/download.cgi))
- OpenAI API key ([Get one](https://platform.openai.com/api-keys))

## 📦 Step 1: Clone & Navigate

```bash
cd assignment
```

## 🔑 Step 2: Set OpenAI API Key

### Windows (PowerShell):
```powershell
$env:OPENAI_API_KEY="your-api-key-here"
```

### Windows (Command Prompt):
```cmd
set OPENAI_API_KEY=your-api-key-here
```

### macOS/Linux:
```bash
export OPENAI_API_KEY="your-api-key-here"
```

## 🏗️ Step 3: Build & Run

```bash
mvn clean install
mvn spring-boot:run
```

**Wait for**: "Started VoiceRagAssistantApplication"

## 🌐 Step 4: Open the App

Open your browser to: **http://localhost:8762**

## 🎤 Step 5: Try It Out!

1. **Click the microphone button** (make sure to allow microphone access)
2. **Say**: "What is your return policy?"
3. **Listen** to the AI assistant's response
4. **Try more questions**:
   - "How do I track my order?"
   - "Where is my order 12345?"
   - "What payment methods do you accept?"

## ✅ You're Done!

The app is now running with:
- ✅ Voice input/output working
- ✅ 15+ FAQ documents loaded
- ✅ RAG pipeline active
- ✅ Multiple intents supported

## 🎯 Next Steps

- Read [README.md](README.md) for full documentation
- See [DEPLOYMENT.md](DEPLOYMENT.md) to deploy online
- Customize FAQ data in `src/main/resources/data/faq/`

## 🐛 Troubleshooting

### "Port 8762 already in use"
```bash
# Change port in application.properties or:
mvn spring-boot:run -Dspring-boot.run.arguments=--server.port=8080
```

### "Microphone not working"
- Use Chrome or Edge browser
- Click the padlock icon → Allow microphone
- Check browser console for errors

### "OpenAI API error"
- Verify your API key is correct
- Check you have credits: https://platform.openai.com/usage
- Ensure no extra quotes or spaces in the API key

### "No documents loaded"
Check logs for "Successfully ingested X documents"

---

**Need more help?** Check [README.md](README.md) or create an issue!

